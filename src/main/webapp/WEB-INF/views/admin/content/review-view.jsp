<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="ko">
<head><%@ include file="/WEB-INF/views/admin/inc/head.jsp" %>
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin.css?v=5811686d46d7'/>">
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin-reference.css?v=99770a9133c4'/>">
<script defer src="<c:url value='/resources/js/admin/admin.js?v=26668e0d5637'/>">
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
</div><div class="card-body"><table class="info" style="margin-bottom:16px"><tr><th>작성자</th><td><c:out value="${review.author}"/></td></tr><tr><th>상태</th><td><c:out value="${review.stateLabel}"/></td></tr></table><p class="help" style="margin-bottom:16px">숨기면 일반 화면의 목록 · 상세에서 보이지 않습니다. 리뷰는 식당 평균 별점도 함께 반영해야 합니다.</p><div class="form-actions"><button class="btn danger" type="button" disabled title="리뷰 상태와 공개 평점 계약 연동 대기">${review.state eq 'HIDDEN' ? '숨김 해제' : '숨김'}</button></div><p class="help">리뷰 상태·평점 및 업체 요청 처리 코드가 확정된 후 변경 기능을 연결합니다.</p>
</div>
</div>
</div></c:when><c:otherwise>
<div class="card empty">리뷰 원문을 표시할 수 없습니다.</div></c:otherwise></c:choose>
</main>
</div>
</body>
</html>
