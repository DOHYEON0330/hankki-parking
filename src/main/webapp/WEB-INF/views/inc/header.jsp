<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%-- user-head.jsp와 같은 이유로 여기에도 선언 --%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

	<!-- header.jsp (사용자 화면 공통) -->
	<%-- menu 값으로 현재 메뉴를 표시. 로그인 상태는 세션의 auth로 판단 --%>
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
			<a href="${path}/notice/list" class="${menu eq 'notice' ? 'on' : ''}">공지사항</a>
		</nav>
		<div class="gnb-util">
			<%-- 업체 신청은 비회원과 일반 회원에게만 (업체 · 관리자 계정은 이미 역할이 있음) --%>
			<c:if test="${empty sessionScope.auth or sessionScope.auth.role eq 'member'}">
				<a href="${path}/member/mypage?tab=apply" class="util-link">업체 신청</a>
			</c:if>
			<c:choose>
				<%-- 로그인 계정은 시안과 같은 드롭다운. 운영자는 마이페이지가 없어 로그아웃만 둔다 --%>
				<c:when test="${not empty sessionScope.auth}">
					<c:set var="authRole" value="${sessionScope.auth.role}" />
					<%-- 운영자는 닉네임 대신 서비스 관리자 화면과 같은 이름을 쓴다 --%>
					<c:set var="accountName" value="${authRole eq 'admin' ? '관리자' : sessionScope.auth.nickname}" />
					<div class="user-menu" id="user-menu">
						<button type="button" class="user-btn" id="user-menu-toggle" aria-label="계정 메뉴" aria-expanded="false" aria-controls="user-menu-panel">
							<span class="avatar"><c:out value="${fn:substring(accountName, 0, 1)}" /><c:if test="${not empty sessionScope.auth.profilePath}"><img src="${path}${fn:escapeXml(sessionScope.auth.profilePath)}" alt="" /></c:if></span>
							<span class="nick"><c:out value="${accountName}" /></span>
							<span class="caret" aria-hidden="true"></span>
						</button>
						<div class="user-drop" id="user-menu-panel" role="region" aria-label="계정" hidden>
							<div class="ud-head">
								<span class="avatar"><c:out value="${fn:substring(accountName, 0, 1)}" /><c:if test="${not empty sessionScope.auth.profilePath}"><img src="${path}${fn:escapeXml(sessionScope.auth.profilePath)}" alt="" /></c:if></span>
								<div>
									<b><c:out value="${accountName}" /></b>
									<span>
										<c:choose>
											<c:when test="${authRole eq 'admin'}">서비스 관리자</c:when>
											<c:when test="${authRole eq 'food'}">음식점 업체</c:when>
											<c:when test="${authRole eq 'park'}">주차장 업체</c:when>
											<c:otherwise>일반 회원</c:otherwise>
										</c:choose>
									</span>
								</div>
							</div>
							<c:if test="${authRole ne 'admin'}">
								<a href="${path}/member/mypage?tab=info">내 정보</a>
								<a href="${path}/member/mypage?tab=activity">내 활동</a>
								<a href="${path}/member/mypage?tab=point">내 포인트</a>
								<a href="${path}/member/mypage?tab=favorites">즐겨찾기</a>
								<c:if test="${authRole eq 'member'}">
									<a href="${path}/member/mypage?tab=apply">업체 신청</a>
								</c:if>
								<a href="${path}/member/mypage?tab=withdraw">회원탈퇴</a>
							</c:if>
							<form method="post" action="${path}/auth/logout">
								<button type="submit" class="ud-logout">로그아웃</button>
							</form>
						</div>
					</div>
					<c:if test="${authRole eq 'admin'}">
						<a href="${path}/admin/dashboard" class="btn line sm">관리자 화면</a>
					</c:if>
					<%-- 업체는 시안처럼 내 시설 바로가기. 주차장 업체 화면(/business/parking/**)은 주차장 업체 담당자가 만든다 --%>
					<c:if test="${authRole eq 'food'}">
						<a href="${path}/business/restaurant/dashboard" class="btn primary sm">내 식당</a>
					</c:if>
					<c:if test="${authRole eq 'park'}">
						<a href="${path}/business/parking/dashboard" class="btn primary sm">내 주차장</a>
					</c:if>
					<script src="${path}/resources/js/common/user-menu.js?v=${ver}"></script>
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
