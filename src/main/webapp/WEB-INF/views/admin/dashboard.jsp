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
<div class="label">활성 회원</div>
<div class="value"><fmt:formatNumber value="${stats.members}"/><small>명</small>
</div>
<div class="delta up">▲ 오늘 신규 <c:out value="${signups[6].total}"/>명</div>
</a>
<a class="stat" href="<c:url value='/admin/business/manager/list'/>">
<div class="label">업체 계정</div>
<div class="value"><fmt:formatNumber value="${stats.businessAccounts}"/><small>개</small>
</div>
<div class="delta">활성 담당 관계 기준</div>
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
<div class="delta">DB 서버 오늘 · 노출 자료</div>
</a>
</div>
<div class="stats">
<a class="stat alert" href="<c:url value='/admin/business/application/list'/>">
<div class="label">업체 권한 신청 대기</div>
<div class="value"><c:out value="${stats.pendingApplications}"/><small>건</small>
</div>
<div class="delta">사용 중인 대기 신청 기록</div>
</a><a class="stat alert" href="<c:url value='/admin/reviews/requests'/>">
<div class="label">업체 리뷰 요청</div>
<div class="value"><c:out value="${stats.pendingRequests}"/><small>건</small>
</div>
<div class="delta">대기 중인 활성 요청</div></a><a class="stat alert" href="<c:url value='/admin/suggestions?status=WAITING'/>">
<div class="label">미답변 건의</div>
<div class="value"><c:out value="${stats.waitingSuggestions}" default="—"/><small>건</small>
</div>
<div class="delta">건의 종류 설정 시 조회</div></a>
<a class="stat alert" href="<c:url value='/admin/data/list'/>">
<div class="label">데이터 확인 대상</div>
<div class="value">—<small>건</small>
</div>
<div class="delta">정제 상태 계약 연동 대기</div>
</a>
</div>
<div class="viz">
<div class="grid side">
<div class="card">
<div class="card-head">
<div>
<h2>업체 승인 · 회수 추이</h2><span class="sub">사용 중인 신청 기록 · 처리 일시 기준</span>
</div>
<div class="chart-tools">
<form class="segmented" method="get" action="<c:url value='/admin/dashboard'/>"><button type="submit" name="businessPeriod" value="MONTH" class="${businessPeriod eq 'MONTH' ? 'active' : ''}">월별</button><button type="submit" name="businessPeriod" value="WEEK" class="${businessPeriod eq 'WEEK' ? 'active' : ''}">주별</button></form>
</div>
</div><div class="card-body"><div class="chart-legend" style="margin-bottom:10px"><span><i style="background:var(--series-food)"></i>승인 시각 기록</span><span><i style="background:var(--series-park)"></i>권한 회수 시각 기록</span></div>
<div class="business-chart" role="img" aria-label="최근 6개 기간의 업체 승인과 회수 기록. 정확한 수치는 아래 표에서 확인할 수 있습니다."><c:forEach var="row" items="${businessRows}"><div class="business-bucket"><div class="business-columns"><span class="business-column approvals" style="height:${row.approvalHeight}%"><b><fmt:formatNumber value="${row.approvals}"/></b></span><span class="business-column revocations" style="height:${row.revocationHeight}%"><b><fmt:formatNumber value="${row.revocations}"/></b></span></div><span class="period-label"><fmt:formatDate value="${row.periodStart}" pattern="${businessPeriod eq 'MONTH' ? 'yyyy/MM' : 'MM/dd'}"/>${businessPeriod eq 'WEEK' ? ' 주' : ''}</span></div></c:forEach></div>
<details class="business-table"><summary class="btn sm">표 보기</summary><table class="tbl"><caption class="sa-visually-hidden">기간별 승인·회수 시각 기록</caption><thead><tr><th>기간 시작</th><th>승인 기록</th><th>회수 기록</th></tr></thead><tbody><c:forEach var="row" items="${businessRows}"><tr><td><fmt:formatDate value="${row.periodStart}" pattern="yyyy-MM-dd"/></td><td><fmt:formatNumber value="${row.approvals}"/>건</td><td><fmt:formatNumber value="${row.revocations}"/>건</td></tr></c:forEach></tbody></table></details>
<p class="help">신청 행의 승인·회수 시각을 집계합니다. 고유 계정 수나 식당·주차장별 분류가 아닙니다. 주별은 월요일 시작입니다.</p>
</div>
</div>
<div class="card">
<div class="card-head">
<h2>주차장 현황 유효 상태</h2><span class="sub">20분 기준</span>
</div><div class="card-body"><div class="text-sub" style="font-size:12px">마지막 현황 갱신 후 20분이 지나면 이용자 화면에서 현황을 숨깁니다.</div><div class="stack-bar" style="background:var(--muted-soft);border-radius:4px" aria-label="현황 집계 연동 대기">
</div>
<ul class="stack-list">
<li><span><i style="background:var(--success)"></i>유효 (20분 이내)</span><b>—</b>
</li>
<li><span><i style="background:var(--warning)"></i>만료 (20분 초과)</span><b>—</b>
</li>
<li><span><i style="background:var(--muted)"></i>미입력</span><b>—</b>
</li>
</ul>
</div>
<div class="card-head" style="border-top:1px solid var(--border)">
<h2 style="font-size:14px">현황 만료가 오래된 주차장</h2>
</div>
<div class="empty">주차 현황 조회 계약 연동 대기</div>
</div>
</div>
<div class="card" style="margin-top:20px">
<div class="card-head">
<div>
<h2>요일 · 시간대별 제보 접수</h2><span class="sub">오늘 포함 최근 28일 · 전체 항목</span>
</div>
<div class="heat-scale">적음 <span class="ramp"><i style="background:#f1f4f8"></i><i style="background:var(--seq-100)"></i><i style="background:var(--seq-250)"></i><i style="background:var(--seq-400)"></i><i style="background:var(--seq-600)"></i><i style="background:var(--seq-700)"></i></span> 많음</div>
</div><div class="card-body"><div class="heatmap" role="img" aria-label="최근 28일 요일별 시간대별 제보 접수 건수"><span></span><c:forEach var="hour" begin="0" end="23"><span class="hd">${hour}</span></c:forEach><c:forEach var="row" items="${reportHeatmap}"><span class="rh"><c:out value="${row[0].dayLabel}"/></span><c:forEach var="cell" items="${row}"><span class="cell heat-level-${cell.level}" title="${cell.dayLabel} ${cell.hourOfDay}시: ${cell.total}건" aria-label="${cell.dayLabel} ${cell.hourOfDay}시 ${cell.total}건"></span></c:forEach></c:forEach></div><p class="help">총 <fmt:formatNumber value="${reportTotal}"/>건 · 원본 제보 시각 기준 접수량이며 인정 건수·현재 혼잡도를 의미하지 않습니다. 혼잡도 항목·인정 상태 코드는 연동 대기입니다.</p></div>
</div>
</div>
<div class="grid side" style="margin-top:20px">
<div class="card">
<div class="card-head">
<h2>최근 7일 신규 가입</h2><span class="sub">DB 서버 일자 기준</span>
</div><div class="card-body"><div class="bars" aria-label="최근 7일 신규 가입자 수"><c:forEach var="day" items="${signups}"><div class="bar"><b><c:out value="${day.total}"/></b><i style="height:${day.height}%"></i><fmt:formatDate value="${day.dayDate}" pattern="MM/dd"/></div></c:forEach>
</div>
</div>
</div>
<div class="card">
<div class="card-head">
<h2>오늘 그룹톡 · 제보</h2>
</div><div class="card-body"><div class="legend-row"><span>오늘 공개 그룹톡 메시지</span><b><fmt:formatNumber value="${metrics.todayMessages}"/>건</b></div><div class="progress">
</div>
<div class="legend-row"><span>오늘 접수 제보 (전체 항목)</span><b><fmt:formatNumber value="${metrics.todayReports}"/>건</b>
</div>
<div class="progress">
</div>
<div class="legend-row"><span>GPS 확인 통과 비율</span><b>—</b>
</div>
<div class="progress">
</div>
<div class="legend-row"><span>자유채팅 추출 후보 → 인정</span><b>—</b>
</div>
<p class="help">메시지 전송·원본 제보 시각 기준입니다. GPS 통과·형식/자유 분류·인정 상태는 계약 확인 전 집계하지 않습니다.</p>
</div>
</div>
</div>
<div class="grid cols-2">
<div class="card">
<div class="card-head">
<h2>API 원본 연결 현황</h2><button class="btn sm" type="button" disabled>수집 기록 연동 대기</button>
</div><div class="card-body flush table-wrap"><table class="tbl"><thead><tr><th>데이터 · 활성 시설</th><th>최근 시설 등록</th><th class="num">오늘 등록</th><th>수집 작업 상태</th></tr></thead><tbody><c:forEach var="source" items="${apiSources}"><tr><td><c:out value="${source.label}"/> · <fmt:formatNumber value="${source.facilities}"/>곳</td><td><c:choose><c:when test="${not empty source.lastCreatedAt}"><fmt:formatDate value="${source.lastCreatedAt}" pattern="MM-dd HH:mm"/></c:when><c:otherwise>등록 기록 없음</c:otherwise></c:choose></td><td class="num"><fmt:formatNumber value="${source.todayFacilities}"/>곳</td><td><span class="badge warning">연동 대기</span></td></tr></c:forEach></tbody></table><p class="help dashboard-note">원본 키가 연결된 시설 등록 기록입니다. 실제 수집 실행 시각·성공·실패·배치 신규 건수는 작업 이력이 없어 표시하지 않습니다.</p></div></div>
<div class="card">
<div class="card-head">
<h2>포인트 변동 현황</h2><a class="btn sm" href="<c:url value='/admin/points'/>">포인트 관리</a>
</div><div class="card-body"><div class="legend-row"><span>오늘 양수 변동 합계</span><b><fmt:formatNumber value="${metrics.positivePoints}"/>P</b></div><div class="progress">
</div>
<div class="legend-row"><span>오늘 음수 변동 합계</span><b><fmt:formatNumber value="${metrics.negativePoints}"/>P</b>
</div>
<div class="progress">
</div>
<div class="legend-row"><span>오늘 원거래 연결 음수 기록</span><b><fmt:formatNumber value="${metrics.linkedNegativeTransactions}"/>건</b>
</div>
<div class="progress">
</div>
<div class="legend-row"><span>음수 잔액 회원</span><b><c:out value="${stats.negativeBalances}"/>명</b>
</div>
<p class="help">전체 거래의 처리 시각·금액 부호 기준입니다. 리뷰/제보별 자동 지급·취소 종류·한도 초과 건수는 코드와 별도 기록 계약 확인 전 집계하지 않습니다.</p>
</div>
</div>
</div>
</main>
</div>
</body>
</html>
