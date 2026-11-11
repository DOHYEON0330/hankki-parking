<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="소식 관리" />
<c:set var="isEdit" value="${not empty editing}" />
<c:set var="formTitle" value="${not empty form ? form.title : (isEdit ? editing.title : '')}" />
<c:set var="formContent" value="${not empty form ? form.content : (isEdit ? editing.content : '')}" />
<c:set var="canWrite" value="${not empty fdto.restaurantId and (newsReady or isEdit)}" />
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

	<%-- 소식 관리 (시안 food/news.do, F-27-01): 왼쪽 공개 중인 소식, 오른쪽 작성 · 수정 --%>
	<main class="business-main">
		<div class="business-head">
			<h1>소식 관리</h1>
			<p>신메뉴, 휴무 같은 소식을 올리면 지도 식당 상세의 '소식' 탭에 최신순으로 보여요.</p>
		</div>

		<c:if test="${empty fdto.restaurantId}">
			<p class="rm-notice">식당 상세 정보가 아직 없어 소식을 저장할 수 없어요. 서비스 관리자에게 문의해 주세요.</p>
		</c:if>
		<c:if test="${not empty fdto.restaurantId and not newsReady}">
			<p class="rm-notice">새 소식 번호(seq_restaurant_news)가 아직 공유 DB에 없어 새 소식은 올릴 수 없어요. DB 담당자가 sql/sequence.sql을 실행하면 바로 쓸 수 있어요.</p>
		</c:if>

		<div class="rm-grid">
			<section class="business-card">
				<div class="card-head"><h2>공개 중인 소식 <span class="help">${fn:length(newsList)}건</span></h2><span class="help">최신순</span></div>
				<c:choose>
					<c:when test="${empty newsList}"><p class="rm-empty">아직 올린 소식이 없어요.</p></c:when>
					<c:otherwise>
						<c:forEach var="n" items="${newsList}">
							<div class="rs-news ${isEdit and editing.newsId == n.newsId ? 'editing' : ''}">
								<div class="top">
									<b><c:out value="${n.title}" /></b>
									<span class="badge food">업체 입력</span>
								</div>
								<p><c:out value="${n.content}" /></p>
								<div class="bottom">
									<span class="help"><fmt:formatDate value="${n.createdAt}" pattern="yyyy-MM-dd" /> 올림<c:if test="${not empty n.updatedAt}"> · <fmt:formatDate value="${n.updatedAt}" pattern="MM-dd" /> 수정</c:if></span>
									<span class="acts">
										<a href="${path}/business/restaurant/news/list?edit=${n.newsId}" class="rm-act">수정</a>
										<form method="post" action="${path}/business/restaurant/news/${n.newsId}/delete" data-confirm="'${fn:escapeXml(n.title)}' 소식을 내릴까요? 식당 상세에서 사라져요.">
											<button type="submit" class="rm-act del">내리기</button>
										</form>
									</span>
								</div>
							</div>
						</c:forEach>
					</c:otherwise>
				</c:choose>
			</section>

			<c:set var="formAction" value="${path}/business/restaurant/news" />
			<c:if test="${isEdit}"><c:set var="formAction" value="${formAction}/${editing.newsId}/edit" /></c:if>
			<form class="business-card rm-form" method="post" action="${formAction}">
				<div class="card-head"><h2>${isEdit ? '소식 수정' : '새 소식 작성'}</h2></div>
				<div class="rm-row">
					<label for="title">제목</label>
					<input type="text" id="title" name="title" maxlength="200" required data-bytes="200" ${canWrite ? '' : 'disabled'} placeholder="예) 11월 신메뉴 출시" value="${fn:escapeXml(formTitle)}">
					<span class="help" data-count-for="title"></span>
				</div>
				<div class="rm-row">
					<label for="content">내용</label>
					<textarea id="content" name="content" rows="7" maxlength="1000" required ${canWrite ? '' : 'disabled'} placeholder="이용자에게 알릴 내용을 입력하세요 (1000자 이내)"><c:out value="${formContent}" /></textarea>
				</div>
				<p class="rm-err" role="alert"><c:out value="${newsError}" /></p>
				<div class="rm-foot">
					<c:if test="${isEdit}"><a href="${path}/business/restaurant/news/list" class="btn line sm">수정 취소</a></c:if>
					<button type="submit" class="btn primary" ${canWrite ? '' : 'disabled'}>${isEdit ? '수정 저장' : '소식 올리기'}</button>
				</div>
			</form>
		</div>
	</main>
</div>

<script src="${path}/resources/js/business/restaurant.js?v=${ver}"></script>
</body>
</html>
