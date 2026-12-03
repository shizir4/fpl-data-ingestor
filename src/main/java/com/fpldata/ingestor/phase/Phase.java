package com.fpldata.ingestor.phase;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "phases")
public class Phase {

    @Id
    private Integer id;
    private String name;
    private int startEvent;
    private int stopEvent;
    private Integer highestScore;

    public Phase() {
    }

    public void setId(Integer id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setStartEvent(int startEvent) { this.startEvent = startEvent; }
    public void setStopEvent(int stopEvent) { this.stopEvent = stopEvent; }
    public void setHighestScore(Integer highestScore) { this.highestScore = highestScore; }
}
