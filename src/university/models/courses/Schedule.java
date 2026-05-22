package university.models.courses;

import university.models.users.Teacher;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Schedule {
    private final String semester;
    private final int year;
    private final List<Lesson> lessons;

    public Schedule(String semester, int year) {
        this.semester = semester;
        this.year = year;
        this.lessons = new ArrayList<>();
    }

    public boolean addLesson(Lesson lesson) {
        if (hasRoomConflict(lesson) || hasTeacherConflict(lesson)) return false;
        lessons.add(lesson);
        return true;
    }

    private boolean hasRoomConflict(Lesson newLesson) {
        return lessons.stream().anyMatch(existing -> 
            existing.getRoom().equals(newLesson.getRoom()) && 
            overlaps(existing, newLesson)
        );
    }

    private boolean hasTeacherConflict(Lesson newLesson) {
        Teacher incomingTeacher = getTeacherFromLesson(newLesson);
        if (incomingTeacher == null) return false;
        return lessons.stream().anyMatch(existing -> {
            Teacher existingTeacher = getTeacherFromLesson(existing);
            return incomingTeacher.equals(existingTeacher) && overlaps(existing, newLesson);
        });
    }

    private Teacher getTeacherFromLesson(Lesson lesson) {
        if (lesson.getLessonType() == university.enums.LessonType.LECTURE) {
            return lesson.getCourse().getLectureTeacher();
        } else {
            return lesson.getCourse().getPracticeTeacher();
        }
    }

    private boolean overlaps(Lesson a, Lesson b) {
        LocalDateTime aStart = a.getDateTime();
        LocalDateTime aEnd = aStart.plusMinutes(90);
        LocalDateTime bStart = b.getDateTime();
        LocalDateTime bEnd = bStart.plusMinutes(90);
        return aStart.isBefore(bEnd) && bStart.isBefore(aEnd);
    }

    public List<Lesson> getLessonsForCourse(Course course) {
        return lessons.stream()
            .filter(l -> l.getCourse().equals(course))
            .collect(Collectors.toList());
    }

    public List<Lesson> getLessonsForRoom(String room) {
        return lessons.stream()
            .filter(l -> l.getRoom().equals(room))
            .collect(Collectors.toList());
    }

    public List<Lesson> getLessonsForTeacher(Teacher teacher) {
        return lessons.stream()
            .filter(l -> teacher.equals(getTeacherFromLesson(l)))
            .collect(Collectors.toList());
    }

    public String print() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== SCHEDULE: ").append(semester).append(" ").append(year).append(" ===\n");
        lessons.stream()
            .sorted((a, b) -> a.getDateTime().compareTo(b.getDateTime()))
            .forEach(l -> sb.append(l).append("\n"));
        return sb.toString();
    }

    public String getSemester() { return semester; }
    public int getYear() { return year; }
    public List<Lesson> getLessons() { return List.copyOf(lessons); }
}