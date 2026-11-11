<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="${canSee ? dto.title : '건의'}" />
<c:set var="menu" value="suggest" />
<!DOCTYPE html>
<html lang="ko">
<head>
<%@ include file="/WEB-INF/views/inc/user-head.jsp" %>
	<link rel="stylesheet" href="${path}/resources/css/post/post.css?v=${ver}">
</head>
<body class="sub">

<%@ include file="/WEB-INF/views/inc/header.jsp" %>

<main class="sub-wrap">

	<c:choose>
		<c:when test="${empty dto}">
			<div class="card denied">
				<b>건의를 찾을 수 없어요.</b>
				삭제되었거나 없는 건의예요.
				<div class="btns"><a href="${path}/inquiry/list" class="btn line">목록으로</a></div>
			</div>
		</c:when>

		<%-- 비공개 건의는 작성자와 관리자만 (F-27-06). 답변도 같은 범위 (F-28-01) --%>
		<c:when test="${not canSee}">
			<div class="card denied">
				<b>비공개 건의예요.</b>
				작성자와 관리자만 볼 수 있어요.
				<div class="btns">
					<a href="${path}/inquiry/list" class="btn line">목록으로</a>
					<c:if test="${empty sessionScope.auth}">
						<c:url var="loginBack" value="/auth/login"><c:param name="back" value="/inquiry/view?inquiryId=${dto.inquiryId}" /></c:url>
						<a href="${loginBack}" class="btn primary">로그인</a>
					</c:if>
				</div>
			</div>
		</c:when>

		<c:otherwise>
			<%-- 수정과 삭제는 내 건의에만 보인다. 차단 회원도 건의는 고칠 수 있다. 실제 확인은 서버에서 다시 한다 --%>
			<c:set var="mine" value="${not empty sessionScope.auth and sessionScope.auth.id eq dto.loginId}" />

			<!-- 건의 상세 (F-27-06, F-28-01) -->
			<article class="card">
				<div class="post-head">
					<span class="badge ${dto.open ? '' : 'warning'}">${dto.open ? '공개' : '비공개'}</span>
					<h1><c:out value="${dto.title}" /></h1>
					<div class="meta"><c:out value="${dto.nickname}" /> · ${dto.createdAt} 작성<c:if test="${not empty dto.updatedAt}"> · ${dto.updatedAt} 수정</c:if></div>
				</div>
				<div class="post-body"><c:out value="${dto.content}" /></div>

				<%-- 답변 등록은 서비스 관리자 화면에서 함 --%>
				<c:choose>
					<c:when test="${not empty dto.officialReply}">
						<div class="answer-box"><b>관리자 답변 · ${dto.officialReply.createdAt}</b><c:out value="${dto.officialReply.content}" /></div>
					</c:when>
					<c:otherwise>
						<div class="answer-box wait">아직 답변이 없어요. 관리자가 확인하면 답변이 달려요.</div>
					</c:otherwise>
				</c:choose>

				<div class="post-acts">
					<a href="${path}/inquiry/list" class="btn line sm">목록</a>
					<c:if test="${mine}">
						<div class="right">
							<a href="${path}/inquiry/edit?inquiryId=${dto.inquiryId}" class="btn line sm">수정</a>
							<form method="post" action="${path}/inquiry/delete" data-confirm="건의를 삭제할까요?">
								<input type="hidden" name="inquiryId" value="${dto.inquiryId}">
								<button type="submit" class="btn line sm">삭제</button>
							</form>
						</div>
					</c:if>
				</div>
			</article>
		</c:otherwise>
	</c:choose>

</main>

<script src="${path}/resources/js/post/post.js?v=${ver}"></script>
</body>
</html>
