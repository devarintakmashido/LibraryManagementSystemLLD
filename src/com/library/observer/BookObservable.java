package com.library.observer;

public interface BookObservable {
    void addObserver(PatronObserver observer);
    void removeObserver(PatronObserver observer);
    void notifyObservers();
}
