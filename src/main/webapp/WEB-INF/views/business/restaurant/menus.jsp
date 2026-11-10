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
						<div class="rm-table-wrap">
							<table class="rm-tbl">
								<thead>
									<tr><th class="ord">순서</th><th>메뉴명</th><th class="num">가격</th><th class="desc-col">설명</th><th class="date-col">수정일</th><th></th></tr>
								</thead>
								<tbody>
									<c:forEach var="m" items="${menuList}" varStatus="st">
										<tr class="${isEdit and editing.menuId == m.menuId ? 'editing' : ''}">
											<td class="ord">
												<form method="post" action="${path}/business/restaurant/menus/${m.menuId}/move">
													<button type="submit" name="direction" value="up" class="rm-move" aria-label="위로" ${st.first ? 'disabled' : ''}>▲</button>
													<button type="submit" name="direction" value="down" class="rm-move" aria-label="아래로" ${st.last ? 'disabled' : ''}>▼</button>
												</form>
											</td>
											<td>
												<div class="rm-name">
													<c:choose>
														<c:when test="${not empty m.filePath}"><img class="rm-thumb" src="${path}${fn:escapeXml(m.filePath)}" alt="" loading="lazy"></c:when>
														<c:otherwise><span class="rm-thumb none" aria-hidden="true">🍽</span></c:otherwise>
													</c:choose>
													<b><c:out value="${m.menuName}" /></b>
												</div>
											</td>
											<td class="num">
												<c:choose>
													<c:when test="${empty m.price}"><span class="none">가격 미정</span></c:when>
													<c:otherwise><fmt:formatNumber value="${m.price}" pattern="#,##0" />원</c:otherwise>
												</c:choose>
											</td>
											<td class="desc desc-col"><c:out value="${m.description}" /></td>
											<td class="date-col"><fmt:formatDate value="${empty m.updatedAt ? m.createdAt : m.updatedAt}" pattern="yyyy.MM.dd" /></td>
											<td class="acts">
												<a href="${path}/business/restaurant/menus?edit=${m.menuId}" class="rm-act">수정</a>
												<form method="post" action="${path}/business/restaurant/menus/${m.menuId}/delete" data-confirm="'${fn:escapeXml(m.menuName)}' 메뉴를 삭제할까요? 식당 상세에서도 사라져요.">
													<button type="submit" class="rm-act del">삭제</button>
												</form>
											</td>
										</tr>
									</c:forEach>
								</tbody>
							</table>
						</div>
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
					<label for="photo">메뉴 사진 <span class="help">(선택)</span></label>
					<div class="rp-pick">
						<c:set var="curPhoto" value="${isEdit ? editing.filePath : ''}" />
						<span class="rp-preview" data-preview-for="photo">
							<c:choose>
								<c:when test="${not empty curPhoto}"><img src="${path}${fn:escapeXml(curPhoto)}" alt="지금 메뉴 사진"></c:when>
								<c:otherwise><i aria-hidden="true">🍽</i></c:otherwise>
							</c:choose>
						</span>
						<div>
							<input type="file" id="photo" name="photo" accept="image/jpeg,image/png" data-photo>
							<p class="help">JPG · PNG, 2MB · 가로세로 5000px까지. 촬영 위치 같은 정보는 빼고 저장돼요.</p>
							<c:if test="${not empty curPhoto}">
								<label class="rp-remove"><input type="checkbox" name="removePhoto" value="true"> 지금 사진 빼기</label>
							</c:if>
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
