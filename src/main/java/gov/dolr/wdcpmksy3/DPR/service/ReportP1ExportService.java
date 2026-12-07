package gov.dolr.wdcpmksy3.DPR.service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import gov.dolr.wdcpmksy3.dto.CodeName;
import gov.dolr.wdcpmksy3.dto.ReportP1DistrictSummary;
import gov.dolr.wdcpmksy3.dto.ReportP1Row;
import gov.dolr.wdcpmksy3.dto.ReportP1StateSummary;

@Service
public class ReportP1ExportService {

    static final String TITLE = "Report P1- State,District and Financial Year-wise Details of Projects "
        + "Sanctioned including Area Sanctioned, Total Cost(Central/State Share)";
    static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm a");

    /** Column kinds: decide alignment and number format. */
    public enum Col { CENTER, TEXT, TEXTR, INT, D2, D4 }

    /** Everything the PDF and Excel writers need for the page the user is on. */
    public static class ExportTable {
        public String fileName;
        public String filters;
        public String[] headers;
        public Col[] types;
        public float[] pdfWidths;
        public int[] excelWidths;
        public List<Object[]> rows = new ArrayList<>();
        public Object[] totals;       // aligned with headers; null entries stay blank
        public int firstTotalCol;     // "Grand Total" label spans/ends just before this column
    }

    private final ReportP1Service service;

    public ReportP1ExportService(ReportP1Service service) { this.service = service; }

    private static String nameOf(List<CodeName> list, Integer code, String all) {
        if (code == null || code <= 0) return all;
        return list.stream().filter(x -> x.getCode().equals(code)).map(CodeName::getName)
                   .findFirst().orElse(all);
    }

