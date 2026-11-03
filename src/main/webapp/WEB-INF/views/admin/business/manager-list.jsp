<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html>
<head>
	<meta charset="UTF-8">
	<title>업체 계정 목록</title>
	<style>

	</style>
</head>
<body>
	<h1>업체 계정 목록</h1>

	<%-- 탭: 신청 대기 / 처리 완료 / 업체 계정 목록 (TestMain owner/list.jsp의 탭) --%>
	<p>
		<a href="<c:url value='/admin/business/application/list'/>">신청 대기</a> |
		<a href="<c:url value='/admin/business/application/list?tab=done'/>">처리 완료</a> |
		<b>업체 계정 목록</b>
	</p>

	<form method="get" action="<c:url value='/admin/business/manager/list'/>">
		<select name="facilityType">
			<option value="">전체 구분</option>
			<option value="RESTAURANT" ${search.facilityType eq 'RESTAURANT' ? 'selected' : ''}>식당</option>
			<option value="PARKING" ${search.facilityType eq 'PARKING' ? 'selected' : ''}>주차장</option>
		</select>
		<select name="status">
			<option value="">전체 상태</option>
			<option value="normal" ${search.status eq 'normal' ? 'selected' : ''}>정상</option>
			<option value="blocked" ${search.status eq 'blocked' ? 'selected' : ''}>차단</option>
			<option value="withdrawn" ${search.status eq 'withdrawn' ? 'selected' : ''}>탈퇴</option>
			<option value="revoked" ${search.status eq 'revoked' ? 'selected' : ''}>회수됨</option>
		</select>
		<input type="text" name="keyword" value="<c:out value='${search.keyword}'/>" placeholder="아이디 · 시설명">
		<button type="submit">검색</button>
		<a href="<c:url value='/admin/business/manager/list'/>">초기화</a>
		<span>총 <b>${fn:length(list)}</b>개</span>
	</form>

	<table border="1">
		<tr>
			<th>아이디</th>
			<th>구분</th>
			<th>담당 시설</th>
			<th>승인일</th>
			<th>계정 상태</th>
			<th>업체 권한</th>
			<th>관리</th>
		</tr>
		<c:forEach items="${list}" var="dto">
			<tr>
				<td>
					<c:out value="${dto.loginId}" /> (<c:out value="${dto.memberName}" />)
				</td>
				<td>
					<c:choose>
						<c:when test="${dto.facilityType eq 'RESTAURANT'}">식당</c:when>
						<c:when test="${dto.facilityType eq 'PARKING'}">주차장</c:when>
						<c:otherwise><c:out value="${dto.facilityType}" /></c:otherwise>
					</c:choose>
				</td>
				<td>
					<c:url var="facilityUrl" value="/admin/facility/view">
						<c:param name="facilityId" value="${dto.facilityId}" />
					</c:url>
					<a href="${facilityUrl}"><c:out value="${dto.facilityName}" /></a> (${dto.facilityId})
				</td>
				<td>${dto.createdAt}</td>
				<td>
					<c:choose>
						<c:when test="${dto.withdrawnFlag eq 'Y'}">탈퇴</c:when>
						<c:when test="${dto.blockedFlag eq 'Y'}">차단</c:when>
						<c:otherwise>정상</c:otherwise>
					</c:choose>
				</td>
				<td>${dto.usableFlag eq 'Y' ? '승인' : '회수됨'}</td>
				<td>
					<%-- 업체 상세 화면은 규칙 문서에 없어서 회원 상세로 연결. 권한 회수 버튼은 17단계 --%>
					<c:url var="memberUrl" value="/admin/member/view">
						<c:param name="memberId" value="${dto.memberId}" />
					</c:url>
					<a href="${memberUrl}">상세</a>
				</td>
			</tr>
		</c:forEach>
	</table>

	<c:if test="${empty list}">
		<c:choose>
			<c:when test="${not empty search.keyword or not empty search.status or not empty search.facilityType}">
				<p>검색 조건에 맞는 업체 계정이 없습니다.</p>
			</c:when>
			<c:otherwise>
				<p>업체 계정이 없습니다.</p>
			</c:otherwise>
		</c:choose>
	</c:if>

</body>
</html>
