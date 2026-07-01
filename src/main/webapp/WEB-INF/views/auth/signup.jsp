<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<c:set var="cp" value="${pageContext.request.contextPath}"/>
<c:set var="pageTitle" value="회원가입"/>
<%@ include file="../common/header.jsp" %>

<div class="auth-box">
    <h2>회원가입</h2>
    <form:form method="post" action="${cp}/signup" modelAttribute="signupForm">
        <label>아이디
            <span class="chk-row">
                <form:input path="loginId"/>
                <button type="button" class="chk-btn" data-field="loginId" data-target="loginId">중복확인</button>
            </span>
            <span id="msg-loginId" class="chk-msg"></span>
            <form:errors path="loginId" cssClass="form-error"/>
        </label>
        <label>비밀번호
            <form:password path="password"/>
            <form:errors path="password" cssClass="form-error"/>
        </label>
        <label>닉네임
            <span class="chk-row">
                <form:input path="nickname"/>
                <button type="button" class="chk-btn" data-field="nickname" data-target="nickname">중복확인</button>
            </span>
            <span id="msg-nickname" class="chk-msg"></span>
            <form:errors path="nickname" cssClass="form-error"/>
        </label>
        <label>이메일 (선택)
            <form:input path="email"/>
            <form:errors path="email" cssClass="form-error"/>
        </label>
        <button type="submit" class="btn-primary">가입하기</button>
    </form:form>
    <p class="auth-foot">이미 계정이 있으신가요? <a href="${cp}/login">로그인</a></p>
</div>

<script>
(function () {
    var cp = '${cp}';
    document.querySelectorAll('.chk-btn').forEach(function (btn) {
        btn.addEventListener('click', function () {
            var field = btn.dataset.field;
            var input = document.getElementById(btn.dataset.target);
            var msg = document.getElementById('msg-' + field);
            var value = (input.value || '').trim();
            if (!value) { msg.textContent = '값을 입력하세요.'; msg.className = 'chk-msg bad'; return; }
            fetch(cp + '/check/' + field + '?value=' + encodeURIComponent(value))
                .then(function (res) { return res.json(); })
                .then(function (data) {
                    if (data.available) { msg.textContent = '✔ 사용 가능합니다.'; msg.className = 'chk-msg ok'; }
                    else { msg.textContent = '✖ 이미 사용 중입니다.'; msg.className = 'chk-msg bad'; }
                })
                .catch(function () { msg.textContent = '확인 중 오류가 발생했습니다.'; msg.className = 'chk-msg bad'; });
        });
    });
})();
</script>

<%@ include file="../common/footer.jsp" %>
