package org.pack.missions_web.viewer.printer;

import org.pack.missions_web.model.Mission;
import org.pack.missions_web.model.Technique;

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
