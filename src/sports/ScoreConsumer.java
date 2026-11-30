package sports;

public class ScoreConsumer extends Thread {
    private Tournament tournament;
    private ScoreBuffer buffer;

    public ScoreConsumer(Tournament tournament, ScoreBuffer buffer) {
        super("Consumer");
        this.tournament = tournament;
        this.buffer = buffer;
    }

    public void run() {
        try {
            ScoreBuffer.Result result = buffer.take();
            while (result != null) {
                tournament.recordResult(result.match, result.scoreA, result.scoreB);
                System.out.println("   -> Points table updated: " + result.match);
                result = buffer.take();
            }
            System.out.println("All results saved.");
        } catch (InterruptedException e) {
            System.out.println("[Consumer] Interrupted.");
        }
    }
}
