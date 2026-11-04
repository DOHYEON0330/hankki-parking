<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="isPark" value="${dto.facilityType eq 'PARKING'}" />
<!DOCTYPE html>
<html lang="ko">
<head><c:set var="activeMenu" value="facility"/><c:set var="pageTitle" value="시설 상세"/><%@ include file="/WEB-INF/views/admin/inc/head.jsp" %>
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin.css?v=5811686d46d7'/>">
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin-reference.css?v=99770a9133c4'/>">
<script defer src="<c:url value='/resources/js/admin/admin.js?v=ecbaee2447a3'/>"></script>
</head>
<body class="sa-app admin"><a class="sa-skip" href="#main-content">본문 바로가기</a><%@ include file="/WEB-INF/views/admin/inc/sidebar.jsp" %>
<div class="sa-workspace main"><%@ include file="/WEB-INF/views/admin/inc/header.jsp" %>
<main class="sa-main content" id="main-content" tabindex="-1"><%@ include file="/WEB-INF/views/admin/inc/messages.jsp" %>

	<c:url var="listUrl" value="/admin/facility/list">
		<c:if test="${isPark}"><c:param name="facilityType" value="PARKING" /></c:if>
	</c:url>
	<section class="sa-page-head page-head">
		<div>
			<p class="sa-eyebrow">FACILITY</p>
			<h1>시설 상세</h1>
			<p>시설의 현재 기본정보와 출처를 확인하고, 사용 상태를 정리합니다.</p>
		</div>
		<a class="sa-button btn" href="${listUrl}">← 목록으로</a>
	</section>

	<%-- 시설 요약 배지 (TestMain admin/place/view.jsp) --%>
	<div class="sa-inline-actions btn-group">
		<span class="sa-badge badge">${isPark ? '주차장' : '맛집'}</span>
		<c:choose>
			<c:when test="${dto.usableFlag eq 'Y'}"><span class="sa-badge sa-badge-success badge">사용</span></c:when>
			<c:otherwise><span class="sa-badge sa-badge-neutral badge">미사용</span></c:otherwise>
		</c:choose>
		<c:if test="${isPark}">
			<c:choose>
				<c:when test="${dto.statusValid eq 'Y'}"><span class="sa-badge sa-badge-success badge">현황 유효</span></c:when>
				<c:when test="${dto.statusValid eq 'N'}"><span class="sa-badge sa-badge-warning badge">현황 만료</span></c:when>
				<c:otherwise><span class="sa-badge sa-badge-neutral badge">현황 없음</span></c:otherwise>
			</c:choose>
		</c:if>
	</div>

	<c:if test="${not empty message}">
		<div class="sa-alert sa-alert-info" role="status"><c:out value="${message}" /></div>
	</c:if>

	<section class="sa-card card">
		<div class="sa-card-head card-head"><h2>기본정보</h2></div>
		<table class="sa-table tbl">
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
				<th>운영시간</th>
				<td>
					<c:if test="${empty hours}">정보 없음</c:if>
					<c:forEach items="${hours}" var="h">
						<c:choose>
							<c:when test="${h.dayType eq 'MON'}">월</c:when>
							<c:when test="${h.dayType eq 'TUE'}">화</c:when>
							<c:when test="${h.dayType eq 'WED'}">수</c:when>
							<c:when test="${h.dayType eq 'THU'}">목</c:when>
							<c:when test="${h.dayType eq 'FRI'}">금</c:when>
							<c:when test="${h.dayType eq 'SAT'}">토</c:when>
							<c:when test="${h.dayType eq 'SUN'}">일</c:when>
							<c:when test="${h.dayType eq 'HOLIDAY'}">공휴일</c:when>
							<c:otherwise><c:out value="${h.dayType}" /></c:otherwise>
						</c:choose>
						<c:choose>
							<c:when test="${h.closedFlag eq 'Y'}">휴무</c:when>
							<c:when test="${h.allDayFlag eq 'Y'}">24시간</c:when>
							<c:otherwise>${h.startTime} ~ ${h.endDayOffset eq 1 ? '다음 날 ' : ''}${h.endTime}</c:otherwise>
						</c:choose>
						<br>
					</c:forEach>
				</td>
			</tr>
			<c:if test="${not isPark}">
				<tr>
					<th>평점 · 리뷰</th>
					<td>
						<c:choose>
							<c:when test="${dto.reviewCount > 0}">${dto.reviewAvg}점 · 리뷰 ${dto.reviewCount}개</c:when>
							<c:otherwise>리뷰 없음</c:otherwise>
						</c:choose>
					</td>
				</tr>
			</c:if>
			<tr>
				<th>담당 업체</th>
				<td><c:out value="${dto.managerLoginId}" default="없음" /></td>
			</tr>
		</table>
		<p class="sa-help">담당 업체 연결은 업체 신청 관리에서만 처리합니다. 기본정보 수정은 재수집 규칙이 정해지면 추가됩니다.</p>
	</section>

	<c:choose>
		<c:when test="${isPark}">
			<section class="sa-card card">
				<div class="sa-card-head card-head"><h2>주차장 정보</h2></div>
				<table class="sa-table tbl">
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
						<th>이용 안내</th>
						<td><c:out value="${dto.guideText}" default="-" /></td>
					</tr>
				</table>
			</section>

			<%-- 업체가 입력한 도면 · 현황 (주차장 담당 기능의 테이블을 조회만 함) --%>
			<section class="sa-card card">
				<div class="sa-card-head card-head"><h2>업체 현황</h2></div>
				<table class="sa-table tbl">
					<tr>
						<th>도면</th>
						<td>
							<c:choose>
								<c:when test="${dto.drawingCount > 0}">${dto.drawingCount}개</c:when>
								<c:otherwise>없음</c:otherwise>
							</c:choose>
						</td>
					</tr>
					<tr>
						<th>도면 저장일</th>
						<td><c:out value="${dto.drawingSavedAt}" default="-" /></td>
					</tr>
					<tr>
						<th>현황 입력 방식</th>
						<td><c:out value="${dto.statusInputMode}" default="-" /></td>
					</tr>
					<tr>
						<th>마지막 현황 갱신</th>
						<td>
							<c:out value="${dto.statusCheckedAt}" default="-" />
							<c:choose>
								<c:when test="${dto.statusValid eq 'Y'}"><span class="sa-badge sa-badge-success badge">유효</span> ${dto.statusValidUntil}까지</c:when>
								<c:when test="${dto.statusValid eq 'N'}"><span class="sa-badge sa-badge-warning badge">만료</span> ${dto.statusValidUntil}</c:when>
							</c:choose>
						</td>
					</tr>
					<tr>
						<th>빈자리 / 기준 면수</th>
						<td>
							<c:choose>
								<c:when test="${not empty dto.statusFreeSpaces}">${dto.statusFreeSpaces} / ${dto.statusBaseSpaces}</c:when>
								<c:otherwise>-</c:otherwise>
							</c:choose>
						</td>
					</tr>
					<tr>
						<th>점유율</th>
						<td>
							<c:choose>
								<c:when test="${not empty dto.statusOccupiedRate}">${dto.statusOccupiedRate}%</c:when>
								<c:otherwise>-</c:otherwise>
							</c:choose>
						</td>
					</tr>
				</table>
				<p class="sa-help">도면 면수와 API 면수는 구분해 표시합니다. 혼잡도(회원 제보 · 점유율 산정)는 주차장 담당 기능과 연결되면 추가됩니다.</p>
			</section>

			<section class="sa-card card">
				<div class="sa-card-head card-head"><h2>필터 속성</h2></div>
				<table class="sa-table tbl">
					<thead>
						<tr>
							<th scope="col">속성</th>
							<th scope="col">값</th>
						</tr>
					</thead>
					<tbody>
						<tr>
							<td>무료 주차</td>
							<td>${dto.freeFlag eq 'Y' ? '무료' : dto.freeFlag eq 'N' ? '유료' : '정보 없음'}</td>
						</tr>
						<tr>
							<td>대형차</td>
							<td>${dto.largeCarFlag eq 'Y' ? '가능' : dto.largeCarFlag eq 'N' ? '불가' : '정보 없음'}</td>
						</tr>
						<tr>
							<td>주차 가능 시간</td>
							<td>${empty hours ? '정보 없음' : '운영시간 참고'}</td>
						</tr>
					</tbody>
				</table>
			</section>
		</c:when>
		<c:otherwise>
			<section class="sa-card card">
				<div class="sa-card-head card-head"><h2>맛집 정보</h2></div>
				<table class="sa-table tbl">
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
			</section>

			<section class="sa-card card">
				<div class="sa-card-head card-head"><h2>필터 속성</h2></div>
				<table class="sa-table tbl">
					<thead>
						<tr>
							<th scope="col">속성</th>
							<th scope="col">값</th>
						</tr>
					</thead>
					<tbody>
						<tr>
							<td>영업 중</td>
							<td>${empty hours ? '정보 없음' : '판단 가능 (영업시간 있음)'}</td>
						</tr>
						<c:forEach items="${services}" var="s">
							<tr>
								<td><c:out value="${s.serviceName}" /></td>
								<td>${s.selectedFlag eq 'Y' ? '있음' : '정보 없음'}</td>
							</tr>
						</c:forEach>
					</tbody>
				</table>
			</section>
		</c:otherwise>
	</c:choose>

	<section class="sa-card card">
		<div class="sa-card-head card-head"><h2>운영 상태</h2></div>
		<p>
			<c:choose>
				<c:when test="${dto.operationStatus eq 'OPEN'}"><span class="sa-badge sa-badge-success badge">${isPark ? '운영 중' : '영업 중'}</span></c:when>
				<c:otherwise><c:out value="${dto.operationStatus}" /></c:otherwise>
			</c:choose>
		</p>
		<p class="sa-help">휴업 · 폐업 확인은 운영 상태 코드가 정해지면 추가됩니다.</p>
	</section>

	<section class="sa-card card">
		<div class="sa-card-head card-head"><h2>서비스 노출 (사용 상태)</h2></div>
		<p>지금: <b>${dto.usableFlag eq 'Y' ? '사용 (서비스에 노출)' : '미사용 (서비스에서 숨김)'}</b></p>
		<form method="post" action="<c:url value='/admin/facility/usable'/>"
		      onsubmit="return confirm('서비스 노출 상태를 바꿀까요?');">
<input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
			<input type="hidden" name="facilityId" value="${dto.facilityId}">
			<div class="sa-field field">
				<label><input type="radio" name="usableFlag" value="Y" ${dto.usableFlag eq 'Y' ? 'checked' : ''}> 사용</label>
				<label><input type="radio" name="usableFlag" value="N" ${dto.usableFlag eq 'N' ? 'checked' : ''}> 미사용</label>
			</div>
			<div class="sa-card-actions">
				<button class="sa-button sa-button-primary btn primary" type="submit">저장</button>
			</div>
		</form>
	</section>

	<section class="sa-card card">
		<div class="sa-card-head card-head"><h2>원천 · 등록 정보</h2></div>
		<table class="sa-table tbl">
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
		<p class="sa-help">일반 데이터의 변경 전후 이력은 저장하지 않습니다.</p>
	</section>

	</main><%@ include file="/WEB-INF/views/admin/inc/footer.jsp" %>
</div>
</body>
</html>
