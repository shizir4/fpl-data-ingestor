package com.fpldata.ingestor.chip;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "chips")
public class Chip {

    @Id
    private Integer id;

    private String name;
    private String chipType;
    private Integer number;
    private int startEvent;
    private int stopEvent;

    public Chip() {
    }

    public void setId(Integer id) { this.id = id; }

    public void setName(String name) { this.name = name; }
    public void setChipType(String chipType) { this.chipType = chipType; }
    public void setNumber(Integer number) { this.number = number; }
    public void setStartEvent(int startEvent) { this.startEvent = startEvent; }
    public void setStopEvent(int stopEvent) { this.stopEvent = stopEvent; }
}
