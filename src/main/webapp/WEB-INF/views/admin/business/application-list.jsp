<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="isDone" value="${search.tab eq 'done'}"/>
<c:set var="businessTab" value="${isDone ? 'history' : 'wait'}"/>
<!DOCTYPE html>
<html lang="ko">
<head><c:set var="activeMenu" value="business"/><c:set var="pageTitle" value="업체 신청 관리"/><%@ include file="/WEB-INF/views/admin/inc/head.jsp" %>
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin.css?v=5811686d46d7'/>">
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin-reference.css?v=776731dba626'/>">
<script defer src="<c:url value='/resources/js/admin/admin.js?v=6a1e0d6cd0c2'/>"></script>
</head>
<body class="sa-app admin"><a class="sa-skip" href="#main-content">본문 바로가기</a><%@ include file="/WEB-INF/views/admin/inc/sidebar.jsp" %>
<div class="sa-workspace main"><%@ include file="/WEB-INF/views/admin/inc/header.jsp" %>
<main class="sa-main content" id="main-content" tabindex="-1"><%@ include file="/WEB-INF/views/admin/inc/messages.jsp" %>

<%@ include file="/WEB-INF/views/admin/business/inc/top.jsp" %>

<c:if test="${search.period eq 'month'}"><div class="filter-note">이번 달 반려 · 회수만 보는 중이에요. <a class="link" href="<c:url value='/admin/business/application/list?tab=done'/>">처리 완료 전체 보기</a></div></c:if>
<div class="toolbar">
	<form class="filter" method="get" action="<c:url value='/admin/business/application/list'/>">
		<input type="hidden" name="tab" value="<c:out value='${search.tab}'/>">
		<c:if test="${not empty search.period}"><input type="hidden" name="period" value="<c:out value='${search.period}'/>"></c:if>
		<select class="select" style="height:32px;" name="placeType" aria-label="구분">
			<option value="">전체 구분</option>
			<option value="RESTAURANT" ${search.placeType eq 'RESTAURANT' ? 'selected' : ''}>식당</option>
			<option value="PARKING" ${search.placeType eq 'PARKING' ? 'selected' : ''}>주차장</option>
		</select>
		<c:if test="${isDone}">
			<select class="select" style="height:32px;" name="status" aria-label="처리">
				<option value="">전체 처리</option>
				<option value="APPROVED" ${search.status eq 'APPROVED' ? 'selected' : ''}>승인</option>
				<option value="REJECTED" ${search.status eq 'REJECTED' ? 'selected' : ''}>반려</option>
				<option value="REVOKED" ${search.status eq 'REVOKED' ? 'selected' : ''}>회수</option>
			</select>
		</c:if>
		<input type="text" class="input" style="height:32px;" name="keyword" value="<c:out value='${search.keyword}'/>" aria-label="검색어" placeholder="아이디 · 이름 · 시설명">
		<button class="btn sm primary" type="submit">검색</button>
	</form>
	<c:if test="${isDone}"><span>승인 · 반려 · 회수의 처리 결과, 시각, 판단 메모 · 회수 사유를 저장합니다. (F-03-02, F-03-03)</span></c:if>
</div>

