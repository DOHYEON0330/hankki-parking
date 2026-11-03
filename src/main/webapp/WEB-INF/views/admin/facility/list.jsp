<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="isPark" value="${search.facilityType eq 'PARKING'}" />
<!DOCTYPE html>
<html>
<head>
	<meta charset="UTF-8">
	<title>시설 관리</title>
	<style>

	</style>
</head>
<body>
	<h1>시설 관리</h1>
	<p>맛집 · 주차장 목록을 조회합니다. 서비스 노출(사용 상태)은 시설 상세에서 바꿉니다.</p>

	<%-- 위쪽 숫자 카드 (TestMain admin/place/list.jsp) --%>
	<p>
		맛집 (사용 / 전체): <b>${stats.restaurantUsable}</b> / ${stats.restaurantTotal} ·
		주차장 (사용 / 전체): <b>${stats.parkingUsable}</b> / ${stats.parkingTotal} ·
		담당 업체 연결 시설: <b>${stats.linkedCount}</b>곳
	</p>

	<%-- 탭: 맛집 / 주차장 --%>
	<p>
		<c:choose>
			<c:when test="${isPark}">
				<a href="<c:url value='/admin/facility/list'/>">맛집 (${stats.restaurantTotal})</a> |
				<b>주차장 (${stats.parkingTotal})</b>
			</c:when>
			<c:otherwise>
				<b>맛집 (${stats.restaurantTotal})</b> |
				<a href="<c:url value='/admin/facility/list?facilityType=PARKING'/>">주차장 (${stats.parkingTotal})</a>
			</c:otherwise>
		</c:choose>
	</p>

	<form method="get" action="<c:url value='/admin/facility/list'/>">
		<input type="hidden" name="facilityType" value="<c:out value='${search.facilityType}'/>">
		<select name="districtName">
			<option value="">전체 구</option>
			<c:forEach items="${districts}" var="district">
				<option value="<c:out value='${district}'/>" ${search.districtName eq district ? 'selected' : ''}><c:out value="${district}" /></option>
			</c:forEach>
		</select>
		<select name="usableFlag">
			<option value="">전체 사용 상태</option>
			<option value="Y" ${search.usableFlag eq 'Y' ? 'selected' : ''}>사용</option>
			<option value="N" ${search.usableFlag eq 'N' ? 'selected' : ''}>미사용</option>
		</select>
		<select name="manager">
			<option value="">전체 담당 업체</option>
			<option value="linked" ${search.manager eq 'linked' ? 'selected' : ''}>연결됨</option>
			<option value="unlinked" ${search.manager eq 'unlinked' ? 'selected' : ''}>미연결</option>
		</select>
		<input type="text" name="keyword" value="<c:out value='${search.keyword}'/>" placeholder="${isPark ? '주차장명' : '상호명'} · 주소 · 시설 번호">
		<button type="submit">검색</button>
		<c:url var="resetUrl" value="/admin/facility/list">
			<c:if test="${isPark}"><c:param name="facilityType" value="PARKING" /></c:if>
		</c:url>
		<a href="${resetUrl}">초기화</a>
		<span>${fn:length(list)}건 (최근 수정 순 최대 100건)</span>
	</form>

	<table border="1">
		<tr>
			<th>번호</th>
			<th>${isPark ? '주차장명' : '상호명'}</th>
			<th>주소</th>
			<c:choose>
				<c:when test="${isPark}">
					<th>API 면수</th>
					<th>도면</th>
					<th>업체 현황</th>
				</c:when>
				<c:otherwise>
					<th>평점</th>
					<th>리뷰</th>
				</c:otherwise>
			</c:choose>
			<th>담당 업체</th>
			<th>운영 상태</th>
			<th>최종 수정</th>
			<th>서비스 노출</th>
		</tr>
		<c:forEach items="${list}" var="dto">
			<tr>
				<td>${dto.facilityId}</td>
				<td>
					<c:url var="viewUrl" value="/admin/facility/view">
						<c:param name="facilityId" value="${dto.facilityId}" />
					</c:url>
					<a href="${viewUrl}"><c:out value="${dto.facilityName}" /></a>
				</td>
				<td><c:out value="${dto.address}" default="-" /></td>
				<c:choose>
					<c:when test="${isPark}">
						<td><c:out value="${dto.totalSpaces}" default="-" /></td>
						<td>${dto.drawingCount > 0 ? '있음' : '없음'}</td>
						<td>
							<c:choose>
								<c:when test="${dto.statusValid eq 'Y'}">유효</c:when>
								<c:when test="${dto.statusValid eq 'N'}">만료</c:when>
								<c:otherwise>없음</c:otherwise>
							</c:choose>
						</td>
					</c:when>
					<c:otherwise>
						<td><c:out value="${dto.reviewAvg}" default="-" /></td>
						<td>${dto.reviewCount}</td>
					</c:otherwise>
				</c:choose>
				<td><c:out value="${dto.managerLoginId}" default="미연결" /></td>
				<td>
					<c:choose>
						<c:when test="${dto.operationStatus eq 'OPEN'}">${isPark ? '운영 중' : '영업 중'}</c:when>
						<c:otherwise><c:out value="${dto.operationStatus}" /></c:otherwise>
					</c:choose>
				</td>
				<td>${dto.updatedAt}</td>
				<td>${dto.usableFlag eq 'Y' ? '노출' : '숨김'}</td>
			</tr>
		</c:forEach>
	</table>

	<c:if test="${empty list}">
		<c:choose>
			<c:when test="${not empty search.districtName or not empty search.usableFlag or not empty search.manager or not empty search.keyword}">
				<p>검색 조건에 맞는 시설이 없습니다.</p>
			</c:when>
			<c:otherwise>
				<p>등록된 ${isPark ? '주차장' : '맛집'}이 없습니다.</p>
			</c:otherwise>
		</c:choose>
	</c:if>

</body>
</html>
