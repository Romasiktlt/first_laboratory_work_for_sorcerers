package org.parsers;

import org.model.Curse;
import org.model.Mission;
import org.model.Sorcerer;
import org.model.Technique;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class MissionTxtParser extends AbstractParser<Mission> {
    @Override
    protected Mission parseFile(File file) {
        int b = 0;
        FileInputStream fis = null;
        InputStreamReader isr = null;
        ArrayList<Character> chars = new ArrayList<>();
        try {
            fis = new FileInputStream(file);
            isr = new InputStreamReader(fis, StandardCharsets.UTF_8);
            while ((b=isr.read())!=-1){
                chars.add((char)b);
            }
        } catch (
                FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        finally {
            try {
                fis.close();
            } catch (IOException e) {e.printStackTrace();}
            try{
                isr.close();
            }catch (IOException e) {e.printStackTrace();}
        }
        return deserialize_into_mission(chars);
    }

    private Mission deserialize_into_mission(ArrayList<Character> chars) {
        Mission mission = new Mission();
        Curse curse = new Curse();
        mission.setCurse(curse);
        mission.setTechniques(new ArrayList<>());
        mission.setSorcerers(new ArrayList<>());

        char[] ar = new char[chars.size()];
        for (int i=0; i<chars.size(); i++) {
            ar[i] = chars.get(i);
        }
        String[] txt = new String(ar).split("\\r?\\n");
        for (String line: txt) {
            line = line.trim();
            if (line.isEmpty()) {continue;}
            if (line.startsWith("missionId:")) {
                mission.setMissionId(line.substring("missionId:".length()).trim());
            } else if (line.startsWith("date:")) {
                mission.setDate(line.substring("date:".length()).trim());
            } else if (line.startsWith("location:")) {
                mission.setLocation(line.substring("location:".length()).trim());
            } else if (line.startsWith("outcome:")) {
                mission.setOutcome(line.substring("outcome:".length()).trim());
            } else if (line.startsWith("damageCost:")) {
                try {
                    int damage = Integer.parseInt(line.substring("damageCost:".length()).trim());
                    mission.setDamageCost(damage);
                } catch (NumberFormatException e) {
                    System.err.println("Ошибка в прочтении дамага: " + line);
                }
            } else if (line.startsWith("curse.name:")) {
                curse.setName(line.substring("curse.name:".length()).trim());
            } else if (line.startsWith("curse.threatLevel:")) {
                curse.setThreatLevel(line.substring("curse.threatLevel:".length()).trim());
            } else if (line.startsWith("note:")) {
                mission.setComment(line.substring("note:".length()).trim());
            } else if (line.startsWith("sorcerer[")) {
                int i = Integer.parseInt(line.substring(9, line.indexOf(']')));
                String field = line.substring(line.indexOf("].") + 2, line.indexOf(':'));
                String value = line.substring(line.indexOf(':') + 1).trim();
                while (mission.getSorcerers().size() <= i) {
                    mission.getSorcerers().add(new Sorcerer());
                }
                Sorcerer s = mission.getSorcerers().get(i);
                if (field.equals("name")) {
                    s.setName(value);
                } else if (field.equals("rank")) {
                    s.setRank(value);
                }
            } else if (line.startsWith("technique[")) {
                int i = Integer.parseInt(line.substring(10, line.indexOf(']')));
                String field = line.substring(line.indexOf("].") + 2, line.indexOf(':'));
                String value = line.substring(line.indexOf(':') + 1).trim();
                while (mission.getTechniques().size() <= i) {
                    mission.getTechniques().add(new Technique());
                }
                Technique t = mission.getTechniques().get(i);
                if (field.equals("name")) {
                    t.setName(value);
                } else if (field.equals("type")) {
                    t.setType(value);
                } else if (field.equals("owner")) {
                    t.setOwner(value);
                } else if (field.equals("damage")) {
                    t.setDamage(Integer.parseInt(value));
                }
            }
        }
        return mission;
    }
}