package org.pack.missions_web.parsers;

import com.fasterxml.jackson.dataformat.yaml.YAMLMapper;
import org.pack.missions_web.model.Mission;
import org.pack.missions_web.source.MissionDataSource;
import org.springframework.stereotype.Component;

import java.io.InputStream;

@Component
public class MissionYamlParser extends AbstractParser<Mission> {
    private final YAMLMapper yamlMapper = new YAMLMapper();

    @Override
    public boolean can_parse(MissionDataSource source) {
        return source.getIdentifier().endsWith(".yaml") || source.getIdentifier().endsWith(".yml");
    }

    @Override
    protected Mission parseFromStream(InputStream is) throws Exception {
        return yamlMapper.readValue(is, Mission.class);
    }
}
