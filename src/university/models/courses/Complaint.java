package university.models.courses;

import university.enums.RequestStatus;
import university.enums.UrgencyLevel;
import university.models.users.Student;
import university.models.users.Teacher;
import java.time.LocalDateTime;

public class Complaint {
    private static int idCounter = 1;
    private final String id;
    private final Student complainant;
    private final Teacher targetTeacher;
    private String description;
    private UrgencyLevel urgencyLevel;
    private RequestStatus status;
    private final LocalDateTime createdAt;
    private String resolution;

    public Complaint(Student complainant, Teacher targetTeacher, String description, UrgencyLevel urgencyLevel) {
        this.id = "CMP-" + String.format("%04d", idCounter++);
        this.complainant = complainant;
        this.targetTeacher = targetTeacher;
        this.description = description;
        this.urgencyLevel = urgencyLevel;
        this.status = RequestStatus.NEW;
        this.createdAt = LocalDateTime.now();
    }

    public void resolve(String resolution) { this.resolution = resolution; this.status = RequestStatus.DONE; }
    public void reject(String reason) { this.resolution = reason; this.status = RequestStatus.REJECTED; }
    public String getId() { return id; }
    public Student getComplainant() { return complainant; }
    public Teacher getTargetTeacher() { return targetTeacher; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public UrgencyLevel getUrgencyLevel() { return urgencyLevel; }
    public void setUrgencyLevel(UrgencyLevel urgencyLevel) { this.urgencyLevel = urgencyLevel; }
    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getResolution() { return resolution; }
    @Override
    public String toString() {
        return String.format("[%s][%s] Complaint from %s about %s | Status: %s",
                id, urgencyLevel, complainant.getFullName(), targetTeacher.getFullName(), status);
    }
}