<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="식당 그룹톡" />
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
	<%-- 그룹톡 관리: 왼쪽 대화 카드, 오른쪽 최근 이용자 제보 · 업체가 할 수 있는 것 (좁은 화면에서는 아래로) --%>
	<main class="business-main">
		<div class="business-head">
			<h1>식당 그룹톡</h1>
			<p>이용자 질문에 답하고 운영 상황을 안내하세요. 업체 메시지에는 <span class="rc-tag owner">사장님</span> 표시가 붙어요.</p>
		</div>

		<div class="rc-layout">
		<section class="business-card rc-card">
			<div class="card-head">
				<h2><c:out value="${fdto.facilityName}" /> 그룹톡 <span class="badge food">담당 업체</span></h2>
				<div class="rc-head-side">
					<span class="help"><span class="rc-live" id="rcLive">연결 중</span></span>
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
							<textarea id="rcInput" aria-label="보낼 메시지" rows="1" maxlength="300" placeholder="운영 안내를 입력하세요 (300자 이내)"></textarea>
							<div class="rc-form-side">
								<span class="help" id="rcCount">0 / 300</span>
								<button type="submit" class="btn primary" id="rcSend">전송</button>
							</div>
						</form>
						<p class="rm-err" id="rcErr" role="alert"></p>
					</div>
				</c:otherwise>
			</c:choose>
			<p class="help rc-foot">최근 30일 내역 · 텍스트 300자 · Enter로 보내고 Shift+Enter로 줄을 바꿔요. 업체 표시는 GPS 확인과 별개예요.</p>
		</section>

		<c:if test="${not empty room}">
		<aside class="rc-side">
			<%-- 최근 이용자 제보: 숫자는 그룹톡 report-summary를 1분마다 다시 읽는다 --%>
			<section class="business-card" id="rcStats" aria-live="polite">
				<div class="card-head"><h2>최근 이용자 제보</h2><span class="help" id="rcSummaryAt">최근 20분</span></div>
				<dl class="rc-sum">
					<div><dt>혼잡도 (대표값)</dt><dd><b id="rcCrowd">-</b> · <span id="rcReporters">-</span>명</dd></div>
					<div><dt>혼잡도 제보 내역</dt><dd id="rcCrowdCounts">-</dd></div>
					<div><dt>마지막 제보</dt><dd id="rcReportLast">불러오는 중</dd></div>
					<div><dt>오늘 메시지</dt><dd><span id="rcToday" data-count="${todayMessages}">${todayMessages}</span>건 <span class="help">(숨긴 메시지 제외)</span></dd></div>
				</dl>
				<p class="help" style="margin-top:10px;">회원마다 가장 최근 제보 하나만 집계해요. 대기 팀 수는 받지 않아요.</p>
			</section>

			<section class="business-card">
				<div class="card-head"><h2>업체가 할 수 있는 것</h2></div>
				<ul class="rc-can">
					<li>업체는 대화로 안내만 해요. 식당 혼잡도 · 대기시간은 회원 제보로만 정해지고, 업체 메시지는 제보로 세지 않아요.</li>
					<li>업체 화면에서는 메시지를 숨기거나 지울 수 없어요.</li>
				</ul>
				<a href="${path}/business/restaurant/news/list" class="help rc-can-link">오래 알릴 내용은 소식으로 →</a>
			</section>
		</aside>
		</c:if>
		</div>
	</main>
</div>

<script src="${path}/resources/js/business/restaurant-chat.js?v=${ver}"></script>
</body>
</html>
