package org.viewer.printer;

public abstract class AbstractMissionDecorator implements MissionPrinter {
    protected MissionPrinter wrapper;

    public AbstractMissionDecorator(MissionPrinter p) {
        wrapper = p;
    }
}
