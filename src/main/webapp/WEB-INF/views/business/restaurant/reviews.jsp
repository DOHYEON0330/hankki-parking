<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="리뷰 · 요청" />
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

	<%-- 리뷰 · 수정 삭제 요청 (시안 food/review.do, F-26-05). 업체는 리뷰를 고치지 않고 사유를 붙여 관리자에게 요청한다 --%>
	<main class="business-main">
		<div class="business-head">
			<h1>리뷰 · 수정 삭제 요청</h1>
			<p>담당 식당 리뷰를 보고, 문제가 있으면 사유를 붙여 관리자에게 수정 · 삭제를 요청해요.</p>
		</div>

		<%-- 요약 카드를 누르면 아래 목록이 그 항목만 보여 준다. 다시 누르면 전체로 돌아간다 --%>
		<c:set var="reviewsUrl" value="${path}/business/restaurant/reviews" />
		<div class="rs-stats">
			<a class="rs-stat rs-stat-link ${show eq 'visible' ? 'on' : ''}" href="${reviewsUrl}${show eq 'visible' ? '' : '?show=visible'}" aria-current="${show eq 'visible' ? 'true' : 'false'}">
				<span>공개 리뷰</span><b>${stats.visibleCount}<small>개</small></b>
				<em><c:choose><c:when test="${stats.visibleCount > 0}">평균 별점 ${stats.avgScore}</c:when><c:otherwise>평균 별점 없음</c:otherwise></c:choose></em></a>
			<a class="rs-stat rs-stat-link ${show eq 'month' ? 'on' : ''}" href="${reviewsUrl}${show eq 'month' ? '' : '?show=month'}" aria-current="${show eq 'month' ? 'true' : 'false'}">
				<span>이번 달 새 리뷰</span><b>${stats.monthNew}<small>개</small></b><em>숨김 리뷰 ${stats.hiddenCount}개</em></a>
			<a class="rs-stat rs-stat-link ${status eq 'pending' ? 'on' : ''}" href="${reviewsUrl}?tab=req${status eq 'pending' ? '' : '&status=pending'}" aria-current="${status eq 'pending' ? 'true' : 'false'}">
				<span>검토 중인 요청</span><b>${stats.pending}<small>건</small></b><em>관리자 검토 대기</em></a>
			<a class="rs-stat rs-stat-link ${status eq 'done' ? 'on' : ''}" href="${reviewsUrl}?tab=req${status eq 'done' ? '' : '&status=done'}" aria-current="${status eq 'done' ? 'true' : 'false'}">
				<span>처리된 요청</span><b>${stats.approved + stats.rejected}<small>건</small></b><em>숨김 ${stats.approved} · 반려 ${stats.rejected}</em></a>
		</div>

		<section class="business-card" id="list">
			<div class="card-head">
				<nav class="rs-tabs" aria-label="리뷰 보기">
					<a href="${reviewsUrl}" class="${tab eq 'all' ? 'on' : ''}">전체 리뷰</a>
					<a href="${reviewsUrl}?tab=req" class="${tab eq 'req' ? 'on' : ''}">내 요청</a>
				</nav>
				<span class="help">최신순</span>
			</div>

			<%-- 목록 거르기 단추: 카드와 같은 값 --%>
			<nav class="rs-chips" aria-label="목록 거르기">
				<c:choose>
					<c:when test="${tab eq 'req'}">
						<a href="${reviewsUrl}?tab=req" class="${empty status ? 'on' : ''}">전체</a>
						<c:forEach var="s" items="${statuses}"><a href="${reviewsUrl}?tab=req&amp;status=${s.key}" class="${status eq s.key ? 'on' : ''}">${s.value}</a></c:forEach>
					</c:when>
					<c:otherwise>
						<a href="${reviewsUrl}" class="${empty show ? 'on' : ''}">전체</a>
						<c:forEach var="s" items="${shows}"><a href="${reviewsUrl}?show=${s.key}" class="${show eq s.key ? 'on' : ''}">${s.value}</a></c:forEach>
					</c:otherwise>
				</c:choose>
			</nav>

			<c:if test="${tab eq 'all'}">
				<c:choose>
					<c:when test="${empty reviewList}"><p class="rm-empty"><c:choose><c:when test="${empty show}">아직 리뷰가 없어요.</c:when><c:otherwise>${shows[show]}가 없어요.</c:otherwise></c:choose></p></c:when>
					<c:otherwise>
						<c:forEach var="r" items="${reviewList}">
							<div class="rs-review rs-review-act">
								<div class="top">
									<b><c:out value="${r.nickname}" /></b>
									<span class="stars" aria-label="별점 ${r.score}점"><c:forEach begin="1" end="5" var="i">${i <= r.score ? '★' : '☆'}</c:forEach></span>
									<span class="help"><fmt:formatDate value="${r.createdAt}" pattern="yyyy-MM-dd" /></span>
									<c:if test="${r.hiddenFlag eq 'Y'}"><span class="badge">관리자가 숨김</span></c:if>
									<c:choose>
										<c:when test="${r.requestStatus eq 'PENDING'}"><span class="badge warning">${requestTypes[r.requestType]} 검토 중</span></c:when>
										<c:when test="${r.requestStatus eq 'APPROVED'}"><span class="badge success">요청 승인</span></c:when>
										<c:when test="${r.requestStatus eq 'REJECTED'}"><span class="badge danger">요청 반려</span></c:when>
									</c:choose>
								</div>
								<p><c:out value="${r.content}" /></p>
								<c:if test="${r.requestable}">
									<details data-open="${openReview == r.reviewId ? 'Y' : 'N'}">
										<summary>수정 · 삭제 요청</summary>
										<form method="post" action="${path}/business/restaurant/reviews/${r.reviewId}/request" class="rs-req-form"
											data-confirm="이 리뷰에 대한 요청을 관리자에게 보낼까요? 보낸 뒤에는 취소할 수 없어요.">
											<label class="rs-label" for="type-${r.reviewId}">요청 종류</label>
											<select id="type-${r.reviewId}" name="requestType">
												<option value="DELETE">삭제 요청 · 광고, 욕설, 다른 가게 리뷰 등</option>
												<option value="EDIT">수정 요청 · 사실과 다른 내용</option>
											</select>
											<label class="rs-label" for="reason-${r.reviewId}">요청 사유</label>
											<textarea id="reason-${r.reviewId}" name="reason" rows="3" maxlength="1000" required minlength="5"
												placeholder="관리자가 판단할 수 있게 구체적으로 적어 주세요 (5자 이상)"><c:if test="${openReview == r.reviewId}"><c:out value="${reason}" /></c:if></textarea>
											<div class="rs-btn-row"><button type="submit" class="btn primary sm">관리자에게 요청</button></div>
										</form>
									</details>
								</c:if>
								<c:if test="${not r.requestable and r.requestStatus eq 'PENDING'}"><span class="rs-side-state">검토 중</span></c:if>
							</div>
						</c:forEach>
					</c:otherwise>
				</c:choose>
			</c:if>

			<c:if test="${tab eq 'req'}">
				<c:choose>
					<c:when test="${empty requestList and not empty status}"><p class="rm-empty">${statuses[status]} 요청이 없어요.</p></c:when>
					<c:when test="${empty requestList}"><p class="rm-empty">아직 보낸 요청이 없어요. '전체 리뷰'에서 리뷰마다 요청할 수 있어요.</p></c:when>
					<c:otherwise>
						<c:forEach var="q" items="${requestList}">
							<div class="rs-review">
								<div class="top">
									<b>${empty requestTypes[q.requestType] ? q.requestType : requestTypes[q.requestType]}</b>
									<c:choose>
										<c:when test="${q.processStatus eq 'PENDING'}"><span class="badge warning">검토 중</span></c:when>
										<c:when test="${q.processStatus eq 'APPROVED'}"><span class="badge success">승인 · 리뷰 숨김</span></c:when>
										<c:when test="${q.processStatus eq 'REJECTED'}"><span class="badge danger">반려</span></c:when>
										<c:otherwise><span class="badge"><c:out value="${q.processStatus}" /></span></c:otherwise>
									</c:choose>
									<span class="help"><fmt:formatDate value="${q.createdAt}" pattern="yyyy-MM-dd" /> 요청</span>
								</div>
								<p><c:out value="${q.reason}" /></p>
								<div class="req">
									대상 리뷰 <c:if test="${not empty q.reviewScore}">(★${q.reviewScore})</c:if> · <c:out value="${empty q.reviewContent ? '작성자가 삭제한 리뷰예요.' : q.reviewContent}" />
									<c:if test="${not empty q.resultNote}"><br>관리자 답변 · <c:out value="${q.resultNote}" /></c:if>
								</div>
							</div>
						</c:forEach>
					</c:otherwise>
				</c:choose>
			</c:if>
		</section>
	</main>
</div>

<script src="${path}/resources/js/business/restaurant.js?v=${ver}"></script>
</body>
</html>
