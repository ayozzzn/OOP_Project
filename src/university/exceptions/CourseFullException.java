package university.exceptions;

public class CourseFullException extends Exception {
    private static final long serialVersionUID = 1L;
    
    public CourseFullException(String courseName) {
        super("Course '" + courseName + "' has reached maximum capacity.");
    }
}