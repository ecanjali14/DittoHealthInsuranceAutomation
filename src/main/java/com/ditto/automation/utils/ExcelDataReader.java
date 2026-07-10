package com.ditto.automation.utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/* Reads test data from testdata/TestData.xlsx (sheet:TestData) using the columns: TestCaseID, Product, MemberRelation, Gender, Age, PinCode, ExistingHDFCPolicy, PlanDuration, Browser, and Execute.
*/
public class ExcelDataReader {

    private static final DataFormatter FORMATTER = new DataFormatter();

    /*
      Reads all rows where "Execute" column = Y/Yes (case-insensitive).
      If no "Execute" column is present, all rows are returned.
     */
    public static List<TestDataModel> readTestData(String filePath, String sheetName) {
        List<TestDataModel> dataList = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new RuntimeException("Sheet '" + sheetName + "' not found in " + filePath);
            }

            Row headerRow = sheet.getRow(0);
            int colCount = headerRow.getLastCellNum();

            // map header name -> column index
            java.util.Map<String, Integer> colIndex = new java.util.HashMap<>();
            for (int c = 0; c < colCount; c++) {
                String header = FORMATTER.formatCellValue(headerRow.getCell(c)).trim();
                colIndex.put(header, c);
            }

            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;

                String executeFlag = colIndex.containsKey("Execute")
                        ? getCell(row, colIndex.get("Execute"))
                        : "Y";
                if (executeFlag != null && !executeFlag.isEmpty()
                        && !executeFlag.equalsIgnoreCase("Y")
                        && !executeFlag.equalsIgnoreCase("Yes")) {
                    continue; // skip rows explicitly marked N/No
                }

                TestDataModel model = new TestDataModel();
                model.setTestCaseId(getCell(row, colIndex.get("TestCaseID")));
                model.setProduct(getCell(row, colIndex.get("Product")));
                model.setMemberRelation(getCell(row, colIndex.get("MemberRelation")));
                model.setGender(getCell(row, colIndex.get("Gender")));
                model.setAge(getCell(row, colIndex.get("Age")));
                model.setPincode(getCell(row, colIndex.get("PinCode")));
                model.setExistingHdfcPolicy(getCell(row, colIndex.get("ExistingHDFCPolicy")));
                model.setPlanDuration(getCell(row, colIndex.get("PlanDuration")));
                model.setBrowser(getCell(row, colIndex.get("Browser")));

                model.setIncludeSpouse(getCell(row, colIndex.get("IncludeSpouse")));
                model.setSpouseGender(getCell(row, colIndex.get("SpouseGender")));
                model.setSonCount(parseIntSafe(getCell(row, colIndex.get("SonCount"))));
                model.setDaughterCount(parseIntSafe(getCell(row, colIndex.get("DaughterCount"))));
                model.setIncludeFather(getCell(row, colIndex.get("IncludeFather")));
                model.setIncludeMother(getCell(row, colIndex.get("IncludeMother")));
                model.setIncludeFatherInLaw(getCell(row, colIndex.get("IncludeFatherInLaw")));
                model.setIncludeMotherInLaw(getCell(row, colIndex.get("IncludeMotherInLaw")));
                model.setCoverAmount(getCell(row, colIndex.get("CoverAmount")));
                model.setSpouseAge(getCell(row, colIndex.get("SpouseAge")));
                model.setFatherAge(getCell(row, colIndex.get("FatherAge")));
                model.setMotherAge(getCell(row, colIndex.get("MotherAge")));
                model.setFatherInLawAge(getCell(row, colIndex.get("FatherInLawAge")));
                model.setMotherInLawAge(getCell(row, colIndex.get("MotherInLawAge")));
                model.setSonAge(getCell(row, colIndex.get("SonAge")));
                model.setDaughterAge(getCell(row, colIndex.get("DaughterAge")));

                dataList.add(model);
            }

        } catch (IOException e) {
            throw new RuntimeException("Failed to read test data file: " + filePath, e);
        }

        return dataList;
    }

    /*
      Convenience: returns the first (row 2) record only - used since this suite
      drives a single linear end-to-end journey.
     */
    public static TestDataModel readFirstRecord(String filePath, String sheetName) {
        List<TestDataModel> data = readTestData(filePath, sheetName);
        if (data.isEmpty()) {
            throw new RuntimeException("No executable test data rows found in " + filePath);
        }
        return data.get(0);
    }

    private static String getCell(Row row, Integer colIdx) {
        if (colIdx == null) return "";
        Cell cell = row.getCell(colIdx);
        if (cell == null) return "";
        return FORMATTER.formatCellValue(cell).trim();
    }

    private static int parseIntSafe(String value) {
        if (value == null || value.trim().isEmpty()) return 0;
        try {
            return (int) Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
