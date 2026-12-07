package gov.dolr.wdcpmksy3.DPR.service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.ToLongFunction;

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
import gov.dolr.wdcpmksy3.dto.ReportM1Row;

@Service
public class ReportM1ExportService {

    static final String TITLE = "Report M1- State wise Project Location Status";
    static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm a");

    /** Column kinds: decide alignment and number format. */
    public enum Col { CENTER, TEXT, INT }

    /** Everything the PDF and Excel writers need for the page the user is on. */
    public static class ExportTable {
        public String fileName;
        public String filters;
        public String groupTitle = "Project Location";
        public int groupFrom;          // first leaf column under the group header (0-based)
        public int groupTo;            // last leaf column under the group header (0-based)
        public String[] headers;
        public Col[] types;
        public float[] pdfWidths;
        public int[] excelWidths;
        public List<Object[]> rows = new ArrayList<>();
        public Object[] totals;        // aligned with headers; null for the label columns
        public int firstTotalCol;      // "Grand Total" label spans columns 0 .. firstTotalCol-1
    }

    private final ReportM1Service service;
    private final ReportP1Service lookups;

    public ReportM1ExportService(ReportM1Service service, ReportP1Service lookups) {
        this.service = service;
        this.lookups = lookups;
    }

    private static String nameOf(List<CodeName> list, Integer code, String all) {
        if (code == null || code <= 0) return all;
        return list.stream().filter(x -> x.getCode().equals(code)).map(CodeName::getName)
                   .findFirst().orElse(all);
    }

    private static long sum(List<ReportM1Row> rows, ToLongFunction<ReportM1Row> f) {
        return rows.stream().mapToLong(f).sum();
    }

    // ---------------- build the table for the current page ----------------
    public ExportTable build(Integer stateCode, Integer districtCode, Integer finYrCd) {

        boolean hasState = stateCode != null && stateCode > 0;
        Integer fy = (finYrCd == null || finYrCd <= 0) ? null : finYrCd;

        // A district only counts inside a valid state (same rule as the on-screen page).
        Integer dc = null;
        if (hasState && districtCode != null && districtCode > 0) {
            final Integer chosen = districtCode;
            if (lookups.districts(stateCode).stream().anyMatch(d -> d.getCode().equals(chosen))) dc = chosen;
        }

        String fyName = nameOf(lookups.finYears(), fy, "All Financial Year");
        ExportTable t = new ExportTable();

        if (hasState) {                                       // ===== DISTRICT WISE =====
            List<ReportM1Row> list = service.getDistrictSummary(stateCode, dc, fy);
            t.fileName = "ReportM1_DistrictWise";
            t.filters = "State: " + nameOf(lookups.states(), stateCode, "All State")
                    + (dc != null ? " | District: " + nameOf(lookups.districts(stateCode), dc, "All District") : "")
                    + " | Financial Year: " + fyName;
            t.headers = new String[] { "S.No.", "District Name", "Total Projects Sanctioned",
                    "No. of Project PIA Assigned", "No. of Project with Location Details",
                    "No. of Village Covered in Project", "Total no. of Watershed Committee",
                    "No. of Villages Mapped with Watershed Committee", "Annual Action Plan Submitted" };
            t.groupFrom = 4;
            t.groupTo = 7;
            t.types = new Col[] { Col.CENTER, Col.TEXT, Col.INT, Col.INT, Col.INT, Col.INT, Col.INT, Col.INT, Col.INT };
            t.pdfWidths = new float[] { 4, 22, 10, 10, 11, 11, 11, 13, 10 };
            t.excelWidths = new int[] { 8, 30, 18, 18, 20, 20, 20, 24, 18 };
            int i = 1;
            for (ReportM1Row x : list) {
                t.rows.add(new Object[] { i++, x.getDistrictName(), x.getProjectsSanctioned(), x.getPiaAssigned(),
                        x.getProjectsWithLocation(), x.getVillagesCovered(), x.getWatershedCommittees(),
                        x.getVillagesMapped(), x.getAapSubmitted() });
            }
            t.firstTotalCol = 2;
            t.totals = new Object[] { null, null,
                    sum(list, ReportM1Row::getProjectsSanctioned), sum(list, ReportM1Row::getPiaAssigned),
                    sum(list, ReportM1Row::getProjectsWithLocation), sum(list, ReportM1Row::getVillagesCovered),
                    sum(list, ReportM1Row::getWatershedCommittees), sum(list, ReportM1Row::getVillagesMapped),
                    sum(list, ReportM1Row::getAapSubmitted) };

        } else {                                              // ===== STATE WISE =====
            List<ReportM1Row> list = service.getStateSummary(fy);
            t.fileName = "ReportM1_StateWise";
            t.filters = "Financial Year: " + fyName;
            t.headers = new String[] { "S.No.", "State Name", "Total no. of Districts",
                    "No. of District Covered in Project", "Total Projects Sanctioned",
                    "No. of Project PIA Assigned", "No. of Project with Location Details",
                    "No. of Village Covered in Project", "Total no. of Watershed Committee",
                    "No. of Villages Mapped with Watershed Committee", "Annual Action Plan Submitted" };
            t.groupFrom = 6;
            t.groupTo = 9;
            t.types = new Col[] { Col.CENTER, Col.TEXT, Col.INT, Col.INT, Col.INT, Col.INT,
                    Col.INT, Col.INT, Col.INT, Col.INT, Col.INT };
            t.pdfWidths = new float[] { 4, 16, 8, 9, 9, 9, 10, 10, 10, 11, 9 };
            t.excelWidths = new int[] { 8, 28, 16, 18, 16, 16, 20, 20, 20, 24, 18 };
            int i = 1;
            for (ReportM1Row x : list) {
                t.rows.add(new Object[] { i++, x.getStateName(), x.getTotalDistricts(), x.getDistrictsCovered(),
                        x.getProjectsSanctioned(), x.getPiaAssigned(), x.getProjectsWithLocation(),
                        x.getVillagesCovered(), x.getWatershedCommittees(), x.getVillagesMapped(),
                        x.getAapSubmitted() });
            }
            t.firstTotalCol = 2;
            t.totals = new Object[] { null, null,
                    sum(list, ReportM1Row::getTotalDistricts), sum(list, ReportM1Row::getDistrictsCovered),
                    sum(list, ReportM1Row::getProjectsSanctioned), sum(list, ReportM1Row::getPiaAssigned),
                    sum(list, ReportM1Row::getProjectsWithLocation), sum(list, ReportM1Row::getVillagesCovered),
                    sum(list, ReportM1Row::getWatershedCommittees), sum(list, ReportM1Row::getVillagesMapped),
                    sum(list, ReportM1Row::getAapSubmitted) };
        }
        return t;
    }

