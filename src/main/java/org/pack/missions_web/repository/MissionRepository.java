package org.pack.missions_web.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.pack.missions_web.model.Mission;
import org.pack.missions_web.model.Sorcerer;
import org.pack.missions_web.model.Technique;
import org.pack.missions_web.model.Curse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class MissionRepository {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public MissionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Mission> missionRowMapper = (rs, rowNum) -> {
        Mission mission = new Mission();
        mission.setMissionId(rs.getString("mission_id"));
        mission.setDate(rs.getString("mission_date"));
        mission.setLocation(rs.getString("location"));
        mission.setOutcome(rs.getString("outcome"));
        mission.setDamageCost(rs.getInt("damage_cost"));
        mission.setComment(rs.getString("comment"));

        Curse curse = new Curse();
        curse.setName(rs.getString("curse_name"));
        curse.setThreatLevel(rs.getString("curse_threat"));
        mission.setCurse(curse);

        String jsonExtra = rs.getString("extra_fields");
        if (jsonExtra != null && !jsonExtra.trim().isEmpty()) {
            try {
                Map<String, Object> extra = objectMapper.readValue(jsonExtra, new TypeReference<Map<String, Object>>() {
                });
                mission.setExtraFields(extra);
            } catch (Exception e) {
                mission.setExtraFields(new HashMap<>());
            }
        }

        return mission;
    };

    public List<Mission> findAllMissions() {
        String sql = "SELECT * FROM missions";
        List<Mission> missions = jdbcTemplate.query(sql, missionRowMapper);
        for (Mission m : missions) {
            m.setSorcerers(findSorcerersByMissionId(m.getMissionId()));
            m.setTechniques(findTechniquesByMissionId(m.getMissionId()));
        }
        return missions;
    }

    private List<Sorcerer> findSorcerersByMissionId(String missionId) {
        String sql = "SELECT * FROM sorcerers WHERE mission_id = ?";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Sorcerer s = new Sorcerer();
            s.setName(rs.getString("name"));
            s.setRank(rs.getString("rank"));
            return s;
        }, missionId);
    }

    private List<Technique> findTechniquesByMissionId(String missionId) {
        String sql = "SELECT * FROM techniques WHERE mission_id = ?";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Technique t = new Technique();
            t.setName(rs.getString("name"));
            t.setType(rs.getString("type"));
            t.setOwner(rs.getString("owner"));
            t.setDamage(rs.getInt("damage"));
            return t;
        }, missionId);
    }

    public Mission findById(String missionId) {
        String sql = "SELECT * FROM missions WHERE mission_id = ?";
        Mission mission = jdbcTemplate.queryForObject(sql, missionRowMapper, missionId);

        if (mission != null) {
            String sqlSorcerers = "SELECT * FROM sorcerers WHERE mission_id = ?";
            List<Sorcerer> sorcerers = jdbcTemplate.query(sqlSorcerers, (rs, rowNum) -> {
                Sorcerer s = new Sorcerer();
                s.setName(rs.getString("name"));
                s.setRank(rs.getString("rank"));
                return s;
            }, missionId);
            mission.setSorcerers(sorcerers);

            String sqlTechniques = "SELECT * FROM techniques WHERE mission_id = ?";
            List<Technique> techniques = jdbcTemplate.query(sqlTechniques, (rs, rowNum) -> {
                Technique t = new Technique();
                t.setName(rs.getString("name"));
                t.setType(rs.getString("type"));
                t.setOwner(rs.getString("owner"));
                t.setDamage(rs.getInt("damage"));
                return t;
            }, missionId);
            mission.setTechniques(techniques);
        }

        return mission;
    }

    @Transactional
    public void save(Mission mission) {
        String jsonExtra = "{}";
        try {
            if (mission.getExtraFields() != null) {
                jsonExtra = objectMapper.writeValueAsString(mission.getExtraFields());
            }
        } catch (Exception e) {
            jsonExtra = "{}";
        }

        String sqlMission = "INSERT INTO missions (mission_id, mission_date, location, outcome, damage_cost, curse_name, curse_threat, comment, extra_fields) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Curse curse = mission.getCurse();
        if (curse == null) {
            curse = new Curse();
            curse.setName("Неизвестно");
            curse.setThreatLevel("Не определен");
            mission.setCurse(curse);
        }

        jdbcTemplate.update(sqlMission,
                mission.getMissionId(),
                mission.getDate(),
                mission.getLocation(),
                mission.getOutcome(),
                mission.getDamageCost(),
                mission.getCurse().getName(),
                mission.getCurse().getThreatLevel(),
                mission.getComment(),
                jsonExtra
        );

        String sqlSorcerer = "INSERT INTO sorcerers (mission_id, name, rank) VALUES (?, ?, ?)";
        for (Sorcerer s : mission.getSorcerers()) {
            jdbcTemplate.update(sqlSorcerer, mission.getMissionId(), s.getName(), s.getRank());
        }

        String sqlTechnique = "INSERT INTO techniques (mission_id, name, type, owner, damage) VALUES (?, ?, ?, ?, ?)";
        for (Technique t : mission.getTechniques()) {
            jdbcTemplate.update(sqlTechnique, mission.getMissionId(), t.getName(), t.getType(), t.getOwner(), t.getDamage());
        }
    }

    @Transactional
    public void deleteById(String missionId) {
        jdbcTemplate.update("DELETE FROM sorcerers WHERE mission_id = ?", missionId);
        jdbcTemplate.update("DELETE FROM techniques WHERE mission_id = ?", missionId);
        jdbcTemplate.update("DELETE FROM missions WHERE mission_id = ?", missionId);
    }

    @Transactional
    public void update(Mission mission) {
        String sqlUpdateMission = "UPDATE missions SET mission_date = ?, location = ?, outcome = ?, " +
                "damage_cost = ?, curse_name = ?, curse_threat = ?, comment = ? WHERE mission_id = ?";

        Curse curse = mission.getCurse();
        if (curse == null) {
            curse = new Curse();
            curse.setName("Неизвестно");
            curse.setThreatLevel("Не определен");
        }

        jdbcTemplate.update(sqlUpdateMission,
                mission.getDate(),
                mission.getLocation(),
                mission.getOutcome(),
                mission.getDamageCost(),
                mission.getCurse().getName(),
                mission.getCurse().getThreatLevel(),
                mission.getComment(),
                mission.getMissionId()
        );

        String deleteSorcerers = "DELETE FROM sorcerers WHERE mission_id = ?";
        jdbcTemplate.update(deleteSorcerers, mission.getMissionId());

        String sqlSorcerer = "INSERT INTO sorcerers (mission_id, name, rank) VALUES (?, ?, ?)";
        for (Sorcerer s : mission.getSorcerers()) {
            jdbcTemplate.update(sqlSorcerer, mission.getMissionId(), s.getName(), s.getRank());
        }

        String deleteTechniques = "DELETE FROM techniques WHERE mission_id = ?";
        jdbcTemplate.update(deleteTechniques, mission.getMissionId());

        String sqlTechnique = "INSERT INTO techniques (mission_id, name, type, owner, damage) VALUES (?, ?, ?, ?, ?)";
        for (Technique t : mission.getTechniques()) {
            jdbcTemplate.update(sqlTechnique, mission.getMissionId(), t.getName(), t.getType(), t.getOwner(), t.getDamage());
        }
    }
}