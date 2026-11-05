<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="isPark" value="${dto.placeType eq 'PARKING'}"/>
<c:url var="facilityUrl" value="/admin/facility/view"><c:param name="facilityId" value="${dto.facilityId}"/></c:url>
<c:url var="memberUrl" value="/admin/member/view"><c:param name="memberId" value="${dto.memberId}"/></c:url>
<!DOCTYPE html>
<html lang="ko">
<head><c:set var="activeMenu" value="business"/><c:set var="pageTitle" value="업체 신청 상세"/><%@ include file="/WEB-INF/views/admin/inc/head.jsp" %>
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin.css?v=5811686d46d7'/>">
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin-reference.css?v=984d78cab113'/>">
<script defer src="<c:url value='/resources/js/admin/admin.js?v=ecbaee2447a3'/>"></script>
</head>
<body class="sa-app admin"><a class="sa-skip" href="#main-content">본문 바로가기</a><%@ include file="/WEB-INF/views/admin/inc/sidebar.jsp" %>
<div class="sa-workspace main"><%@ include file="/WEB-INF/views/admin/inc/header.jsp" %>
<main class="sa-main content" id="main-content" tabindex="-1"><%@ include file="/WEB-INF/views/admin/inc/messages.jsp" %>

<div class="page-head">
	<div>
		<h1>업체 신청 상세</h1>
		<p>신청자와 대상 시설을 확인하고 승인 · 반려합니다. 증빙은 받지 않고 관리자 판단으로 결정합니다. (요구분석서 1.9.2, F-03-02)</p>
	</div>
	<div class="actions"><a href="<c:url value='/admin/business/application/list'/>" class="btn">목록으로</a></div>
</div>

<c:if test="${not empty message}"><div class="sa-alert sa-alert-info" role="status"><c:out value="${message}"/></div></c:if>

<div class="card">
	<div class="card-body">
		<div style="display:flex; align-items:center; gap:8px; margin-bottom:6px;">
			<span class="badge ${isPark ? 'park' : 'food'}">${isPark ? '주차장 업체 신청' : '식당 업체 신청'}</span>
			<c:choose>
				<c:when test="${dto.approvalStatus eq 'PENDING'}"><span class="badge warning">대기</span></c:when>
				<c:when test="${dto.approvalStatus eq 'APPROVED'}"><span class="badge success">승인</span></c:when>
				<c:when test="${dto.approvalStatus eq 'REJECTED'}"><span class="badge danger">반려</span></c:when>
				<c:when test="${dto.approvalStatus eq 'REVOKED'}"><span class="badge">회수</span></c:when>
			</c:choose>
		</div>
		<div style="font-size:20px; font-weight:700;"><c:out value="${dto.loginId}"/> (<c:out value="${dto.memberName}"/>) → <c:out value="${dto.facilityName}"/></div>
		<div class="text-sub">신청일 ${dto.createdAt}</div>
	</div>
</div>

<div class="grid cols-2">
	<div class="card">
		<div class="card-head">
			<h2>신청자</h2>
			<a href="${memberUrl}" class="btn sm">회원 상세</a>
		</div>
		<div class="card-body">
			<table class="info">
				<tr><th>아이디 (이름)</th><td><c:out value="${dto.loginId}"/> (<c:out value="${dto.memberName}"/>)</td></tr>
				<tr><th>계정 상태</th><td>
					<c:choose>
						<c:when test="${dto.withdrawnFlag eq 'Y'}"><span class="badge">탈퇴</span></c:when>
						<c:when test="${dto.blockedFlag eq 'Y'}"><span class="badge danger">차단</span></c:when>
						<c:otherwise><span class="badge success">정상</span></c:otherwise>
					</c:choose>
				</td></tr>
				<tr><th>연결된 업체</th><td><c:out value="${dto.memberFacilityName}" default="없음"/></td></tr>
			</table>
		</div>
	</div>

	<div class="card">
		<div class="card-head">
			<h2>대상 시설</h2>
			<a href="${facilityUrl}" class="btn sm">시설 상세</a>
		</div>
		<div class="card-body">
			<table class="info">
				<tr><th>시설</th><td><c:out value="${dto.facilityName}"/> <span class="text-sub">${dto.facilityId}</span></td></tr>
				<tr><th>주소</th><td><c:out value="${dto.address}" default="-"/></td></tr>
				<tr><th>사용 상태</th><td><span class="badge ${dto.facilityUsableFlag eq 'Y' ? 'success' : ''}">${dto.facilityUsableFlag eq 'Y' ? '사용' : '미사용'}</span></td></tr>
				<tr><th>담당 업체</th><td><c:out value="${dto.facilityManagerLoginId}" default="없음"/></td></tr>
				<tr><th>같은 시설 신청</th><td>
					<c:choose>
						<c:when test="${dto.samePendingCount gt 0}"><span class="text-warning">${dto.samePendingCount}건 더 있음</span></c:when>
						<c:otherwise>없음</c:otherwise>
					</c:choose>
				</td></tr>
			</table>
		</div>
	</div>
