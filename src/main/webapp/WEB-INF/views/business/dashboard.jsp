<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>한끼주차</title>
    <link rel="icon" href="<c:url value='/resources/favicon.svg'/>">
    <%@ include file="/WEB-INF/views/inc/user-head.jsp" %>
    <link rel="stylesheet" href="<c:url value='/resources/css/business/business.css'/>">
</head>
<body>
	<%@ include file="/WEB-INF/views/inc/header.jsp" %>

	<div class="wrap">
	    <%@ include file="/WEB-INF/views/business/inc/sidebar.jsp" %>
	
	    <div class="business-main">
	        <%@ include file="/WEB-INF/views/business/fragment/dashboard-head.jsp" %>
			<c:if test="${not empty flash}"><p class="help"><c:out value="${flash}"/></p></c:if>
			<c:if test="${not empty error}"><p class="help"><c:out value="${error}"/></p></c:if>
	      	<c:if test="${fdto.facilityType eq 'PARKING'}">
		        <%@ include file="/WEB-INF/views/business/fragment/facility-summary.jsp" %>
	        	<%@ include file="/WEB-INF/views/business/fragment/parking-live-banner.jsp" %>
		        <%@ include file="/WEB-INF/views/business/fragment/dashboard-kpis.jsp" %>
		        <%@ include file="/WEB-INF/views/business/fragment/dashboard-card.jsp" %>
	        </c:if>
	        <c:if test="${fdto.facilityType eq 'RESTAURANT'}">
			</c:if>
	    </div>
    </div>
</body>
</html>
