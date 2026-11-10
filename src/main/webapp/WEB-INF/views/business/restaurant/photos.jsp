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

	<%-- 사진 관리 (F-26-03). 사진은 공유 DB에 저장돼 어느 PC 서버에서도 같은 사진이 보인다 --%>
	<main class="business-main">
		<div class="business-head">
			<h1>사진 관리</h1>
			<p>식당 상세의 사진 탭에 보이는 사진이에요. 대표 사진은 여기서, 메뉴 사진은 메뉴 관리에서 올려요.</p>
		</div>

		<section class="business-card">
			<div class="card-head"><h2>대표 사진</h2><span class="help">내 식당 홈 · 식당 상세 맨 앞에 보여요</span></div>
			<div class="rp-main">
				<div class="rp-big" data-preview-for="mainPhoto">
					<c:choose>
						<c:when test="${not empty fdto.filePath}"><img src="${path}${fn:escapeXml(fdto.filePath)}" alt="지금 대표 사진"></c:when>
						<c:otherwise><c:out value="${fdto.initial}" /></c:otherwise>
					</c:choose>
				</div>
				<div>
					<form method="post" action="${path}/business/restaurant/photos/main" enctype="multipart/form-data" class="rs-form">
						<label class="rs-label" for="mainPhoto">${empty fdto.filePath ? '대표 사진 올리기' : '다른 사진으로 바꾸기'}</label>
						<input type="file" id="mainPhoto" name="photo" accept="image/jpeg,image/png" required data-photo>
						<p class="help">JPG · PNG, 2MB · 가로세로 5000px까지. 촬영 방향은 맞춰지고 촬영 위치 같은 정보는 빠져요.</p>
						<p class="rm-err" role="alert"><c:out value="${photoError}" /></p>
						<div class="rs-btn-row"><button type="submit" class="btn primary">${empty fdto.filePath ? '올리기' : '바꾸기'}</button></div>
					</form>
					<c:if test="${not empty fdto.filePath}">
						<form method="post" action="${path}/business/restaurant/photos/main/delete" data-confirm="대표 사진을 뺄까요? 식당 상세에서도 바로 사라져요.">
							<button type="submit" class="btn line sm">대표 사진 빼기</button>
						</form>
					</c:if>
				</div>
			</div>
		</section>

		<section class="business-card">
			<div class="card-head">
				<h2>메뉴 사진</h2>
				<a href="${path}/business/restaurant/menus" class="side-back">메뉴 관리에서 올리기 →</a>
			</div>
			<c:set var="menuPhotoCount" value="0" />
			<c:forEach var="m" items="${menuList}"><c:if test="${not empty m.filePath}"><c:set var="menuPhotoCount" value="${menuPhotoCount + 1}" /></c:if></c:forEach>
			<c:choose>
				<c:when test="${menuPhotoCount == 0}">
					<p class="rm-empty">아직 사진이 있는 메뉴가 없어요. 메뉴를 수정할 때 사진을 함께 올릴 수 있어요.</p>
				</c:when>
				<c:otherwise>
					<div class="rp-menu-grid">
						<c:forEach var="m" items="${menuList}">
							<c:if test="${not empty m.filePath}">
								<figure>
									<a href="${path}/business/restaurant/menus?edit=${m.menuId}"><img src="${path}${fn:escapeXml(m.filePath)}" alt="<c:out value='${m.menuName}' />" loading="lazy"></a>
									<figcaption><c:out value="${m.menuName}" /></figcaption>
								</figure>
							</c:if>
						</c:forEach>
					</div>
				</c:otherwise>
			</c:choose>
			<p class="help" style="margin-top:12px;">여러 장의 매장 사진(설명 · 순서)을 올리는 기능은 팀에서 사진 목록 표를 만든 뒤 이어서 열려요.</p>
		</section>
	</main>
</div>

<script src="${path}/resources/js/business/restaurant.js?v=${ver}"></script>
</body>
</html>
