package com.minichat.model;

/** A room with its activity, for the Rooms page. */
public class RoomSummary {
    private final long id;
    private final String name;
    private final int messages;
    private final int people;
    private final long lastSentAt; // milliseconds since 1970, or 0 if nobody has written

    public RoomSummary(long id, String name, int messages, int people, long lastSentAt) {
        this.id = id;
        this.name = name;
        this.messages = messages;
        this.people = people;
        this.lastSentAt = lastSentAt;
    }

    public long getId() { return id; }
    public String getName() { return name; }
    public int getMessages() { return messages; }
    public int getPeople() { return people; }
    public long getLastSentAt() { return lastSentAt; }
}
