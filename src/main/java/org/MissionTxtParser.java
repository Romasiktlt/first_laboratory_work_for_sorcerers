package org;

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
        mission.setSorceres(new ArrayList<>());

        char[] ar = new char[chars.size()];
        for (int i=0; i<chars.size(); i++) {
            ar[i] = chars.get(i);
        }
        String[] txt = new String(ar).split("\\r?\\n");
        for (String line: txt) {
            line = line.trim();
            if (line.isEmpty()) {continue;}
            if (line.startsWith("Mission ID:")) {
                mission.setMissionId(line.substring("Mission ID:".length()).trim());
            } else if (line.startsWith("Date:")) {
                mission.setDate(line.substring("Date:".length()).trim());
            } else if (line.startsWith("Location:")) {
                mission.setLocation(line.substring("Location:".length()).trim());
            } else if (line.startsWith("Outcome:")) {
                mission.setOutcome(line.substring("Outcome:".length()).trim());
            } else if (line.startsWith("Damage Cost:")) {
                try {
                    int damage = Integer.parseInt(line.substring("Damage Cost:".length()).trim());
                    mission.setDamageCost(damage);
                } catch (NumberFormatException e) {
                    System.err.println("Ошибка в прочтении дамага: " + line);
                }
            } else if (line.startsWith("Curse Name:")) {
                curse.setName(line.substring("Curse Name:".length()).trim());
            } else if (line.startsWith("Threat Level:")) {
                curse.setThreatLevel(line.substring("Threat Level:".length()).trim());
            } else if (line.startsWith("Note:")) {
                mission.setComment(line.substring("Note:".length()).trim());
            }
        }
        return mission;
    }
}