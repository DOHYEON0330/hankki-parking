<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<title>업체 계정 목록</title>
	<%-- PR #1 병합 후: admin/inc/head.jsp, admin.css, admin-reference.css, admin.js 추가 --%>
</head>
<body class="sa-app admin">
	<%-- PR #1 병합 후: sidebar.jsp, header.jsp include. 표의 border="1"과 탭의 <b>는 CSS가 들어오면 지움 --%>
	<main class="sa-main content">

	<section class="sa-page-head page-head">
		<div>
			<p class="sa-eyebrow">BUSINESS</p>
			<h1>업체 신청 관리</h1>
			<p>승인되어 시설을 맡고 있는 업체 계정을 확인하고, 권한을 회수합니다. (F-03-03)</p>
		</div>
	</section>

	<section class="sa-card card">
		<%-- 탭: 신청 대기 / 처리 완료 / 업체 계정 목록 (TestMain owner/list.jsp의 탭) --%>
		<nav class="sa-tabs tabs" aria-label="업체 신청 관리 분류">
			<a href="<c:url value='/admin/business/application/list'/>">신청 대기</a> |
			<a href="<c:url value='/admin/business/application/list?tab=done'/>">처리 완료</a> |
			<a class="is-active" href="<c:url value='/admin/business/manager/list'/>"><b>업체 계정 목록</b></a>
		</nav>

		<form class="sa-filters toolbar" method="get" action="<c:url value='/admin/business/manager/list'/>">
			<div class="sa-field field">
				<label for="manager-type">구분</label>
				<select class="select" id="manager-type" name="facilityType">
					<option value="">전체 구분</option>
					<option value="RESTAURANT" ${search.facilityType eq 'RESTAURANT' ? 'selected' : ''}>식당</option>
					<option value="PARKING" ${search.facilityType eq 'PARKING' ? 'selected' : ''}>주차장</option>
				</select>
			</div>
			<div class="sa-field field">
				<label for="manager-status">상태</label>
				<select class="select" id="manager-status" name="status">
					<option value="">전체 상태</option>
					<option value="normal" ${search.status eq 'normal' ? 'selected' : ''}>정상</option>
					<option value="blocked" ${search.status eq 'blocked' ? 'selected' : ''}>차단</option>
					<option value="withdrawn" ${search.status eq 'withdrawn' ? 'selected' : ''}>탈퇴</option>
					<option value="revoked" ${search.status eq 'revoked' ? 'selected' : ''}>회수됨</option>
				</select>
			</div>
			<div class="sa-field sa-field-grow field grow">
				<label for="manager-keyword">검색어</label>
				<input class="input" type="text" id="manager-keyword" name="keyword" value="<c:out value='${search.keyword}'/>" placeholder="아이디 · 시설명">
			</div>
			<div class="sa-filter-actions">
				<button class="sa-button sa-button-dark btn primary" type="submit">검색</button>
				<a class="sa-button btn" href="<c:url value='/admin/business/manager/list'/>">초기화</a>
			</div>
		</form>
		<p class="sa-muted text-sub">총 <span class="sa-count">${fn:length(list)}</span>개</p>

		<div class="sa-table-scroll table-wrap">
			<table class="sa-table tbl" border="1">
				<thead>
					<tr>
						<th scope="col">아이디</th>
						<th scope="col">구분</th>
						<th scope="col">담당 시설</th>
						<th scope="col">승인일</th>
						<th scope="col">계정 상태</th>
						<th scope="col">업체 권한</th>
						<th scope="col">관리</th>
					</tr>
				</thead>
				<tbody>
					<c:forEach items="${list}" var="dto">
						<tr>
							<td>
								<c:out value="${dto.loginId}" /> (<c:out value="${dto.memberName}" />)
							</td>
							<td>
								<c:choose>
									<c:when test="${dto.facilityType eq 'RESTAURANT'}"><span class="sa-badge badge">식당</span></c:when>
									<c:when test="${dto.facilityType eq 'PARKING'}"><span class="sa-badge badge">주차장</span></c:when>
									<c:otherwise><c:out value="${dto.facilityType}" /></c:otherwise>
								</c:choose>
							</td>
							<td>
								<c:url var="facilityUrl" value="/admin/facility/view">
									<c:param name="facilityId" value="${dto.facilityId}" />
								</c:url>
								<a href="${facilityUrl}"><c:out value="${dto.facilityName}" /></a> (${dto.facilityId})
							</td>
							<td class="sa-nowrap">${dto.createdAt}</td>
							<td>
								<c:choose>
									<c:when test="${dto.withdrawnFlag eq 'Y'}"><span class="sa-badge sa-badge-neutral badge">탈퇴</span></c:when>
									<c:when test="${dto.blockedFlag eq 'Y'}"><span class="sa-badge sa-badge-warning badge">차단</span></c:when>
									<c:otherwise><span class="sa-badge sa-badge-success badge">정상</span></c:otherwise>
								</c:choose>
							</td>
							<td>
								<c:choose>
									<c:when test="${dto.usableFlag eq 'Y'}"><span class="sa-badge sa-badge-success badge">승인</span></c:when>
									<c:otherwise><span class="sa-badge sa-badge-neutral badge">회수됨</span></c:otherwise>
								</c:choose>
							</td>
							<td>
								<%-- 업체 상세 화면은 규칙 문서에 없어서 담당 시설 상세로 연결 --%>
								<a class="sa-button btn" href="${facilityUrl}">상세</a>
								<%-- 권한 회수는 사유 입력이 필요해서 그 연결을 만든 신청 상세에서 함 (F-03-03) --%>
								<c:if test="${dto.usableFlag eq 'Y' and not empty dto.applicationId}">
									<c:url var="revokeUrl" value="/admin/business/application/view">
										<c:param name="applicationId" value="${dto.applicationId}" />
									</c:url>
									<a class="sa-button sa-button-danger btn" href="${revokeUrl}#revoked-reason">권한 회수</a>
								</c:if>
							</td>
						</tr>
					</c:forEach>
					<c:if test="${empty list}">
						<tr>
							<td colspan="7" class="sa-empty-cell">
								<div class="sa-empty empty">
									<c:choose>
										<c:when test="${not empty search.keyword or not empty search.status or not empty search.facilityType}">
											<strong>검색 조건에 맞는 업체 계정이 없습니다.</strong>
										</c:when>
										<c:otherwise>
											<strong>업체 계정이 없습니다.</strong>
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

	</main>
</body>
</html>
