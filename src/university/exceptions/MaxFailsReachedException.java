package university.exceptions;

public class MaxFailsReachedException extends Exception {
    private static final long serialVersionUID = 1L;
    
    public MaxFailsReachedException(String studentName, int failCount) {
        super("Student '" + studentName + "' has reached " + failCount
                + " course failures (max allowed: 3). Academic suspension required.");
    }
}