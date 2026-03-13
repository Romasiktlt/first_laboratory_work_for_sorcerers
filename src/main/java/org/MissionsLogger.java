package org;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MissionsLogger {
    private final String LOGS_PATH = "logs.json";
    private final ObjectMapper mapper = new ObjectMapper();
    private final File file = new File(LOGS_PATH);

    public void writeLog(Mission mission) {
        List<Mission> missions;
        try {
            if (file.exists() && file.length() > 0) {
                CollectionType lstType = mapper.getTypeFactory().constructCollectionType(ArrayList.class,
                        Mission.class);
                missions = mapper.readValue(file, lstType);
            } else {
                missions = new ArrayList<>();
            }
            missions.add(mission);
            mapper.writerWithDefaultPrettyPrinter().writeValue(file, missions);
            System.out.println("Миссия " + mission.getMissionId() + " сохранена.");
        } catch (IOException e) {
            System.err.println("В файле логов что-то не так");
            e.printStackTrace();
        }
    }
}