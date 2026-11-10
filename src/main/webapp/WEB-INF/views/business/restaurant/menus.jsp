<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="메뉴 관리" />
<%-- 고치던 값이 있으면(입력 오류로 돌아온 경우) 그 값을, 수정 중이면 저장된 값을 폼에 채운다 --%>
<c:set var="isEdit" value="${not empty editing}" />
<c:set var="formName" value="${not empty form ? form.menuName : (isEdit ? editing.menuName : '')}" />
<c:set var="formPrice" value="${not empty form ? form.price : (isEdit ? editing.price : '')}" />
<c:set var="formDesc" value="${not empty form ? form.description : (isEdit ? editing.description : '')}" />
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

	<%-- 메뉴 관리 (F-27-02): 왼쪽 등록된 메뉴, 오른쪽 등록 · 수정 폼 --%>
	<main class="business-main">
		<div class="business-head">
			<h1>메뉴 관리</h1>
			<p>식당 상세에 보이는 메뉴를 등록 · 수정 · 삭제해요. 가격을 모르면 비워 두세요.</p>
		</div>

		<c:if test="${empty fdto.restaurantId}">
			<p class="rm-notice">식당 상세 정보가 아직 없어 메뉴를 저장할 수 없어요. 서비스 관리자에게 문의해 주세요.</p>
		</c:if>

		<div class="rm-grid">
			<section class="business-card">
				<div class="card-head">
					<h2>등록된 메뉴 <span class="help">${fn:length(menuList)}개</span></h2>
					<span class="help">식당 상세에 이 순서로 보여요</span>
				</div>
				<c:choose>
					<c:when test="${empty menuList}">
						<p class="rm-empty">아직 등록한 메뉴가 없어요. 오른쪽에서 첫 메뉴를 등록해 보세요.</p>
					</c:when>
					<c:otherwise>
						<%-- 시안 food/menu.do: 이름 · 설명 · 가격 · 수정일, 오른쪽에 사진과 수정 · 삭제. 순서 바꾸기는 그대로 --%>
						<ul class="fd-menu">
							<c:forEach var="m" items="${menuList}" varStatus="st">
								<li class="${isEdit and editing.menuId == m.menuId ? 'editing' : ''}">
									<form method="post" action="${path}/business/restaurant/menus/${m.menuId}/move" class="ord">
										<button type="submit" name="direction" value="up" class="rm-move" aria-label="<c:out value='${m.menuName}' /> 위로" ${st.first ? 'disabled' : ''}>▲</button>
										<button type="submit" name="direction" value="down" class="rm-move" aria-label="<c:out value='${m.menuName}' /> 아래로" ${st.last ? 'disabled' : ''}>▼</button>
									</form>
									<div class="txt">
										<b><c:out value="${m.menuName}" /></b>
										<c:if test="${not empty m.description}"><span class="desc"><c:out value="${m.description}" /></span></c:if>
										<c:choose>
											<c:when test="${empty m.price}"><span class="price none">가격 정보 없음</span></c:when>
											<c:otherwise><span class="price"><fmt:formatNumber value="${m.price}" pattern="#,##0" />원</span></c:otherwise>
										</c:choose>
										<span class="date">수정 <fmt:formatDate value="${empty m.updatedAt ? m.createdAt : m.updatedAt}" pattern="MM-dd" /></span>
									</div>
									<c:choose>
										<c:when test="${not empty m.filePath}"><div class="pic"><img src="${path}${fn:escapeXml(m.filePath)}" alt="" loading="lazy"></div></c:when>
										<c:otherwise><div class="pic empty">사진 없음</div></c:otherwise>
									</c:choose>
									<div class="acts">
										<a href="${path}/business/restaurant/menus?edit=${m.menuId}" class="rm-act">수정</a>
										<form method="post" action="${path}/business/restaurant/menus/${m.menuId}/delete" data-confirm="'${fn:escapeXml(m.menuName)}' 메뉴를 삭제할까요? 식당 상세에서도 사라져요.">
											<button type="submit" class="rm-act del">삭제</button>
										</form>
									</div>
								</li>
							</c:forEach>
						</ul>
					</c:otherwise>
				</c:choose>
			</section>

			<c:set var="formAction" value="${path}/business/restaurant/menus" />
			<c:if test="${isEdit}"><c:set var="formAction" value="${formAction}/${editing.menuId}/edit" /></c:if>
			<form class="business-card rm-form" method="post" action="${formAction}" enctype="multipart/form-data">
				<div class="card-head"><h2>${isEdit ? '메뉴 수정' : '새 메뉴 등록'}</h2></div>
				<div class="rm-row">
					<label for="menuName">메뉴명</label>
					<input type="text" id="menuName" name="menuName" maxlength="100" required data-bytes="100"
						placeholder="예) 트러플 크림 파스타" value="${fn:escapeXml(formName)}">
					<span class="help" data-count-for="menuName"></span>
				</div>
				<div class="rm-row">
					<label for="price">가격 <span class="help">(선택)</span></label>
					<input type="text" id="price" name="price" inputmode="numeric" maxlength="15"
						placeholder="모르면 비워 두세요" value="${fn:escapeXml(formPrice)}">
				</div>
				<div class="rm-row">
					<label for="description">설명</label>
					<textarea id="description" name="description" rows="3" maxlength="500" data-bytes="500"
						placeholder="재료, 맵기 등"><c:out value="${formDesc}" /></textarea>
					<span class="help" data-count-for="description"></span>
				</div>
				<div class="rm-row">
					<span class="rs-field-label">메뉴 사진 <span class="help">(선택)</span></span>
					<c:set var="curPhoto" value="${isEdit ? editing.filePath : ''}" />
					<div class="fd-menu-pic">
						<c:choose>
							<c:when test="${not empty curPhoto}"><div class="pic" data-preview-for="photo"><img src="${path}${fn:escapeXml(curPhoto)}" alt="지금 메뉴 사진"></div></c:when>
							<c:otherwise><div class="pic empty" data-preview-for="photo">사진 없음</div></c:otherwise>
						</c:choose>
						<div class="btns">
							<label class="btn line sm">사진 고르기<input type="file" id="photo" name="photo" accept="image/jpeg,image/png" data-photo hidden></label>
							<c:if test="${not empty curPhoto}">
								<label class="rp-remove"><input type="checkbox" name="removePhoto" value="true"> 지금 사진 빼기</label>
							</c:if>
							<span class="help">JPG · PNG, 2MB 이하. 식당 상세 메뉴 오른쪽에 보여요. 촬영 위치 같은 정보는 빼고 저장돼요.</span>
						</div>
					</div>
				</div>
				<p class="rm-err" role="alert"><c:out value="${menuError}" /></p>
				<div class="rm-foot">
					<c:if test="${isEdit}">
						<a href="${path}/business/restaurant/menus" class="btn line sm">수정 취소</a>
					</c:if>
					<button type="submit" class="btn primary" ${empty fdto.restaurantId ? 'disabled' : ''}>${isEdit ? '수정 저장' : '메뉴 등록'}</button>
				</div>
			</form>
		</div>
	</main>
</div>

<script src="${path}/resources/js/business/restaurant.js?v=${ver}"></script>
</body>
</html>
