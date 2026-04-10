package org.viewer.printer;

import org.model.Mission;
import org.model.Sorcerer;

public class BasicMissionDecorator extends AbstractMissionDecorator {
    public BasicMissionDecorator(MissionPrinter m) {super(m);}

    @Override
    public String formalize(Mission mission) {
        String line = wrapper.formalize(mission) + "\nПроклятие: " +
                mission.getCurse().getName() + " с уровнем угрозы: " + mission.getCurse().getThreatLevel();
        line = line + "\nМаги:";
        for (Sorcerer s: mission.getSorcerers()) {
            line = line + "\nИмя: " + s.getName() + ". Ранг: " + s.getRank();
        }
        return line;
    }
}