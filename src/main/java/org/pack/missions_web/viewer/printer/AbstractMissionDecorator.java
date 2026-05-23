package org.pack.missions_web.viewer.printer;

public abstract class AbstractMissionDecorator implements MissionPrinter {
    protected MissionPrinter wrapper;

    public AbstractMissionDecorator(MissionPrinter p) {
        wrapper = p;
    }
}
