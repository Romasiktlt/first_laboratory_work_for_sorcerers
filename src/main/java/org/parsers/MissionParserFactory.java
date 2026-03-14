package org.parsers;

import org.model.Mission;

import java.io.File;

public class MissionParserFactory {
    public static Parser<Mission> get_parser(File file) {
        String a = file.getName();
        if (a.endsWith(".json")) {return new MissionJsonParser();}
        else if (a.endsWith(".xml")) {return new MissionXmlParser();}
        else if (a.endsWith(".txt")) {return new MissionTxtParser();}
        else {throw new IllegalArgumentException("Этот файл не поддерживается.");}
    }
}