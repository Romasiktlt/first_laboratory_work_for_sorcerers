package org.pack.missions_web.parsers;

import org.pack.missions_web.model.Mission;
import org.pack.missions_web.model.MissionBuilder;
import org.pack.missions_web.source.MissionDataSource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

@Component
public class MissionTxtParser extends AbstractParser<Mission> {

    @Override
    public boolean can_parse(MissionDataSource source) {
        return source.getIdentifier().endsWith(".txt");
    }

    @Override
    protected Mission parseFromStream(InputStream is) throws Exception {
        MissionBuilder builder = new MissionBuilder();
        String currentSection = "";

        try (Scanner scanner = new Scanner(is, StandardCharsets.UTF_8)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) continue;
                if (line.startsWith("[") && line.endsWith("]")) {
                    commitPreviousObject(currentSection, builder);
                    currentSection = line.substring(1, line.length() - 1).toUpperCase();
                    continue;
                }
                String[] parts = line.split("=", 2);
                if (parts.length < 2) continue;
                String key = parts[0].trim();
                String value = parts[1].trim();
                processField(currentSection, key, value, builder);
            }
        }
        return builder.build();
    }

    private void commitPreviousObject(String section, MissionBuilder builder) {
        switch (section) {
            case "SORCERER" -> builder.commitSorcerer();
            case "TECHNIQUE" -> builder.commitTechnique();
        }
    }

    private void processField(String section, String key, String value, MissionBuilder builder) {
        try {
            switch (section) {
                case "MISSION" -> {
                    switch (key.toLowerCase()) {
                        case "missionid" -> builder.setMissionId(value);
                        case "date" -> builder.setDate(value);
                        case "location" -> builder.setLocation(value);
                        case "outcome" -> builder.setOutcome(value);
                        case "damagecost" -> builder.setDamageCost(Integer.parseInt(value));
                        default -> builder.addExtraField(section, key, value);
                    }
                }
                case "CURSE" -> {
                    switch (key.toLowerCase()) {
                        case "name" -> builder.setCurseName(value);
                        case "threatlevel" -> builder.setCurseThreatLevel(value);
                        default -> builder.addExtraField(section, key, value);
                    }
                }
                case "SORCERER" -> builder.setSorcererData(key, value);
                case "TECHNIQUE" -> builder.setTechniqueData(key, value);
                default -> builder.addExtraField(section, key, value);
            }
        } catch (Exception e) {
            builder.addExtraField(section, key, "[PARSE ERROR] " + value);
        }
    }
}