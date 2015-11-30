package others;

// Avoid doing a lot of hashmap.put() when incrementing counters
public class IncrementableCounter {
    private long counter = 1;

    public void increment() {
        counter++;
    }

    public long getValue() {
        return counter;
    }

    @Override
    public String toString() {
        return Long.toString(counter);
    }

}
