<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="isPark" value="${search.facilityType eq 'PARKING'}" />
<!DOCTYPE html>
<html lang="ko">
<head><c:set var="activeMenu" value="facility"/><c:set var="pageTitle" value="시설 관리"/><%@ include file="/WEB-INF/views/admin/inc/head.jsp" %>
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin.css?v=5811686d46d7'/>">
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin-reference.css?v=99770a9133c4'/>">
<script defer src="<c:url value='/resources/js/admin/admin.js?v=ecbaee2447a3'/>"></script>
</head>
<body class="sa-app admin"><a class="sa-skip" href="#main-content">본문 바로가기</a><%@ include file="/WEB-INF/views/admin/inc/sidebar.jsp" %>
<div class="sa-workspace main"><%@ include file="/WEB-INF/views/admin/inc/header.jsp" %>
<main class="sa-main content" id="main-content" tabindex="-1"><%@ include file="/WEB-INF/views/admin/inc/messages.jsp" %>

	<section class="sa-page-head page-head">
		<div>
			<p class="sa-eyebrow">FACILITY</p>
			<h1>시설 관리</h1>
			<p>맛집 · 주차장 목록을 조회합니다. 서비스 노출(사용 상태)은 시설 상세에서 바꿉니다.</p>
		</div>
	</section>

	<%-- 위쪽 숫자 카드 (TestMain admin/place/list.jsp) --%>
	<div class="sa-metrics stats">
		<div class="sa-metric sa-card stat">
			<span>맛집 (사용 / 전체)</span>
			<strong>${stats.restaurantUsable} <small>/ ${stats.restaurantTotal}</small></strong>
		</div>
		<div class="sa-metric sa-card stat">
			<span>주차장 (사용 / 전체)</span>
			<strong>${stats.parkingUsable} <small>/ ${stats.parkingTotal}</small></strong>
		</div>
		<div class="sa-metric sa-card stat">
			<span>담당 업체 연결 시설</span>
			<strong>${stats.linkedCount} <small>곳</small></strong>
		</div>
	</div>

	<section class="sa-card card">
		<%-- 탭: 맛집 / 주차장 --%>
		<nav class="sa-tabs tabs" aria-label="시설 종류">
			<a class="${isPark ? '' : 'is-active'}" href="<c:url value='/admin/facility/list'/>">
				맛집 (${stats.restaurantTotal})
			</a>
			<a class="${isPark ? 'is-active' : ''}" href="<c:url value='/admin/facility/list?facilityType=PARKING'/>">
				주차장 (${stats.parkingTotal})
			</a>
		</nav>

		<form class="sa-filters toolbar" method="get" action="<c:url value='/admin/facility/list'/>">
			<input type="hidden" name="facilityType" value="<c:out value='${search.facilityType}'/>">
			<div class="sa-field field">
				<label for="facility-district">구</label>
				<select class="select" id="facility-district" name="districtName">
					<option value="">전체</option>
					<c:forEach items="${districts}" var="district">
						<option value="<c:out value='${district}'/>" ${search.districtName eq district ? 'selected' : ''}><c:out value="${district}" /></option>
					</c:forEach>
				</select>
			</div>
			<div class="sa-field field">
				<label for="facility-usable">사용 상태</label>
				<select class="select" id="facility-usable" name="usableFlag">
					<option value="">전체</option>
					<option value="Y" ${search.usableFlag eq 'Y' ? 'selected' : ''}>사용</option>
					<option value="N" ${search.usableFlag eq 'N' ? 'selected' : ''}>미사용</option>
				</select>
			</div>
			<div class="sa-field field">
				<label for="facility-manager">담당 업체</label>
				<select class="select" id="facility-manager" name="manager">
					<option value="">전체</option>
					<option value="linked" ${search.manager eq 'linked' ? 'selected' : ''}>연결됨</option>
					<option value="unlinked" ${search.manager eq 'unlinked' ? 'selected' : ''}>미연결</option>
				</select>
			</div>
			<div class="sa-field sa-field-grow field grow">
				<label for="facility-keyword">검색어</label>
				<input class="input" type="text" id="facility-keyword" name="keyword" value="<c:out value='${search.keyword}'/>" placeholder="${isPark ? '주차장명' : '상호명'} · 주소 · 시설 번호">
			</div>
			<div class="sa-filter-actions">
				<button class="sa-button sa-button-dark btn primary" type="submit">검색</button>
				<c:url var="resetUrl" value="/admin/facility/list">
					<c:if test="${isPark}"><c:param name="facilityType" value="PARKING" /></c:if>
				</c:url>
				<a class="sa-button btn" href="${resetUrl}">초기화</a>
			</div>
		</form>
		<p class="sa-muted text-sub"><span class="sa-count">${fn:length(list)}</span>건 (최근 수정 순 최대 100건)</p>

		<div class="sa-table-scroll table-wrap">
			<table class="sa-table tbl">
				<thead>
					<tr>
						<th scope="col" class="sa-col-id">번호</th>
						<th scope="col">${isPark ? '주차장명' : '상호명'}</th>
						<th scope="col">주소</th>
						<c:choose>
							<c:when test="${isPark}">
								<th scope="col">API 면수</th>
								<th scope="col">도면</th>
								<th scope="col">업체 현황</th>
							</c:when>
							<c:otherwise>
								<th scope="col">평점</th>
								<th scope="col">리뷰</th>
							</c:otherwise>
						</c:choose>
						<th scope="col">담당 업체</th>
						<th scope="col">운영 상태</th>
						<th scope="col">최종 수정</th>
						<th scope="col">서비스 노출</th>
					</tr>
				</thead>
				<tbody>
					<c:forEach items="${list}" var="dto">
						<tr>
							<td class="sa-monospace">${dto.facilityId}</td>
							<td class="sa-table-title">
								<c:url var="viewUrl" value="/admin/facility/view">
									<c:param name="facilityId" value="${dto.facilityId}" />
								</c:url>
								<a href="${viewUrl}"><c:out value="${dto.facilityName}" /></a>
							</td>
							<td><c:out value="${dto.address}" default="-" /></td>
							<c:choose>
								<c:when test="${isPark}">
									<td><c:out value="${dto.totalSpaces}" default="-" /></td>
									<td>${dto.drawingCount > 0 ? '있음' : '없음'}</td>
									<td>
										<c:choose>
											<c:when test="${dto.statusValid eq 'Y'}"><span class="sa-badge sa-badge-success badge">유효</span></c:when>
											<c:when test="${dto.statusValid eq 'N'}"><span class="sa-badge sa-badge-warning badge">만료</span></c:when>
											<c:otherwise><span class="sa-muted text-sub">없음</span></c:otherwise>
										</c:choose>
									</td>
								</c:when>
								<c:otherwise>
									<td><c:out value="${dto.reviewAvg}" default="-" /></td>
									<td>${dto.reviewCount}</td>
								</c:otherwise>
							</c:choose>
							<td><c:out value="${dto.managerLoginId}" default="미연결" /></td>
							<td>
								<c:choose>
									<c:when test="${dto.operationStatus eq 'OPEN'}"><span class="sa-badge sa-badge-success badge">${isPark ? '운영 중' : '영업 중'}</span></c:when>
									<c:otherwise><c:out value="${dto.operationStatus}" /></c:otherwise>
								</c:choose>
							</td>
							<td class="sa-nowrap">${dto.updatedAt}</td>
							<td>
								<c:choose>
									<c:when test="${dto.usableFlag eq 'Y'}"><span class="sa-badge sa-badge-success badge">노출</span></c:when>
									<c:otherwise><span class="sa-badge sa-badge-neutral badge">숨김</span></c:otherwise>
								</c:choose>
							</td>
						</tr>
					</c:forEach>
					<c:if test="${empty list}">
						<tr>
							<td colspan="${isPark ? 10 : 9}" class="sa-empty-cell">
								<div class="sa-empty empty">
									<c:choose>
										<c:when test="${not empty search.districtName or not empty search.usableFlag or not empty search.manager or not empty search.keyword}">
											<strong>검색 조건에 맞는 시설이 없습니다.</strong>
										</c:when>
										<c:otherwise>
											<strong>등록된 ${isPark ? '주차장' : '맛집'}이 없습니다.</strong>
										</c:otherwise>
									</c:choose>
								</div>
							</td>
						</tr>
					</c:if>
				</tbody>
			</table>
		</div>
	</section>

	</main><%@ include file="/WEB-INF/views/admin/inc/footer.jsp" %>
</div>
</body>
</html>
