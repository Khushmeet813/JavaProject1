package sports;

public class Match {
    private int round;
    private Team teamA, teamB;
    private int scoreA, scoreB;
    private boolean played = false;

    public Match(int round, Team teamA, Team teamB) {
        this.round = round;
        this.teamA = teamA;
        this.teamB = teamB;
    }

    public int getRound() { return round; }
    public Team getTeamA() { return teamA; }
    public Team getTeamB() { return teamB; }
    public int getScoreA() { return scoreA; }
    public int getScoreB() { return scoreB; }
    public boolean isPlayed() { return played; }

    public synchronized void setResult(int scoreA, int scoreB) {
        this.scoreA = scoreA;
        this.scoreB = scoreB;
        this.played = true;
        teamA.updateStats(scoreA, scoreB);
        teamB.updateStats(scoreB, scoreA);
    }
    
    public void restoreResult(int scoreA, int scoreB) {
        this.scoreA = scoreA;
        this.scoreB = scoreB;
        this.played = true;
    }

    public String summary() {
        if (played) {
            return teamA + " vs " + teamB + "  [" + scoreA + " - " + scoreB + "]";
        }
        return teamA + " vs " + teamB + "  [Not played]";
    }

    public String toString() {
        return "Round " + round + ": " + summary();
    }
}
