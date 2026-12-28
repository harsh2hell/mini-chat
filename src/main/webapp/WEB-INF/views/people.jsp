<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<c:set var="tab" value="people"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="color-scheme" content="light dark">
    <title>People - Mini Chat</title>
    <link rel="icon" href="${base}/img/favicon.svg">
    <link rel="stylesheet" href="${base}/css/style.css?v=4">
    <script src="${base}/js/common.js?v=4" defer></script>
</head>
<body class="app page tone-3">
<main>
    <header><h1>People</h1><button id="open-rooms" aria-controls="sidebar" aria-expanded="false">Menu</button></header>
    <section>
        <ul class="people">
            <c:forEach var="person" items="${people}">
                <li class="reveal ${person.username == user.username ? 'you' : ''}">
                    <span class="avatar" data-person="<c:out value='${person.username}'/>" aria-hidden="true"></span>
                    <div>
                        <h2><c:out value="${person.username}"/><c:if test="${person.username == user.username}"> (you)</c:if></h2>
                        <c:choose>
                            <c:when test="${person.messages == 0}"><p>Hasn't written yet</p></c:when>
                            <c:otherwise>
                                <p>${person.messages} ${person.messages == 1 ? 'message' : 'messages'} in ${person.rooms} ${person.rooms == 1 ? 'room' : 'rooms'}, last one <time data-time="${person.lastSentAt}"></time></p>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </li>
            </c:forEach>
        </ul>
    </section>
    <section>
        <h2>Bring someone in</h2>
        <p>Send them this address. On the same Wi-Fi, use the one the server prints when it starts.</p>
        <p class="address reveal" id="address"></p>
    </section>
</main>
<%@ include file="panel.jspf" %>
</body>
</html>
