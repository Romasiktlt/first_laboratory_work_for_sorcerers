package org.pack.missions_web.parsers;

import org.pack.missions_web.model.Mission;
import org.pack.missions_web.source.MissionDataSource;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class MissionParserFactory {
    private List<Parser<Mission>> parsers = new ArrayList<>();

    public MissionParserFactory(List<Parser<Mission>> parsers) {
        this.parsers = parsers;
    }

    public Parser<Mission> get_parser(MissionDataSource source) {
        for (Parser<Mission> p: parsers) {
            if (p.can_parse(source)) return p;
        }
        throw new IllegalArgumentException("Такой формат не поддерживается!");
    }
}