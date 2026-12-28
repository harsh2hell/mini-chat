<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<c:set var="tab" value="rooms"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="color-scheme" content="light dark">
    <title>Rooms - Mini Chat</title>
    <link rel="icon" href="${base}/img/favicon.svg">
    <link rel="stylesheet" href="${base}/css/style.css?v=4">
    <script src="${base}/js/common.js?v=4" defer></script>
</head>
<body class="app page tone-5">
<main>
    <header><h1>Rooms</h1><button id="open-rooms" aria-controls="sidebar" aria-expanded="false">Menu</button></header>
    <section>
        <ul class="cards">
            <c:forEach var="room" items="${summaries}">
                <li class="card reveal tone-${room.id % 6}">
                    <h2><a href="${base}/chat?room=${room.id}"><c:out value="${room.name}"/></a></h2>
                    <c:choose>
                        <c:when test="${room.messages == 0}"><p>Nobody has written here yet</p></c:when>
                        <c:otherwise>
                            <p>${room.messages} ${room.messages == 1 ? 'message' : 'messages'} from ${room.people} ${room.people == 1 ? 'person' : 'people'}</p>
                            <p>Last one <time data-time="${room.lastSentAt}"></time></p>
                        </c:otherwise>
                    </c:choose>
                </li>
            </c:forEach>
        </ul>
    </section>
    <section class="split">
        <div>
            <h2>Start a new room</h2>
            <p>Name it after a subject, a project or a plan. Everyone who is signed in can join.</p>
        </div>
        <form class="sheet reveal" method="post" action="${base}/rooms">
            <c:if test="${not empty roomError}"><p class="error" role="alert"><c:out value="${roomError}"/></p></c:if>
            <label for="name">Room name</label>
            <input id="name" name="name" maxlength="30" autocomplete="off" required>
            <button>Create room</button>
        </form>
    </section>
</main>
<%@ include file="panel.jspf" %>
</body>
</html>
