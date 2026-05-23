package org.pack.missions_web.logger;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;
import org.pack.missions_web.model.Mission;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MissionsLogger {
    private final String LOGS_PATH = "logs.json";
    private final ObjectMapper mapper = new ObjectMapper();
    private final File file = new File(LOGS_PATH);

    public void writeLog(Mission mission) {
        try {
            List<Mission> missions = getLogs();
            missions.add(mission);
            mapper.writerWithDefaultPrettyPrinter().writeValue(file, missions);
            System.out.println("Миссия " + mission.getMissionId() + " сохранена.\n\n");
        }
        catch (IOException e) {
            System.err.println("В файле логов что-то не так!");
            e.printStackTrace();
        }
    }

    public List<Mission> getLogs() {
        if (!file.exists() || file.length() == 0) {return new ArrayList<>();}
        try {
            CollectionType lstType = mapper.getTypeFactory().constructCollectionType(ArrayList.class,
                    Mission.class);
            return mapper.readValue(file, lstType);
        }
        catch (IOException e) {
            System.err.println("В файле логов что-то не так!");
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
}