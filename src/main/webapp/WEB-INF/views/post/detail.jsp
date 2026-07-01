<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="cp" value="${pageContext.request.contextPath}"/>
<c:set var="pageTitle" value="${post.title}"/>
<%@ include file="../common/header.jsp" %>

<article class="post-view">
    <div class="post-head">
        <h1 class="post-subject">
            <c:if test="${not empty post.categoryName}"><span class="badge">${post.categoryName}</span></c:if>
            <c:out value="${post.title}"/>
        </h1>
        <div class="post-meta">
            <a href="${cp}/users/${post.userId}" class="writer writer-link">${post.nickname}</a>
            <span>
                <fmt:parseDate value="${post.createdAt}" pattern="yyyy-MM-dd'T'HH:mm" var="cd" type="date"/>
                <fmt:formatDate value="${cd}" pattern="yyyy-MM-dd HH:mm"/>
            </span>
            <span>조회 ${post.viewCount}</span>
            <span>추천 ${post.likeCount}</span>
        </div>
    </div>

    <div class="post-body">
        ${post.content}
    </div>

    <!-- 추천 / 비추천 -->
    <div class="vote-box" data-post-id="${post.id}" data-myvote="${myVote}">
        <button type="button" class="vote-btn like ${myVote == 1 ? 'on':''}" data-type="1">
            ▲ 추천 <span class="like-count">${post.likeCount}</span>
        </button>
        <button type="button" class="vote-btn dislike ${myVote == -1 ? 'on':''}" data-type="-1">
            ▼ 비추천 <span class="dislike-count">${post.dislikeCount}</span>
        </button>
    </div>

    <div class="post-actions">
        <a class="btn-list" href="${cp}/b/${channel.code}">목록</a>
        <sec:authorize access="isAuthenticated()">
            <c:if test="${myId != post.userId}">
                <button type="button" class="btn-report" data-post-id="${post.id}">🚨 신고</button>
            </c:if>
            <c:if test="${myId == post.userId}">
                <a class="btn-edit" href="${cp}/b/${channel.code}/${post.id}/edit">수정</a>
                <form method="post" action="${cp}/b/${channel.code}/${post.id}/delete"
                      style="display:inline" onsubmit="return confirm('정말 삭제하시겠습니까?');">
                    <button type="submit" class="btn-del">삭제</button>
                </form>
            </c:if>
        </sec:authorize>
    </div>
</article>

<!-- 댓글 -->
<section class="comments">
    <h3 class="comments-title">댓글 <span>${post.commentCount}</span></h3>

    <c:if test="${empty comments}">
        <p class="no-comment">첫 댓글을 남겨보세요.</p>
    </c:if>

    <ul class="comment-list">
        <c:forEach var="root" items="${comments}">
            <t:comment comment="${root}" post="${post}" channel="${channel}"
                       myId="${myId}" cp="${cp}" depth="0"/>
        </c:forEach>
    </ul>

    <!-- 댓글 작성 -->
    <sec:authorize access="isAuthenticated()">
        <form class="comment-write" method="post" action="${cp}/comments">
            <input type="hidden" name="postId" value="${post.id}"/>
            <input type="hidden" name="channelCode" value="${channel.code}"/>
            <textarea name="content" rows="3" placeholder="댓글을 입력하세요" required></textarea>
            <button type="submit">댓글 등록</button>
        </form>
    </sec:authorize>
    <sec:authorize access="!isAuthenticated()">
        <p class="login-hint"><a href="${cp}/login">로그인</a> 후 댓글을 작성할 수 있습니다.</p>
    </sec:authorize>
</section>

<script>
(function () {
    var cp = '${cp}';

    // 답글 폼 토글
    document.querySelectorAll('.c-reply-btn').forEach(function (btn) {
        btn.addEventListener('click', function () {
            var f = document.getElementById(btn.dataset.target);
            if (f) f.style.display = (f.style.display === 'none' || !f.style.display) ? 'block' : 'none';
        });
    });

    // 게시글 신고
    var reportBtn = document.querySelector('.btn-report');
    if (reportBtn) {
        reportBtn.addEventListener('click', function () {
            var reason = prompt('신고 사유를 입력하세요. (선택)');
            if (reason === null) return;   // 취소
            var pid = reportBtn.dataset.postId;
            fetch(cp + '/posts/' + pid + '/report', {
                method: 'POST',
                headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
                body: 'reason=' + encodeURIComponent(reason)
            })
            .then(function (res) {
                if (res.status === 401) { alert('로그인이 필요합니다.'); location.href = cp + '/login'; throw new Error('401'); }
                return res.json();
            })
            .then(function (data) { alert(data.msg); })
            .catch(function () {});
        });
    }

    // 추천/비추천 AJAX
    var box = document.querySelector('.vote-box');
    if (!box) return;
    box.querySelectorAll('.vote-btn').forEach(function (btn) {
        btn.addEventListener('click', function () {
            var postId = box.dataset.postId;
            var type = btn.dataset.type;
            fetch(cp + '/posts/' + postId + '/vote?type=' + type, { method: 'POST' })
                .then(function (res) {
                    if (res.status === 401) {
                        alert('로그인이 필요합니다.');
                        location.href = cp + '/login';
                        throw new Error('unauthorized');
                    }
                    return res.json();
                })
                .then(function (data) {
                    box.querySelector('.like-count').textContent = data.likeCount;
                    box.querySelector('.dislike-count').textContent = data.dislikeCount;
                    var like = box.querySelector('.vote-btn.like');
                    var dislike = box.querySelector('.vote-btn.dislike');
                    like.classList.toggle('on', data.myVote === 1);
                    dislike.classList.toggle('on', data.myVote === -1);
                })
                .catch(function () {});
        });
    });
})();
</script>

<%@ include file="../common/footer.jsp" %>
