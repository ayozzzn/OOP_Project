package university.utils;

import university.models.courses.Course;
import university.models.courses.Mark;
import university.models.research.ResearchPaper;
import university.models.users.Student;
import university.models.users.Teacher;
import java.util.Comparator;

public final class Comparators {

    private Comparators() {}

    public static final Comparator<Student> STUDENT_BY_GPA_DESC =
            Comparator.comparingDouble(Student::getGpa).reversed();

    public static final Comparator<Student> STUDENT_BY_NAME =
            Comparator.comparing(Student::getFullName);

    public static final Comparator<Student> STUDENT_BY_YEAR =
            Comparator.comparingInt(Student::getYearOfStudy);

    public static final Comparator<Student> STUDENT_BY_CREDITS_DESC =
            Comparator.comparingInt(Student::getTotalCredits).reversed();

    public static final Comparator<Teacher> TEACHER_BY_RATING_DESC =
            Comparator.comparingDouble(Teacher::getRating).reversed();

    public static final Comparator<Teacher> TEACHER_BY_HINDEX_DESC =
            Comparator.comparingInt(Teacher::calculateHIndex).reversed();

    public static final Comparator<Teacher> TEACHER_BY_NAME =
            Comparator.comparing(Teacher::getFullName);

    public static final Comparator<ResearchPaper> PAPER_BY_CITATIONS_DESC =
            Comparator.comparingInt(ResearchPaper::getCitations).reversed();

    public static final Comparator<ResearchPaper> PAPER_BY_DATE_DESC =
            Comparator.comparing(ResearchPaper::getPublishDate).reversed();

    public static final Comparator<ResearchPaper> PAPER_BY_PAGES_DESC =
            Comparator.comparingInt(ResearchPaper::getPages).reversed();

    public static final Comparator<ResearchPaper> PAPER_BY_TITLE =
            Comparator.comparing(p -> p.getTitle().toLowerCase());

    public static final Comparator<Course> COURSE_BY_ENROLLMENT_DESC =
            Comparator.comparingInt(c -> -c.getEnrolledStudents().size());

    public static final Comparator<Course> COURSE_BY_CREDITS_DESC =
            Comparator.comparingInt(Course::getCredits).reversed();

    public static final Comparator<Course> COURSE_BY_NAME =
            Comparator.comparing(Course::getName);

    public static final Comparator<Mark> MARK_BY_SCORE_DESC =
            Comparator.comparingDouble(Mark::getTotalScore).reversed();
}