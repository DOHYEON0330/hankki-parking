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
<h1>건의 관리</h1>
<p>회원 건의를 확인하고 답변을 작성합니다. 비공개 건의와 답변은 작성 회원과 관리자만 볼 수 있습니다.</p>
</div>
</div>
<div class="stats">
<a class="stat alert" href="<c:url value='/admin/suggestions?status=WAITING'/>">
<div class="label">미답변</div>
<div class="value"><fmt:formatNumber value="${summary.waiting}"/><small>건</small>
</div>
</a>
<a class="stat" href="<c:url value='/admin/suggestions?period=MONTH_RECEIVED'/>">
<div class="label">이번 달 접수</div>
<div class="value"><fmt:formatNumber value="${summary.monthReceived}"/><small>건</small>
</div>
</a>
<a class="stat" href="<c:url value='/admin/suggestions?period=MONTH_ANSWERED'/>">
<div class="label">이번 달 답변 완료</div>
<div class="value"><fmt:formatNumber value="${summary.monthAnswered}"/><small>건</small>
</div>
</a>
<a class="stat" href="<c:url value='/admin/suggestions?status=ANSWERED'/>">
<div class="label">평균 답변 시간</div>
<div class="value"><c:out value="${summary.averageHours}" default="—"/><small>시간</small>
</div>
</a>
</div>
<c:if test="${not empty param.period}"><div class="filter-note">${param.period eq 'MONTH_ANSWERED' ? '이번 달 답변 완료' : '이번 달 접수'} 건의만 보는 중이에요. <a class="link" href="<c:url value='/admin/suggestions'/>">전체 보기</a></div></c:if>
<div class="grid side">
<div class="card">
<div class="toolbar">
<form class="filter" method="get" action="<c:url value='/admin/suggestions'/>"><c:if test="${not empty param.period}"><input type="hidden" name="period" value="<c:out value='${param.period}'/>"></c:if><label class="sa-visually-hidden" for="status">답변 상태</label><select class="select" style="height:32px" name="status" id="status"><option value="ALL">전체 상태</option><option value="WAITING" ${status eq 'WAITING' ? 'selected' : ''}>미답변</option><option value="ANSWERED" ${status eq 'ANSWERED' ? 'selected' : ''}>답변 완료</option></select><label class="sa-visually-hidden" for="publicFlag">공개 범위</label><select class="select" style="height:32px" name="publicFlag" id="publicFlag"><option value="ALL">공개 · 비공개</option><option value="Y" ${publicFlag eq 'Y' ? 'selected' : ''}>공개</option><option value="N" ${publicFlag eq 'N' ? 'selected' : ''}>비공개</option></select><label class="sa-visually-hidden" for="q">검색어</label><input class="input" style="height:32px" type="search" id="q" name="q" maxlength="100" value="<c:out value='${q}'/>" placeholder="제목 · 작성자"><button class="btn sm primary" type="submit">검색</button>
</form>
</div>
<div class="table-wrap">
<table class="tbl" data-selectable>
<thead>
<tr>
<th>번호</th>
<th>제목</th>
<th>작성자</th>
<th>공개</th>
<th>상태</th>
<th>작성일</th>
</tr>
</thead>
<tbody><c:forEach var="row" items="${rows}"><c:url var="selectUrl" value="/admin/suggestions"><c:param name="selectedId" value="${row.inquiryId}"/><c:param name="q" value="${q}"/><c:param name="status" value="${status}"/><c:param name="publicFlag" value="${publicFlag}"/><c:if test="${not empty param.period}"><c:param name="period" value="${param.period}"/></c:if><c:param name="page" value="${page}"/></c:url>
<tr class="${row.inquiryId eq selectedId ? 'selected' : ''}" data-row-url="<c:out value='${selectUrl}'/>">
<td><c:out value="${row.inquiryId}"/>
</td>
<td><a class="ellipsis" href="<c:out value='${selectUrl}'/>"><c:if test="${row.publicFlag ne 'Y'}">&#128274; </c:if><c:out value="${row.title}"/></a>
</td>
<td><c:out value="${row.author}"/>
</td>
<td><span class="badge ${row.publicFlag eq 'Y' ? '' : 'dark'}">${row.publicFlag eq 'Y' ? '공개' : '비공개'}</span>
</td>
<td><span class="badge ${row.answered gt 0 ? 'success' : 'warning'}">${row.answered gt 0 ? '답변 완료' : '미답변'}</span>
</td>
<td><fmt:formatDate value="${row.createdAt}" pattern="MM-dd HH:mm"/>
</td>
</tr></c:forEach><c:if test="${empty rows}">
<tr>
<td colspan="6">
<div class="empty">검색 조건에 맞는 건의가 없습니다.</div>
</td>
</tr></c:if>
</tbody>
</table>
</div>
<div class="list-foot"><span>총 <fmt:formatNumber value="${total}"/>건</span><c:set var="paginationUrl" value="/admin/suggestions"/><%@ include file="/WEB-INF/views/admin/inc/pagination.jsp" %>
</div>
</div>
<aside aria-label="건의 상세 및 답변" data-selected-detail><c:choose><c:when test="${not empty inquiry}"><%@ include file="fragment/detail.jsp" %>
</c:when><c:otherwise>
<div class="card empty">목록에서 건의를 선택해 주세요.</div></c:otherwise></c:choose>
</aside>
</div>
</main>
</div>
</body>
</html>
