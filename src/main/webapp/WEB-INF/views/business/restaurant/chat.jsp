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

	<%-- 그룹톡 관리: 지도로 나가지 않고 업체 화면 안에서 내 식당 방을 본다. 방은 세션의 담당 식당으로만 정한다.
	     보낸 사람 표시(사장님 · 운영자)는 서버가 내려 주는 senderRole만 따른다. 업체는 메시지를 숨기거나 지우지 못한다 --%>
	<main class="business-main">
		<div class="business-head">
			<h1>그룹톡 관리</h1>
			<p>손님들이 내 식당 그룹톡에 남긴 대화와 현장 제보를 보고 바로 답할 수 있어요. 내가 쓴 글에는 <span class="rc-tag owner">사장님</span> 표시가 붙어요.</p>
		</div>

		<c:if test="${not empty room}">
		<div class="rs-kpis rc-kpis" id="rcStats" aria-live="polite">
			<div class="rs-kpi"><i class="ic purple">💬</i><div><span>오늘 메시지</span><b><span id="rcToday" data-count="${todayMessages}">${todayMessages}</span><small>건</small></b><em>숨긴 메시지는 빼고 세요</em></div></div>
			<div class="rs-kpi"><i class="ic green">📍</i><div><span>최근 20분 현장 제보</span><b><span id="rcReporters">-</span><small>명</small></b><em id="rcReportLast">불러오는 중</em></div></div>
			<div class="rs-kpi"><i class="ic orange">👥</i><div><span>제보로 본 혼잡도</span><b id="rcCrowd">-</b><em id="rcCrowdCounts">최근 20분 기준</em></div></div>
			<div class="rs-kpi"><i class="ic blue">⏱</i><div><span>집계 기준</span><b class="rc-kpi-text">20분</b><em id="rcSummaryAt">1분마다 새로 읽어요</em></div></div>
		</div>
		</c:if>

		<section class="business-card rc-card">
			<div class="card-head">
				<h2><c:out value="${fdto.facilityName}" /> 그룹톡</h2>
				<div class="rc-head-side">
					<span class="help"><span class="rc-live" id="rcLive">연결 중</span> · 최근 30일</span>
					<a href="${path}/map?place=R-${fdto.facilityId}" class="btn sm" target="_blank" rel="noopener">지도에서 보기 ↗</a>
				</div>
			</div>
			<c:choose>
				<c:when test="${empty room}">
					<p class="rm-empty">그룹톡 방을 열지 못했어요. 잠시 후 다시 시도해 주세요.</p>
				</c:when>
				<c:otherwise>
					<div id="rcChat" data-path="${path}" data-room="${room.roomId}" data-member="${fdto.memberId}">
						<div class="rc-filter" role="group" aria-label="대화 거르기">
							<label>종류
								<select id="rcType">
									<option value="">전체</option>
									<option value="CHAT">대화</option>
									<option value="REPORT">현장 제보</option>
								</select>
							</label>
							<label>날짜
								<input type="date" id="rcDate">
							</label>
							<button type="button" class="btn sm" id="rcReset">전체 보기</button>
							<span class="help" id="rcFilterInfo"></span>
						</div>
						<div class="rc-older hide" id="rcOlderBox"><button type="button" class="btn sm" id="rcOlder">이전 대화 더 보기</button></div>
						<div class="rc-talk" id="rcTalk" aria-live="polite"><p class="rm-empty">대화를 불러오는 중이에요.</p></div>
						<form class="rc-form" id="rcForm" autocomplete="off">
							<textarea id="rcInput" aria-label="보낼 메시지" rows="1" maxlength="300" placeholder="손님에게 답하거나 오늘 소식을 알려 보세요 (300자)"></textarea>
							<div class="rc-form-side">
								<span class="help" id="rcCount">0 / 300</span>
								<button type="submit" class="btn primary" id="rcSend">보내기</button>
							</div>
						</form>
						<p class="rm-err" id="rcErr" role="alert"></p>
					</div>
				</c:otherwise>
			</c:choose>
			<p class="help rc-foot">Enter로 보내고 Shift+Enter로 줄을 바꿔요. 업체 화면에서는 메시지를 숨기거나 지울 수 없어요.</p>
		</section>
	</main>
</div>

<script src="${path}/resources/js/business/restaurant-chat.js?v=${ver}"></script>
</body>
</html>
