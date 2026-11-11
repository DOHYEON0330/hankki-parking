<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>운영시간 관리 | 한끼주차</title>
<link rel="icon" href="<c:url value='/resources/favicon.svg'/>">
<%@ include file="/WEB-INF/views/inc/user-head.jsp" %>
<link rel="stylesheet" href="<c:url value='/resources/css/business/business.css'/>">
<link rel="stylesheet" href="<c:url value='/resources/css/business/facility-info.css'/>">
<link rel="stylesheet" href="<c:url value='/resources/css/business/facility-hours-editor.css'/>">
</head>
<body>
<%@ include file="/WEB-INF/views/inc/header.jsp"%>
<div class="wrap">
    <%@ include file="/WEB-INF/views/business/inc/sidebar.jsp"%>
    <main class="business-main facility-info hours-editor">
        <div class="business-head"><h1>운영시간 관리</h1><p><c:out value="${fdto.facilityName}"/>의 운영시간과 특별 운영일을 관리하세요.</p></div>
        <c:if test="${managedFacilities.size() gt 1}">
            <nav aria-label="관리 시설 선택"><c:forEach var="facility" items="${managedFacilities}">
                <c:url var="facilityHoursUrl" value="/business/facility/hours"><c:param name="facilityId" value="${facility.facilityId}"/></c:url>
                <a class="btn" href="${facilityHoursUrl}"><c:out value="${facility.facilityName}"/></a>
            </c:forEach></nav>
        </c:if>
        <form id="hours-edit-form" class="business-card"
              action="<c:url value='/business/facility/hours/save'/>"
              data-id="${hours.facilityId}" data-revision="${hours.revision}" data-restaurant="${fdto.facilityType eq 'RESTAURANT'}">
            <div class="card-head"><h2>정규 운영시간</h2></div>
            <div class="hr-presets" role="group" aria-label="운영시간 입력 방식">
                <button type="button" data-mode="same">매일 같아요</button>
                <button type="button" data-mode="week">평일 · 주말 달라요</button>
                <button type="button" data-mode="each">요일별로 달라요</button>
            </div>
            <p class="help">공휴일은 별도로 설정합니다. 미등록 요일은 휴무로 표시되며 저장 시 등록됩니다.</p>
            <div id="regular-hours">
                <c:forTokens items="MON,TUE,WED,THU,FRI,SAT,SUN,HOLIDAY" delims="," var="code" varStatus="idx">
                    <fieldset class="hours-row" data-day="${code}">
                        <legend><c:out value="${['월요일','화요일','수요일','목요일','금요일','토요일','일요일','공휴일'][idx.index]}"/></legend>
                        <div class="hours-fields">
                            <label><input type="checkbox" data-field="closedFlag"> 휴무</label>
                            <label><input type="checkbox" data-field="allDayFlag"> 24시간</label>
                            <label>시작 <input type="time" data-field="startTime"></label>
                            <label>종료 <input type="time" data-field="endTime"></label>
                            <label>종료일 <select data-field="endDayOffset"><option value="0">당일</option><option value="1">다음날</option></select></label>
                        </div>
                        <c:if test="${fdto.facilityType eq 'RESTAURANT'}">
                            <div class="hours-fields hours-break"><span>브레이크 타임</span>
                                <input type="time" data-field="breakStartTime" aria-label="브레이크 시작">
                                <span>~</span><input type="time" data-field="breakEndTime" aria-label="브레이크 종료">
                            </div>
                        </c:if>
                    </fieldset>
                </c:forTokens>
            </div>
            <h2>특별 운영일</h2>
            <p class="help">임시 휴무나 단축 운영을 등록하세요. 날짜별 설정이 정규 운영시간보다 우선합니다.</p>
            <div id="hours-exceptions"></div>
            <button type="button" id="add-hours-exception" class="btn">+ 특별 운영일 추가</button>
            <div class="hours-actions"><a href="<c:url value="${fdto.facilityType eq 'PARKING' ? '/business/parking/info' : '/business/restaurant/info'}"/>" class="btn">기본정보로</a>
                <button type="submit" class="btn primary">운영시간 저장</button></div>
            <p id="hours-feedback" role="status"></p>
        </form>
        <template id="saved-hours">
            <c:forEach var="row" items="${hours.days}">
                <i data-day="${row.dayType}" data-start-time="${row.startTime}" data-end-time="${row.endTime}"
                   data-end-day-offset="${row.endDayOffset}" data-closed-flag="${row.closedFlag}" data-all-day-flag="${row.allDayFlag}"
                   data-break-start-time="${row.breakStartTime}" data-break-end-time="${row.breakEndTime}"></i>
            </c:forEach>
            <c:forEach var="row" items="${hours.exceptions}">
                <i data-date="${row.applyDate}" data-start-time="${row.startTime}" data-end-time="${row.endTime}"
                   data-end-day-offset="${row.endDayOffset}" data-closed-flag="${row.closedFlag}" data-all-day-flag="${row.allDayFlag}"
                   data-notice-text="<c:out value='${row.noticeText}'/>"></i>
            </c:forEach>
        </template>
        <template id="exception-hours-template">
            <fieldset class="hours-row"><legend>특별 운영일</legend>
                <div class="hours-fields">
                    <label>날짜 <input type="date" data-field="applyDate" required></label>
                    <label><input type="checkbox" data-field="closedFlag" checked> 휴무</label>
                    <label><input type="checkbox" data-field="allDayFlag"> 24시간</label>
                    <label>시작 <input type="time" data-field="startTime"></label>
                    <label>종료 <input type="time" data-field="endTime"></label>
                    <label>종료일 <select data-field="endDayOffset"><option value="0">당일</option><option value="1">다음날</option></select></label>
                </div>
                <div class="hours-fields"><label class="hours-notice">사유 <input type="text" data-field="noticeText" maxlength="166"></label>
                    <button type="button" data-remove class="btn">삭제</button></div>
            </fieldset>
        </template>
    </main>
</div>
<script src="<c:url value='/resources/js/business/facility-hours-editor.js'/>"></script>
</body>
</html>
