package tracker.service;

import javafx.application.Platform;
import tracker.dao.UtilityDao;
import tracker.exception.DatabaseException;
import tracker.model.MeterReading;
import tracker.model.User;
import tracker.model.UtilityBill;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.function.Consumer;

/**
 * Unit 3: Multithreading, Synchronization, and Java File I/O
 * Runs monthly usage comparisons and anomaly detection in background threads,
 * protects shared summary variables using synchronized methods,
 * and exports/imports reports using BufferedWriter and BufferedReader.
 */
public class ReportAndAnalysisTask {

    private final UtilityDao dao;

    // Shared state protected by synchronized methods (Unit 3: Synchronization)
    private String lastAnalysisSummary = "No background analysis run yet.";
    private double lastTotalElecUnits = 0.0;
    private double lastTotalWaterUnits = 0.0;
    private int lastAlertCount = 0;
    private int totalAnalysisRuns = 0;

    public ReportAndAnalysisTask(UtilityDao dao) {
        this.dao = dao;
    }

    public synchronized void recordAnalysisResult(String summary, double totalElecUnits,
                                                  double totalWaterUnits, int alertCount) {
        this.lastAnalysisSummary = summary;
        this.lastTotalElecUnits = totalElecUnits;
        this.lastTotalWaterUnits = totalWaterUnits;
        this.lastAlertCount = alertCount;
        this.totalAnalysisRuns++;
    }

    public synchronized String getLastAnalysisSummary() {
        return lastAnalysisSummary;
    }

    public synchronized String getSharedStatusLine() {
        return "Shared Sync Stats -> Total Runs: " + totalAnalysisRuns
                + " | Last Elec Total: " + String.format("%.1f", lastTotalElecUnits) + " kWh"
                + " | Last Water Total: " + String.format("%.1f", lastTotalWaterUnits) + " kL"
                + " | Alerts Found: " + lastAlertCount;
    }

