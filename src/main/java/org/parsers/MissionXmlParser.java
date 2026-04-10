package org.parsers;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.model.Mission;
import org.source.MissionDataSource;

import java.io.File;
import java.io.InputStream;

public class MissionXmlParser extends AbstractParser<Mission> {
    private final XmlMapper xmlMapper = new XmlMapper();

    @Override
    public boolean can_parse(MissionDataSource source) {
        return source.getIdentifier().endsWith(".xml");
    }

    @Override
    protected Mission parseFromStream(InputStream is) throws Exception {
        return xmlMapper.readValue(is, Mission.class);
    }
}