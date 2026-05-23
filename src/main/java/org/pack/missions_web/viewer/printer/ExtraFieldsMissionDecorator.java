package org.pack.missions_web.viewer.printer;

import org.pack.missions_web.model.Mission;

import java.util.List;
import java.util.Map;

public class ExtraFieldsMissionDecorator extends AbstractMissionDecorator {
    public ExtraFieldsMissionDecorator(MissionPrinter p) {super(p);}

    @Override
    public String formalize(Mission m) {
        StringBuilder sb = new StringBuilder(wrapper.formalize(m));
        Map<String, Object> extras = m.getExtraFields();

        if (extras != null && !extras.isEmpty()) {
            sb.append("\nДополнительные данные:\n");
            for (Map.Entry<String, Object> entry : extras.entrySet()) {
                formatValue(sb, entry.getKey().replace(".", " > "), entry.getValue(), 0);
            }
        }
        return sb.toString();
    }

    private void formatValue(StringBuilder sb, String key, Object value, int indent) {
        String tabulation = "  ".repeat(indent);

        if (value instanceof Map<?, ?> map) {
            sb.append(String.format("%s%-25s :\n", tabulation, key));
            for (Map.Entry<?, ?> e : map.entrySet()) {
                formatValue(sb, e.getKey().toString(), e.getValue(), indent + 1);
            }
        } else if (value instanceof List<?> list) {
            sb.append(String.format("%s%-25s :\n", tabulation, key));
            for (Object item : list) {
                if (item instanceof Map || item instanceof List) {
                    formatValue(sb, "-", item, indent + 1);
                }
                else {
                    sb.append(tabulation).append("  - ").append(item).append("\n");
                }
            }
        } else {
            sb.append(String.format("%s%-25s : %s\n", tabulation, key, value));
        }
    }
}
