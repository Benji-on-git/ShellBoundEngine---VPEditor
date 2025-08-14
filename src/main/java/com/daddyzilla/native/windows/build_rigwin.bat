@echo on
call "C:\Program Files(x86)\Microsoft Visual Studio\2022\BuildTools\Common7\Tools\VsDevCmd.bat" -arch=x64
set "JAVA_HOME=C:\Program Files\jdk"
echo JAVA_HOME=%JAVA_HOME%

cd /d "C:\Users\benja\OneDrive\Desktop\ShellBound\ShellBoundEngine\src\main\java\com\daddyzilla\native\windows"
echo === CLEAN ===
del /q RigWin.dll RigWin.obj RigWin.exp RigWin.lib 2>nul

echo === COMPILE ===
cl /nologo /LD /O2 /EHsc /W4 ^
 /I"%JAVA_HOME%\include" ^
 /I"%JAVA_HOME%\include\win32" ^
 RigWin.c ^
 /link /OUT:RigWin.dll user32.lib gdi32.lib

echo === EXPORTS ===
dumpbin /exports RigWin.dll | findstr /i "RigWindow_maximize RigWindow_setDecorated"
echo === DONE ===
