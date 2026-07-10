package com.ditto.automation.utils;

import org.apache.poi.common.usermodel.HyperlinkType;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/*Collects the results of all executed test methods and generates a formatted Excel report containing an Execution Summary and detailed step-by-step execution results.**
*/
public class ExcelReportGenerator {

    private static final List<TestStepResult> RESULTS = new CopyOnWriteArrayList<>();
    private static volatile String capturedPremium = "N/A";
    private static volatile String runStartTime;
    private static volatile String runEndTime;

    public static void addResult(TestStepResult result) {
        RESULTS.add(result);
    }

    public static void setCapturedPremium(String premium) {
        capturedPremium = premium;
    }

    public static void setRunStartTime(String time) {
        runStartTime = time;
    }

    public static void setRunEndTime(String time) {
        runEndTime = time;
    }

    public static synchronized void generateReport(String outputPath) {
        File outputFile = new File(outputPath).getAbsoluteFile();
        File parentDir = outputFile.getParentFile();

        System.out.println("----------------------------------------------------------------");
        System.out.println("Current working directory : " + new File("").getAbsolutePath());
        System.out.println("Resolved report file path : " + outputFile.getAbsolutePath());

        if (parentDir != null && !parentDir.exists()) {
            boolean created = parentDir.mkdirs();
            System.out.println("Created report directory  : " + parentDir.getAbsolutePath() + " -> " + created);
        }

        try (Workbook workbook = new XSSFWorkbook()) {

            CellStyle titleStyle = titleStyle(workbook);
            CellStyle headerStyle = headerStyle(workbook);
            CellStyle passStyle = statusStyle(workbook, IndexedColors.GREEN.getIndex());
            CellStyle failStyle = statusStyle(workbook, IndexedColors.RED.getIndex());
            CellStyle skipStyle = statusStyle(workbook, IndexedColors.ORANGE.getIndex());
            CellStyle bodyStyle = bodyStyle(workbook);
            CellStyle wrapStyle = wrapStyle(workbook);

            writeSummarySheet(workbook, titleStyle, headerStyle, bodyStyle);
            writeStepsSheet(workbook, titleStyle, headerStyle, bodyStyle, wrapStyle, passStyle, failStyle, skipStyle);

            try (FileOutputStream fos = new FileOutputStream(outputFile)) {
                workbook.write(fos);
            }

            if (outputFile.exists()) {
                System.out.println("Report WRITTEN successfully : " + outputFile.getAbsolutePath()
                        + " (" + outputFile.length() + " bytes)");
            } else {
                System.out.println("WARNING: write() completed without error but file was not found at: "
                        + outputFile.getAbsolutePath());
            }
        } catch (IOException e) {
            System.err.println("FAILED to write Excel report to: " + outputFile.getAbsolutePath());
            throw new RuntimeException("Failed to generate Excel report at " + outputFile.getAbsolutePath(), e);
        }
        System.out.println("----------------------------------------------------------------");
    }

