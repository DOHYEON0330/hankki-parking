<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
	<meta charset="UTF-8">
	<title>업체 신청 상세</title>
	<style>
		
	</style>
</head>
<body>
	<h1>업체 신청 상세</h1>
	<h2>신청 정보</h2>
	<table border="1">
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
	
	<h2>신청자</h2>
	<table border="1">
		<tr>
			<th>회원 번호</th>
			<td>
				<a href="${memberUrl}">${dto.memberId}</a>
			</td>
		</tr>
		<tr>
			<th>아이디</th>
			<td>
				<c:url var="viewUrl" value="/admin/business/application/view">
					<c:param name="applicationId" value="${dto.applicationId}" />
				</c:url>
				<c:out value="${dto.loginId}" />
			</td>
		</tr>
		<tr>
			<th>닉네임</th>
			<td><c:out value="${dto.nickname}" /></td>
		</tr>
		<tr>
			<th>탈퇴 여부</th>
			<td>${dto.withdrawnFlag eq 'Y' ? '탈퇴한 회원' : '정상'}</td>
		</tr>
	</table>
	
	<h2>대상 시설</h2>
	<table border="1">
		<tr>
			<th>시설 번호</th>
			<td>${dto.facilityId}</td>
		</tr>
		<tr>
			<th>시설 이름</th>
			<td><c:out value="${dto.facilityName}" /></td>
		</tr>
		<tr>
			<th>주소</th>
			<td><c:out value="${dto.address}" default="-" /></td>
		</tr>
	</table>
	
	<h2>처리 정보</h2>
	<table border="1">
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
	</table>
	
	<a href="<c:url value='/admin/business/application/list'/>">목록으로</a>
	

</body>
</html>