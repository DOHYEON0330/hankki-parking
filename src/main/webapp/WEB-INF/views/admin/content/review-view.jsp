<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="ko">
<head><%@ include file="/WEB-INF/views/admin/inc/head.jsp" %>
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin.css?v=5811686d46d7'/>">
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin-reference.css?v=776731dba626'/>">
<script defer src="<c:url value='/resources/js/admin/admin.js?v=6a1e0d6cd0c2'/>">
</script>
</head>
<body class="sa-app admin"><a class="sa-skip" href="#main-content">본문 바로가기</a><%@ include file="/WEB-INF/views/admin/inc/sidebar.jsp" %>
<div class="sa-workspace main"><%@ include file="/WEB-INF/views/admin/inc/header.jsp" %>
<main class="sa-main content" id="main-content" tabindex="-1"><%@ include file="/WEB-INF/views/admin/inc/messages.jsp" %>
<div class="page-head">
<div>
<h1>콘텐츠 상세</h1>
<p>원문을 확인하고 공개 상태를 검토합니다. 관리자 화면에도 원문 수정 기능은 없습니다.</p>
</div>
<div class="actions"><a class="btn" href="<c:url value='/admin/reviews'/>">목록으로</a>
</div>
</div><c:choose><c:when test="${not empty review}">
<div class="grid side"><%@ include file="fragment/review-original.jsp" %>
<div class="card">
<div class="card-head">
<h2>숨김 처리</h2>
</div><div class="card-body"><table class="info" style="margin-bottom:16px"><tr><th>작성자</th><td><c:out value="${review.author}"/></td></tr><tr><th>상태</th><td><c:out value="${review.stateLabel}"/></td></tr><tr><th>공개 리뷰 수</th><td><fmt:formatNumber value="${rating.reviewCount}"/>건</td></tr><tr><th>공개 평균 별점</th><td><c:choose><c:when test="${rating.reviewCount gt 0}"><fmt:formatNumber value="${rating.averageScore}" maxFractionDigits="2"/></c:when><c:otherwise>리뷰 없음</c:otherwise></c:choose></td></tr></table>
<p class="help" style="margin-bottom:16px">숨김 리뷰는 공개 목록·상세·평점에서 제외합니다. 원문과 별점은 변경하지 않습니다.</p>
<c:if test="${not reviewVisibilityConfigured}"><p class="notice-box warning">공개 목록·상세·평점 연동 계약 확인 전에는 서버에서 상태 변경을 차단합니다.</p></c:if>
<c:choose><c:when test="${review.state eq 'INACTIVE'}"><p class="notice-box">사용 중지 리뷰의 상태는 변경할 수 없습니다.</p></c:when><c:when test="${review.state eq 'HIDDEN'}">
<form method="post" action="<c:url value='/admin/reviews/${review.id}/visibility'/>" data-submit-lock data-confirm="리뷰 숨김을 해제하고 공개 집계에 다시 포함하시겠습니까?">
<input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>"><input type="hidden" name="revision" value="<c:out value='${review.revision}'/>"><input type="hidden" name="hidden" value="N">
<button class="btn" type="submit" <c:if test="${preview or not reviewVisibilityConfigured}">disabled</c:if>>숨김 해제</button></form>
</c:when><c:otherwise><button class="btn danger" type="button" data-modal="review-hide-modal">숨김 검토</button></c:otherwise></c:choose>
<c:if test="${not empty review.updatedBy}"><p class="help">최근 처리: 관리자 번호 <c:out value="${review.updatedBy}"/> · <fmt:formatDate value="${review.updatedAt}" pattern="yyyy-MM-dd HH:mm:ss"/></p></c:if>
</div>
</div>
</div></c:when><c:otherwise>
<div class="card empty">리뷰 원문을 표시할 수 없습니다.</div></c:otherwise></c:choose>
<c:if test="${not empty review and review.state eq 'VISIBLE'}">
<div class="modal" id="review-hide-modal" role="dialog" aria-modal="true" aria-hidden="true" aria-labelledby="review-hide-title"><div class="dialog">
<div class="dialog-head"><h3 id="review-hide-title">리뷰 숨김</h3><button class="close" type="button" data-close aria-label="닫기">×</button></div>
<form method="post" action="<c:url value='/admin/reviews/${review.id}/visibility'/>" data-submit-lock>
<input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>"><input type="hidden" name="revision" value="<c:out value='${review.revision}'/>"><input type="hidden" name="hidden" value="Y">
<div class="dialog-body"><p class="help">원문·별점을 보존하고 공개 리뷰와 평균 별점 집계에서 제외합니다. 포인트는 자동 취소하지 않습니다.</p><div class="form-row"><label for="review-hide-reason">숨김 사유</label><textarea class="textarea" id="review-hide-reason" name="reason" required maxlength="500" aria-describedby="review-hide-help"></textarea><p class="help" id="review-hide-help">1~500바이트 · 한글은 글자당 3바이트</p></div></div>
<div class="dialog-foot"><button class="btn" type="button" data-close>취소</button><button class="btn danger solid" type="submit" <c:if test="${preview or not reviewVisibilityConfigured}">disabled</c:if>>숨김 확인</button></div>
</form></div></div></c:if>
</main>
</div>
</body>
</html>
