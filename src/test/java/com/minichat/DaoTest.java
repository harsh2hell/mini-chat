package com.minichat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.minichat.dao.Database;
import com.minichat.dao.MessageDao;
import com.minichat.dao.RoomDao;
import com.minichat.dao.UserDao;
import com.minichat.model.Message;
import com.minichat.model.Room;
import com.minichat.model.User;
import com.minichat.util.Passwords;

/** Tests the database code against an in-memory database. */
class DaoTest {
    private final UserDao users = new UserDao();
    private final RoomDao rooms = new RoomDao();
    private final MessageDao messages = new MessageDao();

    @BeforeEach
    void open() throws Exception {
        Database.start("jdbc:h2:mem:" + System.nanoTime() + ";DB_CLOSE_DELAY=-1");
    }

    @AfterEach
    void close() {
        Database.stop();
    }

    @Test
    void passwordsAreHashed() {
        String stored = Passwords.hash("a test password");
        assertFalse(stored.contains("a test password"));
        assertTrue(Passwords.matches("a test password", stored));
        assertFalse(Passwords.matches("another password", stored));
    }

    @Test
    void loginNeedsTheRightPassword() throws Exception {
        users.create("asha", "a test password");
        assertNotNull(users.login("asha", "a test password"));
        assertNull(users.login("asha", "wrong"));
        assertNull(users.login("nobody", "a test password"));
        assertNull(users.login("' OR '1'='1", "a test password"));
    }

    @Test
    void namesMustBeUnique() throws Exception {
        assertNotNull(users.create("asha", "a test password"));
        assertNull(users.create("asha", "a test password"));
        assertNotNull(rooms.create("Java"));
        assertNull(rooms.create("Java"));
    }

    @Test
    void messagesStayInTheirRoomAndInOrder() throws Exception {
        User asha = users.create("asha", "a test password");
        Room java = rooms.create("Java");
        Room other = rooms.create("Other");
        messages.create(java.getId(), asha.getId(), "first");
        messages.create(other.getId(), asha.getId(), "elsewhere");
        messages.create(java.getId(), asha.getId(), "second");

        List<Message> all = messages.findAfter(java.getId(), 0);
        assertEquals(List.of("first", "second"), all.stream().map(Message::getBody).toList());

        List<Message> newer = messages.findAfter(java.getId(), all.get(0).getId());
        assertEquals(List.of("second"), newer.stream().map(Message::getBody).toList());
    }

    @Test
    void activityIsCounted() throws Exception {
        User asha = users.create("asha", "a test password");
        User ravi = users.create("ravi", "a test password");
        Room java = rooms.create("Java");
        messages.create(java.getId(), asha.getId(), "one");
        messages.create(java.getId(), asha.getId(), "two");
        messages.create(java.getId(), ravi.getId(), "three");

        assertEquals(0, rooms.findSummaries().get(0).getMessages()); // General is empty
        assertEquals(3, rooms.findSummaries().get(1).getMessages());
        assertEquals(2, rooms.findSummaries().get(1).getPeople());
        assertEquals("asha", users.findPeople().get(0).getUsername());
        assertEquals(2, users.findPerson(asha.getId()).getMessages());
        assertEquals("two", messages.findLatestBy(asha.getId()).get(0).getBody());
    }

    @Test
    void passwordCanBeChanged() throws Exception {
        User asha = users.create("asha", "a test password");
        users.create("ravi", "a test password");
        users.changePassword(asha.getId(), "a newer password");
        assertNull(users.login("asha", "a test password"));
        assertNotNull(users.login("asha", "a newer password"));
        assertNotNull(users.login("ravi", "a test password"));
    }
}
