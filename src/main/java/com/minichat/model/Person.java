package com.minichat.model;

/** Someone with an account and how much they have written, for the People and Profile pages. */
public class Person {
    private final String username;
    private final int messages;
    private final int rooms;
    private final long lastSentAt; // milliseconds since 1970, or 0 if they have not written

    public Person(String username, int messages, int rooms, long lastSentAt) {
        this.username = username;
        this.messages = messages;
        this.rooms = rooms;
        this.lastSentAt = lastSentAt;
    }

    public String getUsername() { return username; }
    public int getMessages() { return messages; }
    public int getRooms() { return rooms; }
    public long getLastSentAt() { return lastSentAt; }
}
