package sports;

import java.util.Comparator;

public class RankingComparator implements Comparator<Team> {
    public int compare(Team a, Team b) {
        if (a.getPoints() != b.getPoints()) {
            return b.getPoints() - a.getPoints();
        }
        if (a.getGoalDiff() != b.getGoalDiff()) {
            return b.getGoalDiff() - a.getGoalDiff();
        }
        return a.getName().compareToIgnoreCase(b.getName());
    }
}
