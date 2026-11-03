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

	<%-- 신청 목록과 업체 계정 목록을 탭처럼 오감 (TestMain owner/list.jsp의 탭) --%>
	<p>
		<b>신청 목록</b> |
		<a href="<c:url value='/admin/business/manager/list'/>">업체 계정 목록</a>
	</p>

	<form method="get" action="<c:url value='/admin/business/application/list'/>">
		<input type="text" name="keyword" value="<c:out value='${search.keyword}'/>" placeholder="아이디, 이름, 시설 이름">
		<select name="status">
			<option value="">전체 상태</option>
			<option value="PENDING" ${search.status eq 'PENDING' ? 'selected' : ''}>대기</option>
			<option value="APPROVED" ${search.status eq 'APPROVED' ? 'selected' : ''}>승인</option>
			<option value="REJECTED" ${search.status eq 'REJECTED' ? 'selected' : ''}>반려</option>
			<option value="REVOKED" ${search.status eq 'REVOKED' ? 'selected' : ''}>회수</option>
		</select>
		<select name="placeType">
			<option value="">전체 종류</option>
			<option value="RESTAURANT" ${search.placeType eq 'RESTAURANT' ? 'selected' : ''}>식당</option>
			<option value="PARKING" ${search.placeType eq 'PARKING' ? 'selected' : ''}>주차장</option>
		</select>
		<button type="submit">검색</button>
		<a href="<c:url value='/admin/business/application/list'/>">초기화</a>
	</form>
	
	
	<table border="1">
		<tr>
			<th>번호</th>
			<th>신청자</th>
			<th>업체 종류</th>
			<th>대상 시설</th>
			<th>상태</th>
			<th>승인 시점 확인</th>
			<th>신청일</th>
			<th>처리</th>
		</tr>
		<c:forEach items="${list}" var="dto">
			<tr>
				<td>${dto.applicationId}</td>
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
				<td><c:out value="${dto.facilityName}" /></td>
				<td>
					<c:choose>
						<c:when test="${dto.approvalStatus eq 'PENDING'}">대기</c:when>
						<c:when test="${dto.approvalStatus eq 'APPROVED'}">승인</c:when>
						<c:when test="${dto.approvalStatus eq 'REJECTED'}">반려</c:when>
						<c:when test="${dto.approvalStatus eq 'REVOKED'}">회수</c:when>
						<c:otherwise><c:out value="${dto.approvalStatus}" /></c:otherwise>
					</c:choose>
				</td>
				<td>
					<c:choose>
						<c:when test="${dto.approvalStatus ne 'PENDING'}">-</c:when>
						<c:otherwise>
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
						</c:otherwise>
					</c:choose>
				</td>
				<td>${dto.createdAt}</td>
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
				<p>검색 조건에 맞는 신청이 없습니다.</p>
			</c:when>
			<c:otherwise>
				<p>업체 신청이 없습니다.</p>
			</c:otherwise>
		</c:choose>
	</c:if>

</body>
</html>