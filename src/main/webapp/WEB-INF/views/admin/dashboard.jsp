<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="ko">
<head><%@ include file="/WEB-INF/views/admin/inc/head.jsp" %>
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin.css?v=5811686d46d7'/>">
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin-reference.css?v=776731dba626'/>">
<link rel="stylesheet" href="<c:url value='/resources/css/admin/dashboard-metrics.css?v=4de410ce1d66'/>">
<script defer src="<c:url value='/resources/js/admin/admin.js?v=6a1e0d6cd0c2'/>">
</script>
</head>
<body class="sa-app admin sa-dashboard"><a class="sa-skip" href="#main-content">본문 바로가기</a><%@ include file="/WEB-INF/views/admin/inc/sidebar.jsp" %>
<div class="sa-workspace main"><%@ include file="/WEB-INF/views/admin/inc/header.jsp" %>
<main class="sa-main content" id="main-content" tabindex="-1"><%@ include file="/WEB-INF/views/admin/inc/messages.jsp" %>
<div class="page-head">
<div>
<h1>서비스 관리자 홈</h1>
<p>회원 · 업체 · 시설 · 콘텐츠 · 포인트 현황과 처리할 일을 한 화면에서 보고 분석합니다.</p>
</div>
<form class="actions" method="get" action="<c:url value='/admin/dashboard'/>"><input type="hidden" name="businessPeriod" value="<c:out value='${businessPeriod}'/>"><span class="text-sub" style="align-self:center">기준 <fmt:formatDate value="${stats.generatedAt}" pattern="yyyy-MM-dd HH:mm"/></span><button class="btn" type="submit">새로고침</button>
</form>
</div>
<div class="stats">
<a class="stat" href="<c:url value='/admin/member/list'/>">
<div class="label">전체 회원</div>
<div class="value"><fmt:formatNumber value="${stats.members}"/><small>명</small>
</div>
<div class="delta${signups[6].total gt 0 ? ' up' : ''}">${signups[6].total gt 0 ? '▲ ' : ''}오늘 신규 <c:out value="${signups[6].total}"/>명</div>
</a>
<a class="stat" href="<c:url value='/admin/business/manager/list'/>">
<div class="label">업체 계정</div>
<div class="value"><fmt:formatNumber value="${stats.businessAccounts}"/><small>개</small>
</div>
<div class="delta">승인된 업체 계정</div>
</a>
<a class="stat" href="<c:url value='/admin/facility/list'/>">
<div class="label">등록 시설 (공개 중)</div>
<div class="value"><fmt:formatNumber value="${stats.facilities}"/><small>곳</small>
</div>
<div class="delta">사용 중인 식당 · 주차장</div>
</a>
<a class="stat" href="<c:url value='/admin/reviews'/>">
<div class="label">오늘 게시글 · 리뷰</div>
<div class="value"><fmt:formatNumber value="${stats.todayContents}"/><small>건</small>
</div>
<div class="delta">오늘 올라온 공개 글</div>
</a>
</div>
<div class="stats">
<a class="stat alert" href="<c:url value='/admin/business/application/list'/>">
<div class="label">업체 권한 신청 대기</div>
<div class="value"><c:out value="${stats.pendingApplications}"/><small>건</small>
</div>
<div class="delta">처리할 업체 신청</div>
</a><a class="stat alert" href="<c:url value='/admin/reviews/requests'/>">
<div class="label">업체 리뷰 요청</div>
<div class="value"><c:out value="${stats.pendingRequests}"/><small>건</small>
</div>
<div class="delta">처리할 리뷰 수정 · 삭제 요청</div></a><a class="stat alert" href="<c:url value='/admin/suggestions?status=WAITING'/>">
<div class="label">미답변 건의</div>
<div class="value"><c:out value="${stats.waitingSuggestions}" default="—"/><small>건</small>
</div>
<div class="delta">답변을 기다리는 건의</div></a>
<a class="stat alert" href="<c:url value='/admin/facility/list?dataStatus=check'/>">
<div class="label">운영 확인 필요 시설</div>
<div class="value"><fmt:formatNumber value="${stats.checkFacilities}"/><small>곳</small>
</div>
<div class="delta">확인 필요 · 폐업으로 표시한 시설</div>
</a>
</div>
<div class="viz">
<div class="grid side">
<div class="card">
<div class="card-head">
<div>
<h2>업체 승인 · 회수 추이</h2><span class="sub">처리한 날짜 기준</span>
</div>
<div class="chart-tools">
<form class="segmented" method="get" action="<c:url value='/admin/dashboard'/>"><button type="submit" name="businessPeriod" value="MONTH" class="${businessPeriod eq 'MONTH' ? 'active' : ''}">월별</button><button type="submit" name="businessPeriod" value="WEEK" class="${businessPeriod eq 'WEEK' ? 'active' : ''}">주별</button></form>
</div>
</div><div class="card-body"><div class="chart-legend" style="margin-bottom:10px"><span><i style="background:var(--series-food)"></i>승인</span><span><i style="background:var(--series-park)"></i>권한 회수</span></div>
<div class="business-chart" role="img" aria-label="최근 6개 기간의 업체 승인과 회수 기록. 정확한 수치는 아래 표에서 확인할 수 있습니다."><c:forEach var="row" items="${businessRows}"><div class="business-bucket"><div class="business-columns"><span class="business-column approvals" style="height:${row.approvalHeight}%"><b><fmt:formatNumber value="${row.approvals}"/></b></span><span class="business-column revocations" style="height:${row.revocationHeight}%"><b><fmt:formatNumber value="${row.revocations}"/></b></span></div><span class="period-label"><fmt:formatDate value="${row.periodStart}" pattern="${businessPeriod eq 'MONTH' ? 'yyyy/MM' : 'MM/dd'}"/>${businessPeriod eq 'WEEK' ? ' 주' : ''}</span></div></c:forEach></div>
<details class="business-table"><summary class="btn sm">표 보기</summary><table class="tbl"><caption class="sa-visually-hidden">기간별 승인·회수 시각 기록</caption><thead><tr><th>기간 시작</th><th>승인 기록</th><th>회수 기록</th></tr></thead><tbody><c:forEach var="row" items="${businessRows}"><tr><td><fmt:formatDate value="${row.periodStart}" pattern="yyyy-MM-dd"/></td><td><fmt:formatNumber value="${row.approvals}"/>건</td><td><fmt:formatNumber value="${row.revocations}"/>건</td></tr></c:forEach></tbody></table></details>
<p class="help">기간별 업체 승인 · 권한 회수 건수입니다. 주별은 월요일부터 셉니다.</p>
</div>
</div>
<div class="card">
<div class="card-head">
<h2>주차장 현황 유효 상태</h2><span class="sub">20분 기준</span>
</div><div class="card-body"><div class="text-sub" style="font-size:12px">마지막 현황 갱신 후 20분이 지나면 이용자 화면에서 현황을 숨깁니다.</div><c:set var="parkingTotal" value="${stats.parkingValid + stats.parkingExpired + stats.parkingMissing}"/>
<div class="stack-bar" style="background:var(--muted-soft);border-radius:4px" aria-label="주차장 현황: 유효 ${stats.parkingValid}곳, 만료 ${stats.parkingExpired}곳, 미입력 ${stats.parkingMissing}곳"><c:if test="${parkingTotal gt 0}"><i style="width:${stats.parkingValid * 100 / parkingTotal}%;background:var(--success)"></i><i style="width:${stats.parkingExpired * 100 / parkingTotal}%;background:var(--warning)"></i><i style="width:${stats.parkingMissing * 100 / parkingTotal}%;background:var(--muted)"></i></c:if>
</div>
<ul class="stack-list">
<li><span><i style="background:var(--success)"></i>유효 (20분 이내)</span><b><fmt:formatNumber value="${stats.parkingValid}"/>곳</b>
</li>
<li><span><i style="background:var(--warning)"></i>만료 (20분 초과)</span><b><fmt:formatNumber value="${stats.parkingExpired}"/>곳</b>
</li>
<li><span><i style="background:var(--muted)"></i>미입력 (업체 연결 주차장)</span><b><fmt:formatNumber value="${stats.parkingMissing}"/>곳</b>
</li>
</ul>

