package com.fpldata.ingestor.gameweek;

import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "gameweeks")
public class Gameweek {

    @Id
    private Integer id;

    private String name;
    private OffsetDateTime deadlineTime;
    private OffsetDateTime releaseTime;
    private Long deadlineTimeEpoch;
    private Integer deadlineTimeGameOffset;
    private Integer averageEntryScore;
    private Integer highestScore;
    private Integer highestScoringEntry;
    private Integer rankedCount;
    private Long transfersMade;
    private boolean finished;
    private boolean dataChecked;
    private boolean released;
    private boolean canEnter;
    private boolean canManage;
    private boolean cupLeaguesCreated;
    private boolean h2hKoMatchesCreated;

    @Column(name = "is_current")
    private boolean current;

    @Column(name = "is_next")
    private boolean next;

    @Column(name = "is_previous")
    private boolean previous;

    private Integer mostSelected;
    private Integer mostTransferredIn;
    private Integer mostCaptained;
    private Integer mostViceCaptained;
    private Integer topElement;
    private Integer topElementPoints;

    public Gameweek() {
    }

    public void setId(Integer id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setDeadlineTime(OffsetDateTime deadlineTime) { this.deadlineTime = deadlineTime; }
    public void setReleaseTime(OffsetDateTime releaseTime) { this.releaseTime = releaseTime; }
    public void setDeadlineTimeEpoch(Long deadlineTimeEpoch) { this.deadlineTimeEpoch = deadlineTimeEpoch; }
    public void setDeadlineTimeGameOffset(Integer deadlineTimeGameOffset) { this.deadlineTimeGameOffset = deadlineTimeGameOffset; }
    public void setAverageEntryScore(Integer averageEntryScore) { this.averageEntryScore = averageEntryScore; }
    public void setHighestScore(Integer highestScore) { this.highestScore = highestScore; }
    public void setHighestScoringEntry(Integer highestScoringEntry) { this.highestScoringEntry = highestScoringEntry; }
    public void setRankedCount(Integer rankedCount) { this.rankedCount = rankedCount; }
    public void setTransfersMade(Long transfersMade) { this.transfersMade = transfersMade; }
    public void setFinished(boolean finished) { this.finished = finished; }
    public void setDataChecked(boolean dataChecked) { this.dataChecked = dataChecked; }
    public void setReleased(boolean released) { this.released = released; }
    public void setCanEnter(boolean canEnter) { this.canEnter = canEnter; }
    public void setCanManage(boolean canManage) { this.canManage = canManage; }
    public void setCupLeaguesCreated(boolean cupLeaguesCreated) { this.cupLeaguesCreated = cupLeaguesCreated; }
    public void setH2hKoMatchesCreated(boolean h2hKoMatchesCreated) { this.h2hKoMatchesCreated = h2hKoMatchesCreated; }
    public void setCurrent(boolean current) { this.current = current; }
    public void setNext(boolean next) { this.next = next; }
    public void setPrevious(boolean previous) { this.previous = previous; }
    public void setMostSelected(Integer mostSelected) { this.mostSelected = mostSelected; }
    public void setMostTransferredIn(Integer mostTransferredIn) { this.mostTransferredIn = mostTransferredIn; }
    public void setMostCaptained(Integer mostCaptained) { this.mostCaptained = mostCaptained; }
    public void setMostViceCaptained(Integer mostViceCaptained) { this.mostViceCaptained = mostViceCaptained; }
    public void setTopElement(Integer topElement) { this.topElement = topElement; }
    public void setTopElementPoints(Integer topElementPoints) { this.topElementPoints = topElementPoints; }

    public Integer getId() {
        return id;
    }
}