    // ---------------- build the table for the current page ----------------
    public ExportTable build(Integer stateCode, Integer districtCode, Integer finYrCd) {

        boolean hasDistrict = districtCode != null && districtCode > 0;
        boolean hasState = stateCode != null && stateCode > 0;

        String fy = nameOf(service.finYears(), finYrCd, "All Financial Year");
        String st = nameOf(service.states(), stateCode, "All State");

        ExportTable t = new ExportTable();

        if (hasDistrict) {                                   // ===== PROJECT DETAILS =====
            List<ReportP1Row> list = service.getReport(stateCode, districtCode, finYrCd);
            t.fileName = "ReportP1_ProjectDetails";
            t.filters = "State: " + st
                    + " | District: " + nameOf(service.districts(stateCode), districtCode, "All District")
                    + " | Financial Year: " + fy;
            t.headers = new String[] { "S.No.", "State Name", "District Name", "Financial Year", "Project Name",
                    "Project Sanction Date", "Area Sanctioned", "Total Cost", "Central Share", "State Share" };
            t.types = new Col[] { Col.CENTER, Col.TEXT, Col.TEXT, Col.TEXTR, Col.TEXT, Col.TEXTR,
                    Col.D4, Col.D2, Col.D2, Col.D2 };
            t.pdfWidths = new float[] { 4, 12, 13, 8, 22, 10, 10, 8, 8, 8 };
            t.excelWidths = new int[] { 8, 24, 26, 14, 42, 20, 18, 16, 16, 16 };
            int i = 1;
            for (ReportP1Row x : list) {
                t.rows.add(new Object[] { i++, x.getStateName(), x.getDistrictName(),
                        x.getFinYear() == null ? "" : x.getFinYear(),
                        x.getProjectName(),
                        x.getSanctionDate() == null ? "" : x.getSanctionDate().format(DF),
                        x.getAreaSanctioned(), x.getTotCost(), x.getCentralShare(), x.getStateShare() });
            }
            t.firstTotalCol = 6;
            t.totals = new Object[] { null, null, null, null, null, "Grand Total",
                    service.sum(list, ReportP1Row::getAreaSanctioned),
                    service.sum(list, ReportP1Row::getTotCost),
                    service.sum(list, ReportP1Row::getCentralShare),
                    service.sum(list, ReportP1Row::getStateShare) };

        } else if (hasState) {                               // ===== DISTRICT WISE =====
            List<ReportP1DistrictSummary> list = service.getDistrictSummary(stateCode, finYrCd);
            t.fileName = "ReportP1_DistrictWise";
            t.filters = "State: " + st + " | Financial Year: " + fy;
            t.headers = new String[] { "S.No.", "District Name", "No. of Projects",
                    "Area Sanctioned", "Total Cost", "Central Share", "State Share" };
            t.types = new Col[] { Col.CENTER, Col.TEXT, Col.INT, Col.D4, Col.D2, Col.D2, Col.D2 };
            t.pdfWidths = new float[] { 5, 28, 12, 15, 14, 14, 14 };
            t.excelWidths = new int[] { 8, 32, 16, 18, 16, 16, 16 };
            int i = 1;
            for (ReportP1DistrictSummary x : list) {
                t.rows.add(new Object[] { i++, x.getDistrictName(), x.getProjectCount(),
                        x.getAreaSanctioned(), x.getTotCost(), x.getCentralShare(), x.getStateShare() });
            }
            t.firstTotalCol = 2;
            t.totals = new Object[] { null, "Grand Total",
                    list.stream().mapToLong(ReportP1DistrictSummary::getProjectCount).sum(),
                    service.sum(list, ReportP1DistrictSummary::getAreaSanctioned),
                    service.sum(list, ReportP1DistrictSummary::getTotCost),
                    service.sum(list, ReportP1DistrictSummary::getCentralShare),
                    service.sum(list, ReportP1DistrictSummary::getStateShare) };

        } else {                                             // ===== STATE WISE =====
            List<ReportP1StateSummary> list = service.getStateSummary(finYrCd);
            t.fileName = "ReportP1_StateWise";
            t.filters = "Financial Year: " + fy;
            t.headers = new String[] { "S.No.", "State Name", "No. of Districts", "No. of Projects",
                    "Area Sanctioned", "Total Cost", "Central Share", "State Share" };
            t.types = new Col[] { Col.CENTER, Col.TEXT, Col.INT, Col.INT, Col.D4, Col.D2, Col.D2, Col.D2 };
            t.pdfWidths = new float[] { 5, 24, 12, 12, 15, 14, 14, 14 };
            t.excelWidths = new int[] { 8, 28, 16, 16, 18, 16, 16, 16 };
            int i = 1;
            for (ReportP1StateSummary x : list) {
                t.rows.add(new Object[] { i++, x.getStateName(), x.getDistrictCount(), x.getProjectCount(),
                        x.getAreaSanctioned(), x.getTotCost(), x.getCentralShare(), x.getStateShare() });
            }
            t.firstTotalCol = 2;
            t.totals = new Object[] { null, "Grand Total",
                    list.stream().mapToLong(ReportP1StateSummary::getDistrictCount).sum(),
                    list.stream().mapToLong(ReportP1StateSummary::getProjectCount).sum(),
                    service.sum(list, ReportP1StateSummary::getAreaSanctioned),
                    service.sum(list, ReportP1StateSummary::getTotCost),
                    service.sum(list, ReportP1StateSummary::getCentralShare),
                    service.sum(list, ReportP1StateSummary::getStateShare) };
        }
        return t;
    }

