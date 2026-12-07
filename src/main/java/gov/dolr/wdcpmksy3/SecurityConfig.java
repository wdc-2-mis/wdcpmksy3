package gov.dolr.wdcpmksy3;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import gov.dolr.wdcpmksy3.SmartAuthenticationEntryPoint;



@Configuration
public class SecurityConfig {
	
	// an INSTANCE of the entry point, injected by Spring — not the class itself
    private final SmartAuthenticationEntryPoint smartAuthenticationEntryPoint;
 
    public SecurityConfig(SmartAuthenticationEntryPoint smartAuthenticationEntryPoint) {
        this.smartAuthenticationEntryPoint = smartAuthenticationEntryPoint;
    }


    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http

            .csrf(csrf -> csrf.disable())

            .authorizeHttpRequests(auth -> auth

                .requestMatchers(

                		"/reports/m1","/reports/m1/pdf","/reports/m1/excel","/reports/m1/districts","/downloadPPRPdf","/reports",	"/reports/p1/pdf" ,"/reports/p1/districts","/reports/p1/excel",	"/reports/p1" ,"/error","/test500","/test404","/preliminaryPPR15","/testppr15","/saveDraftPPR15","/checkMwIdAndVcodeExistsInMigration","/getVillagesByProject1","/getMicroWatershedsByProject1","/getDraftsPPR15","/getDraftsPPR15", "/updatePPR15","/deletePreliminaryPPR15", "/viewPPR", "/checkTransPPRExists", "/forwardViewPPR", "/newMenu", "/saveMenu", "/mainmenu", "/editMenu", "/deleteMenu", "/fetchMenu", 
                  	    "/completePreliminaryPPR15","/", "/login", "/loginSuccess", "/getEmailandGenerateotp", "/verifyOtp", "/piaPjtNotLocatiaon", "/institutionalStructurePPR1", "/saveInstitutionalStructurePPR1", "/updateInstitutionalStructurePPR1", "/viewPdfPreliminaryPPR4A","/editPreliminaryPPR4A", "/updatePreliminaryPPR4A", "/detailsOfSLNA", "/saveDetailsOfSLNA", "/downloadPPRPdf", "/getAgroClimateConditionProject", "/getLivelihoodSummaryProjectData",
                        "/deleteDetailsOfSLNA", "/completeDetailsOfSLNA", "/updateDetailsOfSLNA", "/getDetailsOfSLNAById", "/register", "/register/**", "/technicalsupport", "/customLogout", "/download/**","/viewPdfInstitutionalStructure", "/deleteInstitutionalStructurePPR1", "/completeInstitutionalStructurePPR1", "/editInstitutionalStructurePPR1", "/skipFloodDroughtArea", "/skipPendingUCPPR19", "/getDrinkingWaterStatusProjectData", "/getPendingUCPPR19ProjectData",
                        "/slnaFunctionariesPPR3", "/saveSLNAFunctionariesPPR3", "/deleteSLNAFunctionariesPPR3", "/editSLNAFunctionariesPPR3", "/completeSLNAFunctionariesPPR3","/updateSLNAFunctionariesPPR3", "/preliminaryPPR4A", "/savePreliminaryPPR4A", "/deletePreliminaryPPR4A", "/completePreliminaryPPR4A","/checkDistrictExists", "/areaCoveredUnderWP", "/skipPreliminaryPPR15", "/skipPprWaterOutcomes",  "/getUnspentBalancePPR20ProjectData",
                        "/wcdcFunctionariesPPR4B", "/saveWCDCFunctionariesPPR4B", "/UpdateWCDCFunctionariesPPR4B", "/deleteWCDCFunctionariesPPR4B", "/editWCDCFunctionariesPPR4B", "/completeWCDCFunctionariesPPR4B", "/pprDistrict", "/savePPRDistrict", "/updatePPRDistrict", "/completePPRDistrict/**", "/deletePPRDistrict/**", "/pprProposedProjectDetails", "/skipAgroClimateConditionPPR10", "/skipUnspentBalancePPR20", "/checkProjectGlanceByPPRIDExists",
                        "/getMicroWatershedCodeByMwId", "/getProjAndMicroWaterDetailsByDcode", "/savePrioritizedListOfProposedProject", "/getPprProposedProjectForEdit", "/updatePprProposedProject", "/viewSavedCriteriaDetails", "/deletePprProposedProject", "/completePprProposedProject", "/checkPprProposedProjectExists", "/skipAreaCover", "/skipPreliminaryPPR8", "/skippprLandPatternArea", "/checkPPRTransctionExists",
                        "/pprProjectAtGlance", "/getMWListbyPprId",  "/getGPlistbyBlock", "/getVillageListByGcode", "/savePprProjectAtGlance", "/getPprProjectGlanceById", "/updatePprProjectAtGlance", "/deletePprProProjectGlance", "/getVillageDetailsByVcode", "/completePprProProjectGlance", "/checkMwIdAndVcodesExistsInProjectGlance", "/skipProposedProjectDetails", "/skipProjectAtGlanceDetails", "/checkUnspentBalancePPR20", "/skipDrinkingWaterStatus",
                        "/agroClimateConditionPPR10", "/getProjectsByDistrictPPR10", "/getVillagesByProjectPPR10", "/saveAgroClimateConditionPPR10", "/deleteAgroClimateConditionPPR10", "/completeAgroClimateConditionPPR10", "/editAgroClimateConditionPPR10", "/getAgroClimateConditionPPR10Id",  "/skipPprSoilErosion", "/skipLivelihoodSummaryPPR13", "/skipEmploymentGeneration", "/skipPprCropOutcomes",
                        "/districtStats/**", "/microWatershedArea/**", "/saveAreaWP",  "/preliminaryPPR8" , "/getBlockByProjectPPR8", "/saveDraftPPR8", "/updateDraftPPR8", "/getPPR8ById" ,"/getAllDraftPPR8", "/updateAreaWP", "/completeAreaConveredWP", "/deleteAreaConveredWP", "/profile", "/changePassword", "/progressdashboard", "/sl/**",  "/pprLandPatternArea", "/getProjectsByDistrictLandPattern", "/getMicroWatershedsByProject", 
                        "/getVillagesByProject", "/getLandPatternVillageStatus", "/savePPRLandPatternArea", "/getLandPatternAreaByDistrict", "/updatePPRLandPatternArea", "/deletePPRLandPatternArea", "/completePPRLandPatternArea", "/getPprProposedProjectForEdit", "/updatePprProposedProject","/completeDraftPPR8","/deleteDraftPPR8", "/dtlFloodDroughtArea", "/saveFloodDrought", "/updateFloodDroughtArea", "/completeFloodDrought", "/deleteFloodDrought",
                        "/livelihoodSummaryPPR13", "/getBlocksByDistrictPPR13","/saveLivelihoodSummaryPPR13", "/editLivelihoodSummaryPPR13","/completeLivelihoodSummaryPPR13","/deleteLivelihoodSummaryPPR13", "/drinkingWaterStatus", "/saveDrinkingWaterStatus", "/editDrinkingWaterStatus", "/deleteDrinkingWaterStatus", "/completeDrinkingWaterStatus", "/pprSoilErosion", "/getErosionTypes", "/getSoilErosionById", "/savePPRSoilErosion", "/getPprTransaction", 
                        "/updatePPRSoilErosion", "/deletePPRSoilErosion", "/completePPRSoilErosion", "/pprWaterOutcomes", "/savegroundWaterDepthArea", "/getWaterOutcomesByDistrict", "/updateWaterOutcome", "/completeWaterOutcome", "/deleteWaterOutcome", "/pendingUCPPR19", "/savePendingUCPPR19", "/deletePendingUCPPR19", "/completePendingUCPPR19", "/editPendingUCPPR19", "/unspentBalancePPR20", "/saveUnspentBalancePPR20", "/editUnspentBalancePPR20", "/deleteUnspentBalancePPR20", "/completeUnspentBalancePPR20",
                        "/pprEmploymentGeneration", "/getProjectsByDistrictEmployment", "/getMicroWatershedsByProjectEmployment", "/getVillagesByProjectEmployment", "/getEmploymentVillageStatus", "/getEmploymentGenerationByDistrict", "/savePPREmployment", "/updatePPREmployment", "/deletePPREmployment", "/completePPREmployment", "/pprCropOutcomes", "/getUsedCropsByPpr", "/savecropRelatedOutcome", "/getCropOutcomesByDistrict", "/updateCropOutcome", "/completeCropOutcome", "/deleteCropOutcome", "/areaCoveredUnderWP/**",
                        "/checkDistrictCompleted", "/nextProjectName", "/rajectAndConfirm","/modifyPprTransaction", "/pprRequestDolrApproval", "/rejPprReqForAprov", "/referBackPprReqForAprov", "/approvePprReqForAprov", "/viewPprRequest", "/stWisePprTransactionStatus", "/newUserActiveDelete", "/slnausersrch", "/activatePiaUser", "/userRoleMap", "/userRoleMap/**", "/deleteUser", "/deactivateUser", "/activateExistingUser", "/extendSession", "/projectStats/**", "/checkWaterOutcome", "/checkPPR8BlockStatus",  "/checkFloodDroughtVillage",
                        "/checkCropOutcomeSeason", "/getLandPatternAreaByState", "/dprPhyOtherHeadActivities", "/getUnitDescByOtherActivity", "/saveDPROtherHeadActivities", "/checkProjectActivityExistsOther", "/getOtherDtlEditById", "/deleteDPROtherTarget", "/updateDPROtherTargetRecord", "/completeDprOtherTargetData", "/getAgroClimateConditiondist", "/getLivelihoodSummaryDistData", "/getDrinkingWaterStatusData", "/getPendingUCPPR19Data", "/getUnspentBalancePPR20Data", "/getWCDCFunctionariesDistData",
// DPR 					 
                        "/createDPRNRMPlan", "/saveDPRNRMTarget", "/getProjectsByDistrictDPRNRM", "/getActivitiesByHeadCodeDPRNRM", "/getUnitDescByActivity", "/checkProjectActivityExistsNRM", "/deleteDPRNRMTarget", "/completeDPRNRMTarget", "/editDPRNRMTarget", "/completeDPRNRMTargetAll", "/deleteDPRNRMTargetAll", "/getProjectsByDPRNRMData", "/epalivproddetails", "/getActivitiesByHeadCodeDPRELP", "/getUnitDescByelpActivity", "/saveDPRELPTarget", "/editDPRELPTarget",  "/deleteDprELPTarget", "/completeSelectedDprELPTargets", "/completeDprELPTarget",
                        "/getProjectsByDistrictDPREPA", "/getDprELPByProject", "/getViewConfirmDPRPlan", "/confirmDPR", "/checkDPRProjectDataApproved", "/getDistrictByDPRNRMData", "/downloadDPRActivityPdf", "/getPPRDistrictRecords", "/completeSelectedPPREmployment", "/skipDPRNRMTarget", "/skipDPRELPTarget", "/skipDPROtherHeadActivities", "/completeSelectedCropOutcomes", "/wcdcslnaPhyActPlan", "/approveRejectAAP", "/getAAPTransaction", "/getPhysicalActionPlanViewProjection",
        
//PI
                        
                        "/getProjectBlocks", "/getBlockVillages", "/getProjectLocationData", "/saveProjectLocationDraft", "/deleteProjectLocation", "/completeProjectLocation", "/addDPRAnnualTarget", "/getUnitDescByActivityAnnually", "/saveDPRAnnualTarget", "/getAnnualDPRTargetDtlEditById", "/deleteDPRAnnualTarget", "/updateDPRAnnualTargetRecord", "/completeDprAnnualTargetData", "/piaListWSComittee", "/deleteWatershedCommittee", "/saveVillageWatershedMappingDraft", "/completeVillageWatershedMapping",
             
                        
                        "/css/**",
                        "/js/**",
                        "/images/**",
                        "/fonts/**",
                        "/video/**"
                       

                ).permitAll()

                .anyRequest().authenticated()

            )

            .formLogin(form -> form

                    .loginPage("/login")

                    .permitAll()

            )

            .exceptionHandling(ex -> ex
           		 
                    .authenticationEntryPoint(smartAuthenticationEntryPoint)
 
            )

            .logout(logout -> logout

                    .logoutUrl("/logout")

                    .logoutSuccessUrl("/login?logout")

                    .invalidateHttpSession(true)

                    .deleteCookies("JSESSIONID")

                    .clearAuthentication(true)

            )
            
            .sessionManagement(session -> session

                    .sessionFixation(fix -> fix.migrateSession())

                    .maximumSessions(1)

                    .maxSessionsPreventsLogin(false)

            );

        return http.build();

    }

}