<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="isPark" value="${search.facilityType eq 'PARKING'}"/>
<!DOCTYPE html>
<html lang="ko">
<head><c:set var="activeMenu" value="facility"/><c:set var="pageTitle" value="시설 관리"/><%@ include file="/WEB-INF/views/admin/inc/head.jsp" %>
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin.css?v=5811686d46d7'/>">
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin-reference.css?v=776731dba626'/>">
<script defer src="<c:url value='/resources/js/admin/admin.js?v=6a1e0d6cd0c2'/>"></script>
</head>
<body class="sa-app admin"><a class="sa-skip" href="#main-content">본문 바로가기</a><%@ include file="/WEB-INF/views/admin/inc/sidebar.jsp" %>
<div class="sa-workspace main"><%@ include file="/WEB-INF/views/admin/inc/header.jsp" %>
<main class="sa-main content" id="main-content" tabindex="-1"><%@ include file="/WEB-INF/views/admin/inc/messages.jsp" %><c:if test="${not empty message}"><div class="sa-alert sa-alert-info" role="status"><c:out value="${message}"/></div></c:if>

<div class="page-head">
	<div>
		<h1>시설 관리</h1>
		<p>맛집 · 주차장 목록을 조회합니다. 서비스 노출(사용 상태)은 시설 상세에서 바꿉니다. 확인된 폐업은 일반 검색에서 제외됩니다.</p>
	</div>
</div>

<div class="stats">
	<a class="stat" href="<c:url value='/admin/facility/list'/>"><div class="label">맛집 (사용 / 전체)</div><div class="value"><fmt:formatNumber value="${empty stats.restaurantUsable ? 0 : stats.restaurantUsable}"/><small>/ <fmt:formatNumber value="${empty stats.restaurantTotal ? 0 : stats.restaurantTotal}"/></small></div></a>
	<a class="stat" href="<c:url value='/admin/facility/list?facilityType=PARKING'/>"><div class="label">주차장 (사용 / 전체)</div><div class="value"><fmt:formatNumber value="${empty stats.parkingUsable ? 0 : stats.parkingUsable}"/><small>/ <fmt:formatNumber value="${empty stats.parkingTotal ? 0 : stats.parkingTotal}"/></small></div></a>
	<a class="stat" href="<c:url value='/admin/business/manager/list?status=active'/>"><div class="label">담당 업체 연결 시설</div><div class="value"><fmt:formatNumber value="${empty stats.linkedCount ? 0 : stats.linkedCount}"/><small>곳</small></div></a>
	<a class="stat alert" href="<c:url value='/admin/facility/list?dataStatus=check'/>"><div class="label">운영 확인 필요</div><div class="value"><fmt:formatNumber value="${empty stats.checkCount ? 0 : stats.checkCount}"/><small>건</small></div></a>
</div>

