<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<c:set var="tab" value="how"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="color-scheme" content="light dark">
    <title>How it works - Mini Chat</title>
    <link rel="icon" href="${base}/img/favicon.svg">
    <link rel="stylesheet" href="${base}/css/style.css?v=4">
    <script src="${base}/js/common.js?v=4" defer></script>
</head>
<body class="site">
<section class="band hero short tone-0">
    <%@ include file="top.jspf" %>
    <h1>What happens when you press Send</h1>
    <p>Follow one message through the Java code, told by the parts that handle it.</p>
</section>
<main>
    <section class="band tone-1">
        <h2>One message, start to finish</h2>
        <ol class="story">
        <li class="group reveal "><span class="avatar tone-1" aria-hidden="true">J</span><div class="bubbles"><p class="about"><strong>chat.js</strong></p><p class="bubble">Asha wrote “Hi” in room 1. I'm posting it to /messages.</p></div></li>
        <li class="group reveal mine"><span class="avatar tone-3" aria-hidden="true">F</span><div class="bubbles"><p class="about"><strong>AuthFilter</strong></p><p class="bubble">Stop there. Is anyone signed in on this session? Yes, Asha is. Go ahead.</p></div></li>
        <li class="group reveal "><span class="avatar tone-5" aria-hidden="true">S</span><div class="bubbles"><p class="about"><strong>MessagesServlet</strong></p><p class="bubble">My doPost has it. It isn't empty, it's under 1,000 characters and the room exists.</p></div></li>
        <li class="group reveal mine"><span class="avatar tone-4" aria-hidden="true">D</span><div class="bubbles"><p class="about"><strong>MessageDao</strong></p><p class="bubble">I'll save it with a prepared statement, so the text can't change the SQL.</p></div></li>
        <li class="group reveal "><span class="avatar tone-0" aria-hidden="true">M</span><div class="bubbles"><p class="about"><strong>MySQL database</strong></p><p class="bubble">Saved in the messages table. It's number 42.</p></div></li>
        <li class="group reveal mine"><span class="avatar tone-2" aria-hidden="true">J</span><div class="bubbles"><p class="about"><strong>chat.js on Ravi's laptop</strong></p><p class="bubble">Anything after number 41? I ask every 1.5 seconds.</p></div></li>
        <li class="group reveal "><span class="avatar tone-5" aria-hidden="true">S</span><div class="bubbles"><p class="about"><strong>MessagesServlet</strong></p><p class="bubble">One new message. My doGet is sending it to you as JSON.</p></div></li>
        </ol>
    </section>
    <section class="band tone-3">
        <h2>Three kinds of code</h2>
        <ul class="cards">
            <li class="card reveal tone-1"><h3>Model</h3><p>Plain Java classes such as Room and Message, and the DAO classes that read and save them with JDBC.</p></li>
            <li class="card reveal tone-4"><h3>View</h3><p>JSP pages build the HTML. One CSS file holds the colours, bubbles and movement.</p></li>
            <li class="card reveal tone-5"><h3>Controller</h3><p>Servlets take each request, ask a DAO for data and choose which page to show.</p></li>
        </ul>
    </section>
    <section class="band tone-2">
        <h2>How it stays safe</h2>
        <ul class="cards">
            <li class="card reveal tone-3"><h3>Passwords</h3><p>Only a salted PBKDF2 hash is stored, never the password itself.</p></li>
            <li class="card reveal tone-1"><h3>Messages</h3><p>Text is always shown as text, so nobody can slip HTML or a script into a room.</p></li>
            <li class="card reveal tone-0"><h3>Pages</h3><p>A filter checks the session before every private page and sends visitors to sign in.</p></li>
        </ul>
    </section>
    <%@ include file="join.jspf" %>
</main>
</body>
</html>
