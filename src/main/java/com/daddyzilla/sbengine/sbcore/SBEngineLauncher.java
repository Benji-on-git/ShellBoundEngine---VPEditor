package com.daddyzilla.sbengine.sbcore;

import java.io.File;

public class SBEngineLauncher {

    public static void main(String[] args) {
        System.out.println("=== Bedrock Server Launcher ===");
        try {
            launchBedrockServer();

            System.out.println("=== Bedrock server launched ===");

            // Keep the launcher running to capture server output
            Thread.currentThread().join();

        } catch (Exception e) {
            System.err.println("SBEngineLauncher encountered an error during startup:");
            e.printStackTrace();
        }
    }

    private static void launchBedrockServer() {
        try {
            // Update this path to your actual bedrock_server.exe location
            File bedrockExe = new File("C:/Users/benja/OneDrive/Desktop/ShellBound/ShellBoundEngine/src/main/java/com/daddyzilla/sbengine/modules/bedrock-server-1.21.93.1/bedrock_server.exe");

            System.out.println("Bedrock exe absolute path: " + bedrockExe.getAbsolutePath());
            System.out.println("Exists? " + bedrockExe.exists());

            if (!bedrockExe.exists()) {
                System.err.println("Bedrock server executable not found. Please check the path.");
                return;
            }

            ProcessBuilder pb = new ProcessBuilder(bedrockExe.getAbsolutePath());
            pb.redirectErrorStream(true);
            Process bedrockProcess = pb.start();

            new Thread(() -> {
                try (var reader = new java.io.BufferedReader(
                        new java.io.InputStreamReader(bedrockProcess.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        System.out.println("[BedrockServer] " + line);
                    }
                } catch (Exception e) {
                    System.err.println("[BedrockServer] Error reading process output:");
                    e.printStackTrace();
                }
            }).start();

        } catch (Exception ex) {
            System.err.println("Failed to start Bedrock server process:");
            ex.printStackTrace();
        }
    }
}
