package university.patterns.observer;

public interface Observer {
    void update(String message);
    String getObserverId();
}