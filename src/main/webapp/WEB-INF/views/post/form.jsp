<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<c:set var="cp" value="${pageContext.request.contextPath}"/>
<c:set var="pageTitle" value="${mode == 'edit' ? '글 수정' : '글쓰기'}"/>
<%@ include file="../common/header.jsp" %>

<c:choose>
    <c:when test="${mode == 'edit'}">
        <c:set var="actionUrl" value="${cp}/b/${channel.code}/${postForm.id}/edit"/>
    </c:when>
    <c:otherwise>
        <c:set var="actionUrl" value="${cp}/b/${channel.code}/write"/>
    </c:otherwise>
</c:choose>

<!-- Summernote (이미지 크기조절 지원) -->
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/summernote@0.8.18/dist/summernote-lite.min.css">

<div class="write-box">
    <h2>${pageTitle} <span class="ch-name">${channel.name}</span></h2>

    <form:form modelAttribute="postForm" action="${actionUrl}" method="post"
               enctype="multipart/form-data">
        <div class="field-row">
            <form:select path="categoryId" cssClass="sel-cat">
                <form:option value="">말머리 선택</form:option>
                <c:forEach var="cat" items="${categories}">
                    <form:option value="${cat.id}">${cat.name}</form:option>
                </c:forEach>
            </form:select>

            <sec:authorize access="hasRole('ADMIN')">
                <label class="notice-check">
                    <form:checkbox path="notice"/> 공지로 등록
                </label>
            </sec:authorize>
        </div>

        <div class="field">
            <form:input path="title" placeholder="제목" cssClass="inp-title"/>
            <form:errors path="title" cssClass="form-error"/>
        </div>

        <!-- 본문: Summernote 가 이 textarea(name=content)를 감싸고 HTML을 동기화 -->
        <div class="field">
            <textarea id="summernote" name="content">${postForm.content}</textarea>
        </div>

        <div class="write-actions">
            <a class="btn-cancel" href="${cp}/b/${channel.code}">취소</a>
            <button type="submit" class="btn-submit">${mode == 'edit' ? '수정' : '등록'}</button>
        </div>
    </form:form>
</div>

<script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/summernote@0.8.18/dist/summernote-lite.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/summernote@0.8.18/dist/lang/summernote-ko-KR.min.js"></script>
<script>
$(function () {
    var cp = '${cp}';

    $('#summernote').summernote({
        lang: 'ko-KR',
        height: 420,
        placeholder: '내용을 입력하세요. 이미지는 그림 버튼으로 넣고, 이미지를 클릭하면 크기를 조절할 수 있어요.',
        callbacks: {
            onImageUpload: function (files) {
                for (var i = 0; i < files.length; i++) {
                    uploadImage(files[i]);
                }
            }
        }
    });

    function uploadImage(file) {
        var fd = new FormData();
        fd.append('file', file);
        $.ajax({
            url: cp + '/editor/image',
            method: 'POST',
            data: fd,
            contentType: false,
            processData: false
        }).done(function (data) {
            $('#summernote').summernote('insertImage', data.url, function ($img) {
                $img.css('max-width', '100%');   // 처음엔 본문 폭에 맞춤 (이후 클릭해서 조절)
            });
        }).fail(function () {
            alert('이미지 업로드에 실패했습니다.');
        });
    }

    // 제출 검증
    document.querySelector('.write-box form').addEventListener('submit', function (e) {
        var form = this;
        var html = $('#summernote').summernote('code');
        var textOnly = $('<div>').html(html).text().replace(/ /g, '').trim();
        var hasImage = html.indexOf('<img') !== -1;

        if (form.categoryId && !form.categoryId.value) {
            alert('말머리를 선택하세요.'); form.categoryId.focus(); e.preventDefault(); return;
        }
        if (!form.title.value.trim()) {
            alert('제목을 입력하세요.'); form.title.focus(); e.preventDefault(); return;
        }
        if (!textOnly && !hasImage) {
            alert('내용을 입력하세요.'); e.preventDefault(); return;
        }
    });
});
</script>

<%@ include file="../common/footer.jsp" %>
