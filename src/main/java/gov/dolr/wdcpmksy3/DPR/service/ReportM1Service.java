package gov.dolr.wdcpmksy3.DPR.service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

import gov.dolr.wdcpmksy3.dto.ReportM1Row;

@Service
public class ReportM1Service {

    private final NamedParameterJdbcTemplate jdbc;

    public ReportM1Service(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * One row per APPROVED project (m_ppr.status = 'A') with all its counts.
     * State and district queries just GROUP BY this, so the logic lives in one place.
     */
    private static final String BASE = """
        SELECT p.ppr_id, p.fin_yr_cd, d.st_code, d.dcode, d.dist_name,
               EXISTS (SELECT 1 FROM m_sanction_project sp
                        WHERE sp.ppr_id = p.ppr_id)                     AS sanctioned,
               EXISTS (SELECT 1
                         FROM wdcpmksy_user_project_map upm
                         JOIN wdcpmksy_user_reg ur ON ur.reg_id = upm.reg_id
                         JOIN wdcpmksy_user_map um ON um.reg_id = ur.reg_id
                        WHERE upm.proj_id = p.ppr_id)                   AS pia_assigned,
               EXISTS (SELECT 1 FROM wdcpmksy_project_location l
                        WHERE l.proj_id = p.ppr_id AND l.status = 'C')  AS has_location,
               (SELECT COUNT(DISTINCT l.vcode) FROM wdcpmksy_project_location l
                 WHERE l.proj_id = p.ppr_id AND l.status = 'C')         AS villages,
               (SELECT COUNT(w.wc_id) FROM wdcpmksy_project_wc w
                 WHERE w.proj_id = p.ppr_id)                            AS wcs,
               (SELECT COUNT(DISTINCT l.vcode)
                  FROM wdcpmksy_project_location l
                  JOIN wdcpmksy_project_village_wc vw
                    ON vw.location_id = l.location_id AND vw.status = 'C'
                 WHERE l.proj_id = p.ppr_id AND l.status = 'C')         AS villages_mapped,
               (SELECT COUNT(pp.plan_id) FROM wdcpmksy_project_physical_plan pp
                 WHERE pp.proj_id = p.ppr_id AND pp.status = 'C')       AS aap
          FROM m_ppr p
          JOIN m_district d ON d.dcode = p.dcode
         WHERE p.status = 'A'
           AND (CAST(:fy AS integer) IS NULL OR p.fin_yr_cd = CAST(:fy AS integer))
        """;

    private static final String COUNTS = """
               COUNT(DISTINCT b.dcode)                                          AS districts_covered,
               COUNT(*) FILTER (WHERE b.sanctioned)                             AS projects_sanctioned,
               COUNT(*) FILTER (WHERE b.sanctioned AND b.pia_assigned)          AS pia_assigned,
               COUNT(*) FILTER (WHERE b.sanctioned AND b.has_location)          AS projects_with_location,
               COALESCE(SUM(b.villages)        FILTER (WHERE b.sanctioned), 0)  AS villages_covered,
               COALESCE(SUM(b.wcs)             FILTER (WHERE b.sanctioned), 0)  AS watershed_committees,
               COALESCE(SUM(b.villages_mapped) FILTER (WHERE b.sanctioned), 0)  AS villages_mapped,
               COALESCE(SUM(b.aap)             FILTER (WHERE b.sanctioned), 0)  AS aap_submitted
        """;

    // ---------------- LEVEL 1 : state wise ----------------
    public List<ReportM1Row> getStateSummary(Integer finYrCd) {
        String sql = """
            SELECT s.st_code, s.st_name,
                   (SELECT COUNT(*) FROM m_district dd
                     WHERE dd.st_code = s.st_code AND dd.wdcpmksy3 = true) AS total_districts,
            """ + COUNTS + """
              FROM (""" + BASE + """
                   ) b
              JOIN m_state s ON s.st_code = b.st_code
             GROUP BY s.st_code, s.st_name
             ORDER BY s.st_name
            """;
        var params = new MapSqlParameterSource().addValue("fy", finYrCd);
        return jdbc.query(sql, params, (rs, i) -> {
            ReportM1Row r = common(rs);
            r.setStateCode(rs.getInt("st_code"));
            r.setStateName(rs.getString("st_name"));
            r.setTotalDistricts(rs.getLong("total_districts"));
            return r;
        });
    }

    // ---------------- LEVEL 2 : district wise of one state ----------------
    public List<ReportM1Row> getDistrictSummary(Integer stateCode, Integer districtCode, Integer finYrCd) {
        String sql = """
            SELECT b.dcode, b.dist_name,
            """ + COUNTS + """
              FROM (""" + BASE + """
                   ) b
             WHERE b.st_code = :st
               AND (CAST(:dc AS integer) IS NULL OR b.dcode = CAST(:dc AS integer))
             GROUP BY b.dcode, b.dist_name
             ORDER BY b.dist_name
            """;
        var params = new MapSqlParameterSource()
                .addValue("fy", finYrCd)
                .addValue("st", stateCode)
                .addValue("dc", districtCode);
        return jdbc.query(sql, params, (rs, i) -> {
            ReportM1Row r = common(rs);
            r.setDistrictCode(rs.getInt("dcode"));
            r.setDistrictName(rs.getString("dist_name"));
            return r;
        });
    }

    private static ReportM1Row common(ResultSet rs) throws SQLException {
        ReportM1Row r = new ReportM1Row();
        r.setDistrictsCovered(rs.getLong("districts_covered"));
        r.setProjectsSanctioned(rs.getLong("projects_sanctioned"));
        r.setPiaAssigned(rs.getLong("pia_assigned"));
        r.setProjectsWithLocation(rs.getLong("projects_with_location"));
        r.setVillagesCovered(rs.getLong("villages_covered"));
        r.setWatershedCommittees(rs.getLong("watershed_committees"));
        r.setVillagesMapped(rs.getLong("villages_mapped"));
        r.setAapSubmitted(rs.getLong("aap_submitted"));
        return r;
    }
}                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  