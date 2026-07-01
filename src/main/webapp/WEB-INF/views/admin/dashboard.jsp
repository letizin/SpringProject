<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="cp" value="${pageContext.request.contextPath}"/>
<c:set var="pageTitle" value="관리자 페이지"/>
<%@ include file="../common/header.jsp" %>

<section class="channel-head">
    <h1 class="channel-title">관리자 페이지</h1>
    <p class="channel-desc">사이트 현황과 회원·게시글을 관리합니다.</p>
</section>

<!-- 통계 -->
<div class="admin-stats">
    <div class="stat-card"><span class="stat-num">${userCount}</span><span class="stat-label">회원</span></div>
    <div class="stat-card"><span class="stat-num">${channelCount}</span><span class="stat-label">채널</span></div>
    <div class="stat-card"><span class="stat-num">${postCount}</span><span class="stat-label">게시글</span></div>
    <div class="stat-card"><span class="stat-num">${commentCount}</span><span class="stat-label">댓글</span></div>
    <div class="stat-card"><span class="stat-num">${reportCount}</span><span class="stat-label">신고</span></div>
</div>

<!-- 신고 관리 -->
<h3 class="admin-section">신고 관리 <span class="report-badge">${reportCount}</span></h3>
<table class="post-table admin-table">
    <thead>
        <tr><th>ID</th><th>채널</th><th class="col-title">신고된 글</th><th>신고자</th><th class="col-title">사유</th><th>처리</th></tr>
    </thead>
    <tbody>
        <c:if test="${empty reports}">
            <tr><td colspan="6" class="empty">접수된 신고가 없습니다.</td></tr>
        </c:if>
        <c:forEach var="r" items="${reports}">
            <tr>
                <td>${r.id}</td>
                <td>${r.channelName}</td>
                <td class="col-title"><a href="${cp}/b/${r.channelCode}/${r.postId}">${r.postTitle}</a></td>
                <td>${r.reporterNickname}</td>
                <td class="col-title"><c:out value="${r.reason}"/></td>
                <td class="report-actions">
                    <form method="post" action="${cp}/admin/posts/${r.postId}/delete" style="display:inline"
                          onsubmit="return confirm('신고된 게시글을 삭제할까요?');">
                        <button type="submit" class="mini-btn danger">글 삭제</button>
                    </form>
                    <form method="post" action="${cp}/admin/reports/${r.id}/dismiss" style="display:inline">
                        <button type="submit" class="mini-btn">무시</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
    </tbody>
</table>

<!-- 회원 관리 -->
<h3 class="admin-section">회원 관리</h3>
<table class="post-table admin-table">
    <thead>
        <tr><th>ID</th><th>아이디</th><th>닉네임</th><th>이메일</th><th>권한</th><th>가입일</th><th>변경</th></tr>
    </thead>
    <tbody>
        <c:forEach var="u" items="${users}">
            <tr>
                <td>${u.id}</td>
                <td>${u.loginId}</td>
                <td>${u.nickname}</td>
                <td>${u.email}</td>
                <td><span class="role-badge ${u.role == 'ADMIN' ? 'role-admin':''}">${u.role}</span></td>
                <td>
                    <fmt:parseDate value="${u.createdAt}" pattern="yyyy-MM-dd'T'HH:mm" var="ud" type="date"/>
                    <fmt:formatDate value="${ud}" pattern="yy-MM-dd"/>
                </td>
                <td>
                    <c:choose>
                        <c:when test="${u.role == 'ADMIN'}">
                            <form method="post" action="${cp}/admin/users/${u.id}/role" style="display:inline">
                                <input type="hidden" name="role" value="USER"/>
                                <button type="submit" class="mini-btn">USER로</button>
                            </form>
                        </c:when>
                        <c:otherwise>
                            <form method="post" action="${cp}/admin/users/${u.id}/role" style="display:inline">
                                <input type="hidden" name="role" value="ADMIN"/>
                                <button type="submit" class="mini-btn promote">ADMIN으로</button>
                            </form>
                        </c:otherwise>
                    </c:choose>
                </td>
            </tr>
        </c:forEach>
    </tbody>
</table>

<!-- 채널 / 말머리 관리 -->
<h3 class="admin-section">채널 / 말머리 관리</h3>
<div class="admin-channels">
    <c:forEach var="ch" items="${channels}">
        <div class="ch-manage">
            <div class="ch-manage-head">
                <a href="${cp}/b/${ch.code}"><b>${ch.name}</b></a> <span class="ch-code">/${ch.code}</span>
            </div>
            <div class="ch-cats">
                <c:forEach var="cat" items="${categoriesByChannel[ch.id]}">
                    <span class="cat-chip">
                        ${cat.name}
                        <form method="post" action="${cp}/admin/categories/${cat.id}/delete" style="display:inline"
                              onsubmit="return confirm('말머리 [${cat.name}]를 삭제할까요?');">
                            <button type="submit" class="cat-x" title="삭제">×</button>
                        </form>
                    </span>
                </c:forEach>
            </div>
            <form method="post" action="${cp}/admin/channels/${ch.id}/categories" class="cat-add-form">
                <input type="text" name="name" placeholder="말머리 추가" required/>
                <button type="submit" class="mini-btn">추가</button>
            </form>
        </div>
    </c:forEach>
</div>

<form method="post" action="${cp}/admin/channels" class="channel-add-form">
    <input type="text" name="code" placeholder="채널 코드(영문)" required/>
    <input type="text" name="name" placeholder="채널 이름" required/>
    <input type="text" name="description" placeholder="설명 (선택)"/>
    <button type="submit" class="btn-submit">채널 추가</button>
</form>

<!-- 최근 게시글 관리 -->
<h3 class="admin-section">최근 게시글</h3>
<table class="post-table admin-table">
    <thead>
        <tr><th>ID</th><th>채널</th><th class="col-title">제목</th><th>작성자</th><th>조회</th><th>추천</th><th>공지</th><th>삭제</th></tr>
    </thead>
    <tbody>
        <c:if test="${empty recentPosts}">
            <tr><td colspan="8" class="empty">게시글이 없습니다.</td></tr>
        </c:if>
        <c:forEach var="p" items="${recentPosts}">
            <tr>
                <td>${p.id}</td>
                <td>${p.channelName}</td>
                <td class="col-title"><a href="${cp}/b/${p.channelCode}/${p.id}">${p.title}</a></td>
                <td>${p.nickname}</td>
                <td>${p.viewCount}</td>
                <td class="reco">${p.likeCount}</td>
                <td>
                    <form method="post" action="${cp}/admin/posts/${p.id}/notice" style="display:inline">
                        <button type="submit" class="mini-btn ${p.isNotice eq 'Y' ? 'promote':''}">
                            ${p.isNotice eq 'Y' ? '공지해제' : '공지지정'}
                        </button>
                    </form>
                </td>
                <td>
                    <form method="post" action="${cp}/admin/posts/${p.id}/delete" style="display:inline"
                          onsubmit="return confirm('이 게시글을 삭제하시겠습니까?');">
                        <button type="submit" class="mini-btn danger">삭제</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
    </tbody>
</table>

<%@ include file="../common/footer.jsp" %>
