<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="isDone" value="${search.tab eq 'done'}" />
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<title>업체 신청 관리</title>
	<%-- PR #1 병합 후: admin/inc/head.jsp, admin.css, admin-reference.css, admin.js 추가 --%>
</head>
<body class="sa-app admin">
	<%-- PR #1 병합 후: sidebar.jsp, header.jsp include. 표의 border="1"과 탭의 <b>는 CSS가 들어오면 지움 --%>
	<main class="sa-main content">

	<section class="sa-page-head page-head">
		<div>
			<p class="sa-eyebrow">BUSINESS</p>
			<h1>업체 신청 관리</h1>
			<p>일반 회원의 업체 신청을 검토해 승인 · 반려하고, 업체 권한을 회수합니다. (F-03-02, F-03-03)</p>
		</div>
	</section>

	<section class="sa-card card">
		<%-- 탭: 신청 대기 / 처리 완료 / 업체 계정 목록 (TestMain owner/list.jsp의 탭) --%>
		<nav class="sa-tabs tabs" aria-label="업체 신청 관리 분류">
			<a class="${isDone ? '' : 'is-active'}" href="<c:url value='/admin/business/application/list'/>">
				<c:choose><c:when test="${isDone}">신청 대기</c:when><c:otherwise><b>신청 대기</b></c:otherwise></c:choose>
			</a> |
			<a class="${isDone ? 'is-active' : ''}" href="<c:url value='/admin/business/application/list?tab=done'/>">
				<c:choose><c:when test="${isDone}"><b>처리 완료</b></c:when><c:otherwise>처리 완료</c:otherwise></c:choose>
			</a> |
			<a href="<c:url value='/admin/business/manager/list'/>">업체 계정 목록</a>
		</nav>

		<form class="sa-filters toolbar" method="get" action="<c:url value='/admin/business/application/list'/>">
			<%-- 검색해도 지금 탭이 유지되게 함께 보냄 --%>
			<input type="hidden" name="tab" value="<c:out value='${search.tab}'/>">
			<div class="sa-field sa-field-grow field grow">
				<label for="application-keyword">검색어</label>
				<input class="input" type="text" id="application-keyword" name="keyword" value="<c:out value='${search.keyword}'/>" placeholder="아이디, 이름, 시설 이름">
			</div>
			<%-- 처리 결과는 처리 완료 탭에서만 고름 (신청 대기 탭은 모두 대기) --%>
			<c:if test="${isDone}">
				<div class="sa-field field">
					<label for="application-status">처리</label>
					<select class="select" id="application-status" name="status">
						<option value="">전체 처리</option>
						<option value="APPROVED" ${search.status eq 'APPROVED' ? 'selected' : ''}>승인</option>
						<option value="REJECTED" ${search.status eq 'REJECTED' ? 'selected' : ''}>반려</option>
						<option value="REVOKED" ${search.status eq 'REVOKED' ? 'selected' : ''}>회수</option>
					</select>
				</div>
			</c:if>
			<div class="sa-field field">
				<label for="application-type">구분</label>
				<select class="select" id="application-type" name="placeType">
					<option value="">전체 종류</option>
					<option value="RESTAURANT" ${search.placeType eq 'RESTAURANT' ? 'selected' : ''}>식당</option>
					<option value="PARKING" ${search.placeType eq 'PARKING' ? 'selected' : ''}>주차장</option>
				</select>
			</div>
			<div class="sa-filter-actions">
				<button class="sa-button sa-button-dark btn primary" type="submit">검색</button>
				<c:url var="resetUrl" value="/admin/business/application/list">
					<c:if test="${isDone}"><c:param name="tab" value="done" /></c:if>
				</c:url>
				<a class="sa-button btn" href="${resetUrl}">초기화</a>
			</div>
		</form>

		<div class="sa-table-scroll table-wrap">
			<c:choose>
				<%-- 처리 완료: 승인 · 반려 · 회수된 신청 --%>
				<c:when test="${isDone}">
					<table class="sa-table tbl" border="1">
						<thead>
							<tr>
								<th scope="col">처리 시각</th>
								<th scope="col">대상 계정</th>
								<th scope="col">구분</th>
								<th scope="col">대상 시설</th>
								<th scope="col">처리</th>
								<th scope="col">판단 메모 · 회수 사유</th>
								<th scope="col">처리자</th>
								<th scope="col">상세</th>
							</tr>
						</thead>
						<tbody>
							<c:forEach items="${list}" var="dto">
								<tr>
									<td class="sa-nowrap"><c:out value="${dto.processedAt}" default="-" /></td>
									<td>
										<c:out value="${dto.loginId}" /> (<c:out value="${dto.memberName}" />)
									</td>
									<td>
										<c:choose>
											<c:when test="${dto.placeType eq 'RESTAURANT'}"><span class="sa-badge badge">식당</span></c:when>
											<c:when test="${dto.placeType eq 'PARKING'}"><span class="sa-badge badge">주차장</span></c:when>
											<c:otherwise><c:out value="${dto.placeType}" /></c:otherwise>
										</c:choose>
									</td>
									<td>
										<c:url var="facilityUrl" value="/admin/facility/view">
											<c:param name="facilityId" value="${dto.facilityId}" />
										</c:url>
										<a href="${facilityUrl}"><c:out value="${dto.facilityName}" /></a>
									</td>
									<td>
										<c:choose>
											<c:when test="${dto.approvalStatus eq 'APPROVED'}"><span class="sa-badge sa-badge-success badge">승인</span></c:when>
											<c:when test="${dto.approvalStatus eq 'REJECTED'}"><span class="sa-badge sa-badge-warning badge">반려</span></c:when>
											<c:when test="${dto.approvalStatus eq 'REVOKED'}"><span class="sa-badge sa-badge-neutral badge">회수</span></c:when>
											<c:otherwise><c:out value="${dto.approvalStatus}" /></c:otherwise>
										</c:choose>
									</td>
									<td>
										<c:choose>
											<c:when test="${dto.approvalStatus eq 'REVOKED'}"><c:out value="${dto.revokedReason}" default="-" /></c:when>
											<c:otherwise><c:out value="${dto.reviewNote}" default="-" /></c:otherwise>
										</c:choose>
									</td>
									<%-- 처리한 관리자 번호(updated_by)를 저장하게 되면 채워짐 --%>
									<td><c:out value="${dto.processorLoginId}" default="-" /></td>
									<td>
										<c:url var="viewUrl" value="/admin/business/application/view">
											<c:param name="applicationId" value="${dto.applicationId}" />
										</c:url>
										<a class="sa-button btn" href="${viewUrl}">상세</a>
									</td>
								</tr>
							</c:forEach>
							<c:if test="${empty list}">
								<tr>
									<td colspan="8" class="sa-empty-cell">
										<div class="sa-empty empty">
											<c:choose>
												<c:when test="${not empty search.keyword or not empty search.status or not empty search.placeType}">
													<strong>검색 조건에 맞는 처리 내역이 없습니다.</strong>
												</c:when>
												<c:otherwise>
													<strong>처리된 신청이 없습니다.</strong>
												</c:otherwise>
											</c:choose>
										</div>
									</td>
								</tr>
							</c:if>
						</tbody>
					</table>
				</c:when>

				<%-- 신청 대기: 승인 · 반려를 기다리는 신청 --%>
				<c:otherwise>
					<table class="sa-table tbl" border="1">
						<thead>
							<tr>
								<th scope="col">신청일</th>
								<th scope="col">신청자</th>
								<th scope="col">구분</th>
								<th scope="col">대상 시설</th>
								<th scope="col">승인 시점 확인</th>
								<th scope="col">처리</th>
							</tr>
						</thead>
						<tbody>
							<c:forEach items="${list}" var="dto">
								<tr>
									<td class="sa-nowrap">${dto.createdAt}</td>
									<td>
										<c:out value="${dto.loginId}" /> (<c:out value="${dto.memberName}" />)
									</td>
									<td>
										<c:choose>
											<c:when test="${dto.placeType eq 'RESTAURANT'}"><span class="sa-badge badge">식당</span></c:when>
											<c:when test="${dto.placeType eq 'PARKING'}"><span class="sa-badge badge">주차장</span></c:when>
											<c:otherwise><c:out value="${dto.placeType}" /></c:otherwise>
										</c:choose>
									</td>
									<td>
										<c:url var="facilityUrl" value="/admin/facility/view">
											<c:param name="facilityId" value="${dto.facilityId}" />
										</c:url>
										<a href="${facilityUrl}"><c:out value="${dto.facilityName}" /></a>
									</td>
									<td>
										<c:choose>
											<c:when test="${dto.facilityManagerCount > 0}">✗ 시설에 이미 연결된 계정 있음</c:when>
											<c:otherwise>✓ 시설에 연결된 계정 없음</c:otherwise>
										</c:choose>
										<br>
										<c:choose>
											<c:when test="${dto.withdrawnFlag eq 'Y'}">✗ 신청자 탈퇴</c:when>
											<c:when test="${dto.blockedFlag eq 'Y'}">✗ 신청자 차단</c:when>
											<c:otherwise>✓ 신청자 정상 회원</c:otherwise>
										</c:choose>
										<%-- 회원당 역할은 1개: 이미 업체이거나 관리자면 승인 불가 --%>
										<c:if test="${not empty dto.memberRoleId}">
											<br>✗ 신청자에게 이미 역할 있음
										</c:if>
									</td>
									<td>
										<c:url var="viewUrl" value="/admin/business/application/view">
											<c:param name="applicationId" value="${dto.applicationId}" />
										</c:url>
										<a class="sa-button sa-button-primary btn primary" href="${viewUrl}">상세</a>
									</td>
								</tr>
							</c:forEach>
							<c:if test="${empty list}">
								<tr>
									<td colspan="6" class="sa-empty-cell">
										<div class="sa-empty empty">
											<c:choose>
												<c:when test="${not empty search.keyword or not empty search.placeType}">
													<strong>검색 조건에 맞는 신청이 없습니다.</strong>
												</c:when>
												<c:otherwise>
													<strong>대기 중인 업체 신청이 없습니다.</strong>
												</c:otherwise>
											</c:choose>
										</div>
									</td>
								</tr>
							</c:if>
						</tbody>
					</table>
				</c:otherwise>
			</c:choose>
		</div>
	</section>
	<p class="sa-page-note">신청자 정보 · 이력은 상세에서 확인하고, 승인 · 반려도 상세에서 처리합니다.</p>

	</main>
</body>
</html>
