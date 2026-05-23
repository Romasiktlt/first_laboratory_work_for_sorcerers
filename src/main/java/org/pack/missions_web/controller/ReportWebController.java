package org.pack.missions_web.controller;

import org.pack.missions_web.model.Mission;
import org.pack.missions_web.service.MissionService;
import org.pack.missions_web.viewer.printer.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

@Controller
public class ReportWebController {

    private final MissionService missionService;

    public ReportWebController(MissionService missionService) {
        this.missionService = missionService;
    }

    @PostMapping("/report/setup")
    public String showReportSetup(@RequestParam(value = "selectedIds", required = false) List<String> selectedIds, Model model) {
        if (selectedIds == null || selectedIds.isEmpty()) {
            return "redirect:/missions";
        }
        model.addAttribute("missionIds", selectedIds);
        return "report_settings";
    }

    @PostMapping("/report/generate")
    public String generateReport(
            @RequestParam("missionIds") List<String> missionIds,
            @RequestParam(value = "useBasicDecorator", defaultValue = "false") boolean useBasic,
            @RequestParam(value = "useDetailedDecorator", defaultValue = "false") boolean useDetailed,
            @RequestParam(value = "useExtraDecorator", defaultValue = "false") boolean useExtra,
            Model model) {

        MissionPrinter printer = new BasicMissionPrinter();

        if (useBasic) {
            printer = new BasicMissionDecorator(printer);
        }
        if (useDetailed) {
            printer = new DetailedMissionDecorator(printer);
        }
        if (useExtra) {
            printer = new ExtraFieldsMissionDecorator(printer);
        }

        List<String> formattedReports = new ArrayList<>();

        List<Mission> allMissions = missionService.findAllMissions();

        for (Mission m : allMissions) {
            if (missionIds.contains(m.getMissionId())) {
                String reportText = printer.formalize(m);
                formattedReports.add(reportText);
            }
        }

        model.addAttribute("reports", formattedReports);
        return "report_view";
    }
}