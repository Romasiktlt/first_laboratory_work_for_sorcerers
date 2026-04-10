package org.viewer.printer;

import org.model.Mission;
import org.model.Technique;

public class DetailedMissionDecorator extends AbstractMissionDecorator {
    public DetailedMissionDecorator(MissionPrinter p) {super(p);}

    @Override
    public String formalize(Mission m) {
        String line = wrapper.formalize(m);
        line = line + "\nДата: " + m.getDate();
        line = line + "\nПринесенный урон: " + m.getDamageCost();
        line = line + "\nТехники:";
        for (Technique t: m.getTechniques()) {
            line = line + "\nНазвание: " + t.getName() + "; тип: " + t.getType() +
                    "; владелец: " + t.getOwner() + "; урон: " + t.getDamage();
        }
        line = line + "\nКомментарий: " + m.getComment();
        return line;
    }
}
