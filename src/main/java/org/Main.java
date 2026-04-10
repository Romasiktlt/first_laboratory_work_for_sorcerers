package org;

import org.parsers.MissionBinParser;
import org.parsers.MissionJsonParser;
import org.parsers.MissionTxtParser;
import org.parsers.MissionXmlParser;
import org.viewer.CUI;

public class Main {
    static void main(String[] args) {
        CUI interf = new CUI();
        interf.add_parser(new MissionBinParser());
        interf.add_parser(new MissionTxtParser());
        interf.add_parser(new MissionXmlParser());
        interf.add_parser(new MissionJsonParser());
        interf.show_interface();
        // C:/Users/romch/Downloads/Данные о миссиях. Вариант 1/Mission A1.json
    }
}