<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="그룹톡 관리" />
<!DOCTYPE html>
<html lang="ko" class="business-page">
<head>
<%@ include file="/WEB-INF/views/inc/user-head.jsp" %>
	<link rel="stylesheet" href="${path}/resources/css/business/business.css?v=${ver}">
	<link rel="stylesheet" href="${path}/resources/css/business/restaurant.css?v=${ver}">
</head>
<body class="business">

<%@ include file="/WEB-INF/views/inc/header.jsp" %>

<div class="wrap">
	<%@ include file="/WEB-INF/views/business/inc/sidebar.jsp" %>

	<%-- 그룹톡 관리: 지도로 나가지 않고 업체 화면 안에서 내 식당 방을 본다. 업체가 쓴 글에는 "업체" 표시가 붙는다 --%>
	<main class="business-main">
		<div class="business-head">
			<h1>그룹톡 관리</h1>
			<p>손님들이 내 식당 그룹톡에 남긴 대화를 보고 바로 답할 수 있어요. 내가 쓴 글에는 <span class="badge food">업체</span> 표시가 붙어요.</p>
		</div>

		<section class="business-card rc-card">
			<div class="card-head">
				<h2><c:out value="${fdto.facilityName}" /> 그룹톡</h2>
				<span class="help"><span class="rc-live" id="rcLive">연결 중</span> · 최근 30일</span>
			</div>
			<c:choose>
				<c:when test="${empty room}">
					<p class="rm-empty">그룹톡 방을 열지 못했어요. 잠시 후 다시 시도해 주세요.</p>
				</c:when>
				<c:otherwise>
					<div id="rcChat" data-path="${path}" data-room="${room.roomId}" data-member="${fdto.memberId}">
						<div class="rc-older hide" id="rcOlderBox"><button type="button" class="btn sm" id="rcOlder">이전 대화 더 보기</button></div>
						<div class="rc-talk" id="rcTalk" aria-live="polite"><p class="rm-empty">대화를 불러오는 중이에요.</p></div>
						<form class="rc-form" id="rcForm" autocomplete="off">
							<textarea id="rcInput" aria-label="보낼 메시지" rows="2" maxlength="300" placeholder="손님에게 답하거나 오늘 소식을 알려 보세요 (300자)"></textarea>
							<div class="rc-form-side">
								<span class="help" id="rcCount">0 / 300</span>
								<button type="submit" class="btn primary" id="rcSend">보내기</button>
							</div>
						</form>
						<p class="rm-err" id="rcErr" role="alert"></p>
					</div>
				</c:otherwise>
			</c:choose>
			<p class="help rc-foot">Enter로 보내고 Shift+Enter로 줄을 바꿔요. 손님 화면에서 보려면
				<a href="${path}/map?place=R-${fdto.facilityId}" class="side-back" target="_blank" rel="noopener">지도에서 내 식당 열기 ↗</a></p>
		</section>
	</main>
</div>

<script src="${path}/resources/js/business/restaurant-chat.js?v=${ver}"></script>
</body>
</html>