    private static boolean inGroup(ExportTable t, int i) { return i >= t.groupFrom && i <= t.groupTo; }

    // ---------------- Excel ----------------
    public byte[] toExcel(ExportTable t) throws Exception {
        try (XSSFWorkbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sh = wb.createSheet("Report M1");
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
            head.setBorderBottom(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            head.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            head.setBorderLeft(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            head.setBorderRight(org.apache.poi.ss.usermodel.BorderStyle.THIN);

            XSSFCellStyle numRow = wb.createCellStyle();
            numRow.cloneStyleFrom(head);
            numRow.setFillForegroundColor(light);
            numRow.setFont(darkBold);

            XSSFCellStyle filterStyle = wb.createCellStyle();
            filterStyle.setFont(bold);

            DataFormat df = wb.createDataFormat();
            CellStyle int0 = wb.createCellStyle(); int0.setDataFormat(df.getFormat("#,##0"));
            CellStyle center = wb.createCellStyle(); center.setAlignment(HorizontalAlignment.CENTER);

            XSSFCellStyle bTxt = wb.createCellStyle(); bTxt.setFont(bold);
            bTxt.setAlignment(HorizontalAlignment.RIGHT);
            bTxt.setFillForegroundColor(total); bTxt.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            XSSFCellStyle b0 = wb.createCellStyle(); b0.cloneStyleFrom(int0); b0.setFont(bold);
            b0.setFillForegroundColor(total); b0.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            int r = 0;

            // title
            Row tr = sh.createRow(r++);
            tr.setHeightInPoints(34);
            Cell tc = tr.createCell(0); tc.setCellValue(TITLE); tc.setCellStyle(titleStyle);
            for (int i = 1; i < cols; i++) tr.createCell(i).setCellStyle(titleStyle);
            sh.addMergedRegion(new CellRangeAddress(0, 0, 0, cols - 1));

            // filters + report date
            Cell fc = sh.createRow(r++).createCell(0);
            fc.setCellValue(t.filters);
            fc.setCellStyle(filterStyle);
            sh.createRow(r++).createCell(0).setCellValue("Report as on: " + LocalDateTime.now().format(TS));

            // two-row grouped header
            int h1 = r++;
            int h2 = r++;
            Row row1 = sh.createRow(h1); row1.setHeightInPoints(30);
            Row row2 = sh.createRow(h2); row2.setHeightInPoints(48);
            for (int i = 0; i < cols; i++) {
                if (inGroup(t, i)) {
                    Cell top = row1.createCell(i);
                    top.setCellStyle(head);
                    if (i == t.groupFrom) top.setCellValue(t.groupTitle);
                    Cell sub = row2.createCell(i);
                    sub.setCellValue(t.headers[i]);
                    sub.setCellStyle(head);
                } else {
                    Cell top = row1.createCell(i);
                    top.setCellValue(t.headers[i]);
                    top.setCellStyle(head);
                    row2.createCell(i).setCellStyle(head);
                    sh.addMergedRegion(new CellRangeAddress(h1, h2, i, i));
                }
            }
            sh.addMergedRegion(new CellRangeAddress(h1, h1, t.groupFrom, t.groupTo));

            // column-number row
            Row n = sh.createRow(r++);
            for (int i = 0; i < cols; i++) { Cell c = n.createCell(i); c.setCellValue(i + 1); c.setCellStyle(numRow); }
            sh.createFreezePane(0, r);

            // data
            if (t.rows.isEmpty()) {
                Row e = sh.createRow(r++);
                e.createCell(0).setCellValue("No records found.");
                sh.addMergedRegion(new CellRangeAddress(r - 1, r - 1, 0, cols - 1));
            } else {
                for (Object[] vals : t.rows) {
                    Row row = sh.createRow(r++);
                    for (int i = 0; i < cols; i++) {
                        CellStyle st = switch (t.types[i]) { case INT -> int0; case CENTER -> center; default -> null; };
                        putCell(row, i, vals[i], st);
                    }
                }

                // grand total
                Row g = sh.createRow(r);
                for (int i = 0; i < cols; i++) g.createCell(i).setCellStyle(bTxt);
                g.getCell(0).setCellValue("Grand Total");
                if (t.firstTotalCol > 1) sh.addMergedRegion(new CellRangeAddress(r, r, 0, t.firstTotalCol - 1));
                for (int i = t.firstTotalCol; i < cols; i++) putCell(g, i, t.totals[i], b0);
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
        com.lowagie.text.Font hf = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 7, Color.WHITE);
        com.lowagie.text.Font nrf = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, navy);
        com.lowagie.text.Font bf = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8);

        doc.add(new Paragraph(TITLE, tf));
        doc.add(new Paragraph(t.filters, ff));
        doc.add(new Paragraph("Report as on: " + LocalDateTime.now().format(TS), nf));
        doc.add(new Paragraph(" "));

        int cols = t.headers.length;
        PdfPTable table = new PdfPTable(t.pdfWidths);
        table.setWidthPercentage(100);
        table.setHeaderRows(3);                       // group header row + sub-header row + number row
        Color blue  = new Color(0x3F, 0x66, 0xC2);
        Color light = new Color(0x7F, 0xB8, 0xEA);

        // header row 1: plain columns span two rows, the group title spans its columns
        for (int i = 0; i < cols; i++) {
            if (i == t.groupFrom) {
                PdfPCell g = cell(t.groupTitle, hf, blue, Element.ALIGN_CENTER);
                g.setColspan(t.groupTo - t.groupFrom + 1);
                table.addCell(g);
            } else if (inGroup(t, i)) {
                continue;
            } else {
                PdfPCell c = cell(t.headers[i], hf, blue, Element.ALIGN_CENTER);
                c.setRowspan(2);
                c.setVerticalAlignment(Element.ALIGN_MIDDLE);
                table.addCell(c);
            }
        }
        // header row 2: the columns under the group
        for (int i = t.groupFrom; i <= t.groupTo; i++) {
            table.addCell(cell(t.headers[i], hf, blue, Element.ALIGN_CENTER));
        }
        // column-number row
        for (int i = 1; i <= cols; i++) table.addCell(cell(String.valueOf(i), nrf, light, Element.ALIGN_CENTER));

        DecimalFormat d0 = new DecimalFormat("#,##0");

        int sno = 1;
        for (Object[] vals : t.rows) {
            Color bg = (sno++ % 2 == 1) ? new Color(0xEE, 0xF5, 0xFC) : Color.WHITE;
            for (int i = 0; i < cols; i++) {
                table.addCell(cell(text(vals[i], t.types[i], d0), nf, bg, align(t.types[i])));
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
                table.addCell(cell(text(t.totals[i], t.types[i], d0), bf, gt, Element.ALIGN_RIGHT));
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

    private static String text(Object v, Col type, DecimalFormat d0) {
        if (v == null) return "";
        return switch (type) {
            case INT -> d0.format(v);
            default -> String.valueOf(v);
        };
    }

    private static PdfPCell cell(String txt, com.lowagie.text.Font f, Color bg, int align) {
        PdfPCell c = new PdfPCell(new Phrase(txt == null ? "" : txt, f));
        c.setBackgroundColor(bg);
        c.setHorizontalAlignment(align);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        c.setPadding(4);
        return c;
    }
}