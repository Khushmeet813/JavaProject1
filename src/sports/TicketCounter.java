package sports;

public class TicketCounter {
    private int capacity;
    private int sold = 0;

    public TicketCounter(int capacity) {
        this.capacity = capacity;
    }

    public synchronized boolean sell() {
        if (sold >= capacity) {
            return false;          
        }
        sold++;
        return true;
    }

    public synchronized int getSold() {
        return sold;
    }

    public int getCapacity() {
        return capacity;
    }
}
