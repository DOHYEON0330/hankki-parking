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
<h1>업체 리뷰 요청 상세</h1>
<p>요청 사유와 원문을 확인하고 검토합니다. 관리자는 리뷰를 직접 고치지 않습니다.</p>
</div>
<div class="actions"><a class="btn" href="<c:url value='/admin/reviews/requests'/>">목록으로</a>
</div>
</div><c:choose><c:when test="${not empty actionRequest}">
<div class="grid cols-2">
<div class="card">
<div class="card-head">
<h2>요청</h2><span class="badge ${actionRequest.state eq 'PENDING' ? 'warning' : ''}"><c:out value="${actionRequest.stateLabel}"/></span>
</div><div class="card-body"><table class="info"><tr><th>요청 업체</th><td><c:out value="${actionRequest.facilityName}"/></td></tr><tr><th>요청자</th><td><c:out value="${actionRequest.requester}"/></td></tr><tr><th>요청 종류</th><td><span class="badge danger"><c:out value="${actionRequest.typeLabel}"/></span></td></tr><tr><th>요청일</th><td><fmt:formatDate value="${actionRequest.createdAt}" pattern="yyyy-MM-dd HH:mm"/></td></tr><tr><th>요청 사유</th><td style="white-space:pre-wrap"><c:out value="${actionRequest.reason}"/></td></tr></table><c:if test="${not empty actionRequest.resultNote}"><p class="notice-box"><c:out value="${actionRequest.resultNote}"/></p></c:if></div></div><c:choose><c:when test="${not empty review}"><%@ include file="/WEB-INF/views/admin/content/fragment/review-original.jsp" %>
</c:when><c:otherwise>
<div class="card empty">대상 리뷰 연결을 확인해 주세요.</div></c:otherwise></c:choose>
</div>
<div class="card" style="margin-top:20px">
<div class="card-head">
<h2>처리</h2>
</div><div class="card-body"><p class="help" style="margin-bottom:16px">승인하면 리뷰 숨김과 공개 평균 별점 반영을 함께 처리해야 합니다. 상태 코드와 일반 사용자 조회 계약 연동 전에는 처리할 수 없습니다.</p><div class="form-actions"><button class="btn" type="button" disabled>반려</button><button class="btn danger solid" type="button" disabled>승인 · 리뷰 숨김</button></div></div>
</div></c:when><c:otherwise>
<div class="card empty">업체 요청을 찾을 수 없습니다.</div></c:otherwise></c:choose>
</main>
</div>
</body>
</html>
