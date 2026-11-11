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
		<p>식당 · 주차장 기본정보 원천 자료가 시설로 얼마나 등록됐는지 확인합니다. 수치는 현재 DB 기준입니다.</p>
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

</main><%@ include file="/WEB-INF/views/admin/inc/footer.jsp" %>
</div>
</body>
</html>
