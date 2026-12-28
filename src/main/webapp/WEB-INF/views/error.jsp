<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<c:set var="missing" value="${requestScope['jakarta.servlet.error.status_code'] == 404}"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="color-scheme" content="light dark">
    <title>${missing ? 'Page not found' : 'Something went wrong'} - Mini Chat</title>
    <link rel="icon" href="${base}/img/favicon.svg">
    <link rel="stylesheet" href="${base}/css/style.css?v=4">
</head>
<body class="problem">
<main>
    <h1>${missing ? 'Page not found' : 'Something went wrong'}</h1>
    <p>${missing ? 'Check the address, or go back to your rooms.' : 'The server could not finish that. Go back to your rooms and try again.'}</p>
    <a class="button" href="${base}/chat">Open Mini Chat</a>
</main>
</body>
</html>
