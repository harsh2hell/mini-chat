package com.minichat.model;

/** One of your own messages and the room it is in, for the Profile page. */
public class SentMessage {
    private final Room room;
    private final String body;
    private final long sentAt;

    public SentMessage(Room room, String body, long sentAt) {
        this.room = room;
        this.body = body;
        this.sentAt = sentAt;
    }

    public Room getRoom() { return room; }
    public String getBody() { return body; }
    public long getSentAt() { return sentAt; }
}
