<%@ tag pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ attribute name="comment" required="true" type="com.arca.domain.Comment" %>
<%@ attribute name="post" required="true" type="com.arca.domain.Post" %>
<%@ attribute name="channel" required="true" type="com.arca.domain.Channel" %>
<%@ attribute name="myId" required="false" type="java.lang.Long" %>
<%@ attribute name="cp" required="true" type="java.lang.String" %>
<%@ attribute name="depth" required="false" type="java.lang.Integer" %>
<c:set var="d" value="${empty depth ? 0 : depth}"/>

<li class="comment-item ${d > 0 ? 'reply' : ''}">
    <div class="comment-main">
        <c:if test="${d > 0}"><span class="c-arrow">↳</span></c:if>
        <span class="c-writer">${comment.nickname}</span>
        <span class="c-content"><c:out value="${comment.content}"/></span>
        <div class="c-foot">
            <fmt:parseDate value="${comment.createdAt}" pattern="yyyy-MM-dd'T'HH:mm" var="cd" type="date"/>
            <span class="c-date"><fmt:formatDate value="${cd}" pattern="yy-MM-dd HH:mm"/></span>
            <sec:authorize access="isAuthenticated()">
                <button type="button" class="c-reply-btn" data-target="reply-${comment.id}">답글</button>
            </sec:authorize>
            <c:if test="${myId == comment.userId}">
                <form method="post" action="${cp}/comments/${comment.id}/delete" style="display:inline">
                    <input type="hidden" name="postId" value="${post.id}"/>
                    <input type="hidden" name="channelCode" value="${channel.code}"/>
                    <button type="submit" class="c-del-btn">삭제</button>
                </form>
            </c:if>
        </div>

        <!-- 답글 작성 폼 (토글) -->
        <sec:authorize access="isAuthenticated()">
            <form id="reply-${comment.id}" class="reply-form" method="post" action="${cp}/comments" style="display:none">
                <input type="hidden" name="postId" value="${post.id}"/>
                <input type="hidden" name="channelCode" value="${channel.code}"/>
                <input type="hidden" name="parentId" value="${comment.id}"/>
                <textarea name="content" rows="2" placeholder="답글 입력" required></textarea>
                <button type="submit">답글 등록</button>
            </form>
        </sec:authorize>
    </div>

    <!-- 하위 답글: 자기 자신을 재귀 호출 -->
    <c:if test="${not empty comment.children}">
        <ul class="reply-list">
            <c:forEach var="child" items="${comment.children}">
                <t:comment comment="${child}" post="${post}" channel="${channel}"
                           myId="${myId}" cp="${cp}" depth="${d + 1}"/>
            </c:forEach>
        </ul>
    </c:if>
</li>
