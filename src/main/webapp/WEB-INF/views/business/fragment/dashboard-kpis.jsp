<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<div class="business-kpis">
    <c:choose>
        <c:when test="${fdto.facilityType eq 'PARKING'}">
            <div class="kpi">
            	<i class="ic blue">👁</i>
                <div>
                    <span>오늘 상세 조회</span>
                    <span><b><c:out value="${todayViewCount}" default="0"/><small>회</small></b></span>
                    <c:if test="${fluc.view > 0 }">
                    	<em class="up">▲ ${fluc.view} %</em>
                    </c:if>
                    <c:if test="${fluc.view < 0 }">
                    	<em class="down">▼ ${fluc.view} %</em>
                    </c:if>
                </div>
            </div>
            <div class="kpi">
            	<i class="ic green">👁</i>
                <div>
                    <span>오늘 현황 갱신</span>
                    <span><b>${statusUpdates.count}<small>회</small></b></span>
					<em><c:choose>
                        <c:when test="${not empty statusUpdates.averageMinutes}">평균 간격 ${statusUpdates.averageMinutes}분</c:when>
                        <c:otherwise>평균 간격 집계 전</c:otherwise>
                    </c:choose></em>
                </div>
            </div>
            <div class="kpi">
            	<i class="ic purple">💬</i>
                <div>
                    <span>오늘 그룹톡 메시지</span>
                    <span><b><c:out value="${todayChatCount}" default="—"/><small>건</small></b></span>
                    <c:if test="${fluc.chat > 0 }">
                    	<em class="up">▲ ${fluc.chat} %</em>
                    </c:if>
                    <c:if test="${fluc.chat < 0 }">
                    	<em class="down">▼ ${fluc.chat} %</em>
                    </c:if>
                </div>
            </div>
            <div class="kpi">
            	<i class="ic orange">📍</i>
                <div>
                    <span>회원 현장 제보</span>
                    <span><b><c:out value="${todayReportCount}" default="—"/><small>건</small></b></span>
					<c:if test="${not empty fluc.gpsRatio}"><em>GPS 통과 ${fluc.gpsRatio} %</em></c:if>
                </div>
            </div>


        </c:when>

        <c:when test="${fdto.facilityType eq 'RESTAURANT'}">
            <div class="kpi">
                <div>
                    <span>식당 KPI 제목</span>
                    <span>${restaurantKpi.value}</span>
                    <span>${restaurantKpi.description}</span>
                </div>
            </div>


        </c:when>
    </c:choose>
</div>
