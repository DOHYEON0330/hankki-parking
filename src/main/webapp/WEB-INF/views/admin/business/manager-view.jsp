<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="isPark" value="${dto.facilityType eq 'PARKING'}"/>
<c:url var="facilityUrl" value="/admin/facility/view"><c:param name="facilityId" value="${dto.facilityId}"/></c:url>
<!DOCTYPE html>
<html lang="ko">
<head><c:set var="activeMenu" value="business"/><c:set var="pageTitle" value="업체 상세"/><%@ include file="/WEB-INF/views/admin/inc/head.jsp" %>
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin.css?v=5811686d46d7'/>">
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin-reference.css?v=984d78cab113'/>">
<script defer src="<c:url value='/resources/js/admin/admin.js?v=6a1e0d6cd0c2'/>"></script>
</head>
<body class="sa-app admin"><a class="sa-skip" href="#main-content">본문 바로가기</a><%@ include file="/WEB-INF/views/admin/inc/sidebar.jsp" %>
<div class="sa-workspace main"><%@ include file="/WEB-INF/views/admin/inc/header.jsp" %>
<main class="sa-main content" id="main-content" tabindex="-1"><%@ include file="/WEB-INF/views/admin/inc/messages.jsp" %>

<div class="page-head">
	<div>
		<h1>업체 상세</h1>
		<p>업체 계정과 담당 시설, 업체가 관리하는 정보를 확인하고 업체 권한을 회수합니다.</p>
	</div>
	<div class="actions"><a href="<c:url value='/admin/business/manager/list'/>" class="btn">목록으로</a></div>
</div>

<div class="grid cols-2">
	<div class="card">
		<div class="card-head">
			<h2>업체 계정</h2>
			<c:choose>
				<c:when test="${dto.usableFlag eq 'Y'}"><span class="badge info">승인</span></c:when>
				<c:otherwise><span class="badge">회수됨</span></c:otherwise>
			</c:choose>
		</div>
		<div class="card-body">
			<table class="info">
				<tr><th>아이디</th><td><c:out value="${dto.loginId}"/></td></tr>
				<tr><th>이름</th><td><c:out value="${dto.memberName}"/></td></tr>
				<tr><th>계정 상태</th><td>
					<c:choose>
						<c:when test="${dto.withdrawnFlag eq 'Y'}"><span class="badge">탈퇴</span></c:when>
						<c:when test="${dto.blockedFlag eq 'Y'}"><span class="badge danger">차단</span></c:when>
						<c:otherwise><span class="badge success">정상</span></c:otherwise>
					</c:choose>
				</td></tr>
				<tr><th>구분</th><td><span class="badge ${isPark ? 'park' : 'food'}">${isPark ? '주차장 업체' : '식당 업체'}</span></td></tr>
				<tr><th>승인일</th><td><c:out value="${dto.approvedAt}" default="-"/><c:if test="${not empty dto.processorLoginId}"> · <c:out value="${dto.processorLoginId}"/></c:if></td></tr>
				<tr><th>판단 메모</th><td><c:out value="${dto.reviewNote}" default="-"/></td></tr>
			</table>
		</div>
	</div>

	<div class="card">
		<div class="card-head">
			<h2>담당 시설</h2>
			<a href="${facilityUrl}" class="btn sm">시설 상세</a>
		</div>
		<div class="card-body">
			<table class="info">
				<tr><th>시설</th><td><c:out value="${dto.facilityName}"/> <span class="text-sub">${dto.facilityId}</span></td></tr>
				<tr><th>주소</th><td><c:out value="${facility.address}" default="-"/></td></tr>
				<tr><th>사용 상태</th><td><span class="badge ${facility.usableFlag eq 'Y' ? 'success' : ''}">${facility.usableFlag eq 'Y' ? '사용' : '미사용'}</span></td></tr>
				<tr><th>기본정보 수정일</th><td><c:out value="${facility.updatedAt}" default="-"/></td></tr>
			</table>
			<p class="help">한 계정에는 한 업체만, 한 업체에도 한 계정만 연결됩니다.</p>
		</div>
	</div>
</div>

