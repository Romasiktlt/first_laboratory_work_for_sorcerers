package org.pack.missions_web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.pack.missions_web.model.Mission;
import org.pack.missions_web.parsers.MissionParserFactory;
import org.pack.missions_web.parsers.Parser;
import org.pack.missions_web.service.MissionService;
import org.pack.missions_web.source.MissionDataSource;
import org.pack.missions_web.viewer.printer.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/missions")
@Tag(name = "Mission API", description = "API для управления архивом миссий")
public class MissionRestController {

    private final MissionService missionService;
    private final MissionParserFactory parserFactory;

    public MissionRestController(MissionService missionService, MissionParserFactory parserFactory) {
        this.missionService = missionService;
        this.parserFactory = parserFactory;
    }

    @GetMapping
    @Operation(summary = "Получить список всех миссий")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список миссий успешно получен")
    })
    public List<Mission> getAllMissions() {
        return missionService.findAllMissions();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить миссию по ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Миссия найдена"),
            @ApiResponse(responseCode = "404", description = "Миссия не найдена")
    })
    public ResponseEntity<Mission> getMissionById(@PathVariable String id) {
        Mission mission = missionService.getMissionById(id);
        if (mission == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(mission);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить данные миссии")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Миссия успешно обновлена"),
            @ApiResponse(responseCode = "400", description = "Некорректный запрос")
    })
    public ResponseEntity<String> updateMission(@PathVariable String id, @RequestBody Mission mission) {
        mission.setMissionId(id);
        missionService.updateMission(mission);
        return ResponseEntity.ok("Миссия " + id + " успешно обновлена.");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить миссию по ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Миссия успешно удалена"),
            @ApiResponse(responseCode = "404", description = "Миссия не найдена")
    })
    public ResponseEntity<String> deleteMission(@PathVariable String id) {
        missionService.deleteMission(id);
        return ResponseEntity.ok("Миссия " + id + " успешно удалена.");
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Загрузить новую миссию через файл")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Миссия успешно создана"),
            @ApiResponse(responseCode = "400", description = "Файл пуст или формат не распознан"),
            @ApiResponse(responseCode = "500", description = "Ошибка парсинга файла")
    })
    public ResponseEntity<String> uploadMissionFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("Файл пуст!");
        }

        try {
            MissionDataSource dataSource = new MissionDataSource() {
                @Override public String getIdentifier() { return file.getOriginalFilename(); }
                @Override public InputStream getInputStream() throws IOException { return file.getInputStream(); }
                @Override public boolean isValid() { return true; }
            };

            Parser<Mission> parser = parserFactory.get_parser(dataSource);
            Mission mission = parser.parse(dataSource);

            if (mission != null) {
                missionService.saveMission(mission);
                return ResponseEntity.status(HttpStatus.CREATED).body("Миссия успешно загружена!");
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Ошибка парсинга.");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Ошибка: " + e.getMessage());
        }
    }

    @PostMapping("/report/generate")
    @Operation(summary = "Сгенерировать текстовые отчеты")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Отчеты успешно сформированы"),
            @ApiResponse(responseCode = "400", description = "Неверный список миссий")
    })
    public ResponseEntity<List<String>> generateReport(
            @RequestParam("missionIds") List<String> missionIds,
            @RequestParam(value = "useBasicDecorator", defaultValue = "false") boolean useBasic,
            @RequestParam(value = "useDetailedDecorator", defaultValue = "false") boolean useDetailed,
            @RequestParam(value = "useExtraDecorator", defaultValue = "false") boolean useExtra) {

        if (missionIds == null || missionIds.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        MissionPrinter printer = new BasicMissionPrinter();
        if (useBasic) printer = new BasicMissionDecorator(printer);
        if (useDetailed) printer = new DetailedMissionDecorator(printer);
        if (useExtra) printer = new ExtraFieldsMissionDecorator(printer);

        List<String> formattedReports = new ArrayList<>();
        List<Mission> allMissions = missionService.findAllMissions();

        for (Mission m : allMissions) {
            if (missionIds.contains(m.getMissionId())) {
                formattedReports.add(printer.formalize(m));
            }
        }

        return ResponseEntity.ok(formattedReports);
    }
}