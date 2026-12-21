package com.fpldata.ingestor.position;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "positions")
public class Position {

    @Id
    private Integer id;

    private String singularName;
    private String singularNameShort;
    private String pluralName;
    private String pluralNameShort;
    private int squadSelect;
    private Integer squadMinSelect;
    private Integer squadMaxSelect;
    private int squadMinPlay;
    private int squadMaxPlay;
    private boolean uiShirtSpecific;
    private int elementCount;

    public Position() {
    }

    public void setId(Integer id) { this.id = id; }
    public void setSingularName(String singularName) { this.singularName = singularName; }
    public void setSingularNameShort(String singularNameShort) { this.singularNameShort = singularNameShort; }
    public void setPluralName(String pluralName) { this.pluralName = pluralName; }
    public void setPluralNameShort(String pluralNameShort) { this.pluralNameShort = pluralNameShort; }
    public void setSquadSelect(int squadSelect) { this.squadSelect = squadSelect; }
    public void setSquadMinSelect(Integer squadMinSelect) { this.squadMinSelect = squadMinSelect; }
    public void setSquadMaxSelect(Integer squadMaxSelect) { this.squadMaxSelect = squadMaxSelect; }
    public void setSquadMinPlay(int squadMinPlay) { this.squadMinPlay = squadMinPlay; }
    public void setSquadMaxPlay(int squadMaxPlay) { this.squadMaxPlay = squadMaxPlay; }
    public void setUiShirtSpecific(boolean uiShirtSpecific) { this.uiShirtSpecific = uiShirtSpecific; }
    public void setElementCount(int elementCount) { this.elementCount = elementCount; }

    public Integer getId() {
        return id;
    }

    public String getSingularName() {
        return singularName;
    }

    public String getPluralName() {
        return pluralName;
    }

    public String getSingularNameShort() {
        return singularNameShort;
    }

    public int getSquadSelect() {
        return squadSelect;
    }

    public String getPluralNameShort() {
        return pluralNameShort;
    }

    public Integer getSquadMinSelect() {
        return squadMinSelect;
    }

    public Integer getSquadMaxSelect() {
        return squadMaxSelect;
    }

    public int getSquadMinPlay() {
        return squadMinPlay;
    }

    public int getSquadMaxPlay() {
        return squadMaxPlay;
    }

    public boolean isUiShirtSpecific() {
        return uiShirtSpecific;
    }

    public int getElementCount() {
        return elementCount;
    }
}
