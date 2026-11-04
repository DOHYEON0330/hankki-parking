<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ko">
<head><c:set var="activeMenu" value="business"/><c:set var="pageTitle" value="업체 신청 상세"/><%@ include file="/WEB-INF/views/admin/inc/head.jsp" %>
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin.css?v=5811686d46d7'/>">
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin-reference.css?v=99770a9133c4'/>">
<script defer src="<c:url value='/resources/js/admin/admin.js?v=ecbaee2447a3'/>"></script>
</head>
<body class="sa-app admin"><a class="sa-skip" href="#main-content">본문 바로가기</a><%@ include file="/WEB-INF/views/admin/inc/sidebar.jsp" %>
<div class="sa-workspace main"><%@ include file="/WEB-INF/views/admin/inc/header.jsp" %>
<main class="sa-main content" id="main-content" tabindex="-1"><%@ include file="/WEB-INF/views/admin/inc/messages.jsp" %>

	<section class="sa-page-head page-head">
		<div>
			<p class="sa-eyebrow">BUSINESS</p>
			<h1>업체 신청 상세</h1>
			<p>신청 내용과 대상 시설을 확인하고 승인 · 반려합니다.</p>
		</div>
		<a class="sa-button btn" href="<c:url value='/admin/business/application/list'/>">← 목록으로</a>
	</section>

	<c:if test="${not empty message}">
		<div class="sa-alert sa-alert-info" role="status"><c:out value="${message}" /></div>
	</c:if>

	<section class="sa-card card">
		<div class="sa-card-head card-head">
			<h2>신청 정보</h2>
			<c:choose>
				<c:when test="${dto.approvalStatus eq 'PENDING'}"><span class="sa-badge sa-badge-warning badge">대기</span></c:when>
				<c:when test="${dto.approvalStatus eq 'APPROVED'}"><span class="sa-badge sa-badge-success badge">승인</span></c:when>
				<c:when test="${dto.approvalStatus eq 'REJECTED'}"><span class="sa-badge sa-badge-neutral badge">반려</span></c:when>
				<c:when test="${dto.approvalStatus eq 'REVOKED'}"><span class="sa-badge sa-badge-neutral badge">회수</span></c:when>
			</c:choose>
		</div>
		<table class="sa-table tbl">
			<tr>
				<th>신청 번호</th>
				<td>${dto.applicationId}</td>
			</tr>
			<tr>
				<th>업체 종류</th>
				<td>
					<c:choose>
						<c:when test="${dto.placeType eq 'RESTAURANT'}">식당</c:when>
						<c:when test="${dto.placeType eq 'PARKING'}">주차장</c:when>
						<c:otherwise><c:out value="${dto.placeType}" /></c:otherwise>
					</c:choose>
				</td>
			</tr>
			<tr>
				<th>상태</th>
				<td>
					<c:choose>
						<c:when test="${dto.approvalStatus eq 'PENDING'}">대기</c:when>
						<c:when test="${dto.approvalStatus eq 'APPROVED'}">승인</c:when>
						<c:when test="${dto.approvalStatus eq 'REJECTED'}">반려</c:when>
						<c:when test="${dto.approvalStatus eq 'REVOKED'}">회수</c:when>
						<c:otherwise><c:out value="${dto.approvalStatus}"/></c:otherwise>
					</c:choose>
				</td>
			</tr>
			<tr>
				<th>증빙 메모</th>
				<td><c:out value="${dto.proofNote}" default="-" /></td>
			</tr>
			<tr>
				<th>신청일</th>
				<td>${dto.createdAt}</td>
			</tr>
		</table>
	</section>

	<section class="sa-card card">
		<div class="sa-card-head card-head"><h2>신청자</h2></div>
		<table class="sa-table tbl">
			<tr>
				<th>회원 번호</th>
				<td>
					<c:url var="memberUrl" value="/admin/member/view">
						<c:param name="memberId" value="${dto.memberId}" />
					</c:url>
					<a href="${memberUrl}">${dto.memberId}</a>
				</td>
			</tr>
			<tr>
				<th>아이디</th>
				<td><c:out value="${dto.loginId}" /></td>
			</tr>
			<tr>
				<th>닉네임</th>
				<td><c:out value="${dto.nickname}" /></td>
			</tr>
			<tr>
				<th>이름</th>
				<td><c:out value="${dto.memberName}" /></td>
			</tr>
			<tr>
				<th>계정 상태</th>
				<td>
					<c:choose>
						<c:when test="${dto.withdrawnFlag eq 'Y'}"><span class="sa-badge sa-badge-neutral badge">탈퇴</span></c:when>
						<c:when test="${dto.blockedFlag eq 'Y'}"><span class="sa-badge sa-badge-warning badge">차단</span></c:when>
						<c:otherwise><span class="sa-badge sa-badge-success badge">정상</span></c:otherwise>
					</c:choose>
				</td>
			</tr>
			<tr>
				<th>연결된 업체</th>
				<td><c:out value="${dto.memberFacilityName}" default="없음" /></td>
			</tr>
		</table>
	</section>

	<section class="sa-card card">
		<div class="sa-card-head card-head">
			<h2>대상 시설</h2>
			<c:url var="facilityUrl" value="/admin/facility/view">
				<c:param name="facilityId" value="${dto.facilityId}" />
			</c:url>
			<a class="sa-button btn" href="${facilityUrl}">시설 상세</a>
		</div>
		<table class="sa-table tbl">
			<tr>
				<th>시설 번호</th>
				<td>${dto.facilityId}</td>
			</tr>
			<tr>
				<th>시설 이름</th>
				<td><a href="${facilityUrl}"><c:out value="${dto.facilityName}" /></a></td>
			</tr>
			<tr>
				<th>주소</th>
				<td><c:out value="${dto.address}" default="-" /></td>
			</tr>
			<tr>
				<th>사용 상태</th>
				<td>
					<c:choose>
						<c:when test="${dto.facilityUsableFlag eq 'Y'}"><span class="sa-badge sa-badge-success badge">사용</span></c:when>
						<c:otherwise><span class="sa-badge sa-badge-neutral badge">사용 안 함</span></c:otherwise>
					</c:choose>
				</td>
			</tr>
			<tr>
				<th>담당 업체</th>
				<td><c:out value="${dto.facilityManagerLoginId}" default="없음" /></td>
			</tr>
			<tr>
				<th>같은 시설 신청</th>
				<td>
					<c:choose>
						<c:when test="${dto.samePendingCount > 0}">대기 중인 신청 ${dto.samePendingCount}건 더 있음</c:when>
						<c:otherwise>없음</c:otherwise>
					</c:choose>
				</td>
			</tr>
		</table>
	</section>

	<section class="sa-card card">
		<div class="sa-card-head card-head"><h2>처리 정보</h2></div>
		<table class="sa-table tbl">
			<tr>
				<th>심사 메모</th>
				<td><c:out value="${dto.reviewNote}" default="-" /></td>
			</tr>
			<tr>
				<th>심사 시각</th>
				<td><c:out value="${dto.reviewedAt}" default="-" /></td>
			</tr>
			<tr>
				<th>승인 시각</th>
				<td><c:out value="${dto.approvedAt}" default="-" /></td>
			</tr>
			<tr>
				<th>회수 사유</th>
				<td><c:out value="${dto.revokedReason}" default="-" /></td>
			</tr>
			<tr>
				<th>회수 시각</th>
				<td><c:out value="${dto.revokedAt}" default="-" /></td>
			</tr>
			<tr>
				<th>처리자</th>
				<td><c:out value="${dto.processorLoginId}" default="-" /></td>
			</tr>
		</table>
	</section>

	<section class="sa-card card">
		<div class="sa-card-head card-head"><h2>승인 시점 확인 · 처리</h2></div>
		<c:choose>
			<c:when test="${dto.approvalStatus eq 'PENDING'}">
				<%-- 승인 가능 여부 (F-03-02: 1계정 1역할, 탈퇴 · 차단 신청자, 이미 연결된 시설) --%>
				<c:choose>
					<c:when test="${empty approveProblems}">
						<div class="sa-alert sa-alert-success">
							✓ 승인할 수 있습니다. 승인하면 신청자에게
							<b>${dto.placeType eq 'PARKING' ? '주차장 업체(역할 3)' : '음식점 업체(역할 2)'}</b> 역할을 주고
							<c:out value="${dto.facilityName}" />과(와) 1:1로 연결합니다.
						</div>
					</c:when>
					<c:otherwise>
						<div class="sa-alert sa-alert-danger">
							<strong>승인할 수 없습니다.</strong>
							<ul>
								<c:forEach items="${approveProblems}" var="problem">
									<li><c:out value="${problem}" /></li>
								</c:forEach>
							</ul>
						</div>
					</c:otherwise>
				</c:choose>

				<%-- 판단 메모 하나로 반려 · 승인. 반려는 메모 필수, 승인은 선택(formnovalidate) --%>
				<form method="post" action="<c:url value='/admin/business/application/reject'/>">
