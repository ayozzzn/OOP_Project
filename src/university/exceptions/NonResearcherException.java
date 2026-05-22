package university.exceptions;

public class NonResearcherException extends Exception {
    private static final long serialVersionUID = 1L;
    
    public NonResearcherException(String name) {
        super("'" + name + "' is not a Researcher and cannot join a ResearchProject.");
    }
}