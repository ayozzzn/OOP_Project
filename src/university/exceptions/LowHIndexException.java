package university.exceptions;

public class LowHIndexException extends Exception {
    private static final long serialVersionUID = 1L;
    
    public LowHIndexException(int hIndex, int required) {
        super("H-index " + hIndex + " is below the required threshold of " + required + ".");
    }
}