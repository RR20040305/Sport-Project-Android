package ru.mirea.sport.android.model;

public class NoteRequest {
    public String content;
    public boolean pinned;

    public NoteRequest(String content, boolean pinned) {
        this.content = content;
        this.pinned = pinned;
    }
}