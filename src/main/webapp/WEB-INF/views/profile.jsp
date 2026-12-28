<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<c:set var="tab" value="profile"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="color-scheme" content="light dark">
    <title>Profile - Mini Chat</title>
    <link rel="icon" href="${base}/img/favicon.svg">
    <link rel="stylesheet" href="${base}/css/style.css?v=4">
    <script src="${base}/js/common.js?v=4" defer></script>
</head>
<body class="app page tone-2">
<main>
    <header>
        <span class="avatar big" data-person="<c:out value='${user.username}'/>" aria-hidden="true"></span>
        <h1><c:out value="${user.username}"/></h1><button id="open-rooms" aria-controls="sidebar" aria-expanded="false">Menu</button>
    </header>
    <section>
        <div class="scene-bubbles">
            <c:choose>
                <c:when test="${person.messages == 0}">
                    <p>You haven't written anything yet.</p>
                    <p class="reply"><a href="${base}/chat">Say hello in General</a></p>
                </c:when>
                <c:otherwise>
                    <p>You've sent ${person.messages} ${person.messages == 1 ? 'message' : 'messages'}.</p>
                    <p class="reply">In ${person.rooms} ${person.rooms == 1 ? 'room' : 'different rooms'}.</p>
                </c:otherwise>
            </c:choose>
        </div>
    </section>
    <c:if test="${not empty sent}">
        <section>
            <h2>Your latest messages</h2>
            <ul class="sent">
                <c:forEach var="message" items="${sent}">
                    <li class="reveal tone-${message.room.id % 6}">
                        <p class="bubble"><c:out value="${message.body}"/></p>
                        <p class="about"><a href="${base}/chat?room=${message.room.id}"><c:out value="${message.room.name}"/></a> <time data-time="${message.sentAt}"></time></p>
                    </li>
                </c:forEach>
            </ul>
        </section>
    </c:if>
    <section class="split" id="password-section">
        <div>
            <h2>Change your password</h2>
            <p>Passwords are stored as salted hashes, so nobody can read yours from the database.</p>
        </div>
        <form class="sheet reveal" method="post" action="${base}/profile#password-section">
            <c:if test="${not empty error}"><p class="error" role="alert"><c:out value="${error}"/></p></c:if>
            <c:if test="${param.changed == 'yes' and empty error}"><p class="done" role="status">Password changed</p></c:if>
            <label for="current">Current password</label>
            <input id="current" name="current" type="password" autocomplete="current-password" required>
            <label for="password">New password</label>
            <input id="password" name="password" type="password" minlength="8" maxlength="100" autocomplete="new-password" aria-describedby="password-hint" required>
            <p class="hint" id="password-hint">At least 8 characters</p>
            <button>Change password</button>
        </form>
    </section>
</main>
<%@ include file="panel.jspf" %>
</body>
</html>
