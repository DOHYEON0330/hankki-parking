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
	
	<form method="get" action="<c:url value='/admin/member/list'/>">
		<input type="text" name="keyword" value="<c:out value='${search.keyword}'/>" placeholder="아이디, 닉네임, 이름">
		<select name="status">
			<option value="">전체</option>
			<option value="normal" ${search.status eq 'normal' ? 'selected' : ''}>정상</option>
			<option value="blocked" ${search.status eq 'blocked' ? 'selected' : ''}>차단</option>
			<option value="withdrawn" ${search.status eq 'withdrawn' ? 'selected' : ''}>탈퇴</option>
		</select>
		<button type="submit">검색</button>
		<a href="<c:url value='/admin/member/list'/>">초기화</a>
	</form>
	
	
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
				<td>
					<c:url var="viewUrl" value="/admin/member/view">
						<c:param name="memberId" value="${dto.memberId}" />
					</c:url>
					<a href="${viewUrl}"><c:out value="${dto.loginId}"/></a>
				</td>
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
		<c:choose>
			<c:when test="${not empty search.keyword or not empty search.status}">
				<p>검색 조건에 맞는 회원이 없습니다.</p>
			</c:when>
			<c:otherwise>
				<p>회원이 없습니다.</p>
			</c:otherwise>
		</c:choose>
	</c:if>

</body>
</html>