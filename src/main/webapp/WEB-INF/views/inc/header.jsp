<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%-- user-head.jsp와 같은 이유로 여기에도 선언 --%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

	<!-- header.jsp (사용자 화면 공통) -->
	<%-- menu 값(map, board, suggest, guide, mypage)으로 지금 메뉴를 표시. 로그인 상태는 세션의 auth로 판단 --%>
	<%-- 맛집 · 주차장 전환은 메인 화면 왼쪽 탭에서 함 --%>
	<header class="gnb">
		<a href="${path}/map" class="logo">
			<img src="${path}/resources/images/logo/logo-mark.svg" alt="" class="logo-mark">
			<span class="logo-text">한끼<b>주차</b></span>
		</a>
		<nav class="gnb-menu">
			<a href="${path}/map" class="${menu eq 'map' ? 'on' : ''}">지도</a>
			<a href="${path}/post/list" class="${menu eq 'board' ? 'on' : ''}">커뮤니티</a>
			<a href="${path}/inquiry/list" class="${menu eq 'suggest' ? 'on' : ''}">건의게시판</a>
			<a href="${path}/guide" class="${menu eq 'guide' ? 'on' : ''}">이용 안내</a>
		</nav>
		<div class="gnb-util">
			<%-- 업체 신청은 비회원과 일반 회원에게만 (업체 · 관리자 계정은 이미 역할이 있음) --%>
			<c:if test="${empty sessionScope.auth or sessionScope.auth.role eq 'member'}">
				<a href="${path}/member/mypage?tab=apply" class="util-link">업체 신청</a>
			</c:if>
			<c:choose>
				<c:when test="${not empty sessionScope.auth}">
					<span class="user">
						<span class="avatar"><c:out value="${fn:substring(sessionScope.auth.nickname, 0, 1)}" /></span>
						<c:out value="${sessionScope.auth.nickname}" />
					</span>
					<c:if test="${sessionScope.auth.role eq 'admin'}">
						<a href="${path}/admin/dashboard" class="btn line sm">관리자 화면</a>
					</c:if>
					<a href="${path}/member/mypage" class="btn line sm ${menu eq 'mypage' ? 'on' : ''}">마이페이지</a>
				</c:when>
				<c:otherwise>
					<a href="${path}/auth/login" class="btn line sm">로그인</a>
					<a href="${path}/member/join" class="btn primary sm">회원가입</a>
				</c:otherwise>
			</c:choose>
		</div>
	</header>

	<%-- 처리 결과 알림: 컨트롤러가 RedirectAttributes로 보낸 한 번짜리 메시지 --%>
	<c:if test="${not empty flash}">
		<div class="flash" role="status"><c:out value="${flash}" /></div>
	</c:if>
