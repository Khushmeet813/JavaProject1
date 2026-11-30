package sports;

import java.util.ArrayList;
import java.util.Random;

public class ScoreProducer extends Thread {
    private ArrayList<Match> matches;
    private ScoreBuffer buffer;
    private Random random = new Random();

    public ScoreProducer(ArrayList<Match> matches, ScoreBuffer buffer) {
        super("Producer");
        this.matches = matches;
        this.buffer = buffer;
    }

    public void run() {
        try {
            for (Match match : matches) {
                Thread.sleep(600);

                int scoreA = random.nextInt(5);
                int scoreB = random.nextInt(5);

                System.out.println("FULL TIME: " + match.getTeamA() + " " + scoreA
                        + " - " + scoreB + " " + match.getTeamB());

                buffer.put(new ScoreBuffer.Result(match, scoreA, scoreB));
            }
        } catch (InterruptedException e) {
            System.out.println("[Producer] Interrupted.");
        } finally {
            buffer.finish();
        }
    }
}
