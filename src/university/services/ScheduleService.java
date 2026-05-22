package university.services;

import university.enums.LessonType;
import university.models.courses.Course;
import university.models.courses.Lesson;
import university.models.users.Teacher;
import university.patterns.singleton.Logger;
import java.time.LocalDateTime;
import java.util.*;

public class ScheduleService {

    private static ScheduleService instance;
    private final Map<String, List<LocalDateTime>> roomBookings;
    private final Map<String, List<LocalDateTime>> teacherBookings;
    private final List<Lesson> schedule;
    private static final Map<String, String> ROOMS;

    static {
        ROOMS = new LinkedHashMap<>();
        ROOMS.put("LH-101", "LECTURE_HALL");
        ROOMS.put("LH-102", "LECTURE_HALL");
        ROOMS.put("LAB-201", "LAB");
        ROOMS.put("LAB-202", "LAB");
        ROOMS.put("SEM-301", "SEMINAR");
        ROOMS.put("SEM-302", "SEMINAR");
    }

    private ScheduleService() {
        this.roomBookings = new HashMap<>();
        this.teacherBookings = new HashMap<>();
        this.schedule = new ArrayList<>();
    }

    public static ScheduleService getInstance() {
        if (instance == null) {
            instance = new ScheduleService();
        }
        return instance;
    }

    public Lesson scheduleLesson(Course course, Teacher teacher, LessonType type, LocalDateTime slot) {
        String preferredRoomType = (type == LessonType.LECTURE) ? "LECTURE_HALL" : "LAB";

        List<LocalDateTime> teacherSlots = teacherBookings.computeIfAbsent(teacher.getId(), k -> new ArrayList<>());
        if (teacherSlots.contains(slot)) {
            Logger.getInstance().log("SYSTEM", "SCHEDULE CONFLICT: " + teacher.getFullName() + " already booked at " + slot);
            return null;
        }

        String assignedRoom = null;
        for (Map.Entry<String, String> entry : ROOMS.entrySet()) {
            if (!entry.getValue().equals(preferredRoomType)) continue;
            List<LocalDateTime> roomSlots = roomBookings.computeIfAbsent(entry.getKey(), k -> new ArrayList<>());
            if (!roomSlots.contains(slot)) {
                assignedRoom = entry.getKey();
                roomSlots.add(slot);
                break;
            }
        }

        if (assignedRoom == null) {
            Logger.getInstance().log("SYSTEM", "SCHEDULE: No free " + preferredRoomType + " at " + slot);
            return null;
        }

        teacherSlots.add(slot);
        Lesson lesson = new Lesson(
                course.getName() + " - " + type,
                type,
                slot,
                assignedRoom,
                90,
                course
        );
        course.addLesson(lesson);
        schedule.add(lesson);

        Logger.getInstance().log("SYSTEM", "SCHEDULED: " + course.getName() + " | " + type + " | " + teacher.getFullName() + " | room=" + assignedRoom + " | " + slot);
        return lesson;
    }

    public void printSchedule() {
        System.out.println("=== University Schedule ===");
        schedule.stream()
                .sorted(Comparator.comparing(Lesson::getDateTime))
                .forEach(l -> System.out.println("  " + l));
    }

    public List<Lesson> getLessonsForTeacher(Teacher teacher) {
        return schedule.stream()
                .filter(l -> l.getTeacher() != null && l.getTeacher().equals(teacher))
                .toList();
    }

    public List<Lesson> getLessonsForRoom(String room) {
        return schedule.stream()
                .filter(l -> l.getRoom().equals(room))
                .toList();
    }

    public List<Lesson> getLessonsForCourse(Course course) {
        return schedule.stream()
                .filter(l -> l.getCourse().equals(course))
                .toList();
    }

    public List<Lesson> getSchedule() {
        return Collections.unmodifiableList(schedule);
    }
}