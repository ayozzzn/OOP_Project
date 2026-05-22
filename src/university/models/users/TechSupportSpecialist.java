package university.models.users;

import university.enums.Language;
import university.enums.RequestStatus;
import university.enums.UserRole;
import university.communication.SupportRequest;
import java.util.*;

public class TechSupportSpecialist extends Employee {
    private static final long serialVersionUID = 1L;
    private final List<SupportRequest> requests;

    public TechSupportSpecialist(String id, String firstName, String lastName, String password, Language language,
                                  double salary, String department) {
        super(id, firstName, lastName, password, language, salary, department, UserRole.TECH_SUPPORT);
        this.requests = new ArrayList<>();
    }

    public void viewNewRequests() {
        System.out.println("=== New Requests ===");
        List<SupportRequest> newOnes = requests.stream().filter(r -> r.getStatus() == RequestStatus.NEW).toList();
        if (newOnes.isEmpty()) { System.out.println("  No new requests."); return; }
        newOnes.forEach(r -> { System.out.println("  " + r); r.setStatus(RequestStatus.VIEWED); });
    }

    public void acceptRequest(SupportRequest request) {
        request.setStatus(RequestStatus.ACCEPTED);
        System.out.println("[Accepted] " + request);
    }

    public void rejectRequest(SupportRequest request, String reason) {
        request.setStatus(RequestStatus.REJECTED);
        request.setResolution(reason);
        System.out.println("[Rejected] " + request);
    }

    public void markDone(SupportRequest request) {
        request.setStatus(RequestStatus.DONE);
        System.out.println("[Done] " + request);
    }

    public void addRequest(SupportRequest request) { requests.add(request); }
    public List<SupportRequest> getRequests() { return Collections.unmodifiableList(requests); }

    @Override
    public void performDuties() {
        System.out.println("Tech Support " + getFullName() + " is resolving technical issues.");
    }

    @Override
    public String getInfo() { return String.format("TechSupport{%s, requests=%d}", getFullName(), requests.size()); }
}