<div class="table-wrap">
	<c:choose>
		<c:when test="${isDone}">
			<table class="tbl">
				<thead>
					<tr><th>처리 시각</th><th>대상 계정</th><th>구분</th><th>대상 시설</th><th>처리</th><th>판단 메모 · 회수 사유</th><th>처리자</th><th class="center">상세</th></tr>
				</thead>
				<tbody>
					<c:forEach items="${list}" var="dto">
						<c:url var="viewUrl" value="/admin/business/application/view"><c:param name="applicationId" value="${dto.applicationId}"/></c:url>
						<c:url var="facilityUrl" value="/admin/facility/view"><c:param name="facilityId" value="${dto.facilityId}"/></c:url>
						<tr>
							<td><c:out value="${dto.processedAt}" default="-"/></td>
							<td><c:out value="${dto.loginId}"/></td>
							<td>
								<c:choose>
									<c:when test="${dto.placeType eq 'RESTAURANT'}"><span class="badge food">식당</span></c:when>
									<c:when test="${dto.placeType eq 'PARKING'}"><span class="badge park">주차장</span></c:when>
									<c:otherwise><span class="badge"><c:out value="${dto.placeType}"/></span></c:otherwise>
								</c:choose>
							</td>
							<td><a href="${facilityUrl}" class="link"><c:out value="${dto.facilityName}"/></a></td>
							<td>
								<c:choose>
									<c:when test="${dto.approvalStatus eq 'APPROVED'}"><span class="badge success">승인</span></c:when>
									<c:when test="${dto.approvalStatus eq 'REJECTED'}"><span class="badge danger">반려</span></c:when>
									<c:when test="${dto.approvalStatus eq 'REVOKED'}"><span class="badge">회수</span></c:when>
									<c:otherwise><span class="badge"><c:out value="${dto.approvalStatus}"/></span></c:otherwise>
								</c:choose>
							</td>
							<td class="wrap">
								<c:choose>
									<c:when test="${dto.approvalStatus eq 'REVOKED'}"><c:out value="${dto.revokedReason}" default="-"/></c:when>
									<c:otherwise><c:out value="${dto.reviewNote}" default="-"/></c:otherwise>
								</c:choose>
							</td>
							<td><c:out value="${dto.processorLoginId}" default="-"/></td>
							<td class="center"><a href="${viewUrl}" class="btn sm">상세</a></td>
						</tr>
					</c:forEach>
					<c:if test="${empty list}"><tr><td colspan="8"><div class="empty">처리된 신청이 없습니다.</div></td></tr></c:if>
				</tbody>
			</table>
		</c:when>
		<c:otherwise>
			<table class="tbl">
				<thead>
					<tr><th>신청일</th><th>신청자</th><th>구분</th><th>대상 시설</th><th>승인 시점 확인</th><th class="center">처리</th></tr>
				</thead>
				<tbody>
					<c:forEach items="${list}" var="dto">
						<c:url var="viewUrl" value="/admin/business/application/view"><c:param name="applicationId" value="${dto.applicationId}"/></c:url>
						<c:url var="facilityUrl" value="/admin/facility/view"><c:param name="facilityId" value="${dto.facilityId}"/></c:url>
						<tr>
							<td>${dto.createdAt}</td>
							<td><c:out value="${dto.loginId}"/> (<c:out value="${dto.memberName}"/>)</td>
							<td>
								<c:choose>
									<c:when test="${dto.placeType eq 'RESTAURANT'}"><span class="badge food">식당</span></c:when>
									<c:when test="${dto.placeType eq 'PARKING'}"><span class="badge park">주차장</span></c:when>
									<c:otherwise><span class="badge"><c:out value="${dto.placeType}"/></span></c:otherwise>
								</c:choose>
							</td>
							<td><a href="${facilityUrl}" class="link"><c:out value="${dto.facilityName}"/></a><span class="cell-sub">${dto.facilityId} · <c:out value="${dto.address}" default="-"/></span></td>
							<td>
								<c:choose>
									<c:when test="${dto.facilityManagerCount gt 0}"><span class="text-danger">✗ 시설에 이미 연결된 계정 있음</span></c:when>
									<c:otherwise><span class="text-success">✓ 시설에 연결된 계정 없음</span></c:otherwise>
								</c:choose>
								<c:choose>
									<c:when test="${dto.withdrawnFlag eq 'Y'}"><span class="cell-sub text-danger">✗ 신청자 탈퇴</span></c:when>
									<c:when test="${dto.blockedFlag eq 'Y'}"><span class="cell-sub text-danger">✗ 신청자 차단</span></c:when>
									<c:when test="${not empty dto.memberRoleId}"><span class="cell-sub text-danger">✗ 신청자에게 이미 역할 있음</span></c:when>
									<c:when test="${dto.samePendingCount gt 0}"><span class="cell-sub text-warning">같은 시설 신청 ${dto.samePendingCount}건 더 있음</span></c:when>
									<c:otherwise><span class="cell-sub text-success">✓ 신청자 정상 회원</span></c:otherwise>
								</c:choose>
							</td>
							<td class="center"><a href="${viewUrl}" class="btn sm primary">상세</a></td>
						</tr>
					</c:forEach>
					<c:if test="${empty list}"><tr><td colspan="6"><div class="empty">대기 중인 업체 신청이 없습니다.</div></td></tr></c:if>
				</tbody>
			</table>
		</c:otherwise>
	</c:choose>
</div>
<c:set var="paginationUrl" value="/admin/business/application/list"/><%@ include file="/WEB-INF/views/admin/inc/list-pagination.jsp" %>
<c:if test="${not isDone}">
	<div class="list-foot"><span>신청자 정보 · 이력은 상세에서 확인하고, 승인 · 반려도 상세에서 처리합니다.</span></div>
</c:if>
</div>

</main><%@ include file="/WEB-INF/views/admin/inc/footer.jsp" %>
</div>
</body>
</html>
