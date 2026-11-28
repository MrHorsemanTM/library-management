package com.library.observer;

public interface LibraryObserver {
    void onLibraryEvent(LibraryEventType eventType, String message);
}