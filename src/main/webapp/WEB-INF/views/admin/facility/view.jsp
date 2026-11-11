<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="isPark" value="${dto.facilityType eq 'PARKING'}"/>
<c:url var="listUrl" value="/admin/facility/list"><c:if test="${isPark}"><c:param name="facilityType" value="PARKING"/></c:if></c:url>
<%-- 시설 단위 정보만 저장하므로 출처 · 최종 수정은 항목별이 아니라 시설 전체 기준 --%>
<c:choose>
	<c:when test="${not empty dto.apiSourceType}"><c:set var="srcTag"><span class="src-tag src-api" style="margin:0;">공식 (최초 수집)</span></c:set></c:when>
	<c:otherwise><c:set var="srcTag"><span class="src-tag src-admin" style="margin:0;">직접 등록</span></c:set></c:otherwise>
</c:choose>
<c:set var="lastChange"><c:out value="${empty dto.updatedAt ? dto.createdAt : dto.updatedAt}"/><c:if test="${not empty dto.updaterLoginId}"> · <c:out value="${dto.updaterLoginId}"/></c:if></c:set>
<!DOCTYPE html>
<html lang="ko">
<head><c:set var="activeMenu" value="facility"/><c:set var="pageTitle" value="시설 상세"/><%@ include file="/WEB-INF/views/admin/inc/head.jsp" %>
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin.css?v=5811686d46d7'/>">
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin-reference.css?v=776731dba626'/>">
<script defer src="<c:url value='/resources/js/admin/admin.js?v=6a1e0d6cd0c2'/>"></script>
</head>
<body class="sa-app admin"><a class="sa-skip" href="#main-content">본문 바로가기</a><%@ include file="/WEB-INF/views/admin/inc/sidebar.jsp" %>
<div class="sa-workspace main"><%@ include file="/WEB-INF/views/admin/inc/header.jsp" %>
<main class="sa-main content" id="main-content" tabindex="-1"><%@ include file="/WEB-INF/views/admin/inc/messages.jsp" %>

<div class="page-head">
	<div>
		<h1>시설 상세</h1>
		<p>시설의 현재 기본정보와 출처를 확인하고, 운영 상태 · 사용 상태 · 중복을 정리합니다.</p>
	</div>
	<div class="actions"><a href="${listUrl}" class="btn">목록으로</a></div>
</div>

<c:if test="${not empty message}"><div class="sa-alert sa-alert-info" role="status"><c:out value="${message}"/></div></c:if>

<div class="card">
	<div class="card-body" style="display:flex; justify-content:space-between; align-items:center; gap:20px; flex-wrap:wrap;">
		<div>
			<div style="display:flex; align-items:center; gap:8px; margin-bottom:6px;">
				<span class="badge ${isPark ? 'park' : 'food'}">${isPark ? '주차장' : '맛집'}</span>
				<span class="badge ${dto.usableFlag eq 'Y' ? 'success' : ''}">${dto.usableFlag eq 'Y' ? '사용' : '미사용'}</span>
				<c:if test="${dto.operationStatus ne 'OPEN'}"><span class="badge warning">운영 확인 필요</span></c:if>
			</div>
			<div style="font-size:20px; font-weight:700;"><c:out value="${dto.facilityName}"/></div>
			<div class="text-sub">${dto.facilityId} · <c:out value="${dto.address}" default="-"/> · 담당 업체 <c:out value="${dto.managerLoginId}" default="없음"/></div>
		</div>
		<div style="display:flex; gap:28px; text-align:center;">
			<div><div class="text-sub" style="font-size:12px;">누적 조회</div><div class="bold" style="font-size:20px;"><fmt:formatNumber value="${dto.viewCount}"/></div></div>
			<c:choose>
				<c:when test="${isPark}">
					<div><div class="text-sub" style="font-size:12px;">API 면수</div><div class="bold" style="font-size:20px;"><c:out value="${dto.totalSpaces}" default="-"/></div></div>
					<div><div class="text-sub" style="font-size:12px;">도면</div><div class="bold" style="font-size:20px;">${dto.drawingCount gt 0 ? '등록' : '미등록'}</div></div>
					<div><div class="text-sub" style="font-size:12px;">빈자리</div><div class="bold text-success" style="font-size:20px;"><c:out value="${dto.statusFreeSpaces}" default="-"/></div></div>
					<div><div class="text-sub" style="font-size:12px;">마지막 갱신</div><div class="bold" style="font-size:20px;"><c:out value="${dto.statusCheckedAt}" default="-"/></div></div>
				</c:when>
				<c:otherwise>
					<div><div class="text-sub" style="font-size:12px;">평점</div><div class="bold" style="font-size:20px;"><c:out value="${dto.reviewAvg}" default="-"/></div></div>
					<div><div class="text-sub" style="font-size:12px;">리뷰</div><div class="bold" style="font-size:20px;"><fmt:formatNumber value="${dto.reviewCount}"/></div></div>
					<div><div class="text-sub" style="font-size:12px;">메뉴</div><div class="bold" style="font-size:20px;"><fmt:formatNumber value="${dto.menuCount}"/></div></div>
				</c:otherwise>
			</c:choose>
		</div>
	</div>
