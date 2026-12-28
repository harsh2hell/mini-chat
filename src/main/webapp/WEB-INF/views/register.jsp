<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="color-scheme" content="light dark">
    <title>Create account - Mini Chat</title>
    <link rel="icon" href="${base}/img/favicon.svg">
    <link rel="stylesheet" href="${base}/css/style.css?v=4">
</head>
<body class="auth">
<%@ include file="auth-side.jspf" %>
<main>
    <div class="auth-form">
        <a class="brand" href="${base}/home"><img src="${base}/img/favicon.svg" alt="" width="28" height="28">Mini Chat</a>
        <h1>Create account</h1>
        <c:if test="${not empty error}">
            <p class="error" role="alert"><c:out value="${error}"/></p>
        </c:if>
        <form method="post" action="${base}/register">
            <label for="username">Username</label>
            <input id="username" name="username" value="<c:out value='${param.username}'/>"
                   maxlength="20" autocomplete="username" autocapitalize="none" spellcheck="false" minlength="3" aria-describedby="username-hint" required autofocus>
            <p class="hint" id="username-hint">3 to 20 letters, numbers or underscores</p>
            <label for="password">Password</label>
            <div class="password">
                <input id="password" name="password" type="password" minlength="8" maxlength="100" autocomplete="new-password" aria-describedby="password-hint" required>
                <button type="button" id="reveal" class="plain" aria-controls="password">Show</button>
            </div>
            <p class="hint" id="password-hint">At least 8 characters</p>
            <button class="primary">Create account</button>
        </form>
        <p class="switch">Already have an account? <a href="${base}/login">Sign in</a></p>
    </div>
</main>
<script src="${base}/js/auth.js?v=4"></script>
</body>
</html>