    private static void writeSummarySheet(Workbook workbook, CellStyle titleStyle,
                                           CellStyle headerStyle, CellStyle bodyStyle) {
        Sheet sheet = workbook.createSheet("Execution Summary");

        int rowNum = 0;
        Row titleRow = sheet.createRow(rowNum++);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("Ditto Health Insurance - HDFC ERGO Optima Secure | E2E Automation Report");
        titleCell.setCellStyle(titleStyle);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 1));

        rowNum++; // blank row

        long total = RESULTS.size();
        long passed = RESULTS.stream().filter(r -> r.getStatus().equalsIgnoreCase("PASS")).count();
        long failed = RESULTS.stream().filter(r -> r.getStatus().equalsIgnoreCase("FAIL")).count();
        long skipped = RESULTS.stream().filter(r -> r.getStatus().equalsIgnoreCase("SKIP")).count();

        String[][] summaryRows = {
                {"Application URL", "https://app.joinditto.in/fq"},
                {"Product", "HDFC ERGO Optima Secure"},
                {"Execution Start Time", nullSafe(runStartTime)},
                {"Execution End Time", nullSafe(runEndTime)},
                {"Total Steps Executed", String.valueOf(total)},
                {"Passed", String.valueOf(passed)},
                {"Failed", String.valueOf(failed)},
                {"Skipped", String.valueOf(skipped)},
                {"Pass %", total == 0 ? "0%" : String.format("%.1f%%", (passed * 100.0 / total))},
                {"Captured Premium (1 Year)", capturedPremium}
        };

        for (String[] pair : summaryRows) {
            Row row = sheet.createRow(rowNum++);
            Cell key = row.createCell(0);
            key.setCellValue(pair[0]);
            key.setCellStyle(headerStyle);
            Cell val = row.createCell(1);
            val.setCellValue(pair[1]);
            val.setCellStyle(bodyStyle);
        }

        sheet.setColumnWidth(0, 32 * 256);
        sheet.setColumnWidth(1, 45 * 256);
    }

    private static void writeStepsSheet(Workbook workbook, CellStyle titleStyle, CellStyle headerStyle,
                                         CellStyle bodyStyle, CellStyle wrapStyle,
                                         CellStyle passStyle, CellStyle failStyle, CellStyle skipStyle) {
        Sheet sheet = workbook.createSheet("Step-by-Step Results");

        int rowNum = 0;
        Row titleRow = sheet.createRow(rowNum++);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("Test Method / Step Level Execution Report");
        titleCell.setCellStyle(titleStyle);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 8));
        rowNum++; // blank row

        String[] headers = {"Step No", "Test Method Name", "Step Description", "Status",
                "Start Time", "End Time", "Duration (ms)", "Remarks / Captured Value / Error", "Screenshot"};
        Row headerRow = sheet.createRow(rowNum++);
        for (int i = 0; i < headers.length; i++) {
            Cell c = headerRow.createCell(i);
            c.setCellValue(headers[i]);
            c.setCellStyle(headerStyle);
        }

        List<TestStepResult> sorted = new java.util.ArrayList<>(RESULTS);
        Collections.sort(sorted, java.util.Comparator.comparingInt(TestStepResult::getStepNo));

        CellStyle linkStyle = workbook.createCellStyle();
        linkStyle.cloneStyleFrom(bodyStyle);
        Font linkFont = workbook.createFont();
        linkFont.setUnderline(Font.U_SINGLE);
        linkFont.setColor(IndexedColors.BLUE.getIndex());
        linkStyle.setFont(linkFont);

        for (TestStepResult result : sorted) {
            Row row = sheet.createRow(rowNum++);

            Cell c0 = row.createCell(0);
            c0.setCellValue(result.getStepNo());
            c0.setCellStyle(bodyStyle);

            Cell c1 = row.createCell(1);
            c1.setCellValue(result.getMethodName());
            c1.setCellStyle(bodyStyle);

            Cell c2 = row.createCell(2);
            c2.setCellValue(result.getDescription());
            c2.setCellStyle(bodyStyle);

            Cell statusCell = row.createCell(3);
            statusCell.setCellValue(result.getStatus());
            if (result.getStatus().equalsIgnoreCase("PASS")) {
                statusCell.setCellStyle(passStyle);
            } else if (result.getStatus().equalsIgnoreCase("FAIL")) {
                statusCell.setCellStyle(failStyle);
            } else {
                statusCell.setCellStyle(skipStyle);
            }

            Cell c4 = row.createCell(4);
            c4.setCellValue(result.getStartTime());
            c4.setCellStyle(bodyStyle);

            Cell c5 = row.createCell(5);
            c5.setCellValue(result.getEndTime());
            c5.setCellStyle(bodyStyle);

            Cell c6 = row.createCell(6);
            c6.setCellValue(result.getDurationMs());
            c6.setCellStyle(bodyStyle);

            Cell remarksCell = row.createCell(7);
            remarksCell.setCellValue(result.getRemarks());
            remarksCell.setCellStyle(wrapStyle);

            Cell screenshotCell = row.createCell(8);
            if (result.getScreenshotPath() != null && !result.getScreenshotPath().isEmpty()) {
                CreationHelper createHelper = workbook.getCreationHelper();
                Hyperlink link = createHelper.createHyperlink(HyperlinkType.FILE);
                // Hyperlinks need forward slashes even on Windows
                link.setAddress(result.getScreenshotPath().replace("\\", "/"));
                screenshotCell.setHyperlink(link);
                screenshotCell.setCellValue("View Screenshot");
                screenshotCell.setCellStyle(linkStyle);
            } else {
                screenshotCell.setCellValue("-");
                screenshotCell.setCellStyle(bodyStyle);
            }
        }

        sheet.setColumnWidth(0, 10 * 256);
        sheet.setColumnWidth(1, 30 * 256);
        sheet.setColumnWidth(2, 45 * 256);
        sheet.setColumnWidth(3, 12 * 256);
        sheet.setColumnWidth(4, 14 * 256);
        sheet.setColumnWidth(5, 14 * 256);
        sheet.setColumnWidth(6, 14 * 256);
        sheet.setColumnWidth(7, 55 * 256);
        sheet.setColumnWidth(8, 20 * 256);
    }

    // ---------- styles ----------

    private static CellStyle titleStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 14);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

    private static CellStyle headerStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_50_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

    private static CellStyle bodyStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

    private static CellStyle wrapStyle(Workbook workbook) {
        CellStyle style = bodyStyle(workbook);
        style.setWrapText(true);
        return style;
    }

    private static CellStyle statusStyle(Workbook workbook, short colorIndex) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(colorIndex);
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    public static String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    private static String nullSafe(String s) {
        return s == null ? "" : s;
    }
}
