<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="ko">
<head><%@ include file="/WEB-INF/views/admin/inc/head.jsp" %>
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin.css?v=5811686d46d7'/>">
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin-reference.css?v=984d78cab113'/>">
<script defer src="<c:url value='/resources/js/admin/admin.js?v=ecbaee2447a3'/>">
</script>
</head>
<body class="sa-app admin"><a class="sa-skip" href="#main-content">본문 바로가기</a><%@ include file="/WEB-INF/views/admin/inc/sidebar.jsp" %>
<div class="sa-workspace main"><%@ include file="/WEB-INF/views/admin/inc/header.jsp" %>
<main class="sa-main content" id="main-content" tabindex="-1"><%@ include file="/WEB-INF/views/admin/inc/messages.jsp" %>
<div class="page-head">
<div>
<h1>콘텐츠 관리</h1>
<p>리뷰 · 게시글 · 댓글의 원문과 공개 상태를 확인하고, 식당 업체의 리뷰 수정 · 삭제 요청을 검토합니다. 관리자는 원문을 고치지 않습니다. (F-30-02)</p>
</div>
</div><%@ include file="/WEB-INF/views/admin/content/fragment/review-summary.jsp" %>
<div class="card"><c:set var="reviewTab" value="requests"/><%@ include file="/WEB-INF/views/admin/inc/content-tabs.jsp" %>
<div class="toolbar">
<form class="filter" method="get" action="<c:url value='/admin/reviews/requests'/>"><label class="sa-visually-hidden" for="status">처리 상태</label><select class="select" style="height:32px" id="status" name="status"><option value="ALL">전체 상태</option><option value="PENDING" ${status eq 'PENDING' ? 'selected' : ''}>대기</option><option value="PROCESSED" ${status eq 'PROCESSED' ? 'selected' : ''}>처리 이력</option></select><label class="sa-visually-hidden" for="q">검색어</label><input class="input" style="height:32px" type="search" id="q" name="q" maxlength="100" value="<c:out value='${q}'/>" placeholder="식당 · 요청 업체 · 사유"><button class="btn sm primary" type="submit">검색</button>
</form>
</div>
<div class="table-wrap">
<table class="tbl">
<thead>
<tr>
<th>요청일</th>
<th>요청 업체</th>
<th>종류</th>
<th>대상 리뷰</th>
<th>요청 사유</th>
<th>상태</th>
<th class="center">상세</th>
</tr>
</thead>
<tbody><c:forEach var="row" items="${requestRows}">
<tr>
<td><fmt:formatDate value="${row.createdAt}" pattern="MM-dd HH:mm"/>
</td>
<td><c:out value="${row.facilityName}"/><span class="cell-sub"><c:out value="${row.requester}"/></span>
</td>
<td><c:out value="${row.typeLabel}"/>
</td>
<td>#<c:out value="${row.reviewId}" default="연결 없음"/>
</td>
<td><span class="ellipsis"><c:out value="${row.reason}"/></span>
</td>
<td><span class="badge ${row.state eq 'PENDING' ? 'warning' : ''}"><c:out value="${row.stateLabel}"/></span>
</td>
<td class="center"><a class="btn sm" href="<c:url value='/admin/reviews/requests/${row.id}'/>">상세</a>
</td>
</tr></c:forEach><c:if test="${empty requestRows}">
<tr>
<td colspan="7">
<div class="empty">검색 조건에 맞는 요청이 없습니다.</div>
</td>
</tr></c:if>
</tbody>
</table>
</div>
<div class="list-foot"><span>총 <fmt:formatNumber value="${total}"/>건</span><c:set var="paginationUrl" value="/admin/reviews/requests"/><%@ include file="/WEB-INF/views/admin/inc/pagination.jsp" %>
</div>
</div>
</main>
</div>
</body>
</html>
