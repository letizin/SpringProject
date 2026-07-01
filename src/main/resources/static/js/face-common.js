/* 공통 face-api 헬퍼. window.FACE_MODEL_URL 필요 (JSP에서 설정) */
(function (w) {
    let modelsLoaded = false;

    async function loadFaceModels() {
        if (modelsLoaded) return;
        const url = w.FACE_MODEL_URL;
        await faceapi.nets.tinyFaceDetector.loadFromUri(url);
        await faceapi.nets.faceLandmark68Net.loadFromUri(url);
        await faceapi.nets.faceRecognitionNet.loadFromUri(url);
        modelsLoaded = true;
    }

    async function startCamera(videoEl) {
        const stream = await navigator.mediaDevices.getUserMedia({ video: { facingMode: 'user' } });
        videoEl.srcObject = stream;
        await videoEl.play();
        return stream;
    }

    function stopCamera(stream) {
        if (stream) stream.getTracks().forEach(t => t.stop());
    }

    /** 비디오에서 얼굴 1개의 128차원 디스크립터(배열) 추출. 없으면 null */
    async function getDescriptor(videoEl) {
        const det = await faceapi
            .detectSingleFace(videoEl, new faceapi.TinyFaceDetectorOptions({ inputSize: 320, scoreThreshold: 0.5 }))
            .withFaceLandmarks()
            .withFaceDescriptor();
        return det ? Array.from(det.descriptor) : null;
    }

    w.FaceHelper = { loadFaceModels, startCamera, stopCamera, getDescriptor };
})(window);