</div>
<div class="card-head" style="border-top:1px solid var(--border)">
<h2 style="font-size:14px">현황 만료가 오래된 주차장</h2>
</div>
<c:choose><c:when test="${empty staleParkings}"><div class="empty">만료된 주차 현황이 없어요</div></c:when><c:otherwise><div class="card-body"><ul class="stack-list"><c:forEach var="stale" items="${staleParkings}"><li><span><a class="link" href="<c:url value='/admin/facility/view'><c:param name='facilityId' value='${stale.facilityId}'/></c:url>"><c:out value="${stale.facilityName}"/></a></span><b class="text-sub"><c:out value="${stale.agoText}"/> 갱신</b></li></c:forEach></ul></div></c:otherwise></c:choose>
</div>
</div>
<div class="card" style="margin-top:20px">
<div class="card-head">
<div>
<h2>요일 · 시간대별 제보 접수</h2><span class="sub">오늘 포함 최근 28일 · 전체 항목</span>
</div>
<div class="heat-scale">적음 <span class="ramp"><i style="background:#f1f4f8"></i><i style="background:var(--seq-100)"></i><i style="background:var(--seq-250)"></i><i style="background:var(--seq-400)"></i><i style="background:var(--seq-600)"></i><i style="background:var(--seq-700)"></i></span> 많음</div>
</div><div class="card-body"><div class="heatmap" role="img" aria-label="최근 28일 요일별 시간대별 제보 접수 건수"><span></span><c:forEach var="hour" begin="0" end="23"><span class="hd">${hour}</span></c:forEach><c:forEach var="row" items="${reportHeatmap}"><span class="rh"><c:out value="${row[0].dayLabel}"/></span><c:forEach var="cell" items="${row}"><span class="cell heat-level-${cell.level}" title="${cell.dayLabel} ${cell.hourOfDay}시: ${cell.total}건" aria-label="${cell.dayLabel} ${cell.hourOfDay}시 ${cell.total}건"></span></c:forEach></c:forEach></div><p class="help">총 <fmt:formatNumber value="${reportTotal}"/>건 · 제보를 보낸 시각 기준 접수량입니다.</p></div>
</div>
</div>
<div class="grid side" style="margin-top:20px">
<div class="card">
<div class="card-head">
<h2>최근 7일 신규 가입</h2><span class="sub">가입한 날짜 기준</span>
</div><div class="card-body"><div class="bars" aria-label="최근 7일 신규 가입자 수"><c:forEach var="day" items="${signups}"><div class="bar"><b><c:out value="${day.total}"/></b><i style="height:${day.height}%"></i><fmt:formatDate value="${day.dayDate}" pattern="MM/dd"/></div></c:forEach>
</div>
</div>
</div>
<div class="card">
<div class="card-head">
<h2>오늘 그룹톡 · 제보</h2>
</div><div class="card-body"><div class="legend-row"><span>오늘 공개 그룹톡 메시지</span><b><fmt:formatNumber value="${metrics.todayMessages}"/>건</b></div>
<div class="legend-row"><span>오늘 접수 제보</span><b><fmt:formatNumber value="${metrics.todayReports}"/>건</b>
</div>
<div class="legend-row"><span>GPS 확인 통과 비율</span><b><c:choose><c:when test="${metrics.todayReports gt 0}"><fmt:formatNumber value="${metrics.todayGpsVerified * 100 / metrics.todayReports}" maxFractionDigits="0"/>%</c:when><c:otherwise>오늘 제보 없음</c:otherwise></c:choose></b>
</div>
<div class="progress"><c:if test="${metrics.todayReports gt 0}"><i style="width:${metrics.todayGpsVerified * 100 / metrics.todayReports}%"></i></c:if>
</div>
<p class="help">오늘 0시부터 지금까지 기준입니다. GPS 확인은 제보 위치가 시설 150m 안인지 본 결과입니다.</p>
</div>
</div>
</div>
<div class="grid cols-2">
<div class="card">
<div class="card-head">
<h2>공공데이터 등록 현황</h2><a class="btn sm" href="<c:url value='/admin/data/list'/>">데이터 수집</a>
</div><div class="card-body flush table-wrap"><table class="tbl"><thead><tr><th>데이터 · 활성 시설</th><th>최근 시설 등록</th><th class="num">오늘 등록</th></tr></thead><tbody><c:forEach var="source" items="${apiSources}"><tr><td><c:out value="${source.label}"/> · <fmt:formatNumber value="${source.facilities}"/>곳</td><td><c:choose><c:when test="${not empty source.lastCreatedAt}"><fmt:formatDate value="${source.lastCreatedAt}" pattern="MM-dd HH:mm"/></c:when><c:otherwise>등록 기록 없음</c:otherwise></c:choose></td><td class="num"><fmt:formatNumber value="${source.todayFacilities}"/>곳</td></tr></c:forEach></tbody></table><p class="help dashboard-note">공공데이터 출처별로 시설로 등록된 수입니다.</p></div></div>
<div class="card">
<div class="card-head">
<h2>포인트 변동 현황</h2><a class="btn sm" href="<c:url value='/admin/points'/>">포인트 관리</a>
</div><div class="card-body"><div class="legend-row"><span>오늘 지급 합계</span><b><fmt:formatNumber value="${metrics.positivePoints}"/>P</b></div>
<div class="legend-row"><span>오늘 차감 · 취소 합계</span><b><fmt:formatNumber value="${metrics.negativePoints}"/>P</b>
</div>
<div class="legend-row"><span>오늘 지급 취소</span><b><fmt:formatNumber value="${metrics.linkedNegativeTransactions}"/>건</b>
</div>
<div class="legend-row"><span>잔액이 음수인 회원</span><b><c:out value="${stats.negativeBalances}"/>명</b>
</div>
<p class="help">오늘 0시부터 지금까지 처리된 포인트 거래 기준입니다.</p>
</div>
</div>
</div>
</main>
</div>
</body>
</html>
