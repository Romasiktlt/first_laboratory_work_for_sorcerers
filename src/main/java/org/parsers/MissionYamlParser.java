package org.parsers;

import com.fasterxml.jackson.dataformat.yaml.YAMLMapper;
import org.model.Mission;

import java.io.File;

public class MissionYamlParser extends AbstractParser<Mission> {
    private final YAMLMapper yamlMapper = new YAMLMapper();

    @Override
    public boolean can_parse(File file) {
        String name = file.getName().toLowerCase();
        return name.endsWith(".yaml") || name.endsWith(".yml");
    }

    @Override
    protected Mission parseFile(File file) throws Exception {
        return yamlMapper.readValue(file, Mission.class);
    }
}