<div class="card">
	<nav class="sa-tabs tabs" aria-label="시설 종류">
		<a class="${isPark ? '' : 'is-active'}" href="<c:url value='/admin/facility/list'/>">맛집 <span class="count"><fmt:formatNumber value="${empty stats.restaurantTotal ? 0 : stats.restaurantTotal}"/></span></a>
		<a class="${isPark ? 'is-active' : ''}" href="<c:url value='/admin/facility/list?facilityType=PARKING'/>">주차장 <span class="count"><fmt:formatNumber value="${empty stats.parkingTotal ? 0 : stats.parkingTotal}"/></span></a>
	</nav>

	<div class="card-body" style="border-bottom:1px solid var(--border);">
		<form class="filter" method="get" action="<c:url value='/admin/facility/list'/>">
			<input type="hidden" name="facilityType" value="<c:out value='${search.facilityType}'/>">
			<div class="field">
				<label for="facility-district">구</label>
				<select class="select" id="facility-district" name="districtName">
					<option value="">전체</option>
					<c:forEach items="${districts}" var="district">
						<option value="<c:out value='${district}'/>" ${search.districtName eq district ? 'selected' : ''}><c:out value="${district}"/></option>
					</c:forEach>
				</select>
			</div>
			<c:if test="${isPark}">
				<div class="field">
					<label for="facility-fresh">주차 현황</label>
					<select class="select" id="facility-fresh" name="fresh">
						<option value="">전체</option>
						<option value="valid" ${search.fresh eq 'valid' ? 'selected' : ''}>유효 (20분 이내)</option>
						<option value="expired" ${search.fresh eq 'expired' ? 'selected' : ''}>만료 (20분 경과)</option>
						<option value="empty" ${search.fresh eq 'empty' ? 'selected' : ''}>현황 미입력</option>
						<option value="none" ${search.fresh eq 'none' ? 'selected' : ''}>도면 미등록</option>
					</select>
				</div>
			</c:if>
			<div class="field">
				<label for="facility-usable">사용 상태</label>
				<select class="select" id="facility-usable" name="usableFlag">
					<option value="">전체</option>
					<option value="Y" ${search.usableFlag eq 'Y' ? 'selected' : ''}>사용</option>
					<option value="N" ${search.usableFlag eq 'N' ? 'selected' : ''}>미사용</option>
				</select>
			</div>
			<c:if test="${not isPark}">
				<div class="field">
					<label for="facility-data">데이터 상태</label>
					<select class="select" id="facility-data" name="dataStatus">
						<option value="">전체</option>
						<option value="normal" ${search.dataStatus eq 'normal' ? 'selected' : ''}>정상</option>
						<option value="check" ${search.dataStatus eq 'check' ? 'selected' : ''}>운영 확인 필요</option>
					</select>
				</div>
				<div class="field">
					<label for="facility-manager">담당 업체</label>
					<select class="select" id="facility-manager" name="manager">
						<option value="">전체</option>
						<option value="linked" ${search.manager eq 'linked' ? 'selected' : ''}>연결됨</option>
						<option value="unlinked" ${search.manager eq 'unlinked' ? 'selected' : ''}>미연결</option>
					</select>
				</div>
			</c:if>
			<div class="field grow">
				<label for="facility-keyword">검색어</label>
				<input type="text" class="input" id="facility-keyword" name="keyword" value="<c:out value='${search.keyword}'/>" placeholder="${isPark ? '주차장명' : '상호명'} · 주소 · 시설 ID">
			</div>
			<button class="btn primary" type="submit">검색</button>
		</form>
	</div>

	<div class="table-wrap">
		<table class="tbl">
			<thead>
				<tr>
					<th class="check"><input type="checkbox" data-batch-all="facility-batch" aria-label="전체 선택"></th>
					<th>ID</th>
					<th>${isPark ? '주차장명' : '상호명'}</th>
					<th>주소</th>
					<th class="num">누적 조회</th>
					<c:choose>
						<c:when test="${isPark}">
							<th class="num">API 면수</th>
							<th>도면</th>
							<th>업체 현황</th>
							<th>담당 업체</th>
							<th>체감 혼잡도 · 회원 제보</th>
							<th>혼잡도 · 점유율 산정</th>
						</c:when>
						<c:otherwise>
							<th class="center">평점</th>
							<th class="num">리뷰</th>
							<th>담당 업체</th>
							<th>데이터 상태</th>
							<th>최종 수정</th>
						</c:otherwise>
					</c:choose>
					<th class="center">서비스 노출</th>
				</tr>
			</thead>
			<tbody>
				<c:forEach items="${list}" var="dto">
					<c:url var="viewUrl" value="/admin/facility/view"><c:param name="facilityId" value="${dto.facilityId}"/></c:url>
					<tr>
						<td class="check"><input type="checkbox" name="facilityIds" value="${dto.facilityId}" form="facility-batch" aria-label="선택"></td>
						<td>${dto.facilityId}</td>
						<td><a href="${viewUrl}" class="link"><c:out value="${dto.facilityName}"/></a></td>
						<td><c:out value="${dto.address}" default="-"/></td>
						<td class="num"><fmt:formatNumber value="${dto.viewCount}"/></td>
						<c:choose>
							<c:when test="${isPark}">
								<td class="num"><c:out value="${dto.totalSpaces}" default="-"/></td>
								<td>
									<c:choose>
										<c:when test="${dto.drawingCount gt 0}">등록</c:when>
										<c:otherwise><span class="text-sub">미등록</span></c:otherwise>
									</c:choose>
								</td>
								<td style="white-space:normal; min-width:150px;">
									<c:choose>
										<c:when test="${dto.statusValid eq 'Y'}"><span class="text-success">유효</span> · <c:out value="${dto.statusCheckedAt}"/><span class="cell-sub">빈자리 <c:out value="${dto.statusFreeSpaces}" default="-"/></span></c:when>
										<c:when test="${dto.statusValid eq 'N'}"><span class="text-danger">만료</span> · <c:out value="${dto.statusCheckedAt}"/><span class="cell-sub">빈자리 <c:out value="${dto.statusFreeSpaces}" default="-"/></span></c:when>
										<c:otherwise><span class="text-sub">미입력</span></c:otherwise>
									</c:choose>
								</td>
								<td><c:out value="${dto.managerLoginId}" default="-"/></td>
								<td class="text-sub">정보 없음</td>
								<td>
									<c:choose>
										<c:when test="${dto.statusValid eq 'Y' and not empty dto.statusOccupiedRate}"><c:out value="${dto.statusCrowdLevel}"/> <span class="text-sub">${dto.statusOccupiedRate}%</span></c:when>
										<c:when test="${dto.statusValid eq 'N'}"><span class="text-sub">현황 만료 · 숨김</span></c:when>
										<c:otherwise><span class="text-sub">-</span></c:otherwise>
									</c:choose>
								</td>
							</c:when>
							<c:otherwise>
								<td class="center"><c:out value="${dto.reviewAvg}" default="-"/></td>
								<td class="num"><fmt:formatNumber value="${dto.reviewCount}"/></td>
								<td><c:out value="${dto.managerLoginId}" default="-"/></td>
								<td>
									<c:choose>
										<c:when test="${dto.operationStatus eq 'OPEN'}"><span class="badge success">정상</span></c:when>
										<c:otherwise><span class="badge warning">운영 확인 필요</span></c:otherwise>
									</c:choose>
								</td>
								<td>${dto.updatedAt}</td>
							</c:otherwise>
						</c:choose>
						<td class="center">
							<c:choose>
								<c:when test="${dto.usableFlag eq 'Y'}"><span class="badge success">노출</span></c:when>
								<c:otherwise><span class="badge">숨김</span></c:otherwise>
							</c:choose>
						</td>
					</tr>
				</c:forEach>
				<c:if test="${empty list}">
					<tr><td colspan="${isPark ? 12 : 11}"><div class="empty">조건에 맞는 ${isPark ? '주차장' : '맛집'}이 없습니다.</div></td></tr>
				</c:if>
			</tbody>
		</table>
	</div>
	<div class="list-foot">
		<form id="facility-batch" class="btn-group" method="post" action="<c:url value='/admin/facility/usable-batch'/>">
			<input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
			<input type="hidden" name="facilityType" value="${isPark ? 'PARKING' : 'RESTAURANT'}">
			<button type="submit" class="btn sm" name="usableFlag" value="Y" data-batch-action disabled>선택 사용</button>
			<button type="submit" class="btn sm danger" name="usableFlag" value="N" data-batch-action disabled data-confirm="선택한 시설을 서비스에서 숨길까요?">선택 미사용</button>
		</form>
		<c:set var="paginationUrl" value="/admin/facility/list"/><%@ include file="/WEB-INF/views/admin/inc/list-pagination.jsp" %>
	</div>
</div>

</main><%@ include file="/WEB-INF/views/admin/inc/footer.jsp" %>
</div>
</body>
</html>
