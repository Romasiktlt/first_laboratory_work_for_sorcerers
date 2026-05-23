package org.pack.missions_web.parsers;

import org.pack.missions_web.model.Mission;
import org.pack.missions_web.model.MissionBuilder;
import org.pack.missions_web.source.MissionDataSource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

@Component
public class MissionBinParser extends AbstractParser<Mission> {
    @Override
    public boolean can_parse(MissionDataSource source) {
        return source.getIdentifier().endsWith("Mission A5") || source.getIdentifier().endsWith(".bin");
    }

    @Override
    protected Mission parseFromStream(InputStream is) throws Exception {
        MissionBuilder builder = new MissionBuilder();
        try (Scanner scanner = new Scanner(is, StandardCharsets.UTF_8)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split("\\|");
                String command = parts[0];
                switch (command) {
                    case "MISSION_CREATED":
                        if (parts.length >= 4) {
                            builder.setMissionId(parts[1]);
                            builder.setDate(parts[2]);
                            builder.setLocation(parts[3]);
                        }
                        break;
                    case "CURSE_DETECTED":
                        if (parts.length >= 3) {
                            builder.setCurseName(parts[1]);
                            builder.setCurseThreatLevel(parts[2]);
                        }
                        break;
                    case "SORCERER_ASSIGNED":
                        if (parts.length >= 3) {
                            builder.setSorcererData("name", parts[1]);
                            builder.setSorcererData("rank", parts[2]);
                            builder.commitSorcerer();
                        }
                        break;
                    case "TECHNIQUE_USED":
                        if (parts.length >= 5) {
                            builder.setTechniqueData("name", parts[1]);
                            builder.setTechniqueData("type", parts[2]);
                            builder.setTechniqueData("owner", parts[3]);
                            builder.setTechniqueData("damage", parts[4]);
                            builder.commitTechnique();
                        }
                        break;
                    case "MISSION_RESULT":
                        if (parts.length >= 3) {
                            builder.setOutcome(parts[1]);
                            String[] costData = parts[2].split("=");
                            if (costData.length == 2 && costData[0].equals("damageCost")) {
                                builder.setDamageCost(Integer.parseInt(costData[1]));
                            }
                        }
                        break;
                    case "TIMELINE_EVENT":
                        if (parts.length >= 4) {
                            String time = parts[1];
                            builder.addExtraField("TIMELINE." + time, parts[2] + " - " + parts[3]);
                        }
                        break;
                    case "ENEMY_ACTION":
                        if (parts.length >= 3) {
                            builder.addExtraField("ENEMY_ACTION.", parts[1] +
                                    " (" + parts[2] + ")");
                        }
                        break;
                    case "CIVILIAN_IMPACT":
                        for (int i = 1; i < parts.length; i++) {
                            String[] impactData = parts[i].split("=", 2);
                            if (impactData.length == 2) {
                                builder.addExtraField("CIVILIAN." + impactData[0], impactData[1]);
                            }
                        }
                        break;
                    default:
                        builder.addExtraField("UNKNOWN_EVENT." + command, line);
                        break;
                }
            }
        }
        return builder.build();
    }
}