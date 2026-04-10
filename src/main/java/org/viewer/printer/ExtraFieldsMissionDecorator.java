package org.viewer.printer;

import org.model.Mission;

import java.util.Map;

public class ExtraFieldsMissionDecorator extends AbstractMissionDecorator {
    public ExtraFieldsMissionDecorator(MissionPrinter p) {super(p);}

    @Override
    public String formalize(Mission m) {
        StringBuilder line = new StringBuilder(wrapper.formalize(m));
        Map<String, String> extras = m.getExtraFields();

        if (extras != null && !extras.isEmpty()) {
            line.append("\nДополнительные данные: \n");
            for (Map.Entry<String, String> entry : extras.entrySet()) {
                String displayKey = entry.getKey().replace(".", " > ");
                line.append(displayKey).append(": ").append(entry.getValue());
            }
        }

        return line.toString();
    }
}
