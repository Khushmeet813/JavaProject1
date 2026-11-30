package sports;

import java.util.Comparator;

public class AgeComparator implements Comparator<Player> {
    public int compare(Player a, Player b) {
        return a.getAge() - b.getAge();
    }
}
