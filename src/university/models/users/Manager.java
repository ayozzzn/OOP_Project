package university.models.users;

import university.enums.Language;
import university.enums.ManagerType;
import university.enums.UserRole;
import university.models.courses.Course;
import java.util.*;

public class Manager extends Employee {
    private static final long serialVersionUID = 1L;

    private final ManagerType managerType;
    private final List<Course> managedCourses;

    public Manager(String id, String firstName, String lastName, String password,
                   Language language, double salary, String department, ManagerType managerType) {
        super(id, firstName, lastName, password, language, salary, department, UserRole.MANAGER);
        this.managerType = managerType;
        this.managedCourses = new ArrayList<>();
    }

    public void assignCourse(Teacher teacher, Course course) {
        course.addTeacher(teacher);
        System.out.printf("[Assign] %s assigned to course '%s'%n",
                teacher.getFullName(), course.getName());
    }

    public void approveCourse(Course course) {
        course.setApproved(true);
        if (!managedCourses.contains(course)) managedCourses.add(course);
        System.out.println("[Approved] Course '" + course.getName() + "'");
    }

    public void createAcademicReport(List<Student> students) {
        System.out.println("=== Academic Report (" + students.size() + " students) ===");
        students.stream()
                .sorted()
                .forEach(s -> System.out.printf("  %-30s GPA: %.2f  Major: %s%n",
                        s.getFullName(), s.getGpa(), s.getMajor()));
    }

    @Override
    public void performDuties() {
        System.out.println("Manager " + getFullName() + " is coordinating academic processes.");
    }

    public ManagerType getManagerType() {
        return managerType;
    }

    public List<Course> getManagedCourses() {
        return Collections.unmodifiableList(managedCourses);
    }

    @Override
    public String getInfo() {
        return String.format("Manager{%s, type=%s, dept=%s}", getFullName(), managerType, getDepartment());
    }
}