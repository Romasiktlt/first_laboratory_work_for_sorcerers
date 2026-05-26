package org.pack.missions_web.controller;

import org.pack.missions_web.model.Mission;
import org.pack.missions_web.parsers.MissionParserFactory;
import org.pack.missions_web.parsers.Parser;
import org.pack.missions_web.service.MissionService;
import org.pack.missions_web.source.FileDataSource;
import org.pack.missions_web.source.MissionDataSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Controller
@RequestMapping("/missions")
public class MissionController {

    private final MissionService missionService;
    private final MissionParserFactory parserFactory;

    public MissionController(MissionService missionService, MissionParserFactory parserFactory) {
        this.missionService = missionService;
        this.parserFactory = parserFactory;
    }

    @GetMapping
    public String getAllMissions(Model model) {
        List<Mission> missions = missionService.findAllMissions();
        model.addAttribute("missions", missions);
        return "archive";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") String missionId, Model model) {
        Mission mission = missionService.getMissionById(missionId);
        model.addAttribute("mission", mission);
        return "edit_mission";
    }

    @PostMapping("/edit/save")
    public String saveEditedMission(@ModelAttribute("mission") Mission mission, RedirectAttributes redirectAttributes) {
        missionService.updateMission(mission);
        redirectAttributes.addFlashAttribute("message", "Миссия " + mission.getMissionId() + " успешно обновлена!");
        return "redirect:/missions";
    }

    @PostMapping("/delete/{id}")
    public String deleteMission(@PathVariable("id") String missionId, RedirectAttributes redirectAttributes) {
        missionService.deleteMission(missionId);
        redirectAttributes.addFlashAttribute("message", "Миссия " + missionId + " удалена.");
        return "redirect:/missions";
    }

    @PostMapping("/upload")
    public String uploadMission(@RequestParam("file") MultipartFile file, RedirectAttributes redirectAttributes) {
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("message", "Файл пуст! Выберите корректный файл миссии.");
            return "redirect:/missions";
        }

        try {
            MissionDataSource dataSource = new MissionDataSource() {
                @Override
                public String getIdentifier() {
                    return file.getOriginalFilename();
                }

                @Override
                public InputStream getInputStream() throws IOException {
                    return file.getInputStream();
                }

                @Override
                public boolean isValid() {
                    return true;
                }
            };

            Parser<Mission> parser = parserFactory.get_parser(dataSource);

            Mission mission = parser.parse(dataSource);

            if (mission != null) {
                missionService.saveMission(mission);
                redirectAttributes.addFlashAttribute("message",
                        "Миссия " + mission.getMissionId() + " успешно загружена через " + parser.getClass().getSimpleName() + "!");
            }

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("message", e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("message", "Ошибка при парсинге файла: " + e.getMessage());
        }

        return "redirect:/missions";
    }
}