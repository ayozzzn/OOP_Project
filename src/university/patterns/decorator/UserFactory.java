package university.patterns.decorator;

import university.enums.*;
import university.models.users.*;

public class UserFactory {

    private static int counter = 1;

    private static String nextId(String prefix) {
        return prefix + "-" + String.format("%04d", counter++);
    }

    public static Student createStudent(String firstName, String lastName,
                                        String password, Language language,
                                        int year, String major) {
        return new Student(nextId("STU"), firstName, lastName, password, language, year, major);
    }

    public static GraduateStudent createGraduateStudent(String firstName, String lastName,
                                                         String password, Language language,
                                                         int year, String major,
                                                         DegreeType degree) {
        return new GraduateStudent(nextId("GRAD"), firstName, lastName, password, language, year, major, degree);
    }

    public static Teacher createTeacher(String firstName, String lastName,
                                         String password, Language language,
                                         double salary, String department,
                                         TeacherPosition position) {
        return new Teacher(nextId("TCH"), firstName, lastName, password, language, salary, department, position);
    }

    public static Manager createManager(String firstName, String lastName,
                                         String password, Language language,
                                         double salary, String department,
                                         ManagerType managerType) {
        return new Manager(nextId("MGR"), firstName, lastName, password, language, salary, department, managerType);
    }

    public static Admin createAdmin(String firstName, String lastName,
                                    String password, Language language,
                                    double salary, String department) {
        return new Admin(nextId("ADM"), firstName, lastName, password, language, salary, department);
    }

    public static TechSupportSpecialist createTechSupport(String firstName, String lastName,
                                                           String password, Language language,
                                                           double salary, String department) {
        return new TechSupportSpecialist(nextId("TECH"), firstName, lastName, password, language, salary, department);
    }
}