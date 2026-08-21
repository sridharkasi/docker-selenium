package com.example.tests;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * Combines every suite's "results-*.txt" (written by ScreenshotListener) plus their
 * screenshots into a single self-contained HTML report with inlined, base64 images.
 * Deliberately dependency-free (no Selenium/TestNG/JSON libs) so CI can compile and
 * run it with plain javac/java after downloading each suite's artifact.
 */
public final class ReportMerger {

    public static void main(String[] args) throws IOException {
        if (args.length < 2) {
            System.err.println("Usage: ReportMerger <artifactsRootDir> <outputHtmlFile>");
            System.exit(1);
        }
        Path root = Paths.get(args[0]);
        Path output = Paths.get(args[1]);

        List<Row> rows = new ArrayList<>();
        try (Stream<Path> paths = Files.walk(root)) {
            List<Path> resultFiles = paths
                    .filter(p -> p.getFileName().toString().startsWith("results-")
                            && p.getFileName().toString().endsWith(".txt"))
                    .sorted(Comparator.comparing(Path::toString))
                    .toList();
            for (Path file : resultFiles) {
                rows.addAll(parse(file));
            }
        }

        if (output.toAbsolutePath().getParent() != null) {
            Files.createDirectories(output.toAbsolutePath().getParent());
        }
        Files.writeString(output, render(rows));
        System.out.println("Wrote combined report with " + rows.size() + " test(s) to " + output);
    }

    private static List<Row> parse(Path file) throws IOException {
        // Screenshots live in a sibling "screenshots" dir next to this suite's "test-reports" dir.
        Path screenshotDir = file.getParent().getParent().resolve("screenshots");
        List<Row> rows = new ArrayList<>();
        for (String line : Files.readAllLines(file)) {
            if (line.isBlank()) {
                continue;
            }
            String[] parts = line.split("\\|\\|\\|", -1);
            if (parts.length != 6) {
                continue;
            }
            Row row = new Row(parts[0], parts[1], parts[2], parts[3], Long.parseLong(parts[4]));
            if (!parts[5].isEmpty()) {
                row.screenshotPath = screenshotDir.resolve(parts[5]);
            }
            rows.add(row);
        }
        return rows;
    }

    private static String render(List<Row> rows) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html><head><meta charset='utf-8'><title>Selenium Test Report</title>");
        sb.append("<style>");
        sb.append("body{font-family:Arial,sans-serif;margin:24px;background:#f7f7f9;color:#222}");
        sb.append("h1{margin-bottom:4px}");
        sb.append(".summary{margin-bottom:20px;color:#555}");
        sb.append("table{border-collapse:collapse;width:100%;background:#fff}");
        sb.append("th,td{border:1px solid #ddd;padding:8px;text-align:left;vertical-align:top}");
        sb.append("th{background:#333;color:#fff}");
        sb.append(".PASS{color:#1a7f37;font-weight:bold}");
        sb.append(".FAIL{color:#c62828;font-weight:bold}");
        sb.append(".SKIP{color:#b8860b;font-weight:bold}");
        sb.append("img{max-width:320px;border:1px solid #ccc;border-radius:4px}");
        sb.append("</style></head><body>");
        sb.append("<h1>Selenium Parallel Test Report</h1>");

        long pass = rows.stream().filter(r -> r.status.equals("PASS")).count();
        long fail = rows.stream().filter(r -> r.status.equals("FAIL")).count();
        long skip = rows.stream().filter(r -> r.status.equals("SKIP")).count();
        sb.append("<p class='summary'>").append(rows.size()).append(" test(s) - ")
                .append(pass).append(" passed, ").append(fail).append(" failed, ")
                .append(skip).append(" skipped</p>");

        sb.append("<table><tr><th>Suite</th><th>Class</th><th>Test</th><th>Status</th>")
                .append("<th>Duration (ms)</th><th>Screenshot</th></tr>");
        for (Row row : rows) {
            sb.append("<tr>");
            sb.append("<td>").append(escape(row.suite)).append("</td>");
            sb.append("<td>").append(escape(row.className)).append("</td>");
            sb.append("<td>").append(escape(row.method)).append("</td>");
            sb.append("<td class='").append(row.status).append("'>").append(row.status).append("</td>");
            sb.append("<td>").append(row.durationMs).append("</td>");
            sb.append("<td>").append(imageTag(row.screenshotPath)).append("</td>");
            sb.append("</tr>");
        }
        sb.append("</table></body></html>");
        return sb.toString();
    }

    private static String imageTag(Path screenshotPath) {
        if (screenshotPath == null || !Files.isRegularFile(screenshotPath)) {
            return "(no screenshot)";
        }
        try {
            byte[] bytes = Files.readAllBytes(screenshotPath);
            String base64 = Base64.getEncoder().encodeToString(bytes);
            return "<img src='data:image/png;base64," + base64 + "'/>";
        } catch (IOException e) {
            return "(screenshot unreadable)";
        }
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static final class Row {
        final String suite;
        final String className;
        final String method;
        final String status;
        final long durationMs;
        Path screenshotPath;

        Row(String suite, String className, String method, String status, long durationMs) {
            this.suite = suite;
            this.className = className;
            this.method = method;
            this.status = status;
            this.durationMs = durationMs;
        }
    }
}
