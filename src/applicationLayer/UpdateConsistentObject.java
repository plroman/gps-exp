package applicationLayer;

public interface UpdateConsistentObject {
    void update(Update update);
    Object query(Query input);
    void onReceive(Object msg);
}
