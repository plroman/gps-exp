package applicationLayer;

public class Common {

    public static DataType transition(DataType state, Update update) {
        return update.getNewValue();
    }
    
    public static DataType generation(DataType state, Query input) {
        return state;
    }
    

}