</div>

<div class="grid side">
	<div>
		<div class="card">
			<div class="card-head">
				<div>
					<h2>기본정보</h2>
					<span class="sub">공식 기본정보 · 업체 입력 · 관리자 수정을 출처로 구분합니다</span>
				</div>
				<button type="button" class="btn sm primary" data-modal="facility-edit-modal">기본정보 수정</button>
			</div>
			<div class="table-wrap">
				<table class="tbl compare">
					<thead><tr><th>항목</th><th>현재 값</th><th>출처</th><th>최종 수정</th></tr></thead>
					<tbody>
						<tr><td class="bold">이름</td><td><c:out value="${dto.facilityName}"/></td><td>${srcTag}</td><td>${lastChange}</td></tr>
						<tr><td class="bold">주소</td><td><c:out value="${dto.address}" default="-"/> <c:out value="${dto.addressDetail}"/></td><td>${srcTag}</td><td>${lastChange}</td></tr>
						<tr><td class="bold">좌표</td><td>
							<c:choose>
								<c:when test="${not empty dto.latitude and not empty dto.longitude}">${dto.latitude}, ${dto.longitude}</c:when>
								<c:otherwise>-</c:otherwise>
							</c:choose>
						</td><td>${srcTag}</td><td>${lastChange}</td></tr>
						<tr><td class="bold">연락처</td><td><c:out value="${dto.phone}" default="-"/></td><td>${srcTag}</td><td>${lastChange}</td></tr>
						<c:if test="${isPark}"><tr><td class="bold">API 면수</td><td><c:out value="${dto.totalSpaces}" default="-"/>면</td><td>${srcTag}</td><td>${lastChange}</td></tr></c:if>
						<tr><td class="bold">${isPark ? '운영시간' : '영업시간'}</td><td>
							<c:if test="${empty hours}"><span class="text-sub">정보 없음</span></c:if>
							<c:forEach items="${hours}" var="h" varStatus="row">
								<c:choose>
									<c:when test="${h.dayType eq 'MON'}">월</c:when>
									<c:when test="${h.dayType eq 'TUE'}">화</c:when>
									<c:when test="${h.dayType eq 'WED'}">수</c:when>
									<c:when test="${h.dayType eq 'THU'}">목</c:when>
									<c:when test="${h.dayType eq 'FRI'}">금</c:when>
									<c:when test="${h.dayType eq 'SAT'}">토</c:when>
									<c:when test="${h.dayType eq 'SUN'}">일</c:when>
									<c:when test="${h.dayType eq 'HOLIDAY'}">공휴일</c:when>
									<c:otherwise><c:out value="${h.dayType}"/></c:otherwise>
								</c:choose>
								<c:choose>
									<c:when test="${h.closedFlag eq 'Y'}">휴무</c:when>
									<c:when test="${h.allDayFlag eq 'Y'}">24시간</c:when>
									<c:otherwise><c:out value="${h.startTime}"/> ~ ${h.endDayOffset eq 1 ? '다음 날 ' : ''}<c:out value="${h.endTime}"/></c:otherwise>
								</c:choose>
								<c:if test="${not row.last}"><br></c:if>
							</c:forEach>
						</td><td>${empty hours ? '-' : srcTag}</td><td>${empty hours ? '-' : lastChange}</td></tr>
						<tr><td class="bold">${isPark ? '운영 상태' : '영업 상태'}</td><td>
							<c:choose>
								<c:when test="${dto.operationStatus eq 'OPEN'}">${isPark ? '운영 중' : '영업 중'}</c:when>
								<c:otherwise><c:out value="${dto.operationStatus}"/></c:otherwise>
							</c:choose>
						</td><td>${srcTag}</td><td>${lastChange}</td></tr>
					</tbody>
				</table>
			</div>
		</div>

		<c:if test="${isPark}">
			<div class="card">
				<div class="card-head">
					<div>
						<h2>업체 현황</h2>
						<span class="sub">마지막 현황 갱신 후 20분 동안만 유효 · 도면 저장일과 현황 갱신 시각은 따로 관리합니다</span>
					</div>
				</div>
				<div class="card-body">
					<div class="grid cols-2">
						<table class="info">
							<tr><th>도면</th><td>${dto.drawingCount gt 0 ? '등록됨' : '미등록'}</td></tr>
							<tr><th>도면 저장일</th><td><c:out value="${dto.drawingSavedAt}" default="-"/></td></tr>
							<tr><th>현황 입력 방식</th><td><c:out value="${dto.statusInputMode}" default="-"/></td></tr>
							<tr><th>마지막 현황 갱신</th><td><c:out value="${dto.statusCheckedAt}" default="-"/>
								<c:choose>
									<c:when test="${dto.statusValid eq 'Y'}"><span class="badge success">유효</span></c:when>
									<c:when test="${dto.statusValid eq 'N'}"><span class="badge warning">만료</span></c:when>
								</c:choose>
							</td></tr>
						</table>
						<div>
							<div class="kpi-row" style="grid-template-columns:repeat(2, 1fr);">
								<div><span>빈자리</span><b class="text-success"><c:out value="${dto.statusFreeSpaces}" default="-"/></b></div>
								<div><span>기준 면수</span><b><c:out value="${dto.statusBaseSpaces}" default="-"/></b></div>
							</div>
						</div>
					</div>
					<table class="info" style="margin-top:6px;">
						<tr><th>체감 혼잡도 · 회원 제보</th><td><span class="text-sub">정보 없음</span></td></tr>
						<tr><th>혼잡도 · 점유율 산정</th><td><c:out value="${dto.statusCrowdLevel}" default="-"/><c:if test="${not empty dto.statusOccupiedRate}"> <span class="text-sub">점유율 ${dto.statusOccupiedRate}% · 업체 현황으로 서버 산정</span></c:if></td></tr>
					</table>
					<p class="help">이용 불가 · 미확인은 빈자리로 계산하지 않습니다. 도면 면수와 API 면수는 구분해 표시합니다.</p>
				</div>
			</div>
		</c:if>

		<div class="card">
			<div class="card-head">
				<div>
					<h2>필터 속성</h2>
					<span class="sub">검증 데이터가 없는 조건은 충족으로 추정하지 않습니다</span>
				</div>
			</div>
			<div class="table-wrap">
				<table class="tbl compare">
					<thead><tr><th>속성</th><th>값</th><th>출처</th></tr></thead>
					<tbody>
						<c:choose>
							<c:when test="${isPark}">
								<tr><td class="bold">무료 주차</td><td class="${empty dto.freeFlag ? 'text-sub' : ''}">${dto.freeFlag eq 'Y' ? '무료' : dto.freeFlag eq 'N' ? '유료' : '정보 없음'}</td><td>${empty dto.freeFlag ? '-' : srcTag}</td></tr>
								<tr><td class="bold">대형차</td><td class="${empty dto.largeCarFlag ? 'text-sub' : ''}">${dto.largeCarFlag eq 'Y' ? '가능' : dto.largeCarFlag eq 'N' ? '불가' : '정보 없음'}</td><td>${empty dto.largeCarFlag ? '-' : srcTag}</td></tr>
								<tr><td class="bold">주차 가능 시간</td><td class="${empty hours ? 'text-sub' : ''}">${empty hours ? '정보 없음' : '운영시간 참고'}</td><td>${empty hours ? '-' : srcTag}</td></tr>
								<tr><td class="bold">예상 요금</td><td class="${empty dto.feeText ? 'text-sub' : ''}"><c:out value="${dto.feeText}" default="정보 없음 (요금 규칙 필요)"/></td><td>${empty dto.feeText ? '-' : srcTag}</td></tr>
								<tr><td class="bold">도보시간</td><td class="text-sub">정보 없음 (경로 근거 필요)</td><td>-</td></tr>
							</c:when>
							<c:otherwise>
								<tr><td class="bold">영업 중</td><td class="${empty hours ? 'text-sub' : ''}">${empty hours ? '정보 없음' : '판단 가능 (영업시간 있음)'}</td><td>${empty hours ? '-' : srcTag}</td></tr>
								<c:forEach items="${services}" var="s">
									<tr><td class="bold"><c:out value="${s.serviceName}"/></td><td class="${s.selectedFlag eq 'Y' ? '' : 'text-sub'}">${s.selectedFlag eq 'Y' ? '있음' : '정보 없음'}</td><td>${s.selectedFlag eq 'Y' ? '<span class="src-tag src-owner" style="margin:0;">업체</span>' : '-'}</td></tr>
								</c:forEach>
							</c:otherwise>
						</c:choose>
					</tbody>
				</table>
			</div>
		</div>
	</div>

	<div>
		<div class="card">
			<div class="card-head"><h2>운영 상태 확인</h2></div>
			<div class="card-body">
				<form method="post" action="<c:url value='/admin/facility/operation'/>">
					<input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
					<input type="hidden" name="facilityId" value="${dto.facilityId}">
					<div class="form-row">
						<label for="facility-operation">확인 결과</label>
						<select class="select" id="facility-operation" name="operationStatus">
							<option value="OPEN" ${dto.operationStatus eq 'OPEN' ? 'selected' : ''}>${isPark ? '운영 중' : '영업 중'}</option>
							<option value="UNKNOWN" ${dto.operationStatus eq 'UNKNOWN' ? 'selected' : ''}>운영 확인 필요</option>
							<option value="CLOSED" ${dto.operationStatus eq 'CLOSED' ? 'selected' : ''}>폐업</option>
						</select>
					</div>
					<p class="help">폐업으로 확인되면 일반 검색에서 제외됩니다.</p>
					<p class="help">폐업 근거가 부족하면 그대로 두고 확인 대상으로 표시합니다. (F-32-02)</p>
					<div class="form-actions"><button type="submit" class="btn primary">저장</button></div>
				</form>
			</div>
		</div>

		<div class="card">
			<div class="card-head"><h2>서비스 노출 (사용 상태)</h2></div>
			<form class="card-body" method="post" action="<c:url value='/admin/facility/usable'/>" data-confirm="서비스 노출 상태를 바꿀까요?">
				<input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
				<input type="hidden" name="facilityId" value="${dto.facilityId}">
				<div class="form-row">
					<div class="radio-group">
						<label><input type="radio" name="usableFlag" value="Y" ${dto.usableFlag eq 'Y' ? 'checked' : ''}> 사용</label>
						<label><input type="radio" name="usableFlag" value="N" ${dto.usableFlag eq 'N' ? 'checked' : ''}> 미사용</label>
					</div>
				</div>
				<div class="form-actions"><button type="submit" class="btn primary">저장</button></div>
			</form>
		</div>

		<div class="card">
			<div class="card-head"><h2>원천 · 등록 정보</h2></div>
			<div class="card-body">
				<table class="info">
					<tr><th>원천</th><td>
						<c:choose>
							<c:when test="${dto.apiSourceType eq 'PARKING_API'}">한국교통안전공단_주차정보 제공 API</c:when>
							<c:when test="${dto.apiSourceType eq 'RESTAURANT_API'}">서울시 일반음식점 인허가 정보</c:when>
							<c:otherwise>직접 등록</c:otherwise>
						</c:choose>
					</td></tr>
					<tr><th>원천 ID</th><td><c:out value="${dto.apiSourceId}" default="-"/></td></tr>
					<tr><th>생성일</th><td>${dto.createdAt}</td></tr>
					<tr><th>최종 수정일</th><td><c:out value="${dto.updatedAt}" default="-"/></td></tr>
					<tr><th>변경자</th><td><c:out value="${dto.updaterLoginId}" default="-"/></td></tr>
				</table>
				<p class="help">일반 데이터의 변경 전후 이력은 저장하지 않습니다.</p>
			</div>
		</div>
	</div>
