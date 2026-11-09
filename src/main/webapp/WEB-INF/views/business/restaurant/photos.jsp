<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="사진 관리" />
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

	<%-- 사진 관리 (시안 food/photo.do). 여러 장을 담을 사진 테이블과 저장 위치가 팀에서 정해지면 이어서 만든다 --%>
	<main class="business-main">
		<div class="business-head">
			<h1>사진 관리</h1>
			<p>식당 상세에 보이는 사진을 관리하는 곳이에요.</p>
		</div>

		<section class="business-card rs-hero" style="grid-template-columns:112px minmax(0,1fr);">
			<div class="rs-hero-photo">
				<c:choose>
					<c:when test="${not empty fdto.filePath}"><img src="${path}${fn:escapeXml(fdto.filePath)}" alt="대표 사진"></c:when>
					<c:otherwise><c:out value="${fdto.initial}" /></c:otherwise>
				</c:choose>
			</div>
			<div>
				<div class="rs-hero-name">대표 사진 <span class="badge">${empty fdto.filePath ? '등록 전' : '등록됨'}</span></div>
				<p class="help" style="margin-top:6px;">사진 올리기는 준비 중이에요. 여러 장의 사진을 담을 저장 방식이 정해지면 이 화면에서 올리고 순서를 바꿀 수 있어요.</p>
				<p class="help">그동안 식당 분위기는 <a href="${path}/business/restaurant/info" class="side-back">식당 소개</a>와 <a href="${path}/business/restaurant/news/list" class="side-back">소식</a>으로 알려 주세요.</p>
			</div>
		</section>
	</main>
</div>
</body>
</html>
