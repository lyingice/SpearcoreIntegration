package com.spearcore.integration.forge.verify;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Tiny dependency-free assertion/report helper for the development verification harness. */
final class TestReport {
    private final String mode;
    private final Path outDir;
    private final List<String> lines = new ArrayList<>();
    private int passed;
    private int failed;

    TestReport(String mode, Path outDir) {
        this.mode = mode;
        this.outDir = outDir;
    }

    void check(String name, boolean condition, String detail) {
        if (condition) {
            passed++;
            lines.add("PASS | " + name + " | " + detail);
            System.out.println("[SCI-VERIFY] PASS " + name + " | " + detail);
        } else {
            failed++;
            lines.add("FAIL | " + name + " | " + detail);
            System.out.println("[SCI-VERIFY] FAIL " + name + " | " + detail);
        }
    }

    void info(String name, Object value) {
        lines.add("INFO | " + name + " | " + value);
        System.out.println("[SCI-VERIFY] INFO " + name + " = " + value);
    }

    void error(String name, Throwable error) {
        failed++;
        StringBuilder sb = new StringBuilder();
        sb.append(error.getClass().getName()).append(": ").append(error.getMessage());
        for (StackTraceElement element : error.getStackTrace()) {
            sb.append("\n    at ").append(element);
            if (sb.length() > 4000) {
                break;
            }
        }
        lines.add("FAIL | " + name + " | " + sb);
        System.out.println("[SCI-VERIFY] FAIL " + name + " | " + sb);
        error.printStackTrace(System.out);
    }

    boolean ok() {
        return failed == 0;
    }

    void write() {
        try {
            Files.createDirectories(outDir);
            java.util.List<String> out = new ArrayList<>(lines);
            out.add("SUMMARY | mode=" + mode + " passed=" + passed + " failed=" + failed);
            Path file = outDir.resolve("verify-" + mode + ".txt");
            Files.write(file, out, StandardCharsets.UTF_8);
            System.out.println("[SCI-VERIFY] report written to " + file.toAbsolutePath());
        } catch (IOException e) {
            System.out.println("[SCI-VERIFY] failed to write report: " + e);
        }
    }
}
