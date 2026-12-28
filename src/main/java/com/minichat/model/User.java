package com.minichat.model;

import java.io.Serializable;

/** The signed-in person. Kept in the HTTP session, so it never holds the password. */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private final long id;
    private final String username;

    public User(long id, String username) {
        this.id = id;
        this.username = username;
    }

    public long getId() { return id; }
    public String getUsername() { return username; }
}
