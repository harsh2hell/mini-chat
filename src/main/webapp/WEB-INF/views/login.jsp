<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="color-scheme" content="light dark">
    <title>Sign in - Mini Chat</title>
    <link rel="icon" href="${base}/img/favicon.svg">
    <link rel="stylesheet" href="${base}/css/style.css?v=4">
</head>
<body class="auth">
<%@ include file="auth-side.jspf" %>
<main>
    <div class="auth-form">
        <a class="brand" href="${base}/home"><img src="${base}/img/favicon.svg" alt="" width="28" height="28">Mini Chat</a>
        <h1>Sign in</h1>
        <c:if test="${not empty error}">
            <p class="error" role="alert"><c:out value="${error}"/></p>
        </c:if>
        <form method="post" action="${base}/login">
            <label for="username">Username</label>
            <input id="username" name="username" value="<c:out value='${param.username}'/>"
                   maxlength="20" autocomplete="username" autocapitalize="none" spellcheck="false"  required autofocus>
            <label for="password">Password</label>
            <div class="password">
                <input id="password" name="password" type="password" autocomplete="current-password" required>
                <button type="button" id="reveal" class="plain" aria-controls="password">Show</button>
            </div>
            <button class="primary">Sign in</button>
        </form>
        <p class="switch">New here? <a href="${base}/register">Create an account</a></p>
    </div>
</main>
<script src="${base}/js/auth.js?v=4"></script>
</body>
</html>
