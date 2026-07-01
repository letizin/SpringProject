<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="cp" value="${pageContext.request.contextPath}"/>
<c:set var="pageTitle" value="${targetUser.nickname}님의 글"/>
<%@ include file="../common/header.jsp" %>

<section class="channel-head">
    <h1 class="channel-title">${targetUser.nickname}님이 작성한 글</h1>
    <p class="channel-desc">전체 ${pagination.total}개</p>
</section>

<table class="post-table">
    <thead>
        <tr>
            <th class="col-ch">채널</th>
            <th class="col-title">제목</th>
            <th class="col-date">날짜</th>
            <th class="col-num">조회</th>
            <th class="col-num">추천</th>
        </tr>
    </thead>
    <tbody>
        <c:if test="${empty posts}">
            <tr><td colspan="5" class="empty">작성한 글이 없습니다.</td></tr>
        </c:if>
        <c:forEach var="p" items="${posts}">
            <tr>
                <td class="col-ch"><a href="${cp}/b/${p.channelCode}" class="ch-tag">${p.channelName}</a></td>
                <td class="col-title">
                    <a href="${cp}/b/${p.channelCode}/${p.id}">${p.title}</a>
                    <c:if test="${p.hasImage}"><span class="ic-media" title="이미지 있음">🖼</span></c:if>
                    <c:if test="${p.commentCount > 0}"><span class="comment-cnt">[${p.commentCount}]</span></c:if>
                </td>
                <td class="col-date">
                    <fmt:parseDate value="${p.createdAt}" pattern="yyyy-MM-dd'T'HH:mm" var="cd" type="date"/>
                    <fmt:formatDate value="${cd}" pattern="yy-MM-dd"/>
                </td>
                <td class="col-num">${p.viewCount}</td>
                <td class="col-num reco">${p.likeCount}</td>
            </tr>
        </c:forEach>
    </tbody>
</table>

<c:if test="${pagination.totalPages > 1}">
<nav class="pagination">
    <c:url var="base" value="/users/${targetUser.id}"/>
    <c:if test="${pagination.hasPrev}">
        <a href="${base}?page=${pagination.startPage - 1}">&laquo;</a>
    </c:if>
    <c:forEach var="i" begin="${pagination.startPage}" end="${pagination.endPage}">
        <a href="${base}?page=${i}" class="${i == pagination.page ? 'active':''}">${i}</a>
    </c:forEach>
    <c:if test="${pagination.hasNext}">
        <a href="${base}?page=${pagination.endPage + 1}">&raquo;</a>
    </c:if>
</nav>
</c:if>

<%@ include file="../common/footer.jsp" %>