<input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
					<input type="hidden" name="applicationId" value="${dto.applicationId}">
					<div class="sa-field field">
						<label for="review-note">판단 메모</label>
						<textarea class="textarea" id="review-note" name="reviewNote" maxlength="330" required placeholder="승인 · 반려 판단 내용을 기록합니다."></textarea>
					</div>
					<div class="sa-card-actions">
						<button class="sa-button sa-button-danger btn" type="submit"
						        onclick="return confirm('이 신청을 반려할까요?');">반려</button>
						<button class="sa-button sa-button-primary btn primary" type="submit"
						        formaction="<c:url value='/admin/business/application/approve'/>" formnovalidate
						        onclick="return confirm('승인하면 신청자에게 업체 역할을 주고 대상 시설과 1:1로 연결합니다. 승인할까요?');"
						        ${empty approveProblems ? '' : 'disabled'}>승인</button>
					</div>
				</form>
			</c:when>
			<%-- 승인된 신청: 권한 회수 (F-03-03) --%>
			<c:when test="${dto.approvalStatus eq 'APPROVED'}">
				<p class="sa-help">승인된 업체입니다. 권한을 회수하면 업체 역할이 삭제되어 일반 회원으로 돌아가고, 담당 시설 연결은 "회수됨"으로 남습니다.</p>
				<form method="post" action="<c:url value='/admin/business/application/revoke'/>"
				      onsubmit="return confirm('이 계정의 업체 권한을 회수할까요? 다음 요청부터 업체 기능을 쓸 수 없습니다.');">
<input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
					<input type="hidden" name="applicationId" value="${dto.applicationId}">
					<div class="sa-field field">
						<label for="revoked-reason">회수 사유</label>
						<textarea class="textarea" id="revoked-reason" name="revokedReason" maxlength="160" required placeholder="회수 사유 (한글 160자 이내)"></textarea>
					</div>
					<div class="sa-card-actions">
						<button class="sa-button sa-button-danger btn" type="submit">권한 회수</button>
					</div>
				</form>
			</c:when>
			<c:otherwise>
				<p class="sa-help">이미 처리된 신청입니다.</p>
			</c:otherwise>
		</c:choose>
	</section>

	</main><%@ include file="/WEB-INF/views/admin/inc/footer.jsp" %>
</div>
</body>
</html>
