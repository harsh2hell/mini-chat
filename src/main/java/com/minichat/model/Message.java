package com.minichat.model;

/** One chat message. Gson turns these fields into JSON for the browser. */
public class Message {
    private final long id;
    private final String author;
    private final String body;
    private final long sentAt; // milliseconds since 1970

    public Message(long id, String author, String body, long sentAt) {
        this.id = id;
        this.author = author;
        this.body = body;
        this.sentAt = sentAt;
    }

    public long getId() { return id; }
    public String getAuthor() { return author; }
    public String getBody() { return body; }
    public long getSentAt() { return sentAt; }
}
