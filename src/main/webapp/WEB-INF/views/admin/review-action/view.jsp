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
</div><div class="card-body"><p class="help" style="margin-bottom:16px">승인하면 리뷰가 숨겨지고, 반려하면 리뷰는 그대로 둡니다. 어느 쪽이든 리뷰 원문 · 별점과 이미 지급된 포인트는 바뀌지 않습니다.</p>
<c:if test="${not reviewRequestConfigured}"><p class="notice-box warning">요청 종류·승인/반려 상태 코드와 공개 목록·상세·평점 연동 계약 확인 전에는 서버에서 처리를 차단합니다.</p></c:if>
<c:choose><c:when test="${actionRequest.state eq 'PENDING' and not empty review and review.state ne 'INACTIVE'}"><div class="form-actions"><button class="btn" type="button" data-modal="review-request-reject">반려 검토</button><button class="btn danger solid" type="button" data-modal="review-request-approve" <c:if test="${review.state eq 'HIDDEN'}">disabled</c:if>>승인 · 숨김 검토</button></div></c:when><c:otherwise><p class="notice-box">이미 처리했거나 대상 연결을 확인해야 하는 요청입니다. 중복 처리하지 않습니다.</p></c:otherwise></c:choose>
<c:if test="${not empty actionRequest.processedAt}"><p class="help">처리: 관리자 번호 <c:out value="${actionRequest.updatedBy}"/> · <fmt:formatDate value="${actionRequest.processedAt}" pattern="yyyy-MM-dd HH:mm:ss"/></p></c:if></div>
</div></c:when><c:otherwise>
<div class="card empty">업체 요청을 찾을 수 없습니다.</div></c:otherwise></c:choose>
<c:if test="${not empty actionRequest and actionRequest.state eq 'PENDING' and not empty review}">
<c:forTokens var="mode" items="reject,approve" delims=","><c:set var="approve" value="${mode eq 'approve'}"/>
<div class="modal" id="review-request-${mode}" role="dialog" aria-modal="true" aria-hidden="true" aria-labelledby="review-request-${mode}-title"><div class="dialog">
<div class="dialog-head"><h3 id="review-request-${mode}-title">업체 요청 ${approve ? '승인' : '반려'}</h3><button class="close" type="button" data-close aria-label="닫기">×</button></div>
<form method="post" action="<c:url value='/admin/reviews/requests/${actionRequest.id}/decision'/>" data-submit-lock>
<input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>"><input type="hidden" name="revision" value="<c:out value='${actionRequest.revision}'/>"><input type="hidden" name="reviewRevision" value="<c:out value='${review.revision}'/>"><input type="hidden" name="decision" value="${approve ? 'APPROVE' : 'REJECT'}">
<div class="dialog-body"><p class="help">${approve ? '리뷰를 숨기고 요청을 승인 처리합니다. 원문을 직접 수정하지 않습니다.' : '처리 결과만 저장하며 리뷰 공개 상태와 원문은 유지합니다.'}</p><div class="form-row"><label for="request-note-${mode}">처리 사유</label><textarea class="textarea" id="request-note-${mode}" name="note" required maxlength="${approve ? 500 : 1000}" aria-describedby="request-note-${mode}-help"></textarea><p class="help" id="request-note-${mode}-help">1~${approve ? 500 : 1000}바이트 · 한글은 글자당 3바이트</p></div></div>
<div class="dialog-foot"><button class="btn" type="button" data-close>취소</button><button class="btn ${approve ? 'danger' : 'primary'} solid" type="submit" <c:if test="${preview or not reviewRequestConfigured}">disabled</c:if>>${approve ? '승인 · 리뷰 숨김' : '반려 확인'}</button></div>
</form></div></div></c:forTokens></c:if>
</main>
</div>
</body>
</html>
