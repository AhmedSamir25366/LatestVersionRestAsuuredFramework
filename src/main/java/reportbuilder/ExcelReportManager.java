package reportbuilder;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;



public class ExcelReportManager {

    public void generateExcelReport(String testName, String status) {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Test Results");
        Row row = sheet.createRow(0);
        row.createCell(0).setCellValue("Test Name");
        row.createCell(1).setCellValue("Status");

        Row dataRow = sheet.createRow(1);
        dataRow.createCell(0).setCellValue(testName);
        dataRow.createCell(1).setCellValue(status);

        try (FileOutputStream fileOut = new FileOutputStream("Test_Report.xlsx")) {
            workbook.write(fileOut);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}