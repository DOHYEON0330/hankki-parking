<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%-- 글쓰기와 수정을 함께 씀. dto가 있으면 수정 --%>
<c:set var="isEdit" value="${not empty dto}" />
<c:set var="pageTitle" value="${isEdit ? '글 수정' : '글쓰기'}" />
<c:set var="menu" value="board" />
<!DOCTYPE html>
<html lang="ko">
<head>
<%@ include file="/WEB-INF/views/inc/user-head.jsp" %>
	<link rel="stylesheet" href="${path}/resources/css/post/post.css?v=${ver}">
</head>
<body class="sub">

<%@ include file="/WEB-INF/views/inc/header.jsp" %>

<main class="sub-wrap">

	<!-- 게시글 작성 (F-27-02) · 수정 (F-27-03) -->
	<div class="page-head">
		<div>
			<h1>${isEdit ? '글 수정' : '글쓰기'}</h1>
			<p>본문은 5,000자까지 쓸 수 있어요.</p>
		</div>
	</div>

	<form class="card" method="post" action="${path}/post/${isEdit ? 'edit' : 'write'}">
		<c:if test="${isEdit}">
			<input type="hidden" name="postId" value="${dto.postId}">
		</c:if>

		<div class="field">
			<label for="type">게시판</label>
			<c:choose>
				<c:when test="${isEdit}">
					<input type="text" id="type" value="${dto.typeName} 게시판" readonly>
					<input type="hidden" name="type" value="${dto.boardType}">
					<p class="help">게시판 종류는 바꿀 수 없어요.</p>
				</c:when>
				<c:otherwise>
					<select id="type" name="type">
						<option value="question" ${type eq 'question' ? 'selected' : ''}>질문 게시판</option>
						<option value="share" ${type eq 'share' ? 'selected' : ''}>공유 게시판</option>
					</select>
				</c:otherwise>
			</c:choose>
		</div>

		<div class="field">
			<label for="title">제목</label>
			<input type="text" id="title" name="title" value="${fn:escapeXml(isEdit ? dto.title : postWriteRequest.title)}" required>
		</div>

		<div class="field">
			<label for="content">본문</label>
			<textarea id="content" name="content" maxlength="5000" required><c:out value="${isEdit ? dto.content : postWriteRequest.content}" /></textarea>
			<span class="count" id="contentCount"></span>
		</div>

		<p class="form-error"><c:out value="${errorMessage}" /></p>

		<div class="form-foot">
			<c:choose>
				<c:when test="${isEdit}"><a href="${path}/post/view?postId=${dto.postId}" class="btn line">취소</a></c:when>
				<c:otherwise><a href="${path}/post/list?type=${type}" class="btn line">취소</a></c:otherwise>
			</c:choose>
			<button type="submit" class="btn primary">${isEdit ? '수정' : '등록'}</button>
		</div>
	</form>

</main>

<script src="${path}/resources/js/post/post.js?v=${ver}"></script>
</body>
</html>