    // ---------------- Excel ----------------
    public byte[] toExcel(ExportTable t) throws Exception {
        try (XSSFWorkbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sh = wb.createSheet("Report P1");
            int cols = t.headers.length;

            XSSFColor navy  = new XSSFColor(new Color(0x0B, 0x1F, 0x8A), null);
            XSSFColor blue  = new XSSFColor(new Color(0x3F, 0x66, 0xC2), null);
            XSSFColor light = new XSSFColor(new Color(0x7F, 0xB8, 0xEA), null);
            XSSFColor total = new XSSFColor(new Color(0xDC, 0xEB, 0xFA), null);

            XSSFFont bold = wb.createFont(); bold.setBold(true);
            XSSFFont white = wb.createFont(); white.setBold(true); white.setColor(IndexedColors.WHITE.getIndex());
            XSSFFont titleFont = wb.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 16);
            titleFont.setColor(IndexedColors.WHITE.getIndex());
            XSSFFont darkBold = wb.createFont();
            darkBold.setBold(true);
            darkBold.setColor(new XSSFColor(new Color(0x0B, 0x1F, 0x8A), null));

            XSSFCellStyle titleStyle = wb.createCellStyle();
            titleStyle.setFillForegroundColor(navy);
            titleStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            titleStyle.setFont(titleFont);
            titleStyle.setAlignment(HorizontalAlignment.CENTER);
            titleStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            titleStyle.setWrapText(true);

            XSSFCellStyle head = wb.createCellStyle();
            head.setFillForegroundColor(blue);
            head.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            head.setFont(white);
            head.setAlignment(HorizontalAlignment.CENTER);
            head.setVerticalAlignment(VerticalAlignment.CENTER);
            head.setWrapText(true);

            XSSFCellStyle numRow = wb.createCellStyle();
            numRow.cloneStyleFrom(head);
            numRow.setFillForegroundColor(light);
            numRow.setFont(darkBold);

            XSSFCellStyle filterStyle = wb.createCellStyle();
            filterStyle.setFont(bold);

            DataFormat df = wb.createDataFormat();
            CellStyle int0 = wb.createCellStyle(); int0.setDataFormat(df.getFormat("#,##0"));
            CellStyle dec2 = wb.createCellStyle(); dec2.setDataFormat(df.getFormat("#,##0.00"));
            CellStyle dec4 = wb.createCellStyle(); dec4.setDataFormat(df.getFormat("#,##0.0000"));

            XSSFCellStyle bTxt = wb.createCellStyle(); bTxt.setFont(bold);
            bTxt.setFillForegroundColor(total); bTxt.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            XSSFCellStyle b0 = wb.createCellStyle(); b0.cloneStyleFrom(int0); b0.setFont(bold);
            b0.setFillForegroundColor(total); b0.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            XSSFCellStyle b2 = wb.createCellStyle(); b2.cloneStyleFrom(dec2); b2.setFont(bold);
            b2.setFillForegroundColor(total); b2.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            XSSFCellStyle b4 = wb.createCellStyle(); b4.cloneStyleFrom(dec4); b4.setFont(bold);
            b4.setFillForegroundColor(total); b4.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            int r = 0;
            Row tr = sh.createRow(r++);
            tr.setHeightInPoints(34);
            Cell tc = tr.createCell(0); tc.setCellValue(TITLE); tc.setCellStyle(titleStyle);
            for (int i = 1; i < cols; i++) tr.createCell(i).setCellStyle(titleStyle);
            sh.addMergedRegion(new CellRangeAddress(0, 0, 0, cols - 1));

            Cell fc = sh.createRow(r++).createCell(0);
            fc.setCellValue(t.filters);
            fc.setCellStyle(filterStyle);

            sh.createRow(r++).createCell(0).setCellValue("Report as on: " + LocalDateTime.now().format(TS)
                + "    (All amounts in Rs lakhs, All Area in Ha.)");

            Row h = sh.createRow(r++);
            for (int i = 0; i < cols; i++) { Cell c = h.createCell(i); c.setCellValue(t.headers[i]); c.setCellStyle(head); }
            Row n = sh.createRow(r++);
            for (int i = 0; i < cols; i++) { Cell c = n.createCell(i); c.setCellValue(i + 1); c.setCellStyle(numRow); }
            sh.createFreezePane(0, r);

            for (Object[] vals : t.rows) {
                Row row = sh.createRow(r++);
                for (int i = 0; i < cols; i++) {
                    CellStyle st = switch (t.types[i]) { case INT -> int0; case D2 -> dec2; case D4 -> dec4; default -> null; };
                    putCell(row, i, vals[i], st);
                }
            }

            Row g = sh.createRow(r);
            for (int i = 0; i < cols; i++) g.createCell(i).setCellStyle(bTxt);
            for (int i = 0; i < cols; i++) {
                Object v = t.totals[i];
                if (v == null) continue;
                XSSFCellStyle st = switch (t.types[i]) { case INT -> b0; case D2 -> b2; case D4 -> b4; default -> bTxt; };
                int col = (v instanceof String) ? t.firstTotalCol - 1 : i;   // label sits just before the first total
                putCell(g, col, v, st);
            }

            for (int i = 0; i < cols; i++) sh.setColumnWidth(i, t.excelWidths[i] * 256);
            wb.write(out);
            return out.toByteArray();
        }
    }

    private static void putCell(Row row, int col, Object v, CellStyle st) {
        Cell c = row.createCell(col);
        if (v instanceof Number num) c.setCellValue(num.doubleValue());
        else c.setCellValue(v == null ? "" : String.valueOf(v));
        if (st != null) c.setCellStyle(st);
    }

    // ---------------- PDF ----------------
    public byte[] toPdf(ExportTable t) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4.rotate(), 20, 20, 25, 25);
        PdfWriter.getInstance(doc, out);
        doc.open();

        Color navy = new Color(0x0B, 0x1F, 0x8A);
        com.lowagie.text.Font tf = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 15, navy);
        com.lowagie.text.Font nf = FontFactory.getFont(FontFactory.HELVETICA, 8);
        com.lowagie.text.Font ff = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9);
        com.lowagie.text.Font hf = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, Color.WHITE);
        com.lowagie.text.Font nrf = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, navy);
        com.lowagie.text.Font bf = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8);

        doc.add(new Paragraph(TITLE, tf));
        doc.add(new Paragraph(t.filters, ff));
        doc.add(new Paragraph("Report as on: " + LocalDateTime.now().format(TS)
            + "     All amounts (in Rs lakhs), All Area in Ha.", nf));
        doc.add(new Paragraph(" "));

        int cols = t.headers.length;
        PdfPTable table = new PdfPTable(t.pdfWidths);
        table.setWidthPercentage(100);
        table.setHeaderRows(2);
        Color blue  = new Color(0x3F, 0x66, 0xC2);
        Color light = new Color(0x7F, 0xB8, 0xEA);
        for (String s : t.headers) table.addCell(cell(s, hf, blue, Element.ALIGN_CENTER));
        for (int i = 1; i <= cols; i++) table.addCell(cell(String.valueOf(i), nrf, light, Element.ALIGN_CENTER));

        DecimalFormat d0 = new DecimalFormat("#,##0"), d2 = new DecimalFormat("#,##0.00"), d4 = new DecimalFormat("#,##0.0000");

        int sno = 1;
        for (Object[] vals : t.rows) {
            Color bg = (sno++ % 2 == 1) ? new Color(0xEE, 0xF5, 0xFC) : Color.WHITE;
            for (int i = 0; i < cols; i++) {
                table.addCell(cell(text(vals[i], t.types[i], d0, d2, d4), nf, bg, align(t.types[i])));
            }
        }

        if (t.rows.isEmpty()) {
            PdfPCell c = cell("No records found.", nf, Color.WHITE, Element.ALIGN_CENTER);
            c.setColspan(cols);
            table.addCell(c);
        } else {
            Color gt = new Color(0xDC, 0xEB, 0xFA);
            PdfPCell lbl = cell("Grand Total", bf, gt, Element.ALIGN_RIGHT);
            lbl.setColspan(t.firstTotalCol);
            table.addCell(lbl);
            for (int i = t.firstTotalCol; i < cols; i++) {
                table.addCell(cell(text(t.totals[i], t.types[i], d0, d2, d4), bf, gt, Element.ALIGN_RIGHT));
            }
        }
        doc.add(table);
        doc.close();
        return out.toByteArray();
    }

    private static int align(Col c) {
        return switch (c) {
            case CENTER -> Element.ALIGN_CENTER;
            case TEXT -> Element.ALIGN_LEFT;
            default -> Element.ALIGN_RIGHT;
        };
    }

    private static String text(Object v, Col type, DecimalFormat d0, DecimalFormat d2, DecimalFormat d4) {
        if (v == null) return "";
        return switch (type) {
            case INT -> d0.format(v);
            case D2 -> d2.format(v);
            case D4 -> d4.format(v);
            default -> String.valueOf(v);
        };
    }

    private static PdfPCell cell(String txt, com.lowagie.text.Font f, Color bg, int align) {
        PdfPCell c = new PdfPCell(new Phrase(txt == null ? "" : txt, f));
        c.setBackgroundColor(bg);
        c.setHorizontalAlignment(align);
        c.setPadding(4);
        return c;
    }
}