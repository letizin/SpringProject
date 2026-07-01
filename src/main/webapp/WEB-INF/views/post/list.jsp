<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<c:set var="cp" value="${pageContext.request.contextPath}"/>
<c:set var="pageTitle" value="${channel.name}"/>
<%@ include file="../common/header.jsp" %>

<section class="channel-head">
    <h1 class="channel-title">${channel.name}</h1>
    <p class="channel-desc">${channel.description}</p>
</section>

<!-- 정렬 탭 + 말머리 필터 -->
<div class="board-toolbar">
    <ul class="sort-tabs">
        <c:url var="recentUrl" value="/b/${channel.code}"><c:param name="sort" value="recent"/></c:url>
        <c:url var="bestUrl"   value="/b/${channel.code}"><c:param name="sort" value="best"/></c:url>
        <c:url var="popUrl"    value="/b/${channel.code}"><c:param name="sort" value="popular"/></c:url>
        <li><a href="${recentUrl}" class="${search.sort=='recent' ? 'active':''}">전체글</a></li>
        <li><a href="${bestUrl}"   class="${search.sort=='best' ? 'active':''}">개념글</a></li>
        <li><a href="${popUrl}"    class="${search.sort=='popular' ? 'active':''}">인기글</a></li>
    </ul>
    <div class="category-filter">
        <a href="${cp}/b/${channel.code}" class="${empty search.categoryId ? 'active':''}">전체</a>
        <c:forEach var="cat" items="${categories}">
            <c:url var="catUrl" value="/b/${channel.code}"><c:param name="categoryId" value="${cat.id}"/></c:url>
            <a href="${catUrl}" class="${search.categoryId == cat.id ? 'active':''}">${cat.name}</a>
        </c:forEach>
    </div>
</div>

<!-- 게시글 목록 -->
<table class="post-table">
    <thead>
        <tr>
            <th class="col-cat">말머리</th>
            <th class="col-title">제목</th>
            <th class="col-writer">작성자</th>
            <th class="col-date">날짜</th>
            <th class="col-num">조회</th>
            <th class="col-num">추천</th>
        </tr>
    </thead>
    <tbody>
        <c:if test="${empty posts}">
            <tr><td colspan="6" class="empty">게시글이 없습니다.</td></tr>
        </c:if>
        <c:forEach var="p" items="${posts}">
            <tr class="${p.isNotice eq 'Y' ? 'notice-row':''}">
                <td class="col-cat">
                    <c:choose>
                        <c:when test="${p.isNotice eq 'Y'}"><span class="badge notice">공지</span></c:when>
                        <c:when test="${not empty p.categoryName}"><span class="badge">${p.categoryName}</span></c:when>
                        <c:otherwise>-</c:otherwise>
                    </c:choose>
                </td>
                <td class="col-title">
                    <a href="${cp}/b/${channel.code}/${p.id}">${p.title}</a>
                    <c:if test="${p.hasImage}"><span class="ic-media" title="이미지 있음">🖼</span></c:if>
                    <c:if test="${p.hasFile}"><span class="ic-file" title="첨부파일 있음">📎</span></c:if>
                    <c:if test="${p.commentCount > 0}">
                        <span class="comment-cnt">[${p.commentCount}]</span>
                    </c:if>
                </td>
                <td class="col-writer"><a href="${cp}/users/${p.userId}" class="writer-link">${p.nickname}</a></td>
                <td class="col-date">${p.displayDate}</td>
                <td class="col-num">${p.viewCount}</td>
                <td class="col-num reco">${p.likeCount}</td>
            </tr>
        </c:forEach>
    </tbody>
</table>

<!-- 하단: 글쓰기 + 페이지네이션 -->
<div class="board-bottom">
    <sec:authorize access="isAuthenticated()">
        <a class="btn-write" href="${cp}/b/${channel.code}/write">글쓰기</a>
    </sec:authorize>
</div>

<c:if test="${pagination.totalPages > 1}">
<nav class="pagination">
    <c:url var="base" value="/b/${channel.code}">
        <c:param name="sort" value="${search.sort}"/>
        <c:if test="${not empty search.categoryId}"><c:param name="categoryId" value="${search.categoryId}"/></c:if>
        <c:if test="${not empty search.keyword}">
            <c:param name="searchType" value="${search.searchType}"/>
            <c:param name="keyword" value="${search.keyword}"/>
        </c:if>
    </c:url>
    <c:if test="${pagination.hasPrev}">
        <a href="${base}&page=${pagination.startPage - 1}">&laquo;</a>
    </c:if>
    <c:forEach var="i" begin="${pagination.startPage}" end="${pagination.endPage}">
        <a href="${base}&page=${i}" class="${i == pagination.page ? 'active':''}">${i}</a>
    </c:forEach>
    <c:if test="${pagination.hasNext}">
        <a href="${base}&page=${pagination.endPage + 1}">&raquo;</a>
    </c:if>
</nav>
</c:if>

<!-- 검색 -->
<form class="board-search" method="get" action="${cp}/b/${channel.code}">
    <input type="hidden" name="sort" value="${search.sort}"/>
    <select name="searchType">
        <option value="titleContent" ${search.searchType=='titleContent'?'selected':''}>제목+내용</option>
        <option value="title"        ${search.searchType=='title'?'selected':''}>제목</option>
        <option value="nickname"     ${search.searchType=='nickname'?'selected':''}>작성자</option>
    </select>
    <input type="text" name="keyword" value="${search.keyword}" placeholder="검색어">
    <button type="submit">검색</button>
</form>

<%@ include file="../common/footer.jsp" %>
