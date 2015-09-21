package applicationLayer;

// Used in algo 2 (UCZero)
public class ApplicationMessage2 {
    private long[] clocks;
    private long source;
    private int sourceInt;
    private Object state;


    public ApplicationMessage2(long[] clocks, long source, Object state) {
        this.clocks = clocks;
        this.source = source;
        this.sourceInt = (int) source;
        this.state = state;
    }


    public long[] getClocks() {
        return clocks;
    }

    public long getSource() {
        return source;
    }

    public int getSourceInt() {
        return sourceInt;
    }

    public Object getState() {
        return state;
    }

}
