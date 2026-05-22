package university.models.courses;

import university.enums.LessonType;
import university.models.users.Teacher;
import java.io.Serializable;
import java.time.LocalDateTime;

public class Lesson implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String id;
    private String topic;
    private LessonType lessonType;
    private LocalDateTime dateTime;
    private String room;
    private int durationMinutes;
    private Course course;

    public Lesson(String topic, LessonType lessonType, LocalDateTime dateTime, String room, int durationMinutes, Course course) {
        this.id = "LES-" + System.nanoTime();
        this.topic = topic;
        this.lessonType = lessonType;
        this.dateTime = dateTime;
        this.room = room;
        this.durationMinutes = durationMinutes;
        this.course = course;
    }

    public Teacher getTeacher() { return lessonType == LessonType.LECTURE ? course.getLectureTeacher() : course.getPracticeTeacher(); }
    public String getId() { return id; }
    public String getTopic() { return topic; }
    public LessonType getLessonType() { return lessonType; }
    public LocalDateTime getDateTime() { return dateTime; }
    public String getRoom() { return room; }
    public int getDurationMinutes() { return durationMinutes; }
    public Course getCourse() { return course; }
    @Override
    public String toString() {
        return String.format("[%s] %s | %s | Room: %s | %s", lessonType, topic, dateTime, room, course.getName());
    }
}