package org.parsers;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.model.Mission;
import org.source.MissionDataSource;

import java.io.File;
import java.io.InputStream;

public class MissionJsonParser extends AbstractParser<Mission> {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public boolean can_parse(MissionDataSource source) {
        return source.getIdentifier().endsWith(".json");
    }

    @Override
    protected Mission parseFromStream(InputStream is) throws Exception {
        // ObjectMapper принимает InputStream напрямую
        return mapper.readValue(is, Mission.class);
    }
}
