package org.parsers;

import com.fasterxml.jackson.dataformat.yaml.YAMLMapper;
import org.model.Mission;
import org.source.MissionDataSource;

import java.io.File;
import java.io.InputStream;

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
