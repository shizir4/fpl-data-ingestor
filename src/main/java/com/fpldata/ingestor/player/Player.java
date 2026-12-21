package com.fpldata.ingestor.player;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "players")
public class Player {

    @Id
    private Integer id;

    private int code;
    private String firstName;
    private String secondName;
    private String webName;
    private String knownName;
    private String photo;
    private String optaCode;
    private LocalDate birthDate;
    private Integer region;
    private Integer squadNumber;
    private LocalDate teamJoinDate;
    private int teamId;
    private Integer teamCode;
    private int positionId;
    private String status;
    private String news;
    private OffsetDateTime newsAdded;
    private Integer chanceOfPlayingNextRound;
    private Integer chanceOfPlayingThisRound;
    private boolean special;
    private boolean inDreamteam;
    private boolean removed;
    private boolean canSelect;
    private boolean canTransact;
    private boolean hasTemporaryCode;
    private int nowCost;
    private int costChangeEvent;
    private int costChangeEventFall;
    private int costChangeStart;
    private int costChangeStartFall;
    private BigDecimal valueForm;
    private BigDecimal valueSeason;
    private BigDecimal selectedByPercent;
    private long transfersIn;
    private long transfersOut;
    private int transfersInEvent;
    private int transfersOutEvent;
    private int dreamteamCount;
    private int minutes;
    private int starts;
    private int goalsScored;
    private int assists;
    private int cleanSheets;
    private int goalsConceded;
    private int ownGoals;
    private int penaltiesMissed;
    private int penaltiesSaved;
    private int yellowCards;
    private int redCards;
    private int saves;
    private int bonus;
    private int bps;
    private int totalPoints;
    private int eventPoints;
    private BigDecimal influence;
    private BigDecimal creativity;
    private BigDecimal threat;
    private BigDecimal ictIndex;
    private int clearancesBlocksInterceptions;
    private int recoveries;
    private int tackles;
    private int defensiveContribution;
    private BigDecimal expectedGoals;
    private BigDecimal expectedAssists;
    private BigDecimal expectedGoalInvolvements;
    private BigDecimal expectedGoalsConceded;
    private BigDecimal form;
    private BigDecimal pointsPerGame;
    private BigDecimal epNext;
    private BigDecimal epThis;
    private Integer cornersAndIndirectFreekicksOrder;
    private String cornersAndIndirectFreekicksText;
    private Integer directFreekicksOrder;
    private String directFreekicksText;
    private Integer penaltiesOrder;
    private String penaltiesText;

    public Player() {
    }

    public void setId(Integer id) { this.id = id; }

