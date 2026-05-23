package org.pack.missions_web.viewer.printer;

import org.pack.missions_web.model.Mission;

public class BasicMissionPrinter implements MissionPrinter {
    @Override
    public String formalize(Mission m) {
        return "Миссия " + m.getMissionId() + " в локации " + m.getLocation() + " с результатом " + m.getOutcome();
    }
}
