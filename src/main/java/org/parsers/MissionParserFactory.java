package org.parsers;

import org.model.Mission;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class MissionParserFactory {
    private final List<Parser<Mission>> parsers = new ArrayList<>();

    public void register_parser(Parser<Mission> p) {
        parsers.add(p);
    }

    public Parser<Mission> get_parser(File file) {
        for (Parser<Mission> p: parsers) {
            if (p.can_parse(file)) {
                return p;
            }
        }
        throw new IllegalArgumentException("Такой формат не поддерживается!");
    }
}