<div class="grid cols-2" style="margin-top:20px;">
	<div class="card">
		<div class="card-head"><h2>업체가 관리하는 정보</h2></div>
		<div class="card-body">
			<c:choose>
				<c:when test="${isPark}">
					<table class="info">
						<tr><th>도면</th><td>${facility.drawingCount gt 0 ? '등록됨' : '미등록'}</td></tr>
						<tr><th>도면 저장일</th><td><c:out value="${facility.drawingSavedAt}" default="-"/></td></tr>
						<tr><th>현황 입력 방식</th><td><c:out value="${facility.statusInputMode}" default="-"/></td></tr>
						<tr><th>마지막 현황 갱신</th><td><c:out value="${facility.statusCheckedAt}" default="-"/>
							<c:choose>
								<c:when test="${facility.statusValid eq 'Y'}"><span class="badge success">유효</span></c:when>
								<c:when test="${facility.statusValid eq 'N'}"><span class="badge warning">만료</span></c:when>
							</c:choose>
						</td></tr>
						<tr><th>점유율 기반 혼잡도</th><td><c:out value="${facility.statusCrowdLevel}" default="-"/><c:if test="${not empty facility.statusOccupiedRate}"> <span class="text-sub">(점유율 ${facility.statusOccupiedRate}% · 서버 산정)</span></c:if></td></tr>
					</table>
				</c:when>
				<c:otherwise>
					<table class="info">
						<tr><th>음식 종류</th><td><c:out value="${facility.foodType}" default="-"/></td></tr>
						<tr><th>메뉴</th><td><fmt:formatNumber value="${facility.menuCount}"/>개</td></tr>
						<tr><th>리뷰</th><td><fmt:formatNumber value="${facility.reviewCount}"/>개</td></tr>
						<tr><th>평점</th><td><c:out value="${facility.reviewAvg}" default="-"/></td></tr>
					</table>
				</c:otherwise>
			</c:choose>
		</div>
	</div>

	<div class="card">
		<div class="card-head">
			<h2>${isPark ? '현재 주차 현황' : '영업 정보'}</h2>
			<c:if test="${isPark}"><span class="sub">마지막 갱신 후 20분 동안만 유효</span></c:if>
		</div>
		<div class="card-body">
			<c:choose>
				<c:when test="${isPark}">
					<div class="kpi-row" style="grid-template-columns:repeat(2, 1fr);">
						<div><span>빈자리</span><b class="text-success"><c:out value="${facility.statusFreeSpaces}" default="-"/></b></div>
						<div><span>기준 면수</span><b><c:out value="${facility.statusBaseSpaces}" default="-"/></b></div>
					</div>
					<table class="info">
						<tr><th>API 면수</th><td><c:out value="${facility.totalSpaces}" default="-"/>면 <span class="text-sub">(도면 면수와 구분해 표시)</span></td></tr>
					</table>
					<p class="help">이용 불가 · 미확인은 빈자리로 계산하지 않습니다.</p>
				</c:when>
				<c:otherwise>
					<table class="info">
						<tr><th>소개</th><td><c:out value="${facility.introText}" default="-"/></td></tr>
						<tr><th>주차 안내</th><td><c:out value="${facility.parkingText}" default="-"/></td></tr>
					</table>
				</c:otherwise>
			</c:choose>
		</div>
	</div>
</div>

<c:if test="${dto.usableFlag eq 'Y' and not empty dto.applicationId}">
	<div class="card" style="margin-top:20px;">
		<div class="card-body" style="display:flex; align-items:center; justify-content:space-between; gap:16px; flex-wrap:wrap;">
			<div>
				<div class="bold">업체 권한 회수</div>
				<div class="text-sub" style="font-size:13px;">회수하면 계정은 일반 회원으로 돌아가고 시설은 담당 업체가 없는 상태가 됩니다. (F-03-03)</div>
			</div>
			<button type="button" class="btn danger" data-modal="revokeModal">권한 회수</button>
		</div>
	</div>
	<c:set var="revokeModalId" value="revokeModal"/>
	<c:set var="revokeApplicationId" value="${dto.applicationId}"/>
	<%@ include file="/WEB-INF/views/admin/business/inc/revoke-modal.jsp" %>
</c:if>

</main><%@ include file="/WEB-INF/views/admin/inc/footer.jsp" %>
</div>
</body>
</html>
