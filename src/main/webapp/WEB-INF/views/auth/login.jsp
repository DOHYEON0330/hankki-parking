<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="로그인" />
<!DOCTYPE html>
<html lang="ko">
<head>
<%@ include file="/WEB-INF/views/inc/user-head.jsp" %>
	<link rel="stylesheet" href="${path}/resources/css/member/member.css?v=${ver}">
</head>
<body class="member">

<%@ include file="/WEB-INF/views/inc/header.jsp" %>

<main class="auth-wrap">

	<!-- 로그인 (F-02-02) -->
	<form class="auth-card" id="loginForm" method="post" action="${path}/auth/login" novalidate>
		<h1>로그인</h1>
		<p class="auth-sub">맛집과 주차 정보를 함께 확인해요.</p>

		<%-- 처리 결과 안내: 서버가 주소 값으로 알려 줌 --%>
		<c:if test="${param.joined eq '1'}">
			<p class="auth-msg ok">가입이 끝났어요. 로그인해 주세요.</p>
		</c:if>
		<c:if test="${not empty param.back and empty param.error}">
			<p class="auth-msg info">로그인이 필요한 기능이에요. 로그인하면 보던 화면으로 돌아가요.</p>
		</c:if>
		<c:if test="${param.error eq 'fail'}">
			<p class="auth-msg error">아이디 또는 비밀번호가 맞지 않아요.</p>
		</c:if>
		<c:if test="${param.error eq 'left'}">
			<p class="auth-msg error">탈퇴한 계정은 로그인할 수 없어요.</p>
		</c:if>
		<c:if test="${param.blocked eq '1'}">
			<p class="auth-msg warn">차단된 계정이에요. 조회와 건의게시판만 이용할 수 있어요. <a href="${path}/map">메인으로 가기</a></p>
		</c:if>

		<div class="field">
			<label for="id">아이디</label>
			<input type="text" id="id" name="id" maxlength="20" autocomplete="username">
		</div>
		<div class="field">
			<label for="pw">비밀번호</label>
			<input type="password" id="pw" name="pw" autocomplete="current-password">
		</div>
		<input type="hidden" name="back" value="${fn:escapeXml(param.back)}">

		<p class="form-error" id="loginError"></p>
		<button type="submit" class="btn primary block">로그인</button>

		<div class="auth-links">
			<a href="${path}/member/join">회원가입</a>
			<a href="${path}/map">로그인 없이 둘러보기</a>
		</div>
	</form>

</main>

<script src="${path}/resources/js/member/member.js?v=${ver}"></script>
</body>
</html>
