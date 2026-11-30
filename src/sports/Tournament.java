package sports;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;

public class Tournament {
    public static final String SINGLE = "Single round-robin";
    public static final String DOUBLE = "Double round-robin";

    private String name;
    private String format = SINGLE;
    private ArrayList<Team> teams = new ArrayList<>();
    private ArrayList<Match> matches = new ArrayList<>();
    private HashMap<String, Team> teamMap = new HashMap<>();  

    public Tournament(String name) {
        this.name = name;
    }

    public String getName() { return name; }
    public String getFormat() { return format; }
    public ArrayList<Team> getTeams() { return teams; }
    public ArrayList<Match> getMatches() { return matches; }

    public void setFormat(String format) {
        if (!matches.isEmpty()) {
            throw new IllegalStateException("Fixtures are already generated. Cannot change the format now.");
        }
        if (DOUBLE.equals(format)) {
            this.format = DOUBLE;
        } else {
            this.format = SINGLE;
        }
    }

    private String key(String teamName) {
        return teamName.trim().toLowerCase();
    }

    public void addTeam(String teamName) throws DuplicateTeamException {
        if (!matches.isEmpty()) {
            throw new IllegalStateException("Fixtures are already generated. Cannot add teams now.");
        }
        String cleanName = teamName.trim();
        if (cleanName.isEmpty()) {
            throw new IllegalArgumentException("Team name cannot be empty.");
        }
        if (teamMap.containsKey(key(cleanName))) {
            throw new DuplicateTeamException("Team '" + teamName + "' is already registered.");
        }
        restoreTeam(new Team(cleanName));
    }

    public void restoreTeam(Team team) {
        teams.add(team);
        teamMap.put(key(team.getName()), team);
    }

    public boolean removeTeam(String teamName) {
        if (!matches.isEmpty()) {
            throw new IllegalStateException("Fixtures are already generated. Cannot remove teams now.");
        }
        Team team = findTeam(teamName);
        if (team == null) {
            return false;
        }
        teams.remove(team);
        teamMap.remove(key(teamName));
        return true;
    }

    public Team findTeam(String teamName) {
        return teamMap.get(key(teamName));
    }

    public void generateFixtures(boolean shuffle) throws ScheduleConflictException {
        if (teams.size() < 2) {
            throw new IllegalStateException("At least 2 teams are needed.");
        }
        for (Match match : matches) {
            if (match.isPlayed()) {
                throw new IllegalStateException("Results are already recorded. Cannot generate again.");
            }
        }

        ArrayList<Team> list = new ArrayList<>(teams);
        if (shuffle) {
            Collections.shuffle(list);
        }
        if (list.size() % 2 != 0) {
            list.add(null);  }

        int total = list.size();
        matches.clear();

        for (int round = 1; round <= total - 1; round++) {
            HashSet<String> busyTeams = new HashSet<>();

            for (int i = 0; i < total / 2; i++) {
                Team teamA = list.get(i);
                Team teamB = list.get(total - 1 - i);
                if (teamA == null || teamB == null) {
                    continue;
                }
                
                if (!busyTeams.add(teamA.getName()) || !busyTeams.add(teamB.getName())) {
                    throw new ScheduleConflictException("Conflict in round " + round + ": " + teamA + " / " + teamB);
                }
                matches.add(new Match(round, teamA, teamB));
            }

            Team lastTeam = list.remove(total - 1);
            list.add(1, lastTeam);     }

        if (format.equals(DOUBLE)) {
            ArrayList<Match> firstLeg = new ArrayList<>(matches);
            for (Match match : firstLeg) {
                matches.add(new Match(match.getRound() + (total - 1), match.getTeamB(), match.getTeamA()));
            }  } }

    public void recordResult(Match match, int scoreA, int scoreB) {
        match.setResult(scoreA, scoreB);  }

    private ArrayList<Team> sortedTeams() {
        ArrayList<Team> sorted = new ArrayList<>(teams);
        Collections.sort(sorted, new RankingComparator());
        return sorted;    }

    private int playedCount() {
        int count = 0;
        for (Match m : matches) {
            if (m.isPlayed()) count++;
        }
        return count; }

    public String scheduleText() {
        StringBuilder text = new StringBuilder("=== MATCH SCHEDULE: " + name + " (" + format + ") ===\n");
        int lastRound = 0;
        for (Match match : matches) {
            if (match.getRound() != lastRound) {
                lastRound = match.getRound();
                text.append("Round ").append(lastRound).append(":\n");
            }
            text.append("   ").append(match.summary()).append("\n");
        }
        return text.toString();  }

    public String backwardText() {
        StringBuilder text = new StringBuilder("=== FIXTURES (LAST TO FIRST) ===\n");
        for (int i = matches.size() - 1; i >= 0; i--) {
            text.append(matches.get(i)).append("\n");
        }
        return text.toString();
    }

    public String completedText() {
        StringBuilder text = new StringBuilder("=== COMPLETED FIXTURES ===\n");
        int done = playedCount();
        if (done == 0) {
            text.append("No matches have been played yet.\n");
        } else {
            for (Match match : matches) {
                if (match.isPlayed()) {
                    text.append(match).append("\n");
                }
            }
        }
        text.append(done + " of " + matches.size() + " matches completed.\n");
        return text.toString();
    }

    public String rankingText() {
        StringBuilder text = new StringBuilder("=== TEAM RANKINGS ===\n");
        text.append(String.format("%-4s %-15s %3s %3s %3s %3s %4s %4s%n",
                "Rank", "Team", "P", "W", "D", "L", "GD", "Pts"));

        int rank = 1;
        for (Team team : sortedTeams()) {
            text.append(String.format("%-4d %-15s %3d %3d %3d %3d %4d %4d%n",
                    rank, team.getName(), team.getPlayed(), team.getWon(),
                    team.getDrawn(), team.getLost(), team.getGoalDiff(), team.getPoints()));
            rank++;
        }
        return text.toString();
    }

    public String resultText() {
        int played = playedCount();
        int goals = 0;
        for (Match m : matches) {
            if (m.isPlayed()) {
                goals += m.getScoreA() + m.getScoreB();
            }
        }

        StringBuilder text = new StringBuilder("=== TOURNAMENT RESULT: " + name + " (" + format + ") ===\n");
        text.append("Teams          : " + teams.size() + "\n");
        text.append("Matches played : " + played + " of " + matches.size() + "\n");
        text.append("Total goals    : " + goals + "\n");

        if (played > 0 && !teams.isEmpty()) {
            String label = (played == matches.size()) ? "Champion       : " : "Current leader : ";
            text.append(label + sortedTeams().get(0).getName() + "\n");
        }
        return text.toString();
    }
}
