<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
	<meta charset="UTF-8">
	<title>회원상세</title>
	<style>
		
	</style>
</head>
<body>
	<h1>회원 상세</h1>
	
	<table border="1">
		<tr>
			<th>회원 번호</th>
			<td>${dto.memberId}</td>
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
			<th>이메일</th>
			<td><c:out value="${dto.email}" /></td>
		</tr>
		<tr>
			<th>전화번호</th>
			<td><c:out value="${dto.phone}" default="-" /></td>
		</tr>
		<tr>
			<th>상태(정상·차단·탈퇴)</th>
			<td>
				<c:choose>
					<c:when test="${dto.withdrawnFlag eq 'Y'}">탈퇴</c:when>
					<c:when test="${dto.blockedFlag eq 'Y'}">차단</c:when>
					<c:otherwise>정상</c:otherwise>
				</c:choose>
			</td>
		</tr>
		<tr>
			<th>차단 사유</th>
			<td><c:out value="${dto.blockReason}" default="-"/></td>
		</tr>
		<tr>
			<th>차단 시각</th>
			<td><c:out value="${dto.blockedAt}" default="-"/></td>
		</tr>
		<tr>
			<th>탈퇴 시각</th>
			<td><c:out value="${dto.withdrawnAt}" default="-"/></td>
		</tr>
		<tr>
			<th>포인트</th>
			<td>${dto.pointBalance}</td>
		</tr>
		<tr>
			<th>가입일</th>
			<td>${dto.createdAt}</td>
		</tr>
		<tr>
			<th>수정일</th>
			<td><c:out value="${dto.updatedAt}" default="-"/></td>
		</tr>
	</table>
	<a href="<c:url value='/admin/member/list'/>">목록으로</a>
	

</body>
</html>