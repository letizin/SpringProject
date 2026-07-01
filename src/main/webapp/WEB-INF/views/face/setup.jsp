<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="cp" value="${pageContext.request.contextPath}"/>
<c:set var="pageTitle" value="얼굴 등록"/>
<%@ include file="../common/header.jsp" %>

<div class="face-box">
    <h2>얼굴 간편 로그인 등록</h2>
    <p class="face-desc">
        등록 후엔 로그인 화면에서 <b>얼굴로 로그인</b>할 수 있습니다.
        <c:if test="${hasFace}"><span class="face-ok-tag">이미 등록됨 · 다시 등록하면 교체됩니다</span></c:if>
    </p>

    <div class="cam-wrap">
        <video id="cam" autoplay muted playsinline></video>
    </div>

    <p id="face-status" class="face-status">카메라를 켜고 얼굴을 화면 중앙에 맞춰주세요.</p>

    <div class="face-actions">
        <button type="button" id="btn-start" class="btn-submit">카메라 켜기</button>
        <button type="button" id="btn-capture" class="btn-submit" disabled>얼굴 등록</button>
        <a class="btn-cancel" href="${cp}/">취소</a>
    </div>

    <p class="face-warn">⚠ 안면인식은 사진으로 도용될 수 있는 보조 수단입니다. 비밀번호 로그인도 그대로 사용하세요.</p>
</div>

<script>window.FACE_MODEL_URL = '${cp}/models';</script>
<script src="${cp}/js/face-api.min.js"></script>
<script src="${cp}/js/face-common.js"></script>
<script>
(function () {
    var cp = '${cp}';
    var video = document.getElementById('cam');
    var status = document.getElementById('face-status');
    var btnStart = document.getElementById('btn-start');
    var btnCapture = document.getElementById('btn-capture');
    var stream = null;

    btnStart.addEventListener('click', async function () {
        try {
            status.textContent = '모델 로딩 중...';
            await FaceHelper.loadFaceModels();
            status.textContent = '카메라 시작 중...';
            stream = await FaceHelper.startCamera(video);
            btnCapture.disabled = false;
            btnStart.disabled = true;
            status.textContent = '얼굴을 중앙에 맞추고 [얼굴 등록]을 누르세요.';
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
                status.textContent = '얼굴을 인식하지 못했습니다. 조명/각도를 조정해 다시 시도하세요.';
                btnCapture.disabled = false;
                return;
            }
            var res = await fetch(cp + '/face/register', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ descriptor: descriptor })
            });
            var data = await res.json();
            if (data.ok) {
                status.textContent = '✅ 등록 완료! 이제 얼굴로 로그인할 수 있습니다.';
                FaceHelper.stopCamera(stream);
                video.srcObject = null;
                btnStart.disabled = false;
            } else {
                status.textContent = '등록 실패: ' + (data.msg || '알 수 없는 오류');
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