</div>

<div class="card" style="margin-top:20px;">
	<div class="card-head">
		<div>
			<h2>중복 의심 시설</h2>
			<span class="sub">원천 ID · 주소 · 좌표 기준 · 이름만으로 중복을 판단하지 않습니다</span>
		</div>
	</div>
	<div class="empty">중복 판단 기준(F-31-02)이 정해지면 표시됩니다.</div>
</div>

<div class="modal" id="facility-edit-modal" aria-hidden="true">
	<form class="dialog" method="post" action="<c:url value='/admin/facility/update'/>">
		<input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
		<input type="hidden" name="facilityId" value="${dto.facilityId}">
		<div class="dialog-head">
			<h3>시설 기본정보 수정</h3>
			<button type="button" class="close" data-close aria-label="닫기">&times;</button>
		</div>
		<div class="dialog-body">
			<div class="form-row"><label for="edit-name">이름</label><input type="text" class="input" id="edit-name" name="facilityName" maxlength="66" required value="<c:out value='${dto.facilityName}'/>"></div>
			<div class="form-row"><label for="edit-address">주소</label><input type="text" class="input" id="edit-address" name="address" maxlength="100" value="<c:out value='${dto.address}'/>"></div>
			<div class="form-row"><label for="edit-detail">상세 주소</label><input type="text" class="input" id="edit-detail" name="addressDetail" maxlength="66" value="<c:out value='${dto.addressDetail}'/>"></div>
			<div class="form-row"><label for="edit-phone">전화번호</label><input type="text" class="input" id="edit-phone" name="phone" maxlength="30" value="<c:out value='${dto.phone}'/>"></div>
			<div class="form-row"><label for="edit-lat">위도</label><input type="text" class="input" id="edit-lat" name="latitude" inputmode="decimal" value="<c:out value='${dto.latitude}'/>"></div>
			<div class="form-row"><label for="edit-lng">경도</label><input type="text" class="input" id="edit-lng" name="longitude" inputmode="decimal" value="<c:out value='${dto.longitude}'/>"></div>
			<p class="help">다시 수집해도 이 값은 덮어쓰이지 않습니다.</p>
		</div>
		<div class="dialog-foot">
			<button type="button" class="btn" data-close>닫기</button>
			<button type="submit" class="btn primary">저장</button>
		</div>
	</form>
</div>
</main><%@ include file="/WEB-INF/views/admin/inc/footer.jsp" %>
</div>
</body>
</html>
