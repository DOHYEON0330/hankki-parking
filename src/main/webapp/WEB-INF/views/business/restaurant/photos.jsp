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

	<%-- 사진 관리 (F-26-03, 시안 food/photo.do 배치). 사진은 공유 DB에 저장돼 어느 PC 서버에서도 같은 사진이 보인다
	     공개 사진 = 대표 사진 + 사진이 있는 메뉴. 여러 장의 매장 사진은 팀에서 사진 목록 표를 만든 뒤 연다 --%>
	<main class="business-main">
		<div class="business-head">
			<h1>사진 관리</h1>
			<p>식당 상세에 보이는 사진이에요. 첫 번째 사진이 대표 사진으로 보이고, 메뉴 사진은 메뉴 관리에서 올려요.</p>
		</div>

		<c:set var="menuPhotoCount" value="0" />
		<c:forEach var="m" items="${menuList}"><c:if test="${not empty m.filePath}"><c:set var="menuPhotoCount" value="${menuPhotoCount + 1}" /></c:if></c:forEach>
		<section class="business-card">
			<div class="card-head">
				<div><h2>공개 사진</h2><span class="help">${(empty fdto.filePath ? 0 : 1) + menuPhotoCount}장</span></div>
				<span class="help">식당 상세에 이 순서로 보여요</span>
			</div>
			<div class="rp-grid">
				<%-- 1번: 대표 사진 --%>
				<figure class="rp-cell">
					<div class="rp-img">
						<span class="rp-no">1</span><span class="rp-flag">대표</span>
						<c:choose>
							<c:when test="${not empty fdto.filePath}"><img src="${path}${fn:escapeXml(fdto.filePath)}" alt="지금 대표 사진"></c:when>
							<c:otherwise><span class="rp-none"><c:out value="${fdto.initial}" /><small>대표 사진 없음</small></span></c:otherwise>
						</c:choose>
					</div>
					<figcaption>
						<span>대표 사진</span>
						<c:choose>
							<c:when test="${not empty fdto.filePath}">
								<form method="post" action="${path}/business/restaurant/photos/main/delete" data-confirm="대표 사진을 뺄까요? 식당 상세에서도 바로 사라져요.">
									<button type="submit" class="rm-act del">빼기</button>
								</form>
							</c:when>
							<c:otherwise><a href="#upload" class="rm-act">올리기</a></c:otherwise>
						</c:choose>
					</figcaption>
				</figure>
				<%-- 2번부터: 메뉴 사진 (메뉴 순서대로) --%>
				<c:set var="no" value="1" />
				<c:forEach var="m" items="${menuList}">
					<c:if test="${not empty m.filePath}">
						<c:set var="no" value="${no + 1}" />
						<figure class="rp-cell">
							<div class="rp-img">
								<span class="rp-no">${no}</span>
								<img src="${path}${fn:escapeXml(m.filePath)}" alt="<c:out value='${m.menuName}' />" loading="lazy">
							</div>
							<figcaption>
								<span><c:out value="${m.menuName}" /></span>
								<a href="${path}/business/restaurant/menus?edit=${m.menuId}" class="rm-act">메뉴에서 바꾸기</a>
							</figcaption>
						</figure>
					</c:if>
				</c:forEach>
			</div>
			<c:if test="${menuPhotoCount == 0}">
				<p class="help" style="margin-top:12px;">메뉴 사진은 <a href="${path}/business/restaurant/menus" class="side-back">메뉴 관리</a>에서 메뉴를 등록 · 수정할 때 함께 올릴 수 있어요.</p>
			</c:if>
		</section>

		<section class="business-card" id="upload">
			<div class="card-head"><h2>사진 올리기</h2><span class="help">${empty fdto.filePath ? '대표 사진으로 올라가요' : '지금 대표 사진을 바꿔요'}</span></div>
			<form method="post" action="${path}/business/restaurant/photos/main" enctype="multipart/form-data" class="rs-form rp-upload">
				<div class="rp-preview" data-preview-for="mainPhoto" aria-hidden="true"></div>
				<div>
					<label class="rs-label" for="mainPhoto">사진 파일</label>
					<input type="file" id="mainPhoto" name="photo" accept="image/jpeg,image/png" required data-photo>
					<p class="help">JPG · PNG, 2MB · 가로세로 5000px까지. 형식 · 용량은 서버에서 다시 검사하고, 실패하면 등록되지 않아요. 촬영 방향은 맞춰지고 촬영 위치 같은 정보는 빠져요.</p>
					<p class="rm-err" role="alert"><c:out value="${photoError}" /></p>
					<div class="rs-btn-row"><button type="submit" class="btn primary">올리기</button></div>
				</div>
			</form>
			<p class="help" style="margin-top:12px;">설명 · 순서를 정해 여러 장의 매장 사진을 올리는 기능은 팀에서 사진 목록 표를 만든 뒤 이어서 열려요.</p>
		</section>
	</main>
</div>

<script src="${path}/resources/js/business/restaurant.js?v=${ver}"></script>
</body>
</html>
