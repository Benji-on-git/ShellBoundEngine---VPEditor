# === build_viewport_run.ps1 ===
$ErrorActionPreference = "Stop"
Write-Host "=== build_viewport_run.ps1 START ===" -ForegroundColor Cyan

& javac -version
& java  -version
if (-not $env:JAVA_HOME) { throw "JAVA_HOME not set (point it at JDK 21+)" }

$Root     = "src/main/java"
$BinDir   = "bin"
$LibDir   = "lib"
$MainFQCN = "com.daddyzilla.sbengine.modules.viewport.ViewportEditor"

$LibCP = Join-Path $PSScriptRoot "lib\*"

Write-Host "JAVA_HOME = $($env:JAVA_HOME)"
Write-Host "Root source folder : $Root"
Write-Host "Bin output folder  : $BinDir"
Write-Host "Lib folder         : $LibDir"
Write-Host "Main class         : $MainFQCN"

# (Optional clean)  — uncomment if you want a fresh bin each run
# if (Test-Path $BinDir) { Remove-Item -Recurse -Force $BinDir }
New-Item -ItemType Directory -Force $BinDir | Out-Null

# Gather sources
Write-Host "Scanning sources..."
$Sources = Get-ChildItem -Path $Root -Recurse -Filter *.java -File | Select-Object -Expand FullName
if ($Sources.Count -eq 0) { throw "No .java sources found under $Root" }
Write-Host ("Found {0} .java files" -f $Sources.Count)
$Sources | Select-Object -First 5 | ForEach-Object { Write-Host "  - $_" }

# Scrub UTF-8 BOMs (only if needed)
Write-Host "Scrubbing UTF-8 BOMs if present..."
[int]$Scrubbed = 0
foreach ($f in $Sources) {
  $bytes = [System.IO.File]::ReadAllBytes($f)
  if ($bytes.Length -ge 3 -and $bytes[0] -eq 0xEF -and $bytes[1] -eq 0xBB -and $bytes[2] -eq 0xBF) {
    [System.IO.File]::WriteAllBytes($f, $bytes[3..($bytes.Length-1)])
    $Scrubbed++
  }
}
Write-Host "BOMs removed from $Scrubbed file(s)."

# Argfile (ASCII; no BOM)
$Argfile = Join-Path $PSScriptRoot "sources.argfile"
$Sources -replace '\\','/' | Set-Content -LiteralPath $Argfile -Encoding Ascii
Write-Host "Writing argfile: $Argfile"

# Compile
$Javac = Join-Path $env:JAVA_HOME "bin\javac.exe"
Write-Host "Compiling with JDK at $($env:JAVA_HOME) ..." -ForegroundColor Cyan
& $Javac --release 21 -encoding UTF-8 -cp $LibCP -d $BinDir "@$Argfile"
if ($LASTEXITCODE -ne 0) { Write-Host "Compilation failed (exit $LASTEXITCODE)" -ForegroundColor Red; exit $LASTEXITCODE }
Write-Host "Compilation OK." -ForegroundColor Green

# Verify main class exists
$MainRelClass   = ($MainFQCN -replace '\.', '\') + ".class"
$MainClassPath  = Join-Path $BinDir $MainRelClass
if (-not (Test-Path $MainClassPath)) {
  Write-Host "Expected main class not found at:" -ForegroundColor Yellow
  Write-Host "  $MainClassPath"
  Write-Host "Searching for *ViewportEditor.class under bin/ ..."
  $found = Get-ChildItem -Path $BinDir -Recurse -Filter "ViewportEditor.class" -File | Select-Object -First 1
  if ($found) {
    Write-Host "Found at: $($found.FullName)" -ForegroundColor Yellow
    Write-Host "=> Package/FQCN mismatch. Update `\$MainFQCN` to match that path." -ForegroundColor Yellow
  } else {
    Write-Host "ViewportEditor.class not found in bin/. Check the package in the source file." -ForegroundColor Red
  }
  throw "Main class not found: $MainFQCN"
}

# Run
$Java   = Join-Path $env:JAVA_HOME "bin\java.exe"
$AbsBin = Join-Path $PSScriptRoot $BinDir
$AbsLib = $LibCP
$CP     = "$AbsBin;$AbsLib"

Write-Host "Classpath: $CP"
Write-Host "Launching $MainFQCN ..." -ForegroundColor Cyan
& $Java --enable-native-access=ALL-UNNAMED -cp $CP $MainFQCN
exit $LASTEXITCODE
