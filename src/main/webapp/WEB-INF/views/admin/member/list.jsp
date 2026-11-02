<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
	<meta charset="UTF-8">
	<title>회원관리</title>
	<style>
		
	</style>
</head>
<body>
	<h1>회원 관리</h1>
	<table border="1">
		<tr>
			<th>번호</th>
			<th>아이디</th>
			<th>닉네임</th>
			<th>이름</th>
			<th>이메일</th>
			<th>포인트</th>
			<th>차단</th>
			<th>탈퇴</th>
			<th>가입일</th>
		</tr>
		<c:forEach items="${list}" var="dto">
			<tr>
				<td>${dto.memberId}</td>
				<td><c:out value="${dto.loginId}"/></td>
				<td><c:out value="${dto.nickname}"/></td>
				<td><c:out value="${dto.memberName}"/></td>
				<td><c:out value="${dto.email}"/></td>
				<td>${dto.pointBalance}</td>
				<td>${dto.blockedFlag}</td>
				<td>${dto.withdrawnFlag}</td>
				<td>${dto.createdAt}</td>
			</tr>
		</c:forEach>
	</table>
	
	<c:if test="${empty list}">
		<p>회원이 없습니다.</p>
	</c:if>

</body>
</html>