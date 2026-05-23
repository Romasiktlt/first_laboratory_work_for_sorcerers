package org.pack.missions_web.parsers;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.pack.missions_web.model.Mission;
import org.pack.missions_web.source.MissionDataSource;
import org.springframework.stereotype.Component;

import java.io.InputStream;

@Component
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