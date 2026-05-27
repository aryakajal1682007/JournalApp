package org.example.journalapp;


import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static java.lang.System.out;

public class log {
    public static void main(String[] args) {

        logsfile();
        logFile();
    }

    private static void logsfile() {
        try {
            File myfile = new File("server.log");

            if (myfile.createNewFile()) {
                out.println("File created successfully:"+ myfile);
            } else {
                out.println("File already exists.");
            }

            try (FileWriter fileWriter = new FileWriter(myfile)) {
                fileWriter.write("2026-05-18 11:30:01 [ERROR] IP:192.168.1.45 - Status:404 - Page Not Found\n");
                fileWriter.write("2026-05-18 11:30:02 [INFO] IP:10.0.0.12 - Request processed successfully\n");
                fileWriter.write("2026-05-18 11:30:02 [ERROR] IP:192.168.1.45 - Status:500 - Internal Error\n");
                fileWriter.write("2026-05-18 11:30:03 [ERROR] IP:192.168.1.45 - Status:404 - Rapid hitting\n");
                fileWriter.write("2026-05-18 11:30:04 [WARN] IP:172.16.254.1 - Memory warning\n");
                fileWriter.write("2026-05-18 11:30:04 [ERROR] IP:192.168.1.45 - Status:404 - Attack simulation\n");
                fileWriter.write("2026-05-18 11:30:05 [ERROR] IP:10.0.0.12 - Status:500 - Database down\n");
            }

        } catch (IOException e) {
            out.println("Error : " + e.getMessage());
        }
    }

    private static void logFile() {
        out.println("Scanning logs by Regex...");

        String regex = "^(\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}) \\[ERROR\\] IP:([\\d\\.]+) - Status:(\\d+)";
        Pattern pattern = Pattern.compile(regex);

        HashMap<String, Integer> error = new HashMap<>();

        try (BufferedReader br = new BufferedReader(new FileReader("server.log"))) {
            String line;

            while ((line = br.readLine()) != null) {
                Matcher m = pattern.matcher(line);

                if (m.find()) {
                    String time = m.group(1); // date-time
                    String ip = m.group(2);   // IP address
                    String code = m.group(3); // status code

                    out.println("Time: " + time + " | IP: " + ip + " | Status: " + code);

                    error.put(ip, error.getOrDefault(ip, 0) + 1);
                }
            }
        } catch (IOException e) {
            out.println("Error: " + e.getMessage());
        }

        out.println("\n-------------------- SECURITY ANALYSIS REPORT --------------------");
        for (Map.Entry<String, Integer> entry : error.entrySet()) {
            String ip = entry.getKey();
            int count = entry.getValue();
            out.println("User IP: " + ip + " triggered " + count + " bad server responses.");
            
            if (count > 2) {
                out.println("ALERT: IP " + ip + " is executing /spam requests!");
            }
        }
        out.println("------------------------------------------------------------------\n");
    }
}