<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
		<div class="business-head">
			<div class="date"></div>
			<h1>안녕하세요, ${mdto.nickname}님</h1>
			<c:if test="${fdto.facilityType eq 'PARKING' }">
				<p>오늘의 주차장 현황을 확인해 보세요.</p>
			</c:if>
			<c:if test="${fdto.facilityType eq 'RESTAURANT' }">
				<p>오늘의 식당 현황을 확인해 보세요.</p>
			</c:if>
		</div>
