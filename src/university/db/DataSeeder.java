package university.db;

import university.enums.*;
import university.models.courses.Course;
import university.models.courses.Mark;
import university.models.research.ResearchPaper;
import university.models.research.ResearchProject;
import university.models.users.*;
import university.patterns.decorator.UserFactory;
import university.patterns.singleton.Database;
import university.services.*;
import java.time.LocalDate;

public class DataSeeder {

    private DataSeeder() {}

    public static void seed() {
        Database db = Database.getInstance();
        CourseService cs = CourseService.getInstance();
        NotificationService ns = NotificationService.getInstance();

        Admin admin = UserFactory.createAdmin("Aibek", "Seitkali",
                "admin123", Language.EN, 350000, "Administration");
        db.addUser(admin);

        TechSupportSpecialist tech = UserFactory.createTechSupport("Nurzhan", "Bekov",
                "tech123", Language.RU, 200000, "IT");
        db.addUser(tech);

        Teacher t1 = UserFactory.createTeacher("Pakizar", "Shamoi",
                "teach123", Language.EN, 400000, "CS", TeacherPosition.PROFESSOR);
        Teacher t2 = UserFactory.createTeacher("Aslan", "Nurmagambetov",
                "teach456", Language.KZ, 320000, "CS", TeacherPosition.SENIOR_LECTOR);
        Teacher t3 = UserFactory.createTeacher("Irina", "Volkova",
                "teach789", Language.RU, 300000, "Math", TeacherPosition.LECTOR);
        db.addUser(t1);
        db.addUser(t2);
        db.addUser(t3);

        ResearchPaper rp1 = new ResearchPaper("Deep Learning Survey", "Nature AI", 12,
                LocalDate.of(2022, 3, 10), "10.1234/dl");
        rp1.addAuthor(t1);
        rp1.setCitations(15);

        ResearchPaper rp2 = new ResearchPaper("Transformer Architectures", "IEEE", 8,
                LocalDate.of(2023, 1, 20), "10.5678/tf");
        rp2.addAuthor(t1);
        rp2.setCitations(9);

        ResearchPaper rp3 = new ResearchPaper("Federated Learning", "ACM", 10,
                LocalDate.of(2023, 6, 5), "10.9999/fl");
        rp3.addAuthor(t1);
        rp3.setCitations(5);

        t1.addPaper(rp1);
        t1.addPaper(rp2);
        t1.addPaper(rp3);
        db.addPaper(rp1);
        db.addPaper(rp2);
        db.addPaper(rp3);

        Manager mgr = UserFactory.createManager("Zarina", "Akhmetova",
                "mgr123", Language.EN, 380000, "Registrar", ManagerType.OR);
        db.addUser(mgr);

        Student s1 = UserFactory.createStudent("Amir", "Seilov", "pass1", Language.EN, 2, "CS");
        Student s2 = UserFactory.createStudent("Aigerim", "Nurova", "pass2", Language.KZ, 2, "CS");
        Student s3 = UserFactory.createStudent("Dmitri", "Petrov", "pass3", Language.RU, 3, "Math");
        db.addUser(s1);
        db.addUser(s2);
        db.addUser(s3);

        GraduateStudent gs1 = UserFactory.createGraduateStudent("Aliya", "Bekova",
                "grad123", Language.EN, 1, "CS", DegreeType.MASTER);
        db.addUser(gs1);
        ResearchService.getInstance().assignSupervisor(gs1, t1);
        gs1.setThesisTopic("Deep Reinforcement Learning for Adaptive Education");

        Course oop = new Course("Object-Oriented Programming", "CS101", 5,
                CourseType.MAJOR, 30, 2, "CS");
        Course algo = new Course("Algorithms & Data Structures", "CS201", 5,
                CourseType.MAJOR, 30, 2, "CS");
        Course calculus = new Course("Calculus", "MATH101", 4,
                CourseType.MINOR, 40, 3, "Math");

        oop.setLectureTeacher(t1);
        oop.setPracticeTeacher(t2);
        oop.addTeacher(t1);
        oop.addTeacher(t2);

        algo.setLectureTeacher(t2);
        algo.addTeacher(t2);

        calculus.setLectureTeacher(t3);
        calculus.addTeacher(t3);

        cs.addCourse(oop);
        cs.addCourse(algo);
        cs.addCourse(calculus);
        cs.approveCourse(oop);
        cs.approveCourse(algo);
        cs.approveCourse(calculus);

        try {
            cs.registerStudent(s1, oop);
            cs.registerStudent(s1, algo);
            cs.registerStudent(s2, oop);
            cs.registerStudent(s3, calculus);
        } catch (Exception e) {
            System.out.println("[Seed] " + e.getMessage());
        }

        cs.putMark(t1, s1, oop, new Mark(80, 85, 90));
        cs.putMark(t1, s2, oop, new Mark(70, 75, 80));
        cs.putMark(t2, s1, algo, new Mark(65, 70, 75));
        cs.putMark(t3, s3, calculus, new Mark(55, 60, 70));

        ns.createJournal("KBTU Research Journal");
        ns.createJournal("IEEE Transactions");
        ns.subscribe(s1, "KBTU Research Journal");
        ns.subscribe(gs1, "KBTU Research Journal");
        ns.subscribe(gs1, "IEEE Transactions");
        ns.subscribe(t1, "KBTU Research Journal");

        ResearchService rs = ResearchService.getInstance();
        ResearchProject proj = new ResearchProject("AI in Education",
                "Applying ML techniques to personalize learning.");
        rs.createProject(proj);
        rs.addToProject(t1, proj);
        rs.addToProject(gs1, proj);

        rs.generateTopCitedNewsAnnouncement();

        System.out.println("\n[Seed] Demo data loaded successfully.\n");
    }
}