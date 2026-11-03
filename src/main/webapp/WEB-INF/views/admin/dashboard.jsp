<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="ko">
<head><%@ include file="/WEB-INF/views/admin/inc/head.jsp" %>
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin.css?v=5811686d46d7'/>">
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin-reference.css?v=99770a9133c4'/>">
<script defer src="<c:url value='/resources/js/admin/admin.js?v=26668e0d5637'/>">
</script>
</head>
<body class="sa-app admin"><a class="sa-skip" href="#main-content">본문 바로가기</a><%@ include file="/WEB-INF/views/admin/inc/sidebar.jsp" %>
<div class="sa-workspace main"><%@ include file="/WEB-INF/views/admin/inc/header.jsp" %>
<main class="sa-main content" id="main-content" tabindex="-1"><%@ include file="/WEB-INF/views/admin/inc/messages.jsp" %>
<div class="page-head">
<div>
<h1>서비스 관리자 홈</h1>
<p>회원 · 업체 · 시설 · 콘텐츠 · 포인트 현황과 처리할 일을 한 화면에서 보고 분석합니다.</p>
</div>
<form class="actions" method="get" action="<c:url value='/admin/dashboard'/>"><span class="text-sub" style="align-self:center">기준 <fmt:formatDate value="${stats.generatedAt}" pattern="yyyy-MM-dd HH:mm"/></span><button class="btn" type="submit">새로고침</button>
</form>
</div>
<div class="stats">
<div class="stat">
<div class="label">전체 회원</div>
<div class="value"><fmt:formatNumber value="${stats.members}"/><small>명</small>
</div>
<div class="delta up">▲ 오늘 신규 <c:out value="${signups[6].total}"/>명</div>
</div>
<div class="stat">
<div class="label">업체 계정</div>
<div class="value"><fmt:formatNumber value="${stats.businessAccounts}"/><small>개</small>
</div>
<div class="delta">활성 담당 관계 기준</div>
</div>
<div class="stat">
<div class="label">등록 시설 (공개 중)</div>
<div class="value"><fmt:formatNumber value="${stats.facilities}"/><small>곳</small>
</div>
<div class="delta">사용 중인 식당 · 주차장</div>
</div>
<div class="stat">
<div class="label">오늘 게시글 · 리뷰</div>
<div class="value"><fmt:formatNumber value="${stats.todayContents}"/><small>건</small>
</div>
<div class="delta">DB 서버 오늘 · 노출 자료</div>
</div>
</div>
<div class="stats">
<div class="stat alert">
<div class="label">업체 권한 신청 대기</div>
<div class="value"><c:out value="${stats.pendingApplications}"/><small>건</small>
</div>
<div class="delta">업체 담당자 화면 연동 대기</div>
</div><a class="stat alert" href="<c:url value='/admin/reviews/requests'/>">
<div class="label">업체 리뷰 요청</div>
<div class="value"><c:out value="${stats.pendingRequests}"/><small>건</small>
</div>
<div class="delta">대기 중인 활성 요청</div></a><a class="stat alert" href="<c:url value='/admin/suggestions'/>">
<div class="label">미답변 건의</div>
<div class="value"><c:out value="${stats.waitingSuggestions}" default="—"/><small>건</small>
</div>
<div class="delta">건의 종류 설정 시 조회</div></a>
<div class="stat alert">
<div class="label">데이터 확인 대상</div>
<div class="value">—<small>건</small>
</div>
<div class="delta">정제 상태 계약 연동 대기</div>
</div>
</div>
<div class="viz">
<div class="grid side">
<div class="card">
<div class="card-head">
<div>
<h2>업체 계정 추이</h2><span class="sub">신규 승인 · 권한 회수 집계</span>
</div>
<div class="chart-tools">
<div class="segmented"><button type="button" class="active" disabled>월별</button><button type="button" disabled>주별</button>
</div><button class="btn sm" type="button" disabled>표 보기</button>
</div>
</div><div class="card-body"><div class="chart-legend" style="margin-bottom:10px"><span><i style="background:var(--series-food)"></i>식당 업체 신규</span><span><i style="background:var(--series-park)"></i>주차장 업체 신규</span></div><div class="chart-box reference-pending">
<p>업체 종류 코드와 승인·회수 집계 계약을 연결한 후 추이를 표시합니다. 원본의 예시 수치는 운영 데이터로 사용하지 않습니다.</p>
</div>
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
<h2>요일 · 시간대별 혼잡도 제보</h2><span class="sub">최근 4주 합계</span>
</div>
<div class="heat-scale">적음 <span class="ramp"><i style="background:#f1f4f8"></i><i style="background:var(--seq-100)"></i><i style="background:var(--seq-250)"></i><i style="background:var(--seq-400)"></i><i style="background:var(--seq-600)"></i><i style="background:var(--seq-700)"></i></span> 많음</div>
</div><div class="card-body"><div class="reference-pending"><p>제보 분류·집계 기준 연결 후 표시합니다. 근거가 없는 제보 건수나 GPS 통과 비율은 생성하지 않습니다.</p></div></div>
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
</div><div class="card-body"><div class="legend-row"><span>그룹톡 메시지</span><b>—</b></div><div class="progress">
</div>
<div class="legend-row"><span>형식 제보 (혼잡도)</span><b>—</b>
</div>
<div class="progress">
</div>
<div class="legend-row"><span>GPS 확인 통과 비율</span><b>—</b>
</div>
<div class="progress">
</div>
<div class="legend-row"><span>자유채팅 추출 후보 → 인정</span><b>—</b>
</div>
<p class="help">채팅·제보 담당자의 집계 계약 연동 대기</p>
</div>
</div>
</div>
<div class="grid cols-2">
<div class="card">
<div class="card-head">
<h2>API 수집 상태</h2><button class="btn sm" type="button" disabled>상세 보기</button>
</div><div class="card-body flush table-wrap"><table class="tbl"><thead><tr><th>데이터</th><th>최근 수집</th><th class="num">신규 추가</th><th>상태</th></tr></thead><tbody><tr><td>식당 기본정보</td><td>—</td><td class="num">—</td><td><span class="badge warning">연동 대기</span></td></tr><tr><td>주차장 기본정보</td><td>—</td><td class="num">—</td><td><span class="badge warning">연동 대기</span></td></tr></tbody></table></div></div>
<div class="card">
<div class="card-head">
<h2>포인트 현황</h2><a class="btn sm" href="<c:url value='/admin/points'/>">포인트 관리</a>
</div><div class="card-body"><div class="legend-row"><span>오늘 자동 지급 · 리뷰</span><b>—</b></div><div class="progress">
</div>
<div class="legend-row"><span>오늘 자동 지급 · 인정 제보</span><b>—</b>
</div>
<div class="progress">
</div>
<div class="legend-row"><span>한도 초과로 지급 안 함</span><b>—</b>
</div>
<div class="progress">
</div>
<div class="legend-row"><span>음수 잔액 회원</span><b><c:out value="${stats.negativeBalances}"/>명</b>
</div>
<p class="help">지급·취소·한도 집계는 포인트 담당자 계약 연동 대기</p>
</div>
</div>
</div>
</main>
</div>
</body>
</html>
