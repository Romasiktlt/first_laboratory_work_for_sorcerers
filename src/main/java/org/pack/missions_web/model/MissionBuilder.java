package org.pack.missions_web.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@JsonPOJOBuilder(withPrefix = "set")
public class MissionBuilder {
    private String missionId;
    private String date;
    private String location;
    private String outcome;
    private int damageCost;
    private String comment = "Без комментариев о миссии";
    private Curse curse = new Curse();
    private List<Sorcerer> sorcerers = new ArrayList<>();
    private List<Technique> techniques = new ArrayList<>();
    private Map<String, Object> extraFields = new HashMap<>();

    private String tempSorcererName;
    private String tempSorcererRank;
    private String tempTechniqueName;
    private String tempTechniqueType;
    private String tempTechniqueOwner;
    private int tempTechniqueDamage;

    // сеттеры для джексона
    public MissionBuilder setMissionId(String missionId) {
        this.missionId = missionId;
        return this;
    }

    public MissionBuilder setDate(String date) {
        this.date = date;
        return this;
    }

    public MissionBuilder setLocation(String location) {
        this.location = location;
        return this;
    }

    public MissionBuilder setOutcome(String outcome) {
        this.outcome = outcome;
        return this;
    }

    public MissionBuilder setDamageCost(int damageCost) {
        this.damageCost = damageCost;
        return this;
    }

    @JsonAlias({"comment", "note"})
    public MissionBuilder setComment(String comment) {
        this.comment = comment;
        return this;
    }

    public MissionBuilder setCurse(Curse curse) {
        if (curse != null) {
            this.curse = curse;
        }
        return this;
    }

    @JsonProperty("sorcerers")
    @JacksonXmlElementWrapper(localName = "sorcerers")
    @JacksonXmlProperty(localName = "sorcerer")
    public MissionBuilder setSorcerers(List<Sorcerer> sorcerers) {
        if (sorcerers != null) {
            this.sorcerers = new ArrayList<>(sorcerers);
        }
        return this;
    }

    @JsonProperty("techniques")
    @JacksonXmlElementWrapper(localName = "techniques")
    @JacksonXmlProperty(localName = "technique")
    public MissionBuilder setTechniques(List<Technique> techniques) {
        if (techniques != null) {
            this.techniques = new ArrayList<>(techniques);
        }
        return this;
    }

    public MissionBuilder addExtraField(String section, String key, String value) {
        this.extraFields.put(section + "." + key, value);
        return this;
    }

    public MissionBuilder setExtraFields(Map<String, Object> extraFields) {
        if (extraFields != null) {
            this.extraFields.putAll(extraFields);
        }
        return this;
    }

    public MissionBuilder setCurseName(String name) {
        this.curse.setName(name);
        return this;
    }

    public MissionBuilder setCurseThreatLevel(String threatLevel) {
        this.curse.setThreatLevel(threatLevel);
        return this;
    }

    public void setSorcererData(String key, String value) {
        if (key.equalsIgnoreCase("name")) this.tempSorcererName = value;
        else if (key.equalsIgnoreCase("rank")) this.tempSorcererRank = value;
    }

    public void commitSorcerer() {
        if (tempSorcererName != null) {
            Sorcerer s = new Sorcerer();
            s.setName(tempSorcererName);
            s.setRank(tempSorcererRank);
            this.sorcerers.add(s);
        }
        tempSorcererName = null;
        tempSorcererRank = null;
    }

    public void setTechniqueData(String key, String value) {
        switch (key.toLowerCase()) {
            case "name" -> this.tempTechniqueName = value;
            case "type" -> this.tempTechniqueType = value;
            case "owner" -> this.tempTechniqueOwner = value;
            case "damage" -> this.tempTechniqueDamage = Integer.parseInt(value);
        }
    }

    public void commitTechnique() {
        if (tempTechniqueName != null) {
            Technique t = new Technique();
            t.setName(tempTechniqueName);
            t.setType(tempTechniqueType);
            t.setOwner(tempTechniqueOwner);
            t.setDamage(tempTechniqueDamage);
            this.techniques.add(t);
        }
        tempTechniqueName = null;
        tempTechniqueType = null;
        tempTechniqueOwner = null;
        tempTechniqueDamage = 0;
    }

    @JsonAnySetter
    public MissionBuilder addExtraField(String key, Object value) {
        this.extraFields.put(key, value);
        return this;
    }

    public Mission build() {
        if (tempSorcererName != null) commitSorcerer();
        if (tempTechniqueName != null) commitTechnique();

        Mission mission = new Mission();
        mission.setMissionId(this.missionId);
        mission.setDate(this.date);
        mission.setLocation(this.location);
        mission.setOutcome(this.outcome);
        mission.setDamageCost(this.damageCost);
        mission.setComment(this.comment);
        mission.setCurse(this.curse);
        mission.setSorcerers(new ArrayList<>(this.sorcerers));
        mission.setTechniques(new ArrayList<>(this.techniques));
        if (mission.getExtraFields() == null) {
            mission.setExtraFields(new HashMap<>());
        }
        mission.getExtraFields().putAll(this.extraFields);
        return mission;
    }
}