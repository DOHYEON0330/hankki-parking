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
	<c:if test="${not empty message}">
		<p><c:out value="${message}" /></p>
	</c:if>	
	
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
					<c:when test="${dto.withdrawnFlag eq 'Y'}">탈퇴</c:when>
					<c:when test="${dto.blockedFlag eq 'Y'}">차단</c:when>
					<c:otherwise>정상</c:otherwise>
				</c:choose>
			</td>
		</tr>
		<tr>
			<th>연결된 업체</th>
			<td><c:out value="${dto.memberFacilityName}" default="없음" /></td>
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
			<td>
				<c:url var="facilityUrl" value="/admin/facility/view">
					<c:param name="facilityId" value="${dto.facilityId}" />
				</c:url>
				<a href="${facilityUrl}"><c:out value="${dto.facilityName}" /></a>
			</td>
		</tr>
		<tr>
			<th>주소</th>
			<td><c:out value="${dto.address}" default="-" /></td>
		</tr>
		<tr>
			<th>사용 상태</th>
			<td>${dto.facilityUsableFlag eq 'Y' ? '사용' : '사용 안 함'}</td>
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
	
	<h2>승인 시점 확인 · 처리</h2>
	<c:choose>
		<c:when test="${dto.approvalStatus eq 'PENDING'}">
			<form method="post" action="<c:url value='/admin/business/application/reject'/>"
			      onsubmit="return confirm('이 신청을 반려할까요?');">
				<input type="hidden" name="applicationId" value="${dto.applicationId}">
				<p>판단 메모</p>
				<textarea name="reviewNote" maxlength="330" required placeholder="승인 · 반려 판단 내용을 기록합니다."></textarea>
				<button type="submit">반려</button>
			</form>
			<p>승인은 업체 역할 번호가 정해지면 추가됩니다.</p>
		</c:when>
		<c:otherwise>
			<p>이미 처리된 신청입니다.</p>
		</c:otherwise>
	</c:choose>
	
	<a href="<c:url value='/admin/business/application/list'/>">목록으로</a>
	

</body>
</html>