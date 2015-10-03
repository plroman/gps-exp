package applicationLayer;

public class DataType {
    private Object value;

    public DataType(Object initialState) {
        this.value = initialState;
    }

    // T: S x U -> S
    public static Object transition(Object state, Update update) {
        return update.getNewValue();
    }

    // G: S x Qi -> Qo
    public static Object generation(Object state, Query input) {
        return state;
    }

    public Object getValue() {
        return value;
    }

}
