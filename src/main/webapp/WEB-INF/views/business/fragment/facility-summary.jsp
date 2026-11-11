<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
		<div class="business-hero">
			<div class="hero-photo">
				<c:if test="${not empty fdto.fileName}">
					<img src="<c:url value='/business/parking/photo/${fdto.fileName}'/>" alt="">
				</c:if>
				<form method="post" enctype="multipart/form-data" action="<c:url value='/business/parking/photo'/>">
					<label>
						<input type="file" name="photo" accept="image/jpeg,image/png" onchange="this.form.requestSubmit()">
						<span>대표 사진 변경</span>
					</label>
				</form>
			</div>
			<div class="hero-name">${fdto.facilityName}</div>
			<div class="hero-info">
				<span class="star">★</span>
				<b>${rating.averageScore}</b>
				<span class="help">리뷰 ${rating.reviewCount}개</span>
			</div>
			<div class="hero-info-detail">
				<c:if test="${fdto.facilityType eq 'PARKING'}">
					<span>도면 ${drawingSpaceCount}면 · 등록 ${pdto.totalSpaces}면</span>
					<span>${fdto.address}</span>
					<span>${fdto.phone}</span>
					<c:if test="${not empty pdto.feeText}"><span class="hero-fee"><em>요금</em><c:out value="${pdto.feeText}"/></span></c:if>
					<c:if test="${not empty liveFacility.operationHours}">
						<c:set var="hourSlots" value="${fn:replace(liveFacility.operationHours, ' · ', '|')}"/>
						<ul class="hero-hours">
							<c:forEach var="slot" items="${fn:split(hourSlots, '|')}">
								<li><c:out value="${slot}"/></li>
							</c:forEach>
						</ul>
					</c:if>
				</c:if>
				<c:if test="${fdto.facilityType eq 'RESTAURANT'}">
				
				</c:if>
			</div>
			<div class="hero-side">
				<span>이번 달 상세 조회</span>
				<b>${monthViewCount}<small>회</small></b>
				<c:if test="${monthViewChange > 0}">
					<em class="up">▲ 지난달보다 ${monthViewChange}% 증가</em>
				</c:if>
				<c:if test="${monthViewChange < 0}">
					<em class="down">▼ 지난달보다 ${-monthViewChange}% 감소</em>
				</c:if>
				<div class="btn-row">
					<c:if test="${fdto.facilityType eq 'PARKING'}">
						<a href="/business/parking/info" class="btn line sm">기본정보 수정</a>
						<a href="<c:url value='/map/?place=P-${fdto.facilityId}'/>" class="btn primary sm">지도에서 보기</a>
					</c:if>
					<c:if test="${fdto.facilityType eq 'RESTAURANT'}">
						<a href="/business/restaurant/info" class="btn line sm">기본 정보 수정</a>
						<a href="<c:url value='/map/?place=R-${fdto.facilityId}'/>" class="btn primary sm">지도에서 보기</a>
					</c:if>
				</div>
			</div>
		</div>
