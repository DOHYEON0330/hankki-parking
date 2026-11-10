<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="내 식당 홈" />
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

	<%-- 내 식당 홈 (시안 food/home.do). 숫자는 모두 실제 DB 집계이고, 없는 값은 0이나 '정보 없음'으로 보인다 --%>
	<main class="business-main">
		<div class="business-head rs-head">
			<div>
				<span class="rs-date"><c:out value="${todayText}" /></span>
				<h1>안녕하세요, <c:out value="${fdto.nickname}" />님</h1>
				<p>오늘의 식당 운영 현황을 확인해 보세요.</p>
			</div>
			<a href="${path}/business/restaurant/news/list" class="btn primary">+ 새 소식 작성</a>
		</div>

		<c:if test="${empty fdto.restaurantId}">
			<p class="rm-notice">식당 상세 정보가 아직 없어 메뉴 · 소식 · 소개를 저장할 수 없어요. 서비스 관리자에게 문의해 주세요.</p>
		</c:if>

		<%-- 담당 식당 --%>
		<section class="business-card rs-hero">
			<a href="${path}/business/restaurant/photos" class="rs-hero-photo" aria-label="사진 관리">
				<c:choose>
					<c:when test="${not empty fdto.filePath}"><img src="${path}${fn:escapeXml(fdto.filePath)}" alt=""></c:when>
					<c:otherwise><c:out value="${fdto.initial}" /></c:otherwise>
				</c:choose>
				<span class="rs-hero-photo-label">대표 사진 변경</span>
			</a>
			<div>
				<div class="rs-hero-name">
					<c:out value="${fdto.facilityName}" />
					<%-- 지도와 같은 기준: 운영 상태 OPEN + 오늘 운영시간으로 지금 영업 여부를 본다 --%>
					<c:choose>
						<c:when test="${fdto.operationStatus eq 'CLOSED'}"><span class="badge danger">휴업 · 폐업 (지도에서 숨김)</span></c:when>
						<c:when test="${openNow eq true}"><span class="badge success">영업 중</span></c:when>
						<c:when test="${openNow eq false}"><span class="badge warning">영업 전</span></c:when>
						<c:otherwise>
							<span class="badge">영업 정보 없음</span>
							<a href="${path}/business/restaurant/info" class="rs-hero-hint"><c:out value="${fdto.operationStatus eq 'OPEN' ? '오늘 운영시간을 입력하면 지도에도 영업 중으로 보여요 →' : '운영 상태를 영업 중으로 바꾸고 운영시간을 입력해 주세요 →'}" /></a>
						</c:otherwise>
					</c:choose>
				</div>
				<div class="rs-hero-line">
					<c:choose>
						<c:when test="${home.reviewCount > 0}">
							<span class="star">★</span> <b>${home.avgScore}</b> <span class="help">리뷰 ${home.reviewCount}개</span>
						</c:when>
						<c:otherwise><span class="help">아직 공개 리뷰가 없어요</span></c:otherwise>
					</c:choose>
					<a href="${path}/business/restaurant/reviews">리뷰 보기 →</a>
				</div>
				<div class="rs-hero-info">
					<span><c:out value="${empty home.foodType ? '업종 미입력' : home.foodType}" /></span>
					<span><c:out value="${fdto.address}" /></span>
					<span><c:out value="${empty fdto.phone ? '연락처 미입력' : fdto.phone}" /></span>
					<span><c:out value="${todayHours}" /></span>
				</div>
			</div>
			<div class="rs-hero-side">
				<span>이번 달 상세 조회</span>
				<b><fmt:formatNumber value="${home.monthViews}" pattern="#,##0" /><small>회</small></b>
				<c:choose>
					<c:when test="${home.viewChange == null}"><em>지난달 기록 없음</em></c:when>
					<c:when test="${home.viewChange >= 0}"><em class="up">▲ 지난달보다 ${home.viewChange}% 증가</em></c:when>
					<c:otherwise><em class="down">▼ 지난달보다 ${-home.viewChange}% 감소</em></c:otherwise>
				</c:choose>
				<div class="rs-btn-row">
					<a href="${path}/business/restaurant/info" class="btn line sm">식당 정보 수정</a>
					<a href="${path}/map?place=R-${fdto.facilityId}" class="btn primary sm">지도에서 보기</a>
				</div>
			</div>
		</section>

		<%-- 오늘 숫자 --%>
		<div class="rs-kpis">
			<div class="rs-kpi"><i class="ic blue">👁</i><div><span>오늘 상세 조회</span><b><fmt:formatNumber value="${home.todayViews}" pattern="#,##0" /><small>회</small></b></div></div>
			<div class="rs-kpi"><i class="ic orange">★</i><div><span>이번 달 새 리뷰</span><b>${home.monthReviews}<small>건</small></b><em><c:choose><c:when test="${home.reviewCount > 0}">평균 별점 ${home.avgScore}</c:when><c:otherwise>평균 별점 없음</c:otherwise></c:choose></em></div></div>
			<div class="rs-kpi"><i class="ic purple">💬</i><div><span>오늘 그룹톡 메시지</span><b>${home.todayChats}<small>건</small></b></div></div>
			<div class="rs-kpi"><i class="ic green">📍</i><div><span>오늘 회원 현장 제보</span><b>${home.todayReports}<small>건</small></b></div></div>
		</div>

		<div class="rs-grid2 rs-stretch">
			<%-- 시간대별 대기시간 · 혼잡도 (F-38-02). 그래프는 restaurant-home.js가 그린다 --%>
			<section class="business-card">
				<div class="card-head">
					<div><h2>시간대별 대기시간 · 혼잡도</h2><span class="help">회원 제보 기준 · 제보가 없는 시간은 비워 둬요</span></div>
					<div class="rs-seg" id="chartRange" role="group" aria-label="그래프 기간">
						<button type="button" class="on" data-range="today" aria-pressed="true">오늘</button>
						<button type="button" data-range="week" aria-pressed="false">최근 7일 평균</button>
					</div>
				</div>
				<div class="rs-chart" id="waitChart" data-hourly="${fn:escapeXml(hourlyJson)}"></div>
				<div class="rs-chart-legend">
					<span><i class="dot success"></i>여유</span>
					<span><i class="dot warning"></i>보통</span>
					<span><i class="dot danger"></i>혼잡</span>
					<span class="help">점 높이 = 대기시간 평균 · 점 색 = 그 시간 혼잡도 대표값</span>
				</div>
			</section>

			<%-- 조회 유입 경로 --%>
			<section class="business-card">
				<div class="card-head"><div><h2>조회 유입 경로</h2><span class="help">이번 달 식당 상세를 연 경로</span></div></div>
				<c:choose>
					<c:when test="${empty viewPaths}"><p class="rm-empty">이번 달 조회 기록이 아직 없어요.</p></c:when>
					<c:otherwise>
						<%-- 도넛은 restaurant-home.js가 아래 목록 값으로 그린다 (스크립트가 없어도 목록은 보인다) --%>
						<div class="rs-donut-wrap">
							<div class="rs-donut" id="donut" data-total="${home.monthViews}"></div>
							<ul class="rs-donut-legend" id="donutLegend">
								<c:forEach var="v" items="${viewPaths}">
									<li data-views="${v.views}"><i></i><span><c:out value="${v.label}" /></span><b>${v.percent}%</b></li>
								</c:forEach>
							</ul>
						</div>
					</c:otherwise>
				</c:choose>
			</section>
		</div>

		<div class="rs-grid2 rs-stretch">
			<%-- 지금 식당 현황 (F-38-01): 지도와 같은 최근 20분 인정 제보, 회원별 최근 1건 --%>
			<section class="business-card">
				<div class="card-head">
					<div><span class="rs-eyebrow">실시간 현황 · 최근 20분</span><h2>지금 식당 현황</h2></div>
					<a href="${path}/business/restaurant/chat" class="help">그룹톡 열기 ›</a>
				</div>
				<c:set var="crowd" value="${liveNow.reportCrowdLevel}" />
				<div class="rs-now">
					<div><span>혼잡도 · 회원 제보</span>
						<b><c:choose>
							<c:when test="${crowd eq 'LOW'}"><span class="badge success big">여유</span></c:when>
							<c:when test="${crowd eq 'MEDIUM'}"><span class="badge warning big">보통</span></c:when>
							<c:when test="${crowd eq 'HIGH'}"><span class="badge danger big">혼잡</span></c:when>
							<c:otherwise><span class="badge big">정보 없음</span></c:otherwise>
						</c:choose></b>
						<em><c:choose><c:when test="${liveNow.reportMemberCount > 0}">${liveNow.reportMemberCount}명 제보 · 회원별 최근 1건</c:when><c:otherwise>최근 20분 제보 없음</c:otherwise></c:choose></em></div>
					<div><span>대기시간 · 회원 제보</span>
						<b><c:choose><c:when test="${not empty liveNow.reportWaitMinutes}">약 ${liveNow.reportWaitMinutes}<small>분</small></c:when><c:otherwise>-</c:otherwise></c:choose></b>
						<em>대기시간을 적은 제보의 평균</em></div>
					<div><span>마지막 제보</span>
						<b><c:choose><c:when test="${not empty liveNow.reportLastTime}">${fn:substring(liveNow.reportLastTime, 11, 16)}</c:when><c:otherwise>-</c:otherwise></c:choose></b>
						<em>20분이 지나면 정보 없음</em></div>
				</div>
				<p class="help" style="margin-top:10px;">식당 현황은 회원 제보로만 집계돼요. 업체가 직접 정하지 않고, 대기 팀 수는 표시하지 않아요.</p>
			</section>

			<%-- 주변 공영주차장 (F-06-02): 지도 '주변 주차장'과 같은 조회 · 같은 순서 --%>
			<section class="business-card">
				<div class="card-head">
					<div><span class="rs-eyebrow">연계</span><h2>주변 공영주차장</h2></div>
					<span class="help">직선거리순 · 1km 안</span>
				</div>
				<c:choose>
					<c:when test="${empty nearParking}"><p class="rm-empty">1km 안에 보여 줄 주차장이 없어요.</p></c:when>
					<c:otherwise>
						<div class="rs-park">
							<c:forEach var="p" items="${nearParking}">
								<a href="${path}/map?place=P-${p.facilityId}" target="_blank" rel="noopener">
									<b><c:out value="${p.name}" /><em>직선 ${p.meters}m · <c:out value="${p.status}" /></em></b>
									<c:choose>
										<c:when test="${p.level eq 'LOW'}"><span class="badge success">여유</span></c:when>
										<c:when test="${p.level eq 'MEDIUM'}"><span class="badge warning">보통</span></c:when>
										<c:when test="${p.level eq 'HIGH'}"><span class="badge danger">혼잡</span></c:when>
										<c:otherwise><span class="badge">정보 없음</span></c:otherwise>
									</c:choose>
								</a>
							</c:forEach>
						</div>
					</c:otherwise>
				</c:choose>
				<p class="help" style="margin-top:8px;">이 식당을 본 이용자에게 같은 순서로 보여요. 혼잡도는 각 주차장의 점유율 기준이에요.</p>
			</section>
		</div>

		<div class="rs-grid2 rs-stretch">
			<%-- 최근 리뷰 --%>
			<section class="business-card">
				<div class="card-head">
					<h2>최근 리뷰</h2>
					<a href="${path}/business/restaurant/reviews" class="help">전체 보기 ›</a>
				</div>
				<c:choose>
					<c:when test="${empty recentReviews}"><p class="rm-empty">아직 리뷰가 없어요.</p></c:when>
					<c:otherwise>
						<c:forEach var="r" items="${recentReviews}">
							<div class="rs-review">
								<div class="top">
									<b><c:out value="${r.nickname}" /></b>
									<span class="stars"><c:forEach begin="1" end="5" var="i">${i <= r.score ? '★' : '☆'}</c:forEach></span>
									<span class="help"><fmt:formatDate value="${r.createdAt}" pattern="MM-dd" /></span>
									<c:if test="${r.hiddenFlag eq 'Y'}"><span class="badge">숨김</span></c:if>
									<c:if test="${r.requestStatus eq 'PENDING'}"><span class="badge warning">${r.requestType eq 'EDIT' ? '수정' : '삭제'} 요청 검토 중</span></c:if>
								</div>
								<p><c:out value="${fn:length(r.content) > 120 ? fn:substring(r.content, 0, 120).concat('…') : r.content}" /></p>
							</div>
						</c:forEach>
					</c:otherwise>
				</c:choose>
				<div class="rs-card-foot">
					<span class="help">업체는 리뷰를 직접 고치거나 지울 수 없고, 사유를 붙여 관리자에게 요청해요.<c:if test="${home.pendingRequests > 0}"> 지금 검토 중인 요청 ${home.pendingRequests}건.</c:if></span>
					<a href="${path}/business/restaurant/reviews" class="btn line sm">수정 · 삭제 요청</a>
				</div>
			</section>

			<div class="rs-col">
				<%-- 빠른 관리 --%>
				<section class="business-card">
					<div class="card-head"><h2>빠른 관리</h2></div>
					<a href="${path}/business/restaurant/menus" class="rs-quick"><div><b>메뉴 관리</b>
						<span>등록된 메뉴 ${home.menuCount}개<c:if test="${not empty home.menuUpdatedAt}"> · <fmt:formatDate value="${home.menuUpdatedAt}" pattern="MM-dd" /> 수정</c:if></span></div><i>›</i></a>
					<a href="${path}/business/restaurant/photos" class="rs-quick"><div><b>사진 관리</b>
						<span>${empty fdto.filePath ? '대표 사진을 올려 주세요' : '대표 사진 등록됨'}</span></div><i>›</i></a>
					<a href="${path}/business/restaurant/news/list" class="rs-quick"><div><b>소식 관리</b>
						<span>공개 소식 ${home.newsCount}건<c:if test="${not empty home.newsLatestAt}"> · 최근 <fmt:formatDate value="${home.newsLatestAt}" pattern="MM-dd" /></c:if></span></div><i>›</i></a>
				</section>

				<%-- 최근 그룹톡: 보낸 사람 표시는 서버의 senderRole만 따른다 --%>
				<section class="business-card">
					<div class="card-head">
						<h2>최근 그룹톡</h2>
						<a href="${path}/business/restaurant/chat" class="help">열기 ›</a>
					</div>
					<c:choose>
						<c:when test="${empty recentChat}"><p class="rm-empty">아직 대화가 없어요.</p></c:when>
						<c:otherwise>
							<div class="rs-talk-mini">
								<c:forEach var="m" items="${recentChat}">
									<div>
										<b><c:out value="${m.memberId eq fdto.memberId ? '나' : m.nickname}" /></b>
										<c:if test="${m.senderRole eq 'OWNER'}"><span class="rc-tag owner">사장님</span></c:if>
										<c:if test="${m.senderRole eq 'ADMIN'}"><span class="rc-tag admin">운영자</span></c:if>
										<c:if test="${m.messageType eq 'REPORT'}"><span class="rc-tag report">현장 제보</span></c:if>
										<span class="help"><c:out value="${fn:substring(m.sentTime, 11, 16)}" /></span>
										<p><c:out value="${m.content}" /></p>
									</div>
								</c:forEach>
							</div>
						</c:otherwise>
					</c:choose>
				</section>
			</div>
		</div>
	</main>
</div>

<script src="${path}/resources/js/business/restaurant-home.js?v=${ver}"></script>
</body>
</html>
