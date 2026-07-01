<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="cp" value="${pageContext.request.contextPath}"/>
<c:set var="pageTitle" value="로그인"/>
<%@ include file="../common/header.jsp" %>

<div class="auth-box">
    <h2>로그인</h2>

    <c:if test="${param.error != null}">
        <p class="form-error">아이디 또는 비밀번호가 올바르지 않습니다.</p>
    </c:if>
    <c:if test="${param.signup != null}">
        <p class="form-ok">회원가입이 완료되었습니다. 로그인해 주세요.</p>
    </c:if>
    <c:if test="${param.logout != null}">
        <p class="form-ok">로그아웃 되었습니다.</p>
    </c:if>

    <form method="post" action="${cp}/login">
        <label>아이디
            <input type="text" name="loginId" required autofocus>
        </label>
        <label>비밀번호
            <input type="password" name="password" required>
        </label>
        <button type="submit" class="btn-primary">로그인</button>
    </form>

    <div class="login-divider"><span>또는</span></div>
    <a href="${cp}/oauth2/authorization/kakao" class="btn-kakao">
        <span class="kakao-ico">💬</span> 카카오 로그인
    </a>
    <button type="button" id="btn-face-login" class="btn-face">😊 얼굴로 간편 로그인</button>

    <!-- 얼굴 로그인 카메라 영역 (토글) -->
    <div id="face-panel" class="face-panel" style="display:none">
        <div class="cam-wrap"><video id="cam" autoplay muted playsinline></video></div>
        <p id="face-status" class="face-status">카메라 준비 중...</p>
        <button type="button" id="btn-face-capture" class="btn-submit" disabled>인식하기</button>
    </div>

    <p class="auth-foot">계정이 없으신가요? <a href="${cp}/signup">회원가입</a></p>
    <p class="hint">테스트 계정: admin / tester (비번 1234)</p>
</div>

<script>window.FACE_MODEL_URL = '${cp}/models';</script>
<script src="${cp}/js/face-api.min.js"></script>
<script src="${cp}/js/face-common.js"></script>
<script>
(function () {
    var cp = '${cp}';
    var btnFace = document.getElementById('btn-face-login');
    var panel = document.getElementById('face-panel');
    var video = document.getElementById('cam');
    var status = document.getElementById('face-status');
    var btnCapture = document.getElementById('btn-face-capture');
    var stream = null;

    btnFace.addEventListener('click', async function () {
        panel.style.display = 'block';
        btnFace.disabled = true;
        try {
            status.textContent = '모델 로딩 중...';
            await FaceHelper.loadFaceModels();
            status.textContent = '카메라 시작 중...';
            stream = await FaceHelper.startCamera(video);
            btnCapture.disabled = false;
            status.textContent = '얼굴을 중앙에 맞추고 [인식하기]를 누르세요.';
        } catch (e) {
            status.textContent = '카메라/모델 오류: ' + e.message;
        }
    });

    btnCapture.addEventListener('click', async function () {
        status.textContent = '얼굴 분석 중...';
        btnCapture.disabled = true;
        try {
            var descriptor = await FaceHelper.getDescriptor(video);
            if (!descriptor) {
                status.textContent = '얼굴을 인식하지 못했습니다. 다시 시도하세요.';
                btnCapture.disabled = false;
                return;
            }
            var res = await fetch(cp + '/face/login', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ descriptor: descriptor })
            });
            var data = await res.json();
            if (data.matched) {
                status.textContent = '✅ ' + data.nickname + '님, 환영합니다!';
                FaceHelper.stopCamera(stream);
                location.href = cp + (data.redirect || '/');
            } else {
                status.textContent = '❌ 일치하는 얼굴이 없습니다. 비밀번호로 로그인하거나 다시 시도하세요.';
                btnCapture.disabled = false;
            }
        } catch (e) {
            status.textContent = '오류: ' + e.message;
            btnCapture.disabled = false;
        }
    });
})();
</script>

<%@ include file="../common/footer.jsp" %>
