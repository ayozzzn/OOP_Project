package university.exceptions;

public class CreditLimitExceededException extends Exception {
    private static final long serialVersionUID = 1L;
    
    public CreditLimitExceededException(int current, int limit) {
        super("Credit limit exceeded: " + current + " credits registered, maximum is " + limit + ".");
    }
}