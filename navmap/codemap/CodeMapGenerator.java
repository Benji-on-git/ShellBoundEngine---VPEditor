package codemap;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * CodeMapGenerator — generates CODEMAP.md by scanning all Java sources.
 * Java 8 compatible (no 'record', no 'var', no List.of, no Path.of, no String.strip).
 *
 * Usage (from repo root):
 *   javac navmap/codemap/CodeMapGenerator.java && java codemap.CodeMapGenerator
 */
public final class CodeMapGenerator {

    // package line:  package com.example.foo;
    private static final Pattern PKG_RE = Pattern.compile("^\\s*package\\s+([\\w\\.]+)\\s*;\\s*$");

    // top-level type: class|interface|enum|record Name [extends X] [implements A, B] {
    private static final Pattern TYPE_RE = Pattern.compile(
        "^\\s*(?:public\\s+)?(?:abstract\\s+|final\\s+)?(class|interface|enum|record)\\s+([A-Za-z0-9_]+)"
      + "(?:\\s+extends\\s+([A-Za-z0-9_\\.]+))?"
      + "(?:\\s+implements\\s+([A-Za-z0-9_\\.,\\s]+))?\\s*\\{?.*$"
    );

    private static final class TypeInfo {
        final String kind;
        final String name;
        final String extendsType;
        final List<String> implementsTypes;
        final Path file;

        TypeInfo(String kind, String name, String extendsType, List<String> implementsTypes, Path file) {
            this.kind = kind;
            this.name = name;
            this.extendsType = extendsType;
            this.implementsTypes = implementsTypes;
            this.file = file;
        }
    }

    public static void main(String[] args) throws Exception {
        Path repoRoot = Paths.get("").toAbsolutePath().normalize();

        // 1) discover all src roots like **/src/main/java
        List<Path> srcRoots = discoverSrcRoots(repoRoot);

        // 2) parse .java files into package -> types map
        Map<String, List<TypeInfo>> byPackage = new TreeMap<String, List<TypeInfo>>();
        for (Path root : srcRoots) {
            scanSourceRoot(root, byPackage);
        }

        // 3) write CODEMAP.md at repo root
        Path out = repoRoot.resolve("CODEMAP.md");
        writeCodeMap(out, byPackage, srcRoots, repoRoot);

        int total = 0;
        for (List<TypeInfo> list : byPackage.values()) total += list.size();
        System.out.println("Generated " + relativize(repoRoot, out) + " with " + total + " types.");
    }

    private static List<Path> discoverSrcRoots(Path repoRoot) throws IOException {
        List<Path> roots = new ArrayList<Path>();
        // Walk up to depth 6 and find */src/main/java
        try (Stream<Path> walk = Files.walk(repoRoot, 6)) {
            List<Path> found = walk
                .filter(Files::isDirectory)
                .filter(p -> p.getNameCount() >= 3)
                .filter(p -> p.endsWith(Paths.get("src", "main", "java")))
                .collect(Collectors.toList());
            roots.addAll(found);
        }
        // fallback: mono-source at /src
        if (roots.isEmpty()) {
            Path alt = repoRoot.resolve("src");
            if (Files.isDirectory(alt)) roots.add(alt);
        }
        Collections.sort(roots, new Comparator<Path>() {
            @Override public int compare(Path a, Path b) {
                return a.toString().toLowerCase().compareTo(b.toString().toLowerCase());
            }
        });
        return roots;
    }

    private static void scanSourceRoot(Path srcRoot, Map<String, List<TypeInfo>> byPackage) throws IOException {
        try (Stream<Path> stream = Files.walk(srcRoot)) {
            for (Path p : stream.filter(p -> p.toString().endsWith(".java")).collect(Collectors.toList())) {
                parseFile(p, byPackage);
            }
        }
    }

    private static void parseFile(Path file, Map<String, List<TypeInfo>> byPackage) {
        String pkg = "(default)";
        String kind = null, name = null, extendsType = null;
        List<String> implementsTypes = Collections.emptyList();

        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            for (String raw : lines) {
                String line = raw == null ? "" : raw.trim();

                // capture package
                if ("(default)".equals(pkg)) {
                    Matcher mPkg = PKG_RE.matcher(line);
                    if (mPkg.matches()) {
                        pkg = mPkg.group(1);
                        continue;
                    }
                }

                // skip simple comments/annotations
                if (line.startsWith("//") || line.startsWith("*") || line.startsWith("/*") || line.startsWith("@")) {
                    continue;
                }

                // capture first top-level type
                Matcher mType = TYPE_RE.matcher(line);
                if (mType.matches()) {
                    kind = mType.group(1);
                    name = mType.group(2);
                    extendsType = mType.group(3);
                    String impl = mType.group(4);
                    if (impl != null) {
                        implementsTypes = Arrays.stream(impl.split(","))
                                .map(new java.util.function.Function<String, String>() {
                                    @Override public String apply(String s) { return s.trim(); }
                                })
                                .filter(new java.util.function.Predicate<String>() {
                                    @Override public boolean test(String s) { return !s.isEmpty(); }
                                })
                                .collect(Collectors.toList());
                    } else {
                        implementsTypes = Collections.emptyList();
                    }
                    break;
                }
            }
        } catch (IOException ignored) {
            return;
        }

        if (name != null) {
            List<TypeInfo> list = byPackage.get(pkg);
            if (list == null) {
                list = new ArrayList<TypeInfo>();
                byPackage.put(pkg, list);
            }
            list.add(new TypeInfo(kind, name, extendsType, implementsTypes, file));
        }
    }

    private static void writeCodeMap(Path out, Map<String, List<TypeInfo>> byPackage, List<Path> roots, Path repoRoot) {
        try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(out, StandardCharsets.UTF_8))) {
            pw.println("# CODEMAP");
            pw.println();
            pw.println("_Auto-generated overview of packages and top-level types._");
            pw.println();
            pw.println("**Scanned roots:**");
            for (Path r : roots) pw.println("- " + relativize(repoRoot, r));
            pw.println();

            for (Map.Entry<String, List<TypeInfo>> entry : byPackage.entrySet()) {
                String pkg = entry.getKey();
                List<TypeInfo> types = entry.getValue();
                Collections.sort(types, new Comparator<TypeInfo>() {
                    @Override public int compare(TypeInfo a, TypeInfo b) {
                        return a.name.compareTo(b.name);
                    }
                });

                pw.println("## " + pkg);
                for (TypeInfo t : types) {
                    String path = relativize(repoRoot, t.file);
                    StringBuilder line = new StringBuilder();
                    line.append("- `").append(t.kind).append("` **").append(t.name).append("**");
                    if (t.extendsType != null) line.append(" _extends_ `").append(t.extendsType).append("`");
                    if (t.implementsTypes != null && !t.implementsTypes.isEmpty()) {
                        line.append(" _implements_ `").append(joinBacktickComma(t.implementsTypes)).append("`");
                    }
                    line.append("  \n  <sub><code>").append(path).append("</code></sub>");
                    pw.println(line.toString());
                }
                pw.println();
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to write CODEMAP.md", e);
        }
    }

    private static String joinBacktickComma(List<String> items) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append("`, `");
            sb.append(items.get(i));
        }
        return sb.toString();
    }

    private static String relativize(Path root, Path p) {
        try {
            return root.relativize(p.toAbsolutePath().normalize()).toString().replace('\\','/');
        } catch (Exception e) {
            return p.toString().replace('\\','/');
        }
    }
}
