<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="businessTab" value="owner"/>
<!DOCTYPE html>
<html lang="ko">
<head><c:set var="activeMenu" value="business"/><c:set var="pageTitle" value="업체 계정 목록"/><%@ include file="/WEB-INF/views/admin/inc/head.jsp" %>
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin.css?v=5811686d46d7'/>">
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin-reference.css?v=776731dba626'/>">
<script defer src="<c:url value='/resources/js/admin/admin.js?v=6a1e0d6cd0c2'/>"></script>
</head>
<body class="sa-app admin"><a class="sa-skip" href="#main-content">본문 바로가기</a><%@ include file="/WEB-INF/views/admin/inc/sidebar.jsp" %>
<div class="sa-workspace main"><%@ include file="/WEB-INF/views/admin/inc/header.jsp" %>
<main class="sa-main content" id="main-content" tabindex="-1"><%@ include file="/WEB-INF/views/admin/inc/messages.jsp" %>

<%@ include file="/WEB-INF/views/admin/business/inc/top.jsp" %>

<div class="toolbar">
	<form class="filter" method="get" action="<c:url value='/admin/business/manager/list'/>">
		<select class="select" style="height:32px;" name="facilityType" aria-label="구분">
			<option value="">전체 구분</option>
			<option value="RESTAURANT" ${search.facilityType eq 'RESTAURANT' ? 'selected' : ''}>식당</option>
			<option value="PARKING" ${search.facilityType eq 'PARKING' ? 'selected' : ''}>주차장</option>
		</select>
		<select class="select" style="height:32px;" name="status" aria-label="상태">
			<option value="">전체 상태</option>
			<option value="active" ${search.status eq 'active' ? 'selected' : ''}>연결 중</option>
			<option value="normal" ${search.status eq 'normal' ? 'selected' : ''}>정상</option>
			<option value="blocked" ${search.status eq 'blocked' ? 'selected' : ''}>차단</option>
			<option value="withdrawn" ${search.status eq 'withdrawn' ? 'selected' : ''}>탈퇴</option>
			<option value="revoked" ${search.status eq 'revoked' ? 'selected' : ''}>회수됨</option>
		</select>
		<input type="text" class="input" style="height:32px;" name="keyword" value="<c:out value='${search.keyword}'/>" aria-label="검색어" placeholder="아이디 · 시설명">
		<button class="btn sm primary" type="submit">검색</button>
	</form>
	<span>총 <b><fmt:formatNumber value="${fn:length(list)}"/></b>개</span>
</div>

<div class="table-wrap">
	<table class="tbl">
		<thead>
			<tr><th>아이디</th><th>구분</th><th>담당 시설</th><th>승인일</th><th>계정 상태</th><th>업체 권한</th><th class="center">관리</th></tr>
		</thead>
		<tbody>
			<c:forEach items="${list}" var="dto">
				<c:url var="viewUrl" value="/admin/business/manager/view"><c:param name="businessManagerId" value="${dto.businessManagerId}"/></c:url>
				<tr>
					<td><c:out value="${dto.loginId}"/><span class="cell-sub"><c:out value="${dto.memberName}"/></span></td>
					<td>
						<c:choose>
							<c:when test="${dto.facilityType eq 'RESTAURANT'}"><span class="badge food">식당</span></c:when>
							<c:when test="${dto.facilityType eq 'PARKING'}"><span class="badge park">주차장</span></c:when>
							<c:otherwise><span class="badge"><c:out value="${dto.facilityType}"/></span></c:otherwise>
						</c:choose>
					</td>
					<td><c:out value="${dto.facilityName}"/><span class="cell-sub">${dto.facilityId}</span></td>
					<td>${dto.createdAt}</td>
					<td>
						<c:choose>
							<c:when test="${dto.withdrawnFlag eq 'Y'}"><span class="badge">탈퇴</span></c:when>
							<c:when test="${dto.blockedFlag eq 'Y'}"><span class="badge danger">차단</span></c:when>
							<c:otherwise><span class="badge success">정상</span></c:otherwise>
						</c:choose>
					</td>
					<td>
						<c:choose>
							<c:when test="${dto.usableFlag eq 'Y'}"><span class="badge info">승인</span></c:when>
							<c:otherwise><span class="badge">회수됨</span></c:otherwise>
						</c:choose>
					</td>
					<td class="center">
						<div class="btn-group">
							<a href="${viewUrl}" class="btn sm">상세</a>
							<c:if test="${dto.usableFlag eq 'Y' and not empty dto.applicationId}">
								<button type="button" class="btn sm danger" data-modal="revokeModal${dto.applicationId}">권한 회수</button>
							</c:if>
						</div>
					</td>
				</tr>
			</c:forEach>
			<c:if test="${empty list}"><tr><td colspan="7"><div class="empty">조건에 맞는 업체 계정이 없습니다.</div></td></tr></c:if>
		</tbody>
	</table>
</div>
</div>

<c:forEach items="${list}" var="dto">
	<c:if test="${dto.usableFlag eq 'Y' and not empty dto.applicationId}">
		<c:set var="revokeModalId" value="revokeModal${dto.applicationId}"/>
		<c:set var="revokeApplicationId" value="${dto.applicationId}"/>
		<%@ include file="/WEB-INF/views/admin/business/inc/revoke-modal.jsp" %>
	</c:if>
</c:forEach>

</main><%@ include file="/WEB-INF/views/admin/inc/footer.jsp" %>
</div>
</body>
</html>