</div>

<div class="card" style="margin-top:20px;">
	<div class="card-head">
		<h2>승인 시점 확인 · 처리</h2>
		<span class="sub">승인 직전에 시설 연결 여부와 신청자 상태를 다시 확인합니다 (F-03-02)</span>
	</div>
	<c:choose>
		<c:when test="${dto.approvalStatus eq 'PENDING'}">
			<form class="card-body" method="post" action="<c:url value='/admin/business/application/reject'/>">
				<input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
				<input type="hidden" name="applicationId" value="${dto.applicationId}">
				<ul style="margin-bottom:16px; line-height:2;">
					<c:forEach items="${approveProblems}" var="problem"><li class="text-danger">✗ <c:out value="${problem}"/></li></c:forEach>
					<c:if test="${empty approveProblems}">
						<li class="text-success">✓ 대상 시설에 연결된 계정 없음</li>
						<li class="text-success">✓ 신청자 정상 회원 (탈퇴 · 차단 아님)</li>
						<li class="text-success">✓ 신청자에게 연결된 업체 없음</li>
					</c:if>
				</ul>
				<p class="help" style="margin-bottom:16px;">한 신청을 승인하면 시설이 그 계정과 연결되므로, 같은 시설의 다른 신청은 승인할 수 없게 됩니다.</p>
				<div class="form-row">
					<label for="review-note">판단 메모</label>
					<textarea class="textarea" id="review-note" name="reviewNote" style="min-height:90px;" maxlength="330" required placeholder="승인 · 반려 판단 내용을 기록합니다."></textarea>
				</div>
				<div class="form-actions">
					<button type="submit" class="btn danger" onclick="return confirm('이 신청을 반려할까요?');">반려</button>
					<button type="submit" class="btn primary" formaction="<c:url value='/admin/business/application/approve'/>" formnovalidate
					        ${empty approveProblems ? '' : 'disabled'}
					        onclick="return confirm('승인하면 계정에 ${isPark ? '주차장' : '식당'} 업체 역할이 부여되고 대상 시설과 1:1로 연결됩니다. 승인할까요?');">승인</button>
				</div>
			</form>
		</c:when>
		<c:when test="${dto.approvalStatus eq 'APPROVED'}">
			<form class="card-body" method="post" action="<c:url value='/admin/business/application/revoke'/>" onsubmit="return confirm('이 계정의 업체 권한을 회수할까요? 다음 요청부터 업체 기능을 쓸 수 없습니다.');">
				<input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
				<input type="hidden" name="applicationId" value="${dto.applicationId}">
				<table class="info">
					<tr><th>승인 시각</th><td><c:out value="${dto.approvedAt}" default="-"/></td></tr>
					<tr><th>판단 메모</th><td><c:out value="${dto.reviewNote}" default="-"/></td></tr>
					<tr><th>처리자</th><td><c:out value="${dto.processorLoginId}" default="-"/></td></tr>
				</table>
				<p class="help" style="margin-bottom:16px;">권한을 회수하면 업체 역할이 삭제되어 일반 회원으로 돌아가고, 담당 시설 연결은 사용 안 함으로 바뀝니다.</p>
				<div class="form-row">
					<label for="revoked-reason">회수 사유</label>
					<input type="text" class="input" id="revoked-reason" name="revokedReason" maxlength="160" required placeholder="예) 폐업 확인">
				</div>
				<div class="form-actions"><button type="submit" class="btn danger solid">권한 회수</button></div>
			</form>
		</c:when>
		<c:otherwise>
			<div class="card-body">
				<table class="info">
					<tr><th>처리 시각</th><td><c:out value="${dto.processedAt}" default="-"/></td></tr>
					<tr><th>판단 메모</th><td><c:out value="${dto.reviewNote}" default="-"/></td></tr>
					<c:if test="${dto.approvalStatus eq 'REVOKED'}">
						<tr><th>회수 사유</th><td><c:out value="${dto.revokedReason}" default="-"/></td></tr>
						<tr><th>회수 시각</th><td><c:out value="${dto.revokedAt}" default="-"/></td></tr>
					</c:if>
					<tr><th>처리자</th><td><c:out value="${dto.processorLoginId}" default="-"/></td></tr>
				</table>
			</div>
		</c:otherwise>
	</c:choose>
</div>

</main><%@ include file="/WEB-INF/views/admin/inc/footer.jsp" %>
</div>
</body>
</html>
