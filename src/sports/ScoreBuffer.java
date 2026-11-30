package sports;

public class ScoreBuffer {

    public static class Result {
        public Match match;
        public int scoreA, scoreB;

        public Result(Match match, int scoreA, int scoreB) {
            this.match = match;
            this.scoreA = scoreA;
            this.scoreB = scoreB;
        }
    }

    private Result slot = null;      
    private boolean finished = false;

    public synchronized void put(Result r) throws InterruptedException {
        while (slot != null) {
            wait();
        }
        slot = r;
        notifyAll();
    }

    public synchronized Result take() throws InterruptedException {
        while (slot == null && !finished) {
            wait();
        }
        Result r = slot;
        slot = null;
        notifyAll();
        return r;
    }

    public synchronized void finish() {
        finished = true;
        notifyAll();
    }
}
