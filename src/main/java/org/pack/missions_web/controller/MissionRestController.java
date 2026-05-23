package org.pack.missions_web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.pack.missions_web.model.Mission;
import org.pack.missions_web.service.MissionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/missions")
@Tag(name = "Mission API", description = "API для управления архивом миссий")
public class MissionRestController {

    private final MissionService missionService;

    public MissionRestController(MissionService missionService) {
        this.missionService = missionService;
    }

    @GetMapping
    @Operation(summary = "Получить список всех миссий", description = "Возвращает полный список миссий из архива")
    public List<Mission> getAllMissions() {
        return missionService.findAllMissions();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить миссию по ID")
    public Mission getMissionById(@PathVariable String id) {
        return missionService.getMissionById(id);
    }

    @PostMapping("/update")
    @Operation(summary = "Обновить данные миссии")
    public String updateMission(@RequestBody Mission mission) {
        missionService.updateMission(mission);
        return "Миссия " + mission.getMissionId() + " успешно обновлена.";
    }
}