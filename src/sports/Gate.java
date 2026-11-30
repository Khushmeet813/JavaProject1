package sports;

import java.util.Random;

public class Gate extends Thread {
    private TicketCounter counter;
    private int requests;
    private int soldHere = 0;
    private Random random = new Random();

    public Gate(int gateNo, TicketCounter counter, int requests) {
        super("Gate-" + gateNo);
        this.counter = counter;
        this.requests = requests;
    }

    public int getSoldHere() {
        return soldHere;
    }

    public void run() {
        try {
            for (int i = 0; i < requests; i++) {
                if (counter.sell()) {
                    soldHere++;
                }
                Thread.sleep(1 + random.nextInt(3));  
            }
        } catch (InterruptedException e) {
            System.out.println(getName() + " interrupted.");
        }
    }
}
