<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="ko">
<head><c:set var="activeMenu" value="data"/><c:set var="pageTitle" value="데이터 수집 관리"/><%@ include file="/WEB-INF/views/admin/inc/head.jsp" %>
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin.css?v=5811686d46d7'/>">
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin-reference.css?v=776731dba626'/>">
<script defer src="<c:url value='/resources/js/admin/admin.js?v=6a1e0d6cd0c2'/>"></script>
</head>
<body class="sa-app admin"><a class="sa-skip" href="#main-content">본문 바로가기</a><%@ include file="/WEB-INF/views/admin/inc/sidebar.jsp" %>
<div class="sa-workspace main"><%@ include file="/WEB-INF/views/admin/inc/header.jsp" %>
<main class="sa-main content" id="main-content" tabindex="-1"><%@ include file="/WEB-INF/views/admin/inc/messages.jsp" %>

<div class="page-head">
	<div>
		<h1>데이터 수집 관리</h1>
		<p>식당 · 주차장 기본정보의 수집 결과와 오류, 신규 시설의 중복 의심 건을 확인합니다.</p>
	</div>
</div>

<div class="grid cols-2">
	<c:forEach items="${sources}" var="src">
		<div class="card source">
			<div class="head">
				<div>
					<div class="name">${src.sourceType eq 'RESTAURANT_API' ? '식당 기본정보 API' : src.sourceType eq 'PARKING_API' ? '주차장 기본정보 API' : src.sourceType}</div>
					<div class="org">${src.sourceType eq 'PARKING_API' ? '한국교통안전공단_주차정보 제공 API' : '서울시 일반음식점 인허가 정보'}</div>
				</div>
				<span class="badge">${src.facilityCount gt 0 ? '시설 등록됨' : '등록 전'}</span>
			</div>
			<dl>
				<dt>수집 지역</dt><dd>서울특별시 전체</dd>
				<dt>최근 등록</dt><dd>${empty src.lastRegisteredAt ? '-' : src.lastRegisteredAt}</dd>
				<dt>원천 자료</dt><dd><fmt:formatNumber value="${src.rawCount}"/>건</dd>
				<dt>시설로 등록</dt><dd class="text-success"><fmt:formatNumber value="${src.facilityCount}"/>건</dd>
				<dt>등록되지 않은 원천</dt><dd class="${src.unregisteredCount gt 0 ? 'text-warning' : ''}"><fmt:formatNumber value="${src.unregisteredCount}"/>건</dd>
			</dl>
		</div>
	</c:forEach>
</div>

<div class="card" style="margin-top:20px;">
	<nav class="sa-tabs tabs" aria-label="데이터 수집 분류">
		<a class="${tab eq 'log' ? 'is-active' : ''}" href="<c:url value='/admin/data/list'/>">수집 이력</a>
		<a class="${tab eq 'error' ? 'is-active' : ''}" href="<c:url value='/admin/data/list?tab=error'/>">오류 · 정제 제외</a>
		<a class="${tab eq 'dup' ? 'is-active' : ''}" href="<c:url value='/admin/data/list?tab=dup'/>">신규 중복 의심</a>
	</nav>

	<c:choose>
		<c:when test="${tab eq 'error'}">
			<div class="table-wrap">
				<table class="tbl">
					<thead><tr><th>발생</th><th>데이터</th><th>유형</th><th>내용</th></tr></thead>
					<tbody><tr><td colspan="4"><div class="empty">수집 기능과 오류 기록 방식이 정해지면 표시됩니다.</div></td></tr></tbody>
				</table>
			</div>
		</c:when>
		<c:when test="${tab eq 'dup'}">
			<div class="toolbar">
				<span>새로 추가된 시설 중 기존 시설과 <b>주소 · 좌표가 같거나 가까운</b> 건입니다. 이름이 같다는 이유만으로 중복으로 보지 않습니다.</span>
			</div>
			<div class="table-wrap">
				<table class="tbl">
					<thead><tr><th>추가일</th><th>신규 시설</th><th>기존 시설</th><th class="num">거리</th><th>판단 근거</th><th class="center">처리</th></tr></thead>
					<tbody><tr><td colspan="6"><div class="empty">중복 판단 기준(F-31-02)이 정해지면 표시됩니다.</div></td></tr></tbody>
				</table>
			</div>
		</c:when>
		<c:otherwise>
			<div class="table-wrap">
				<table class="tbl">
					<thead>
						<tr>
							<th>수집 시각</th>
							<th>데이터</th>
							<th class="num">원천 응답</th>
							<th class="num">신규 추가</th>
							<th class="num">건너뜀</th>
							<th class="num">정제 제외</th>
							<th>결과</th>
						</tr>
					</thead>
					<tbody><tr><td colspan="7"><div class="empty">수집 실행 기록은 아직 저장하지 않아요. 위 건수는 현재 DB 기준이에요.</div></td></tr></tbody>
				</table>
			</div>
		</c:otherwise>
	</c:choose>
</div>

</main><%@ include file="/WEB-INF/views/admin/inc/footer.jsp" %>
</div>
</body>
</html>
