package org.parsers;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.model.Mission;

import java.io.File;

public class MissionXmlParser extends AbstractParser<Mission> {
    private final XmlMapper xmlMapper = new XmlMapper();

    @Override
    public boolean can_parse(File file) {
        String name = file.getName();
        return name.endsWith(".xml");
    }

    @Override
    protected Mission parseFile(File file) throws Exception {
        return xmlMapper.readValue(file, Mission.class);
    }
}