package com.college.placement.service.impl;

import com.college.placement.dto.CompanyStatDto;
import com.college.placement.dto.DepartmentStatDto;
import com.college.placement.dto.EligibilityResultDto;
import com.college.placement.entity.EligibilityStatus;
import com.college.placement.service.DashboardService;
import com.college.placement.service.EligibilityService;
import com.college.placement.service.ReportService;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ReportServiceImpl implements ReportService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final EligibilityService eligibilityService;
    private final DashboardService dashboardService;

    public ReportServiceImpl(EligibilityService eligibilityService, DashboardService dashboardService) {
        this.eligibilityService = eligibilityService;
        this.dashboardService = dashboardService;
    }

    @Override
    public byte[] exportResultsToExcel(String title, Integer companyId, Integer departmentId,
                                       EligibilityStatus status, Short batchYear, String keyword) {
        List<EligibilityResultDto> rows = eligibilityService.findAllMatching(
                companyId, departmentId, status, batchYear, keyword);

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet(sanitizeSheetName(title));
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle eligibleStyle = createStatusStyle(workbook, IndexedColors.LIGHT_GREEN.getIndex());
            CellStyle rejectedStyle = createStatusStyle(workbook, IndexedColors.ROSE.getIndex());

            String[] headers = {
                "Register No", "Student Name", "Department", "Batch",
                "10th %", "12th %", "CGPA", "Backlogs",
                "Company", "Job Role", "Status", "Rejection Reason", "Checked Date"
            };

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            for (EligibilityResultDto r : rows) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(safe(r.getRegisterNumber()));
                row.createCell(1).setCellValue(safe(r.getStudentName()));
                row.createCell(2).setCellValue(safe(r.getDepartmentCode()));
                row.createCell(3).setCellValue(r.getBatchYear() != null ? r.getBatchYear() : 0);
                row.createCell(4).setCellValue(r.getTenthPercentage() != null ? r.getTenthPercentage().doubleValue() : 0.0);
                row.createCell(5).setCellValue(r.getTwelfthPercentage() != null ? r.getTwelfthPercentage().doubleValue() : 0.0);
                row.createCell(6).setCellValue(r.getCgpa() != null ? r.getCgpa().doubleValue() : 0.0);
                row.createCell(7).setCellValue(r.getActiveBacklogs() != null ? r.getActiveBacklogs() : 0);
                row.createCell(8).setCellValue(safe(r.getCompanyName()));
                row.createCell(9).setCellValue(safe(r.getJobRole()));

                Cell statusCell = row.createCell(10);
                boolean isEligible = r.getEligibilityStatus() == EligibilityStatus.ELIGIBLE;
                statusCell.setCellValue(r.getEligibilityStatus() != null ? r.getEligibilityStatus().getDatabaseValue() : "");
                statusCell.setCellStyle(isEligible ? eligibleStyle : rejectedStyle);

                row.createCell(11).setCellValue(isEligible ? "-" : safe(r.getRejectionReason()));
                row.createCell(12).setCellValue(r.getCheckedAt() != null ? r.getCheckedAt().format(DATE_FORMATTER) : "");
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to generate Excel report", ex);
        }
    }

    @Override
    public byte[] exportCompanySummaryToExcel() {
        List<CompanyStatDto> stats = dashboardService.getAdminDashboardStats().getCompanyStats();
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Company Summary");
            CellStyle headerStyle = createHeaderStyle(workbook);

            String[] headers = {"Company", "Job Role", "Total Evaluated", "Eligible", "Not Eligible", "Eligibility Rate (%)"};
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            for (CompanyStatDto s : stats) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(safe(s.getCompanyName()));
                row.createCell(1).setCellValue(safe(s.getJobRole()));
                row.createCell(2).setCellValue(s.getTotalChecked());
                row.createCell(3).setCellValue(s.getEligibleCount());
                row.createCell(4).setCellValue(s.getNotEligibleCount());
                row.createCell(5).setCellValue(s.getEligibilityRate());
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to generate company summary Excel report", ex);
        }
    }

    @Override
    public byte[] exportDepartmentSummaryToExcel() {
        List<DepartmentStatDto> stats = dashboardService.getAdminDashboardStats().getDepartmentStats();
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Department Summary");
            CellStyle headerStyle = createHeaderStyle(workbook);

            String[] headers = {"Code", "Department Name", "Total Students", "Eligible (>=1 Company)", "Not Eligible Anywhere"};
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            for (DepartmentStatDto d : stats) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(safe(d.getDepartmentCode()));
                row.createCell(1).setCellValue(safe(d.getDepartmentName()));
                row.createCell(2).setCellValue(d.getTotalStudents());
                row.createCell(3).setCellValue(d.getEligibleStudents());
                row.createCell(4).setCellValue(d.getNotEligibleStudents());
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to generate department summary Excel report", ex);
        }
    }

    @Override
    public byte[] exportResultsToPdf(String title, Integer companyId, Integer departmentId,
                                     EligibilityStatus status, Short batchYear, String keyword) {
        List<EligibilityResultDto> rows = eligibilityService.findAllMatching(
                companyId, departmentId, status, batchYear, keyword);

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4.rotate(), 24, 24, 30, 30);
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, new Color(29, 78, 216));
            Font subFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.DARK_GRAY);
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, Color.WHITE);
            Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 7.5f, Color.BLACK);
            Font eligibleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 7.5f, new Color(21, 128, 61));
            Font rejectedFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 7.5f, new Color(185, 28, 28));

            Paragraph heading = new Paragraph(title, titleFont);
            heading.setSpacingAfter(4);
            document.add(heading);

            Paragraph meta = new Paragraph(
                    "College Placement Eligibility Management System  |  Generated: "
                            + LocalDateTime.now().format(DATE_FORMATTER)
                            + "  |  Total Records: " + rows.size(),
                    subFont);
            meta.setSpacingAfter(12);
            document.add(meta);

            PdfPTable table = new PdfPTable(new float[]{1.3f, 1.8f, 0.9f, 0.7f, 0.7f, 0.7f, 0.6f, 1.3f, 1.1f, 2.5f});
            table.setWidthPercentage(100);
            table.setHeaderRows(1);

            String[] headers = {"Reg No", "Student Name", "Dept", "10th%", "12th%", "CGPA", "Bklg", "Company", "Status", "Rejection Reason"};
            Color headerBg = new Color(30, 64, 175);
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
                cell.setBackgroundColor(headerBg);
                cell.setPadding(5);
                cell.setHorizontalAlignment(Element.ALIGN_LEFT);
                table.addCell(cell);
            }

            Color zebra = new Color(248, 250, 252);
            int idx = 0;
            for (EligibilityResultDto r : rows) {
                Color bg = (idx++ % 2 == 1) ? zebra : Color.WHITE;
                boolean isEligible = r.getEligibilityStatus() == EligibilityStatus.ELIGIBLE;
                addPdfCell(table, safe(r.getRegisterNumber()), cellFont, bg);
                addPdfCell(table, safe(r.getStudentName()), cellFont, bg);
                addPdfCell(table, safe(r.getDepartmentCode()), cellFont, bg);
                addPdfCell(table, r.getTenthPercentage() != null ? r.getTenthPercentage().toPlainString() : "", cellFont, bg);
                addPdfCell(table, r.getTwelfthPercentage() != null ? r.getTwelfthPercentage().toPlainString() : "", cellFont, bg);
                addPdfCell(table, r.getCgpa() != null ? r.getCgpa().toPlainString() : "", cellFont, bg);
                addPdfCell(table, String.valueOf(r.getActiveBacklogs() != null ? r.getActiveBacklogs() : 0), cellFont, bg);
                addPdfCell(table, safe(r.getCompanyName()), cellFont, bg);
                addPdfCell(table, isEligible ? "ELIGIBLE" : "NOT ELIGIBLE", isEligible ? eligibleFont : rejectedFont, bg);
                addPdfCell(table, isEligible ? "-" : safe(r.getRejectionReason()), cellFont, bg);
            }

            document.add(table);
            document.close();
            return out.toByteArray();
        } catch (DocumentException | IOException ex) {
            throw new IllegalStateException("Failed to generate PDF report", ex);
        }
    }

    private void addPdfCell(PdfPTable table, String text, Font font, Color bg) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(bg);
        cell.setPadding(4);
        cell.setBorderColor(new Color(226, 232, 240));
        table.addCell(cell);
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(IndexedColors.ROYAL_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        org.apache.poi.ss.usermodel.Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        return style;
    }

    private CellStyle createStatusStyle(Workbook workbook, short colorIndex) {
        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(colorIndex);
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        org.apache.poi.ss.usermodel.Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        return style;
    }

    private String sanitizeSheetName(String title) {
        String clean = (title == null || title.isBlank()) ? "Eligibility Report" : title;
        clean = clean.replaceAll("[\\\\/*?:\\[\\]]", " ").trim();
        return clean.length() > 31 ? clean.substring(0, 31) : clean;
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
