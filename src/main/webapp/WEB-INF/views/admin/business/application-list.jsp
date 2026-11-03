<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
	<meta charset="UTF-8">
	<title>업체 신청 관리</title>
	<style>

	</style>
</head>
<body>
	<h1>업체 신청 관리</h1>

	<%-- 탭: 신청 대기 / 처리 완료 / 업체 계정 목록 (TestMain owner/list.jsp의 탭) --%>
	<p>
		<c:choose>
			<c:when test="${search.tab eq 'done'}">
				<a href="<c:url value='/admin/business/application/list'/>">신청 대기</a> |
				<b>처리 완료</b> |
			</c:when>
			<c:otherwise>
				<b>신청 대기</b> |
				<a href="<c:url value='/admin/business/application/list?tab=done'/>">처리 완료</a> |
			</c:otherwise>
		</c:choose>
		<a href="<c:url value='/admin/business/manager/list'/>">업체 계정 목록</a>
	</p>

	<form method="get" action="<c:url value='/admin/business/application/list'/>">
		<%-- 검색해도 지금 탭이 유지되게 함께 보냄 --%>
		<input type="hidden" name="tab" value="<c:out value='${search.tab}'/>">
		<input type="text" name="keyword" value="<c:out value='${search.keyword}'/>" placeholder="아이디, 이름, 시설 이름">
		<%-- 처리 결과는 처리 완료 탭에서만 고름 (신청 대기 탭은 모두 대기) --%>
		<c:if test="${search.tab eq 'done'}">
			<select name="status">
				<option value="">전체 처리</option>
				<option value="APPROVED" ${search.status eq 'APPROVED' ? 'selected' : ''}>승인</option>
				<option value="REJECTED" ${search.status eq 'REJECTED' ? 'selected' : ''}>반려</option>
				<option value="REVOKED" ${search.status eq 'REVOKED' ? 'selected' : ''}>회수</option>
			</select>
		</c:if>
		<select name="placeType">
			<option value="">전체 종류</option>
			<option value="RESTAURANT" ${search.placeType eq 'RESTAURANT' ? 'selected' : ''}>식당</option>
			<option value="PARKING" ${search.placeType eq 'PARKING' ? 'selected' : ''}>주차장</option>
		</select>
		<button type="submit">검색</button>
		<c:url var="resetUrl" value="/admin/business/application/list">
			<c:if test="${search.tab eq 'done'}"><c:param name="tab" value="done" /></c:if>
		</c:url>
		<a href="${resetUrl}">초기화</a>
	</form>

	<c:choose>
		<%-- 처리 완료: 승인 · 반려 · 회수된 신청 --%>
		<c:when test="${search.tab eq 'done'}">
			<table border="1">
				<tr>
					<th>처리 시각</th>
					<th>대상 계정</th>
					<th>구분</th>
					<th>대상 시설</th>
					<th>처리</th>
					<th>판단 메모 · 회수 사유</th>
					<th>처리자</th>
					<th>상세</th>
				</tr>
				<c:forEach items="${list}" var="dto">
					<tr>
						<td><c:out value="${dto.processedAt}" default="-" /></td>
						<td>
							<c:out value="${dto.loginId}" /> (<c:out value="${dto.memberName}" />)
						</td>
						<td>
							<c:choose>
								<c:when test="${dto.placeType eq 'RESTAURANT'}">식당</c:when>
								<c:when test="${dto.placeType eq 'PARKING'}">주차장</c:when>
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
								<c:when test="${dto.approvalStatus eq 'APPROVED'}">승인</c:when>
								<c:when test="${dto.approvalStatus eq 'REJECTED'}">반려</c:when>
								<c:when test="${dto.approvalStatus eq 'REVOKED'}">회수</c:when>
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
							<a href="${viewUrl}">상세</a>
						</td>
					</tr>
				</c:forEach>
			</table>

			<c:if test="${empty list}">
				<c:choose>
					<c:when test="${not empty search.keyword or not empty search.status or not empty search.placeType}">
						<p>검색 조건에 맞는 처리 내역이 없습니다.</p>
					</c:when>
					<c:otherwise>
						<p>처리된 신청이 없습니다.</p>
					</c:otherwise>
				</c:choose>
			</c:if>
		</c:when>

		<%-- 신청 대기: 승인 · 반려를 기다리는 신청 --%>
		<c:otherwise>
			<table border="1">
				<tr>
					<th>신청일</th>
					<th>신청자</th>
					<th>구분</th>
					<th>대상 시설</th>
					<th>승인 시점 확인</th>
					<th>처리</th>
				</tr>
				<c:forEach items="${list}" var="dto">
					<tr>
						<td>${dto.createdAt}</td>
						<td>
							<c:out value="${dto.loginId}" /> (<c:out value="${dto.memberName}" />)
						</td>
						<td>
							<c:choose>
								<c:when test="${dto.placeType eq 'RESTAURANT'}">식당</c:when>
								<c:when test="${dto.placeType eq 'PARKING'}">주차장</c:when>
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
						</td>
						<td>
							<c:url var="viewUrl" value="/admin/business/application/view">
								<c:param name="applicationId" value="${dto.applicationId}" />
							</c:url>
							<a href="${viewUrl}">상세</a>
						</td>
					</tr>
				</c:forEach>
			</table>

			<c:if test="${empty list}">
				<c:choose>
					<c:when test="${not empty search.keyword or not empty search.placeType}">
						<p>검색 조건에 맞는 신청이 없습니다.</p>
					</c:when>
					<c:otherwise>
						<p>대기 중인 업체 신청이 없습니다.</p>
					</c:otherwise>
				</c:choose>
			</c:if>
		</c:otherwise>
	</c:choose>

</body>
</html>
