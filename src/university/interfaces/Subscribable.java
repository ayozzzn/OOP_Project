package university.interfaces;

import university.patterns.observer.NewsPublisher;

public interface Subscribable {
    void subscribe(NewsPublisher journal);
    void unsubscribe(NewsPublisher journal);
}