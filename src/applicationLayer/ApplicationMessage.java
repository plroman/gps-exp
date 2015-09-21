package applicationLayer;

// Used in algos 1 (UCInfinity) and 2 (UCZero)
public class ApplicationMessage implements Comparable<ApplicationMessage> {
    private long clock;
    private long source;
    private int sourceInt;
    private Update update;


    public ApplicationMessage(long clock, long source, Update update) {
        this.clock = clock;
        this.source = source;
        this.sourceInt = (int) source;
        this.update = update;
    }

    // Sorted on (clock, source)
    @Override
    public int compareTo(ApplicationMessage o) {
        // First order on clock
        if (this.clock < o.clock) return -1;
        if (this.clock > o.clock) return 1;

        // Then order on source
        if (this.source < o.source) return -1;
        if (this.source > o.source) return 1;

        // TODO
        // Clocks and source are equals, this shouldn't happen
        //        System.err.println("Warning: " + this.getClass().getName()
        //                + ".compareTo(): two items are identical");
        return 0;
    }

    public long getClock() {
        return clock;
    }

    public long getSource() {
        return source;
    }

    public int getSourceInt() {
        return sourceInt;
    }

    public Update getUpdate() {
        return update;
    }

}
