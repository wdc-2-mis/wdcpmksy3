package gov.dolr.wdcpmksy3.controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.ToLongFunction;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import gov.dolr.wdcpmksy3.DPR.service.ReportM1ExportService;
import gov.dolr.wdcpmksy3.DPR.service.ReportM1Service;
import gov.dolr.wdcpmksy3.DPR.service.ReportP1Service;
import gov.dolr.wdcpmksy3.dto.CodeName;
import gov.dolr.wdcpmksy3.dto.ReportM1Row;

@Controller
@RequestMapping("/reports/m1")
public class ReportM1Controller {

    private final ReportM1Service service;
    private final ReportP1Service lookups;   // reused for State / District / Financial Year dropdowns
    private final ReportM1ExportService export;

    public ReportM1Controller(ReportM1Service service, ReportP1Service lookups, ReportM1ExportService export) {
        this.service = service;
        this.lookups = lookups;
        this.export = export;
    }

    @GetMapping
    public String page(@RequestParam(required = false) Integer stateCode,
                       @RequestParam(required = false) Integer districtCode,
                       @RequestParam(required = false) Integer finYrCd,
                       Model model) {

        if (isAll(stateCode))    stateCode = null;
        if (isAll(districtCode)) districtCode = null;
        if (isAll(finYrCd))      finYrCd = null;

        // A district only makes sense inside a state; drop it if it doesn't belong to the chosen state.
        if (stateCode == null) {
            districtCode = null;
        } else if (districtCode != null) {
            final Integer dc = districtCode;
            if (lookups.districts(stateCode).stream().noneMatch(d -> d.getCode().equals(dc))) {
                districtCode = null;
            }
        }

        String viewMode = stateCode != null ? "DISTRICT" : "STATE";
        model.addAttribute("viewMode", viewMode);

        if ("STATE".equals(viewMode)) {
            List<ReportM1Row> rows = service.getStateSummary(finYrCd);
            model.addAttribute("summaryRows", rows);
            model.addAttribute("totDistricts",        sum(rows, ReportM1Row::getTotalDistricts));
            model.addAttribute("totDistrictsCovered", sum(rows, ReportM1Row::getDistrictsCovered));
            addTotals(model, rows);
        } else {
            List<ReportM1Row> rows = service.getDistrictSummary(stateCode, districtCode, finYrCd);
            model.addAttribute("districtRows", rows);
            addTotals(model, rows);
            final Integer sc = stateCode;
            model.addAttribute("stateName", lookups.states().stream()
                    .filter(s -> s.getCode().equals(sc)).map(CodeName::getName).findFirst().orElse(""));
        }

        final Integer fy = finYrCd;
        model.addAttribute("finYearName", fy == null ? null : lookups.finYears().stream()
                .filter(f -> f.getCode().equals(fy)).map(CodeName::getName).findFirst().orElse(null));

        model.addAttribute("states", lookups.states());
        model.addAttribute("districts", lookups.districts(stateCode));
        model.addAttribute("finYears", lookups.finYears());
        model.addAttribute("stateCode", stateCode);
        model.addAttribute("districtCode", districtCode);
        model.addAttribute("finYrCd", finYrCd);
        model.addAttribute("reportOn",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm a")));

        return "reports/reportM1";
    }

    @GetMapping("/districts")
    @ResponseBody
    public List<CodeNameView> districts(@RequestParam(required = false) Integer stateCode) {
        return lookups.districts(stateCode).stream()
                .map(d -> new CodeNameView(d.getCode(), d.getName())).toList();
    }

    @GetMapping("/excel")
    public ResponseEntity<byte[]> excel(@RequestParam(required = false) Integer stateCode,
                                        @RequestParam(required = false) Integer districtCode,
                                        @RequestParam(required = false) Integer finYrCd) throws Exception {
        var t = export.build(stateCode, districtCode, finYrCd);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + t.fileName + ".xlsx")
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(export.toExcel(t));
    }

    @GetMapping("/pdf")
    public ResponseEntity<byte[]> pdf(@RequestParam(required = false) Integer stateCode,
                                      @RequestParam(required = false) Integer districtCode,
                                      @RequestParam(required = false) Integer finYrCd) throws Exception {
        var t = export.build(stateCode, districtCode, finYrCd);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + t.fileName + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(export.toPdf(t));
    }

    // ---------------- helpers ----------------
    private static void addTotals(Model model, List<ReportM1Row> rows) {
        model.addAttribute("totProjects",     sum(rows, ReportM1Row::getProjectsSanctioned));
        model.addAttribute("totPia",          sum(rows, ReportM1Row::getPiaAssigned));
        model.addAttribute("totWithLocation", sum(rows, ReportM1Row::getProjectsWithLocation));
        model.addAttribute("totVillages",     sum(rows, ReportM1Row::getVillagesCovered));
        model.addAttribute("totWatershed",    sum(rows, ReportM1Row::getWatershedCommittees));
        model.addAttribute("totMapped",       sum(rows, ReportM1Row::getVillagesMapped));
        model.addAttribute("totAap",          sum(rows, ReportM1Row::getAapSubmitted));
    }

    private static long sum(List<ReportM1Row> rows, ToLongFunction<ReportM1Row> f) {
        return rows.stream().mapToLong(f).sum();
    }

    private static boolean isAll(Integer v) { return v == null || v <= 0; }

    public record CodeNameView(Integer code, String name) {}
}