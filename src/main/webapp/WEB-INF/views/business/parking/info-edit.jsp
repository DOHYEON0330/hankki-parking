<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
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
	<link rel="stylesheet" href="<c:url value='/resources/css/business/facility-info.css'/>">
</head>
<body>
	
	<%@ include file="/WEB-INF/views/inc/header.jsp"%>

	<div class="wrap">
		<%@ include file="/WEB-INF/views/business/inc/sidebar.jsp"%>

		<div class="business-main facility-info">
			<div class="business-head">
				<div>
					<h1>기본정보 관리</h1>
					<p>승인된 담당 시설의 정보만 수정할 수 있어요.</p>
				</div>
			</div>

			<c:if test="${not empty flash}"><p class="help"><c:out value="${flash}"/></p></c:if>
			<c:if test="${not empty error}"><p class="help"><c:out value="${error}"/></p></c:if>
			<form class="facility-info-form" id="infoForm" method="post" action="<c:url value='/business/parking/info/save'/>">
				<%@ include file="/WEB-INF/views/business/fragment/facility-info.jsp"%>
				<section class="business-card">
					<div class="card-head"><h2>운영시간</h2></div>
					<p class="help">운영시간은 운영시간 관리 화면에서 저장합니다. 이 화면의 예시 시간은 사용하지 않습니다.</p>
					<a class="btn line sm" href="<c:url value='/business/facility/hours'><c:param name='facilityId' value='${fdto.facilityId}'/></c:url>">운영시간 관리</a>
				</section>
				<%@ include file="/WEB-INF/views/business/fragment/facility-condition.jsp"%>

				<div class="info-actions">
					<span class="help">변경 이력은 남기지 않고 최종 수정 시각만 바뀌어요.</span>
					<div class="info-button-row">
						<button type="reset" class="info-button">취소</button>
						<button type="submit" id="saveInfoButton" class="info-button primary">변경사항 저장</button>
					</div>
				</div>
			</form>


		</div>
	</div>

</body>
</html>
