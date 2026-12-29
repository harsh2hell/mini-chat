# Mini Chat

A group chat web app built with Java servlets, JSP and JDBC. People create an account, join a room and send messages that appear on everyone's screen within about two seconds.

**Made by:** Harendra Pratap Singh

## Run it

You need JDK 17 or newer and MySQL 8. Set up `db.properties` first, as described under How it is built. Tomcat, the MySQL driver and the build tool are downloaded the first time, so that run needs the internet.

```bash
./gradlew run
```

On Windows, use `gradlew.bat run`. Then open http://localhost:8080 and create an account. Press Ctrl+C to stop.

To chat with yourself, open a second account in a private window.

If port 8080 is in use, choose another: `PORT=9090 ./gradlew run`.

### Chat from other devices

Phones and laptops on the same Wi-Fi can join. When the app starts, it prints an address such as `http://192.168.1.5:8080`. Open that address on the other device and create an account.

If it doesn't open, allow Java in the computer's firewall. Some college networks stop devices from reaching each other; a phone hotspot usually works instead.

Anyone on the same network can open the app while it runs, and messages travel over plain HTTP, so don't reuse a real password. To accept only this computer, run `HOST=127.0.0.1 ./gradlew run`.

## Features

- Create an account, sign in, sign out and change your password
- See every room and how busy it is, everyone with an account, and your own latest messages
- Create chat rooms, open to everyone who is signed in
- Send messages and receive new ones without reloading the page
- See unread counts for other rooms, and rooms other people create, within a few seconds
- Each room has its own colours, and each person has a coloured initial
- Bubbles pop in as messages arrive, and pages animate from one to the next (Chrome, Edge and Safari; other browsers just change page)
- Works on phones, and follows the device's light or dark mode
- Accounts, rooms and messages are still there after a restart

## How it is built

| Part | Files | Job |
| --- | --- | --- |
| Pages | `src/main/webapp` | JSP pages, CSS and three small JavaScript files |
| Servlets | `web/` | Handle each request |
| Filter | `web/AuthFilter.java` | Sends people who are not signed in to the login page |
| Listener | `web/AppListener.java` | Reads `db.properties` and connects to the database |
| DAO classes | `dao/` | All the SQL, using JDBC prepared statements |
| Model classes | `model/` | The data the pages show, such as User, Room and Message |

| URL | Method | Servlet | What it does |
| --- | --- | --- | --- |
| `/home`, `/how-it-works` | GET | `PageServlet` | Shows the pages anyone can open |
| `/register` | GET, POST | `RegisterServlet` | Shows the form, creates an account |
| `/login` | GET, POST | `LoginServlet` | Shows the form, starts a session |
| `/logout` | POST | `LogoutServlet` | Ends the session |
| `/chat` | GET | `ChatServlet` | Shows the chat page |
| `/rooms` | GET, POST | `RoomServlet` | Lists the rooms, creates a room |
| `/people` | GET | `PeopleServlet` | Lists everyone with an account |
| `/profile` | GET, POST | `ProfileServlet` | Shows your profile, changes your password |
| `/messages` | GET, POST | `MessagesServlet` | Returns new messages as JSON, saves a message |

The database is MySQL. Start your MySQL server, copy `db.example.properties` to `db.properties` and type your MySQL password in it. The app creates the `minichat` database and its three tables: `users`, `rooms` and `messages`.

## Other commands

| Command | What it does |
| --- | --- |
| `./gradlew test` | Runs the tests |
| `./gradlew war` | Builds `build/libs/mini-chat-1.0.war` for Tomcat 10.1 |
