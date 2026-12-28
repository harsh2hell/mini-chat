<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<c:set var="tab" value="home"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="color-scheme" content="light dark">
    <title>Mini Chat</title>
    <link rel="icon" href="${base}/img/favicon.svg">
    <link rel="stylesheet" href="${base}/css/style.css?v=4">
    <script src="${base}/js/common.js?v=4" defer></script>
</head>
<body class="site">
<section class="band hero tone-1">
    <%@ include file="top.jspf" %>
    <div class="columns">
        <div>
            <h1>Group chat for your class</h1>
            <p>Make a room for each subject, project or plan, and talk it through together.</p>
            <c:choose>
                <c:when test="${empty sessionScope.user}">
                    <p class="actions"><a class="button light" href="${base}/register">Create an account</a> <a class="text-link" href="${base}/login">Sign in</a></p>
                </c:when>
                <c:otherwise><p class="actions"><a class="button light" href="${base}/chat">Open chat</a></p></c:otherwise>
            </c:choose>
        </div>
        <div class="scene-bubbles" aria-hidden="true">
            <p>Are we presenting today?</p>
            <p class="reply">Yes, at 11. Is the project running?</p>
            <p>It is. Come to General.</p>
        </div>
    </div>
</section>
<main>
    <section class="band tone-2">
        <div class="columns">
            <div>
                <h2>A room for every topic</h2>
                <p>Anyone can start one. Each room has its own colours, so you always know where you are.</p>
            </div>
            <ul class="sample-rooms" aria-hidden="true">
                <li class="reveal tone-1">General</li>
                <li class="reveal tone-3">Exam prep</li>
                <li class="reveal tone-4">Canteen</li>
                <li class="reveal tone-5">Java project</li>
                <li class="reveal tone-0">Weekend trip</li>
            </ul>
        </div>
    </section>
    <section class="band tone-3">
        <div class="columns flip">
            <div>
                <h2>Replies show up by themselves</h2>
                <p>New messages appear within about two seconds. There is nothing to refresh.</p>
            </div>
            <div class="scene-bubbles" aria-hidden="true">
                <p class="reveal">Who has the DAO notes?</p>
                <p class="reply reveal">Me! Sending them now.</p>
                <p class="reveal">You saved us.</p>
            </div>
        </div>
    </section>
    <section class="band tone-4">
        <div class="columns">
            <div>
                <h2>Know what you missed</h2>
                <p>A count beside each room shows how many messages are waiting for you.</p>
            </div>
            <ul class="sample-list" aria-hidden="true">
                <li class="reveal tone-1"><span class="swatch"></span>General<span class="badge">4</span></li>
                <li class="reveal tone-5"><span class="swatch"></span>Java project<span class="badge">12</span></li>
                <li class="reveal tone-3"><span class="swatch"></span>Exam prep<span class="badge">1</span></li>
            </ul>
        </div>
    </section>
    <%@ include file="join.jspf" %>
</main>
</body>
</html>
