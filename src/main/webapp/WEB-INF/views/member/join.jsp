<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="회원가입" />
<!DOCTYPE html>
<html lang="ko">
<head>
<%@ include file="/WEB-INF/views/inc/user-head.jsp" %>
	<link rel="stylesheet" href="${path}/resources/css/member/member.css?v=${ver}">
</head>
<body class="member">

<%@ include file="/WEB-INF/views/inc/header.jsp" %>

<main class="auth-wrap">

	<!-- 회원가입 (F-02-01) -->
	<form class="auth-card wide" id="joinForm" method="post" action="${path}/member/join" enctype="multipart/form-data" novalidate>
		<h1>회원가입</h1>
		<p class="auth-sub">별표(*)는 꼭 입력해야 해요. 프로필 사진은 선택이에요.</p>

		<div class="field">
			<label for="id">아이디 <em>*</em></label>
			<div class="inline">
				<input type="text" id="id" name="loginId" maxlength="20" autocomplete="username" value="${fn:escapeXml(memberJoinRequest.loginId)}">
				<button type="button" class="btn line" id="idCheck">중복 확인</button>
			</div>
			<p class="help" id="idMsg">가입한 뒤에는 아이디를 바꿀 수 없어요.</p>
		</div>

		<div class="field-grid">
			<div class="field">
				<label for="pw">비밀번호 <em>*</em></label>
				<input type="password" id="pw" name="password" autocomplete="new-password">
			</div>
			<div class="field">
				<label for="pw2">비밀번호 확인 <em>*</em></label>
				<input type="password" id="pw2" autocomplete="new-password">
			</div>
			<div class="field">
				<label for="nickname">닉네임 <em>*</em></label>
				<input type="text" id="nickname" name="nickname" maxlength="20" value="${fn:escapeXml(memberJoinRequest.nickname)}">
				<p class="help" id="nickMsg"></p>
			</div>
			<div class="field">
				<label for="name">이름 <em>*</em></label>
				<input type="text" id="name" name="memberName" maxlength="20" value="${fn:escapeXml(memberJoinRequest.memberName)}">
			</div>
			<div class="field">
				<label for="email">이메일 <em>*</em></label>
				<input type="email" id="email" name="email" autocomplete="email" value="${fn:escapeXml(memberJoinRequest.email)}">
			</div>
			<div class="field">
				<label for="tel">전화번호 <em>*</em></label>
				<input type="tel" id="tel" name="phone" placeholder="010-0000-0000" autocomplete="tel" value="${fn:escapeXml(memberJoinRequest.phone)}">
			</div>
		</div>

		<div class="field">
			<label for="photo">프로필 사진 <span class="sub">선택</span></label>
			<div class="photo-pick">
				<span class="avatar xl" id="photoPreview">+</span>
				<div>
					<input type="file" id="photo" name="photo" accept="image/jpeg,image/png">
					<p class="help">JPG, PNG 파일을 2MB까지 올릴 수 있어요. 사진이 없으면 이름 첫 글자로 보여요.</p>
				</div>
			</div>
		</div>

		<p class="form-error" id="joinError"><c:out value="${joinError}" /></p>
		<button type="submit" class="btn primary block">가입하기</button>

		<div class="auth-links">
			<span>이미 계정이 있나요?</span>
			<a href="${path}/auth/login">로그인</a>
		</div>
	</form>

</main>

<script src="${path}/resources/js/member/member.js?v=${ver}"></script>
</body>
</html>
