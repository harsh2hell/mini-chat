<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<c:set var="tab" value="chat"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="color-scheme" content="light dark">
    <title><c:out value="${current.name}"/> - Mini Chat</title>
    <link rel="icon" href="${base}/img/favicon.svg">
    <link rel="stylesheet" href="${base}/css/style.css?v=4">
</head>
<%-- The tone class gives each room its own colour. --%>
<body class="app chat tone-${current.id % 6}" data-base="${base}" data-room="${current.id}" data-me="<c:out value='${user.username}'/>">
<main>
    <header>
        <h1><c:out value="${current.name}"/></h1>
        <div id="people" role="img" hidden></div>
        <button id="open-rooms" aria-controls="sidebar" aria-expanded="false">Rooms<span id="total-unread" class="badge" hidden></span></button>
    </header>
    <div id="messages" role="log" aria-label="Messages" tabindex="0">
        <div id="empty" class="scene-bubbles" hidden>
            <p>It's quiet in here.</p>
            <p class="reply">Say hello!</p>
        </div>
        <div id="list"></div>
    </div>
    <div class="dock">
        <button id="jump" type="button" hidden></button>
        <p id="status" class="error" role="status" hidden></p>
        <form id="composer">
            <textarea id="body" rows="1" maxlength="1000" aria-label="Message" aria-describedby="count"
                      placeholder="Write a message" autofocus></textarea>
            <button>Send</button>
        </form>
        <p id="count" hidden></p>
    </div>
</main>
<%@ include file="panel.jspf" %>
<script src="${base}/js/common.js?v=4"></script>
<script src="${base}/js/chat.js?v=4"></script>
</body>
</html>
