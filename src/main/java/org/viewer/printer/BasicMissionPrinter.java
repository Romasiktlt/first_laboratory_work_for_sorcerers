package org.viewer.printer;

import org.model.Mission;

public class BasicMissionPrinter implements MissionPrinter {
    @Override
    public String formalize(Mission m) {
        return "Миссия " + m.getMissionId() + " в локации " + m.getLocation() + " с результатом " + m.getOutcome();
    }
}
