<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<div class="business-live"></div>


<c:choose>
    <c:when test="${fdto.facilityType eq 'PARKING'}">
        <%@ include file="parking-dashboard-cards.jsp" %>
    </c:when>

    <c:when test="${fdto.facilityType eq 'RESTAURANT'}">
        <%@ include file="restaurant-dashboard-cards.jsp" %>
    </c:when>
</c:choose>
