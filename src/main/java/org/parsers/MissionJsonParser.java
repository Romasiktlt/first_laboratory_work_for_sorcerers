package org.parsers;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.model.Mission;

import java.io.File;

public class MissionJsonParser extends AbstractParser<Mission> {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public boolean can_parse(File file) {
        String name = file.getName();
        return name.endsWith(".json");
    }

    @Override
    protected Mission parseFile(File file) throws Exception {
        return mapper.readValue(file, Mission.class);
    }
}
