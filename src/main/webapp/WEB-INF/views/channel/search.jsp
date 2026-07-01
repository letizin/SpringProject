<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="cp" value="${pageContext.request.contextPath}"/>
<c:set var="pageTitle" value="채널 검색"/>
<%@ include file="../common/header.jsp" %>

<section class="channel-head">
    <h1 class="channel-title">채널 검색</h1>
    <p class="channel-desc">
        <c:choose>
            <c:when test="${not empty q}">'<b>${q}</b>' 검색 결과 ${fn:length(results)}개</c:when>
            <c:otherwise>전체 채널 ${fn:length(results)}개</c:otherwise>
        </c:choose>
    </p>
</section>

<ul class="channel-results">
    <c:if test="${empty results}">
        <li class="empty-ch">검색된 채널이 없습니다.</li>
    </c:if>
    <c:forEach var="ch" items="${results}">
        <li class="channel-card">
            <a href="${cp}/b/${ch.code}">
                <div class="ch-name-row">
                    <span class="ch-title">${ch.name}</span>
                    <span class="ch-code">/${ch.code}</span>
                </div>
                <p class="ch-desc">${ch.description}</p>
            </a>
        </li>
    </c:forEach>
</ul>

<%@ include file="../common/footer.jsp" %>
