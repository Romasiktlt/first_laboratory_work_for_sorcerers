package org.parsers;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.model.Mission;

import java.io.File;

public class MissionJsonParser extends AbstractParser<Mission> {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected Mission parseFile(File file) throws Exception {
        return mapper.readValue(file, Mission.class);
    }
}
