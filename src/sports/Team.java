package sports;

import java.util.ArrayList;

public class Team implements Rankable {
    private String name;
    private ArrayList<Player> players = new ArrayList<>();
    private int played, won, drawn, lost, goalsFor, goalsAgainst;

    public Team(String name) {
        this.name = name;
    }

    public String getName() { return name; }
    public ArrayList<Player> getPlayers() { return players; }
    public int getPlayed() { return played; }
    public int getWon() { return won; }
    public int getDrawn() { return drawn; }
    public int getLost() { return lost; }
    public void addPlayer(Player p) {
        players.add(p);
    }

    public int getGoalsFor() { return goalsFor; }
    public int getGoalsAgainst() { return goalsAgainst; }
    
    public void restoreStats(int played, int won, int drawn, int lost, int goalsFor, int goalsAgainst) {
        this.played = played;
        this.won = won;
        this.drawn = drawn;
        this.lost = lost;
        this.goalsFor = goalsFor;
        this.goalsAgainst = goalsAgainst;
    }

    public int getGoalDiff() { return goalsFor - goalsAgainst; }

    public int getPoints() { return won * 3 + drawn; }

    public synchronized void updateStats(int scored, int conceded) {
        played++;
        goalsFor = goalsFor + scored;
        goalsAgainst = goalsAgainst + conceded;
        if (scored > conceded) {
            won++;
        } else if (scored == conceded) {
            drawn++;
        } else {
            lost++;
        }
    }

    public String toString() { return name; }
}