    /**
     * Unit 3: Multithreading
     * Runs monthly comparison and high-usage detection in a separate Thread.
     */
    public void runMonthlyAnalysisInBackground(User user, Consumer<String> onComplete) {
        Thread worker = new Thread(() -> {
            String reportText;
            try {
                // Brief pause to clearly simulate background processing
                Thread.sleep(250);
                reportText = buildAnalysisReportText(user);
            } catch (Exception e) {
                reportText = "Background analysis error: " + e.getMessage();
            }

            final String finalOutput = reportText;
            deliverToUi(onComplete, finalOutput);
        });
        worker.setName("MonthlyAnalysisThread");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * Unit 3: Multithreading + Java File I/O (BufferedWriter & FileWriter)
     * Generates a formatted monthly report and saves it to a .txt file.
     */
    public void exportReportToFile(User user, File targetFile, Consumer<String> onComplete) {
        Thread writerThread = new Thread(() -> {
            String statusMsg;
            try {
                if (targetFile.getParentFile() != null && !targetFile.getParentFile().exists()) {
                    targetFile.getParentFile().mkdirs();
                }

                String reportContent = buildAnalysisReportText(user);

                try (BufferedWriter writer = new BufferedWriter(new FileWriter(targetFile))) {
                    writer.write(reportContent);
                }

                statusMsg = "Report successfully saved to:\n" + targetFile.getAbsolutePath()
                        + "\n\n" + reportContent;
            } catch (Exception e) {
                statusMsg = "Failed to export report: " + e.getMessage();
            }

            final String finalMsg = statusMsg;
            deliverToUi(onComplete, finalMsg);
        });
        writerThread.setName("ReportExportThread");
        writerThread.setDaemon(true);
        writerThread.start();
    }

    /**
     * Unit 3: Multithreading + Java File I/O (BufferedWriter & FileWriter)
     * Exports all meter readings of the selected household into a CSV file.
     */
    public void exportReadingsToCsv(User user, File targetFile, Consumer<String> onComplete) {
        Thread csvThread = new Thread(() -> {
            String statusMsg;
            try {
                if (targetFile.getParentFile() != null && !targetFile.getParentFile().exists()) {
                    targetFile.getParentFile().mkdirs();
                }

                ArrayList<MeterReading> readings = dao.getReadingsByUser(user.getUserId());

                try (BufferedWriter writer = new BufferedWriter(new FileWriter(targetFile))) {
                    writer.write("ReadingID,UtilityType,BillingMonth,ReadingDate,PreviousReading,CurrentReading,UnitsConsumed,ExtraInfo,Remarks");
                    writer.newLine();

                    for (MeterReading r : readings) {
                        String safeRemarks = r.getRemarks() == null ? "" : r.getRemarks().replace(",", ";");
                        String line = r.getReadingId() + ","
                                + r.getUtilityType() + ","
                                + r.getBillingMonth() + ","
                                + r.getReadingDate() + ","
                                + r.getPreviousReading() + ","
                                + r.getCurrentReading() + ","
                                + r.getUnitsConsumed() + ","
                                + r.getExtraDetails() + ","
                                + safeRemarks;
                        writer.write(line);
                        writer.newLine();
                    }
                }

                statusMsg = "Exported " + readings.size() + " meter readings to CSV:\n"
                        + targetFile.getAbsolutePath();
            } catch (Exception e) {
                statusMsg = "Failed to export CSV: " + e.getMessage();
            }

            final String finalMsg = statusMsg;
            deliverToUi(onComplete, finalMsg);
        });
        csvThread.setName("CsvExportThread");
        csvThread.setDaemon(true);
        csvThread.start();
    }

    /**
     * Unit 3: Java File I/O (BufferedReader & FileReader)
     * Reads a previously saved report file and returns its contents.
     */
    public String readReportFromFile(File sourceFile) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(sourceFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        return sb.toString();
    }

    /**
     * Builds the full month-by-month comparison, high usage alert summary, and bill overview.
     */
    public String buildAnalysisReportText(User user) throws DatabaseException {
        if (user == null) {
            return "Please select a household first.";
        }

        StringBuilder sb = new StringBuilder();
        String nowStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        sb.append("====================================================================\n");
        sb.append("        SMART ELECTRICITY & WATER USAGE TRACKER - REPORT\n");
        sb.append("====================================================================\n");
        sb.append("Household   : ").append(user.getFullName()).append(" (Meter: ").append(user.getMeterNumber()).append(")\n");
        sb.append("Address     : ").append(user.getAddress()).append("\n");
        sb.append("Household   : ").append(user.getHouseholdSize()).append(" members\n");
        sb.append("Generated   : ").append(nowStr).append("\n");
        sb.append("Thread Name : ").append(Thread.currentThread().getName()).append("\n\n");

        HashMap<String, Double> elecMap = dao.getMonthlyUsageMap(user.getUserId(), "Electricity");
        HashMap<String, Double> waterMap = dao.getMonthlyUsageMap(user.getUserId(), "Water");
        HashMap<String, Double> costMap = dao.getCategoryCostMap(user.getUserId());
        ArrayList<MeterReading> allReadings = dao.getReadingsByUser(user.getUserId());
        ArrayList<UtilityBill> bills = dao.getBillsByUser(user.getUserId());

        int alertCount = 0;

        // 1. Electricity Month-by-Month Analysis
        sb.append("--- 1. ELECTRICITY MONTHLY CONSUMPTION COMPARISON (kWh) ---\n");
        double totalElec = 0.0;
        ArrayList<String> elecMonths = new ArrayList<>(elecMap.keySet());
        Collections.sort(elecMonths);

        double prevElec = -1;
        for (String month : elecMonths) {
            double units = elecMap.get(month);
            totalElec += units;
            String note = "Normal";
            if (prevElec > 0) {
                double pctChange = ((units - prevElec) / prevElec) * 100.0;
                if (pctChange > 25.0 || units > 300.0) {
                    note = String.format("HIGH USAGE ALERT (+%.1f%% vs prev month)", pctChange);
                    alertCount++;
                } else {
                    note = String.format("%+.1f%% vs prev month", pctChange);
                }
            }
            sb.append(String.format("  Month %-8s : %7.1f kWh   | %s\n", month, units, note));
            prevElec = units;
        }
        if (elecMonths.isEmpty()) {
            sb.append("  No electricity readings recorded.\n");
        }

        // 2. Water Month-by-Month Analysis
        sb.append("\n--- 2. WATER MONTHLY CONSUMPTION COMPARISON (kL) ---\n");
        double totalWater = 0.0;
        ArrayList<String> waterMonths = new ArrayList<>(waterMap.keySet());
        Collections.sort(waterMonths);

        double prevWater = -1;
        for (String month : waterMonths) {
            double units = waterMap.get(month);
            totalWater += units;
            String note = "Normal";
            if (prevWater > 0) {
                double pctChange = ((units - prevWater) / prevWater) * 100.0;
                if (pctChange > 25.0 || units > 25.0) {
                    note = String.format("HIGH USAGE ALERT (+%.1f%% vs prev month)", pctChange);
                    alertCount++;
                } else {
                    note = String.format("%+.1f%% vs prev month", pctChange);
                }
            }
            sb.append(String.format("  Month %-8s : %7.1f kL    | %s\n", month, units, note));
            prevWater = units;
        }
        if (waterMonths.isEmpty()) {
            sb.append("  No water readings recorded.\n");
        }

        // 3. Peak Consumption using Collections.max()
        MeterReading peakReading = dao.getPeakReading(allReadings);
        sb.append("\n--- 3. OVERALL SUMMARY & COST BREAKDOWN ---\n");
        sb.append(String.format("  Total Electricity Used : %.1f kWh (Total Bill: Rs. %.2f)\n",
                totalElec, costMap.getOrDefault("Electricity", 0.0)));
        sb.append(String.format("  Total Water Used       : %.1f kL  (Total Bill: Rs. %.2f)\n",
                totalWater, costMap.getOrDefault("Water", 0.0)));
        if (peakReading != null) {
            sb.append(String.format("  Peak Single Reading    : %s in %s (%.1f units)\n",
                    peakReading.getUtilityType(), peakReading.getBillingMonth(), peakReading.getUnitsConsumed()));
        }
        sb.append("  High Consumption Alerts: ").append(alertCount).append("\n");

        // 4. Unpaid Bills Reminder
        int unpaidCount = 0;
        double unpaidTotal = 0.0;
        for (UtilityBill b : bills) {
            if ("UNPAID".equalsIgnoreCase(b.getPaymentStatus())) {
                unpaidCount++;
                unpaidTotal += b.getBillAmount();
            }
        }
        sb.append(String.format("  Pending Unpaid Bills   : %d bill(s) totaling Rs. %.2f\n", unpaidCount, unpaidTotal));
        sb.append("====================================================================\n");

        String finalReport = sb.toString();
        recordAnalysisResult(finalReport, totalElec, totalWater, alertCount);
        return finalReport;
    }

    private void deliverToUi(Consumer<String> onComplete, String message) {
        if (onComplete == null) {
            return;
        }
        try {
            Platform.runLater(() -> onComplete.accept(message));
        } catch (IllegalStateException ex) {
            // Fallback when executed from a non-JavaFX test runner
            onComplete.accept(message);
        }
    }
}
