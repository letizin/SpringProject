<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${pageTitle}" default="아카라이브 클론"/></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<header class="site-header">
    <div class="container header-inner">
        <a href="${pageContext.request.contextPath}/" class="logo">ARCA</a>

        <div class="channel-nav">
            <button type="button" class="ch-nav-btn">채널 ▾</button>
            <ul class="ch-nav-menu">
                <c:forEach var="ch" items="${navChannels}">
                    <li>
                        <a href="${pageContext.request.contextPath}/b/${ch.code}"
                           class="${channel.code == ch.code ? 'cur' : ''}">${ch.name}</a>
                    </li>
                </c:forEach>
            </ul>
        </div>

        <form class="top-search" method="get"
              action="${pageContext.request.contextPath}/channels">
            <input type="text" name="q" placeholder="채널 검색" value="${param.q}">
            <button type="submit">🔍</button>
        </form>
        <nav class="top-nav">
            <sec:authorize access="isAuthenticated()">
                <a class="me" href="${pageContext.request.contextPath}/users/<sec:authentication property='principal.id'/>"
                   title="내가 쓴 글 보기"><sec:authentication property="principal.nickname"/> 님</a>
                <sec:authorize access="hasRole('ADMIN')">
                    <a class="admin-link" href="${pageContext.request.contextPath}/admin">관리자</a>
                </sec:authorize>
                <a href="${pageContext.request.contextPath}/face/setup">얼굴등록</a>
                <form method="post" action="${pageContext.request.contextPath}/logout" style="display:inline">
                    <button class="link-btn" type="submit">로그아웃</button>
                </form>
            </sec:authorize>
            <sec:authorize access="!isAuthenticated()">
                <a href="${pageContext.request.contextPath}/login">로그인</a>
                <a href="${pageContext.request.contextPath}/signup">회원가입</a>
            </sec:authorize>
        </nav>
    </div>
</header>
<main class="container">
