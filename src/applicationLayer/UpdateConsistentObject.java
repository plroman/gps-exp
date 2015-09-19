package applicationLayer;

public interface UpdateConsistentObject {
    void update(Update update);
    DataType query(Query input);
    void onReceive(Object message);
}
