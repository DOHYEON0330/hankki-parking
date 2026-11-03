<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="isPark" value="${dto.facilityType eq 'PARKING'}" />
<!DOCTYPE html>
<html>
<head>
	<meta charset="UTF-8">
	<title>시설 상세</title>
	<style>

	</style>
</head>
<body>
	<h1>시설 상세</h1>
	<c:if test="${not empty message}">
		<p><c:out value="${message}" /></p>
	</c:if>

	<h2>기본정보</h2>
	<table border="1">
		<tr>
			<th>시설 번호</th>
			<td>${dto.facilityId}</td>
		</tr>
		<tr>
			<th>구분</th>
			<td>
				<c:choose>
					<c:when test="${dto.facilityType eq 'RESTAURANT'}">맛집</c:when>
					<c:when test="${isPark}">주차장</c:when>
					<c:otherwise><c:out value="${dto.facilityType}" /></c:otherwise>
				</c:choose>
			</td>
		</tr>
		<tr>
			<th>이름</th>
			<td><c:out value="${dto.facilityName}" /></td>
		</tr>
		<tr>
			<th>주소</th>
			<td><c:out value="${dto.address}" default="-" /> <c:out value="${dto.addressDetail}" /></td>
		</tr>
		<tr>
			<th>구</th>
			<td><c:out value="${dto.districtName}" default="-" /></td>
		</tr>
		<tr>
			<th>좌표 (위도, 경도)</th>
			<td>
				<c:choose>
					<c:when test="${not empty dto.latitude and not empty dto.longitude}">${dto.latitude}, ${dto.longitude}</c:when>
					<c:otherwise>-</c:otherwise>
				</c:choose>
			</td>
		</tr>
		<tr>
			<th>연락처</th>
			<td><c:out value="${dto.phone}" default="-" /></td>
		</tr>
		<tr>
			<th>담당 업체</th>
			<td><c:out value="${dto.managerLoginId}" default="없음" /></td>
		</tr>
	</table>
	<p>담당 업체 연결은 업체 신청 관리에서만 처리합니다. 기본정보 수정은 재수집 규칙이 정해지면 추가됩니다.</p>

	<c:choose>
		<c:when test="${isPark}">
			<h2>주차장 정보</h2>
			<table border="1">
				<tr>
					<th>주차장 종류</th>
					<td><c:out value="${dto.parkingType}" default="-" /></td>
				</tr>
				<tr>
					<th>API 면수</th>
					<td><c:out value="${dto.totalSpaces}" default="-" /></td>
				</tr>
				<tr>
					<th>요금 안내</th>
					<td><c:out value="${dto.feeText}" default="-" /></td>
				</tr>
				<tr>
					<th>기본 요금</th>
					<td>
						<c:choose>
							<c:when test="${not empty dto.baseMinutes}">${dto.baseMinutes}분 ${dto.baseFee}원</c:when>
							<c:otherwise>-</c:otherwise>
						</c:choose>
					</td>
				</tr>
				<tr>
					<th>추가 요금</th>
					<td>
						<c:choose>
							<c:when test="${not empty dto.extraMinutes}">${dto.extraMinutes}분마다 ${dto.extraFee}원</c:when>
							<c:otherwise>-</c:otherwise>
						</c:choose>
					</td>
				</tr>
				<tr>
					<th>1일 요금</th>
					<td>
						<c:choose>
							<c:when test="${not empty dto.dailyFee}">${dto.dailyFee}원</c:when>
							<c:otherwise>-</c:otherwise>
						</c:choose>
					</td>
				</tr>
				<tr>
					<th>무료 주차</th>
					<td>${dto.freeFlag eq 'Y' ? '무료' : dto.freeFlag eq 'N' ? '유료' : '-'}</td>
				</tr>
				<tr>
					<th>대형차</th>
					<td>${dto.largeCarFlag eq 'Y' ? '가능' : dto.largeCarFlag eq 'N' ? '불가' : '-'}</td>
				</tr>
				<tr>
					<th>이용 안내</th>
					<td><c:out value="${dto.guideText}" default="-" /></td>
				</tr>
			</table>
		</c:when>
		<c:otherwise>
			<h2>맛집 정보</h2>
			<table border="1">
				<tr>
					<th>음식 종류</th>
					<td><c:out value="${dto.foodType}" default="-" /></td>
				</tr>
				<tr>
					<th>소개</th>
					<td><c:out value="${dto.introText}" default="-" /></td>
				</tr>
				<tr>
					<th>주차 안내</th>
					<td><c:out value="${dto.parkingText}" default="-" /></td>
				</tr>
			</table>
		</c:otherwise>
	</c:choose>

	<h2>운영 상태</h2>
	<p>
		<c:choose>
			<c:when test="${dto.operationStatus eq 'OPEN'}">${isPark ? '운영 중' : '영업 중'}</c:when>
			<c:otherwise><c:out value="${dto.operationStatus}" /></c:otherwise>
		</c:choose>
		(휴업 · 폐업 확인은 운영 상태 코드가 정해지면 추가됩니다.)
	</p>

	<h2>서비스 노출 (사용 상태)</h2>
	<p>지금: <b>${dto.usableFlag eq 'Y' ? '사용 (서비스에 노출)' : '미사용 (서비스에서 숨김)'}</b></p>
	<form method="post" action="<c:url value='/admin/facility/usable'/>"
	      onsubmit="return confirm('서비스 노출 상태를 바꿀까요?');">
		<input type="hidden" name="facilityId" value="${dto.facilityId}">
		<label><input type="radio" name="usableFlag" value="Y" ${dto.usableFlag eq 'Y' ? 'checked' : ''}> 사용</label>
		<label><input type="radio" name="usableFlag" value="N" ${dto.usableFlag eq 'N' ? 'checked' : ''}> 미사용</label>
		<button type="submit">저장</button>
	</form>

	<h2>원천 · 등록 정보</h2>
	<table border="1">
		<tr>
			<th>원천</th>
			<td>
				<c:choose>
					<c:when test="${dto.apiSourceType eq 'PARKING_API'}">주차장 API</c:when>
					<c:when test="${dto.apiSourceType eq 'RESTAURANT_API'}">식당 API</c:when>
					<c:when test="${empty dto.apiSourceType}">직접 등록</c:when>
					<c:otherwise><c:out value="${dto.apiSourceType}" /></c:otherwise>
				</c:choose>
			</td>
		</tr>
		<tr>
			<th>원천 ID</th>
			<td><c:out value="${dto.apiSourceId}" default="-" /></td>
		</tr>
		<tr>
			<th>생성일</th>
			<td>${dto.createdAt}</td>
		</tr>
		<tr>
			<th>최종 수정일</th>
			<td><c:out value="${dto.updatedAt}" default="-" /></td>
		</tr>
		<tr>
			<th>변경자</th>
			<td><c:out value="${dto.updaterLoginId}" default="-" /></td>
		</tr>
	</table>
	<p>일반 데이터의 변경 전후 이력은 저장하지 않습니다.</p>

	<c:url var="listUrl" value="/admin/facility/list">
		<c:if test="${isPark}"><c:param name="facilityType" value="PARKING" /></c:if>
	</c:url>
	<a href="${listUrl}">목록으로</a>

</body>
</html>