    public void setCode(int code) { this.code = code; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setSecondName(String secondName) { this.secondName = secondName; }
    public void setWebName(String webName) { this.webName = webName; }
    public void setKnownName(String knownName) { this.knownName = knownName; }
    public void setPhoto(String photo) { this.photo = photo; }
    public void setOptaCode(String optaCode) { this.optaCode = optaCode; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
    public void setRegion(Integer region) { this.region = region; }
    public void setSquadNumber(Integer squadNumber) { this.squadNumber = squadNumber; }
    public void setTeamJoinDate(LocalDate teamJoinDate) { this.teamJoinDate = teamJoinDate; }
    public void setTeamId(int teamId) { this.teamId = teamId; }
    public void setTeamCode(Integer teamCode) { this.teamCode = teamCode; }
    public void setPositionId(int positionId) { this.positionId = positionId; }
    public void setStatus(String status) { this.status = status; }
    public void setNews(String news) { this.news = news; }
    public void setNewsAdded(OffsetDateTime newsAdded) { this.newsAdded = newsAdded; }
    public void setChanceOfPlayingNextRound(Integer chanceOfPlayingNextRound) { this.chanceOfPlayingNextRound = chanceOfPlayingNextRound; }
    public void setChanceOfPlayingThisRound(Integer chanceOfPlayingThisRound) { this.chanceOfPlayingThisRound = chanceOfPlayingThisRound; }
    public void setSpecial(boolean special) { this.special = special; }
    public void setInDreamteam(boolean inDreamteam) { this.inDreamteam = inDreamteam; }
    public void setRemoved(boolean removed) { this.removed = removed; }
    public void setCanSelect(boolean canSelect) { this.canSelect = canSelect; }
    public void setCanTransact(boolean canTransact) { this.canTransact = canTransact; }
    public void setHasTemporaryCode(boolean hasTemporaryCode) { this.hasTemporaryCode = hasTemporaryCode; }
    public void setNowCost(int nowCost) { this.nowCost = nowCost; }
    public void setCostChangeEvent(int costChangeEvent) { this.costChangeEvent = costChangeEvent; }
    public void setCostChangeEventFall(int costChangeEventFall) { this.costChangeEventFall = costChangeEventFall; }
    public void setCostChangeStart(int costChangeStart) { this.costChangeStart = costChangeStart; }
    public void setCostChangeStartFall(int costChangeStartFall) { this.costChangeStartFall = costChangeStartFall; }
    public void setValueForm(BigDecimal valueForm) { this.valueForm = valueForm; }
    public void setValueSeason(BigDecimal valueSeason) { this.valueSeason = valueSeason; }
    public void setSelectedByPercent(BigDecimal selectedByPercent) { this.selectedByPercent = selectedByPercent; }
    public void setTransfersIn(long transfersIn) { this.transfersIn = transfersIn; }
    public void setTransfersOut(long transfersOut) { this.transfersOut = transfersOut; }
    public void setTransfersInEvent(int transfersInEvent) { this.transfersInEvent = transfersInEvent; }
    public void setTransfersOutEvent(int transfersOutEvent) { this.transfersOutEvent = transfersOutEvent; }
    public void setDreamteamCount(int dreamteamCount) { this.dreamteamCount = dreamteamCount; }
    public void setMinutes(int minutes) { this.minutes = minutes; }
    public void setStarts(int starts) { this.starts = starts; }
    public void setGoalsScored(int goalsScored) { this.goalsScored = goalsScored; }
    public void setAssists(int assists) { this.assists = assists; }
    public void setCleanSheets(int cleanSheets) { this.cleanSheets = cleanSheets; }
    public void setGoalsConceded(int goalsConceded) { this.goalsConceded = goalsConceded; }
    public void setOwnGoals(int ownGoals) { this.ownGoals = ownGoals; }
    public void setPenaltiesMissed(int penaltiesMissed) { this.penaltiesMissed = penaltiesMissed; }
    public void setPenaltiesSaved(int penaltiesSaved) { this.penaltiesSaved = penaltiesSaved; }
    public void setYellowCards(int yellowCards) { this.yellowCards = yellowCards; }
    public void setRedCards(int redCards) { this.redCards = redCards; }
    public void setSaves(int saves) { this.saves = saves; }
    public void setBonus(int bonus) { this.bonus = bonus; }
    public void setBps(int bps) { this.bps = bps; }
    public void setTotalPoints(int totalPoints) { this.totalPoints = totalPoints; }
    public void setEventPoints(int eventPoints) { this.eventPoints = eventPoints; }
    public void setInfluence(BigDecimal influence) { this.influence = influence; }
    public void setCreativity(BigDecimal creativity) { this.creativity = creativity; }
    public void setThreat(BigDecimal threat) { this.threat = threat; }
    public void setIctIndex(BigDecimal ictIndex) { this.ictIndex = ictIndex; }
    public void setClearancesBlocksInterceptions(int clearancesBlocksInterceptions) { this.clearancesBlocksInterceptions = clearancesBlocksInterceptions; }
    public void setRecoveries(int recoveries) { this.recoveries = recoveries; }
    public void setTackles(int tackles) { this.tackles = tackles; }
    public void setDefensiveContribution(int defensiveContribution) { this.defensiveContribution = defensiveContribution; }
    public void setExpectedGoals(BigDecimal expectedGoals) { this.expectedGoals = expectedGoals; }
    public void setExpectedAssists(BigDecimal expectedAssists) { this.expectedAssists = expectedAssists; }
    public void setExpectedGoalInvolvements(BigDecimal expectedGoalInvolvements) { this.expectedGoalInvolvements = expectedGoalInvolvements; }
    public void setExpectedGoalsConceded(BigDecimal expectedGoalsConceded) { this.expectedGoalsConceded = expectedGoalsConceded; }
    public void setForm(BigDecimal form) { this.form = form; }
    public void setPointsPerGame(BigDecimal pointsPerGame) { this.pointsPerGame = pointsPerGame; }
    public void setEpNext(BigDecimal epNext) { this.epNext = epNext; }
    public void setEpThis(BigDecimal epThis) { this.epThis = epThis; }
    public void setCornersAndIndirectFreekicksOrder(Integer cornersAndIndirectFreekicksOrder) { this.cornersAndIndirectFreekicksOrder = cornersAndIndirectFreekicksOrder; }
    public void setCornersAndIndirectFreekicksText(String cornersAndIndirectFreekicksText) { this.cornersAndIndirectFreekicksText = cornersAndIndirectFreekicksText; }
    public void setDirectFreekicksOrder(Integer directFreekicksOrder) { this.directFreekicksOrder = directFreekicksOrder; }
    public void setDirectFreekicksText(String directFreekicksText) { this.directFreekicksText = directFreekicksText; }
    public void setPenaltiesOrder(Integer penaltiesOrder) { this.penaltiesOrder = penaltiesOrder; }
    public void setPenaltiesText(String penaltiesText) { this.penaltiesText = penaltiesText; }

    public Integer getId() { return id; }
    public int getCode() { return code; }
    public String getFirstName() { return firstName; }
    public String getSecondName() { return secondName; }
    public String getWebName() { return webName; }
    public String getKnownName() { return knownName; }
    public String getPhoto() { return photo; }
    public String getOptaCode() { return optaCode; }
    public LocalDate getBirthDate() { return birthDate; }
    public Integer getRegion() { return region; }
    public Integer getSquadNumber() { return squadNumber; }
    public LocalDate getTeamJoinDate() { return teamJoinDate; }
    public int getTeamId() { return teamId; }
    public Integer getTeamCode() { return teamCode; }
    public int getPositionId() { return positionId; }
    public String getStatus() { return status; }
    public String getNews() { return news; }
    public OffsetDateTime getNewsAdded() { return newsAdded; }
    public Integer getChanceOfPlayingNextRound() { return chanceOfPlayingNextRound; }
    public Integer getChanceOfPlayingThisRound() { return chanceOfPlayingThisRound; }
    public boolean isSpecial() { return special; }
    public boolean isInDreamteam() { return inDreamteam; }
    public boolean isRemoved() { return removed; }
    public boolean isCanSelect() { return canSelect; }
    public boolean isCanTransact() { return canTransact; }
    public boolean isHasTemporaryCode() { return hasTemporaryCode; }
    public int getNowCost() { return nowCost; }
    public int getCostChangeEvent() { return costChangeEvent; }
    public int getCostChangeEventFall() { return costChangeEventFall; }
    public int getCostChangeStart() { return costChangeStart; }
    public int getCostChangeStartFall() { return costChangeStartFall; }
    public BigDecimal getValueForm() { return valueForm; }
    public BigDecimal getValueSeason() { return valueSeason; }
    public BigDecimal getSelectedByPercent() { return selectedByPercent; }
    public long getTransfersIn() { return transfersIn; }
    public long getTransfersOut() { return transfersOut; }
    public int getTransfersInEvent() { return transfersInEvent; }
    public int getTransfersOutEvent() { return transfersOutEvent; }
    public int getDreamteamCount() { return dreamteamCount; }
    public int getMinutes() { return minutes; }
    public int getStarts() { return starts; }
    public int getGoalsScored() { return goalsScored; }
    public int getAssists() { return assists; }
    public int getCleanSheets() { return cleanSheets; }
    public int getGoalsConceded() { return goalsConceded; }
    public int getOwnGoals() { return ownGoals; }
    public int getPenaltiesMissed() { return penaltiesMissed; }
    public int getPenaltiesSaved() { return penaltiesSaved; }
    public int getYellowCards() { return yellowCards; }
    public int getRedCards() { return redCards; }
    public int getSaves() { return saves; }
    public int getBonus() { return bonus; }
    public int getBps() { return bps; }
    public int getTotalPoints() { return totalPoints; }
    public int getEventPoints() { return eventPoints; }
    public BigDecimal getInfluence() { return influence; }
    public BigDecimal getCreativity() { return creativity; }
    public BigDecimal getThreat() { return threat; }
    public BigDecimal getIctIndex() { return ictIndex; }
    public int getClearancesBlocksInterceptions() { return clearancesBlocksInterceptions; }
    public int getRecoveries() { return recoveries; }
    public int getTackles() { return tackles; }
    public int getDefensiveContribution() { return defensiveContribution; }
    public BigDecimal getExpectedGoals() { return expectedGoals; }
    public BigDecimal getExpectedAssists() { return expectedAssists; }
    public BigDecimal getExpectedGoalInvolvements() { return expectedGoalInvolvements; }
    public BigDecimal getExpectedGoalsConceded() { return expectedGoalsConceded; }
    public BigDecimal getForm() { return form; }
    public BigDecimal getPointsPerGame() { return pointsPerGame; }
    public BigDecimal getEpNext() { return epNext; }
    public BigDecimal getEpThis() { return epThis; }
    public Integer getCornersAndIndirectFreekicksOrder() { return cornersAndIndirectFreekicksOrder; }
    public String getCornersAndIndirectFreekicksText() { return cornersAndIndirectFreekicksText; }
    public Integer getDirectFreekicksOrder() { return directFreekicksOrder; }
    public String getDirectFreekicksText() { return directFreekicksText; }
    public Integer getPenaltiesOrder() { return penaltiesOrder; }
    public String getPenaltiesText() { return penaltiesText; }
}
