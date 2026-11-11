<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<div class="business-live"></div>


<%-- 식당 업체는 business/restaurant/dashboard.jsp를 따로 쓴다. 없는 식당 카드 파일을 정적 include하면 이 화면 컴파일이 실패해 뺐다 --%>
<c:choose>
    <c:when test="${fdto.facilityType eq 'PARKING'}">
        <%@ include file="parking-dashboard-cards.jsp" %>
    </c:when>
</c:choose>
