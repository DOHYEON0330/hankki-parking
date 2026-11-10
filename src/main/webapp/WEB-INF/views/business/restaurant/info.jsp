<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="식당 정보 관리" />
<%-- 입력 오류로 돌아오면 보낸 값(form)을, 아니면 저장된 값(info)을 채운다 --%>
<c:set var="v" value="${not empty form ? form : info}" />
<!DOCTYPE html>
<html lang="ko" class="business-page">
<head>
<%@ include file="/WEB-INF/views/inc/user-head.jsp" %>
	<link rel="stylesheet" href="${path}/resources/css/business/business.css?v=${ver}">
	<link rel="stylesheet" href="${path}/resources/css/business/restaurant.css?v=${ver}">
</head>
<body class="business">

<%@ include file="/WEB-INF/views/inc/header.jsp" %>

<div class="wrap">
	<%@ include file="/WEB-INF/views/business/inc/sidebar.jsp" %>

	<%-- 식당 정보 관리 (시안 food/info.do, F-33-02). 지도 상세 · 필터에 바로 쓰이는 값만 받는다 --%>
	<main class="business-main">
		<div class="business-head">
			<h1>식당 정보 관리</h1>
			<p>승인된 담당 식당의 정보만 수정할 수 있어요. 저장하면 지도 식당 상세에 바로 반영돼요.</p>
		</div>

		<c:if test="${not empty infoError}"><p class="rm-notice" role="alert"><c:out value="${infoError}" /></p></c:if>

		<form method="post" action="${path}/business/restaurant/info" class="rs-form" id="infoForm" data-warn-unsaved>
			<section class="business-card">
				<div class="card-head">
					<h2>식당 정보</h2>
					<span class="help">최종 수정 <fmt:formatDate value="${info.updatedAt}" pattern="yyyy-MM-dd HH:mm" /></span>
				</div>
				<div class="rs-fgrid">
					<div class="rs-field">
						<label for="facilityName">식당 이름</label>
						<input type="text" id="facilityName" name="facilityName" maxlength="200" required data-bytes="200" value="${fn:escapeXml(v.facilityName)}">
					</div>
					<div class="rs-field">
						<label for="foodType">업종</label>
						<input type="text" id="foodType" name="foodType" maxlength="50" data-bytes="50" placeholder="예) 한식 · 백반"
							value="${fn:escapeXml(v.foodType)}" ${empty fdto.restaurantId ? 'readonly' : ''}>
					</div>
					<div class="rs-field wide">
						<label for="address">주소</label>
						<input type="text" id="address" value="${fn:escapeXml(info.address)}" readonly>
						<span class="help">주소는 지도 위치와 묶여 있어 직접 바꿀 수 없어요. 틀렸다면 사이드바의 '건의'로 알려 주세요.</span>
					</div>
					<div class="rs-field">
						<label for="phone">연락처</label>
						<input type="text" id="phone" name="phone" maxlength="30" inputmode="tel" placeholder="예) 02-465-0024" value="${fn:escapeXml(v.phone)}">
					</div>
					<div class="rs-field">
						<label for="operationStatus">영업 상태</label>
						<select id="operationStatus" name="operationStatus" data-saved="${fn:escapeXml(info.operationStatus)}">
							<option value="OPEN" ${v.operationStatus eq 'OPEN' ? 'selected' : ''}>영업 중</option>
							<option value="UNKNOWN" ${v.operationStatus eq 'UNKNOWN' ? 'selected' : ''}>미정 (정보 없음으로 표시)</option>
							<option value="CLOSED" ${v.operationStatus eq 'CLOSED' ? 'selected' : ''}>휴업 · 폐업 (지도에서 숨겨져요)</option>
						</select>
					</div>
					<div class="rs-field wide">
						<label for="introText">식당 소개</label>
						<textarea id="introText" name="introText" rows="3" maxlength="1000" data-bytes="1000" placeholder="대표 메뉴, 분위기 등을 소개해 주세요"
							${empty fdto.restaurantId ? 'readonly' : ''}><c:out value="${v.introText}" /></textarea>
						<span class="help" data-count-for="introText"></span>
					</div>
					<div class="rs-field wide">
						<label for="parkingText">주차 안내</label>
						<textarea id="parkingText" name="parkingText" rows="2" maxlength="500" data-bytes="500" placeholder="예) 건물 뒤 공영주차장 이용, 2시간 무료 주차권 제공"
							${empty fdto.restaurantId ? 'readonly' : ''}><c:out value="${v.parkingText}" /></textarea>
						<span class="help" data-count-for="parkingText"></span>
					</div>
				</div>
			</section>

			<section class="business-card">
				<div class="card-head"><h2>운영시간</h2><span class="help">지도의 '영업 정보'와 상세 화면에 보여요</span></div>
				<div class="rs-hour-tools">
					<button type="button" class="btn line sm" data-copy="weekday">월요일 시간을 평일에 적용</button>
					<button type="button" class="btn line sm" data-copy="all">월요일 시간을 매일 적용</button>
				</div>
				<div class="rs-hours">
					<c:forEach var="h" items="${hours}" varStatus="st">
						<%-- 입력 오류로 돌아오면 보낸 값을 우선 --%>
						<c:set var="fh" value="${not empty form and fn:length(form.hours) > st.index ? form.hours[st.index] : null}" />
						<c:set var="mode" value="${not empty fh ? fh.mode : h.mode}" />
						<div class="rs-hour ${mode eq 'OPEN' ? '' : 'off'}" data-day="${h.dayType}">
							<b>${h.label}</b>
							<input type="hidden" name="hours[${st.index}].dayType" value="${h.dayType}">
							<select name="hours[${st.index}].mode" aria-label="${h.label} 영업 방식">
								<option value="OPEN" ${mode eq 'OPEN' ? 'selected' : ''}>영업</option>
								<option value="CLOSED" ${mode eq 'CLOSED' ? 'selected' : ''}>휴무</option>
								<option value="ALLDAY" ${mode eq 'ALLDAY' ? 'selected' : ''}>24시간</option>
								<option value="NONE" ${mode eq 'NONE' ? 'selected' : ''}>정보 없음</option>
							</select>
							<div class="t">
								<input type="time" name="hours[${st.index}].open" aria-label="${h.label} 시작" value="${fn:escapeXml(not empty fh ? fh.open : h.startTime)}">
								<span>~</span>
								<input type="time" name="hours[${st.index}].close" aria-label="${h.label} 종료" value="${fn:escapeXml(not empty fh ? fh.close : h.endTime)}">
							</div>
						</div>
					</c:forEach>
				</div>
				<p class="help" style="margin-top:10px;">종료가 시작보다 이르면(예: 18:00 ~ 02:00) 다음 날 새벽까지 영업으로 저장해요. 브레이크 타임은 아직 저장할 칸이 없어 소개에 적어 주세요.</p>
			</section>

			<section class="business-card">
				<div class="card-head"><h2>시설 조건</h2><span class="help">지도 필터와 식당 상세에 쓰여요</span></div>
				<c:choose>
					<c:when test="${empty services}"><p class="help">등록된 조건 목록이 없어요.</p></c:when>
					<c:otherwise>
						<%-- 조건 칸이 있었다는 표시. 체크를 모두 빼도 빈 목록으로 저장된다 --%>
						<input type="hidden" name="servicesShown" value="true">
						<div class="rs-chk rs-chk-pick" role="group" aria-label="시설 조건">
							<c:forEach var="s" items="${services}">
								<label class="rs-pill">
									<input type="checkbox" name="services" value="${s.serviceId}" ${s.selected ? 'checked' : ''}>
									<span><c:out value="${s.serviceName}" /></span>
								</label>
							</c:forEach>
						</div>
						<p class="help" style="margin-top:10px;">우리 식당에 해당하는 조건을 모두 골라 주세요. 아래 '변경사항 저장'을 누르면 지도에 바로 반영돼요.</p>
					</c:otherwise>
				</c:choose>
			</section>

			<div class="rs-actions">
				<span class="help">변경 이력은 남기지 않고 최종 수정 시각만 바뀌어요.</span>
				<div class="rs-btn-row">
					<a href="${path}/business/restaurant/info" class="btn line">되돌리기</a>
					<button type="submit" class="btn primary">변경사항 저장</button>
				</div>
			</div>
		</form>
	</main>
</div>

<script src="${path}/resources/js/business/restaurant.js?v=${ver}"></script>
</body>
</html>
