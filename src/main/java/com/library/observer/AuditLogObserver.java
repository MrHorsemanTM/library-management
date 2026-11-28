package com.library.observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AuditLogObserver implements LibraryObserver {
    private final List<String> logs = new ArrayList<>();

    @Override
    public void onLibraryEvent(LibraryEventType eventType, String message) {
        logs.add("[" + eventType + "] " + message);
    }

    public List<String> getLogs() {
        return Collections.unmodifiableList(logs);
    }
}