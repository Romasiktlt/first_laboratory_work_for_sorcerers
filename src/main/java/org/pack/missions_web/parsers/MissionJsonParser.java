package org.pack.missions_web.parsers;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.pack.missions_web.model.Mission;
import org.pack.missions_web.source.MissionDataSource;
import org.springframework.stereotype.Component;

import java.io.InputStream;

@Component
public class MissionJsonParser extends AbstractParser<Mission> {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public boolean can_parse(MissionDataSource source) {
        return source.getIdentifier().endsWith(".json");
    }

    @Override
    protected Mission parseFromStream(InputStream is) throws Exception {
        return mapper.readValue(is, Mission.class);
    }
}
