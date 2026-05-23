package org.pack.missions_web.service;

import org.pack.missions_web.model.Mission;
import org.pack.missions_web.parsers.MissionParserFactory;
import org.pack.missions_web.parsers.Parser;
import org.pack.missions_web.source.MissionDataSource;
import org.springframework.stereotype.Service;
import org.pack.missions_web.repository.MissionRepository;
import java.util.List;

@Service
public class MissionService {
    private final MissionRepository repository;
//    private final MissionParserFactory parserFactory;

    public MissionService(MissionRepository repository, MissionParserFactory parserFactory) {
        this.repository = repository;
//        this.parserFactory = parserFactory;
    }

    public void saveMission(Mission mission) {
        repository.save(mission);
    }

//    public void processAndSave(MissionDataSource source) throws Exception {
//        Parser<Mission> parser = parserFactory.get_parser(source);
//        Mission mission = parser.parse(source);
//        repository.save(mission);
//    }

    public List<Mission> findAllMissions() {
        return repository.findAllMissions();
    }

    public void deleteMission(String id) {
        repository.deleteById(id);
    }

    public void updateMission(Mission mission) {
        repository.update(mission);
    }

    public Mission getMissionById(String missionId) {
        try {
            return repository.findById(missionId);
        } catch (Exception e) {
            throw new IllegalArgumentException("Миссия с ID " + missionId + " не найдена в архиве.");
        }
    }
}