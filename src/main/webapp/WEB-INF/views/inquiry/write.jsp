<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%-- 건의 작성과 수정을 함께 씀. dto가 있으면 수정 --%>
<c:set var="isEdit" value="${not empty dto}" />
<c:set var="pageTitle" value="${isEdit ? '건의 수정' : '건의하기'}" />
<c:set var="menu" value="suggest" />
<%-- 새 건의는 비공개로 시작. 수정할 때는 저장된 값 --%>
<c:set var="isOpen" value="${isEdit ? dto.open : inquiryWriteRequest.open}" />
<!DOCTYPE html>
<html lang="ko">
<head>
<%@ include file="/WEB-INF/views/inc/user-head.jsp" %>
	<link rel="stylesheet" href="${path}/resources/css/post/post.css?v=${ver}">
</head>
<body class="sub">

<%@ include file="/WEB-INF/views/inc/header.jsp" %>

<main class="sub-wrap">

	<!-- 건의 작성 · 공개 설정 (F-27-06) -->
	<div class="page-head">
		<div>
			<h1>${isEdit ? '건의 수정' : '건의하기'}</h1>
			<p>차단된 계정도 건의는 쓸 수 있어요.</p>
		</div>
	</div>

	<form class="card" method="post" action="${path}/inquiry/${isEdit ? 'edit' : 'write'}">
		<c:if test="${isEdit}">
			<input type="hidden" name="inquiryId" value="${dto.inquiryId}">
		</c:if>

		<div class="field">
			<label for="title">제목</label>
			<input type="text" id="title" name="title" value="${fn:escapeXml(isEdit ? dto.title : inquiryWriteRequest.title)}" required>
		</div>

		<div class="field">
			<label for="content">내용</label>
			<textarea id="content" name="content" maxlength="5000" required><c:out value="${isEdit ? dto.content : inquiryWriteRequest.content}" /></textarea>
			<span class="count" id="contentCount"></span>
		</div>

		<div class="field">
			<label>공개 설정</label>
			<div class="radio-row">
				<label><input type="radio" name="open" value="false" ${isOpen ? '' : 'checked'}> 비공개 · 나와 관리자만</label>
				<label><input type="radio" name="open" value="true" ${isOpen ? 'checked' : ''}> 공개 · 비회원을 포함한 모두</label>
			</div>
			<p class="help">비공개로 쓴 건의는 탈퇴해도 비공개로 남아요. 관리자 답변도 같은 범위로 보여요.</p>
		</div>

		<p class="form-error"><c:out value="${errorMessage}" /></p>

		<div class="form-foot">
			<c:choose>
				<c:when test="${isEdit}"><a href="${path}/inquiry/view?inquiryId=${dto.inquiryId}" class="btn line">취소</a></c:when>
				<c:otherwise><a href="${path}/inquiry/list" class="btn line">취소</a></c:otherwise>
			</c:choose>
			<button type="submit" class="btn primary">${isEdit ? '수정' : '등록'}</button>
		</div>
	</form>

</main>

<script src="${path}/resources/js/post/post.js?v=${ver}"></script>
</body>
</html>
