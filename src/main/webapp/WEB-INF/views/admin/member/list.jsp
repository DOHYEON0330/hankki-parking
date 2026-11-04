<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ko">
<head><c:set var="activeMenu" value="member"/><c:set var="pageTitle" value="회원 관리"/><%@ include file="/WEB-INF/views/admin/inc/head.jsp" %>
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin.css?v=5811686d46d7'/>">
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin-reference.css?v=99770a9133c4'/>">
<script defer src="<c:url value='/resources/js/admin/admin.js?v=ecbaee2447a3'/>"></script>
</head>
<body class="sa-app admin"><a class="sa-skip" href="#main-content">본문 바로가기</a><%@ include file="/WEB-INF/views/admin/inc/sidebar.jsp" %>
<div class="sa-workspace main"><%@ include file="/WEB-INF/views/admin/inc/header.jsp" %>
<main class="sa-main content" id="main-content" tabindex="-1"><%@ include file="/WEB-INF/views/admin/inc/messages.jsp" %>

	<section class="sa-page-head page-head">
		<div>
			<p class="sa-eyebrow">MEMBER</p>
			<h1>회원 관리</h1>
			<p>회원을 검색하고 상세에서 차단 · 해제합니다.</p>
		</div>
	</section>

	<section class="sa-card card">
		<form class="sa-filters toolbar" method="get" action="<c:url value='/admin/member/list'/>">
			<div class="sa-field sa-field-grow field grow">
				<label for="member-keyword">검색어</label>
				<input class="input" type="text" id="member-keyword" name="keyword" value="<c:out value='${search.keyword}'/>" placeholder="아이디, 이름, 이메일">
			</div>
			<div class="sa-field field">
				<label for="member-status">상태</label>
				<select class="select" id="member-status" name="status">
					<option value="">전체</option>
					<option value="normal" ${search.status eq 'normal' ? 'selected' : ''}>정상</option>
					<option value="blocked" ${search.status eq 'blocked' ? 'selected' : ''}>차단</option>
					<option value="withdrawn" ${search.status eq 'withdrawn' ? 'selected' : ''}>탈퇴</option>
				</select>
			</div>
			<div class="sa-filter-actions">
				<button class="sa-button sa-button-dark btn primary" type="submit">검색</button>
				<a class="sa-button btn" href="<c:url value='/admin/member/list'/>">초기화</a>
			</div>
		</form>

		<div class="sa-table-scroll table-wrap">
			<table class="sa-table tbl">
				<thead>
					<tr>
						<th scope="col">아이디</th>
						<th scope="col">이름</th>
						<th scope="col">이메일</th>
						<th scope="col">상태</th>
						<th scope="col">포인트</th>
						<th scope="col">가입일</th>
						<th scope="col">관리</th>
					</tr>
				</thead>
				<tbody>
					<c:forEach items="${list}" var="dto">
						<tr>
							<td class="sa-table-title">
								<c:url var="viewUrl" value="/admin/member/view">
									<c:param name="memberId" value="${dto.memberId}" />
								</c:url>
								<a href="${viewUrl}"><c:out value="${dto.loginId}" /></a>
							</td>
							<td><c:out value="${dto.memberName}" /></td>
							<td><c:out value="${dto.email}" /></td>
							<td>
								<c:choose>
									<c:when test="${dto.withdrawnFlag eq 'Y'}"><span class="sa-badge sa-badge-neutral badge">탈퇴</span></c:when>
									<c:when test="${dto.blockedFlag eq 'Y'}"><span class="sa-badge sa-badge-warning badge">차단</span></c:when>
									<c:otherwise><span class="sa-badge sa-badge-success badge">정상</span></c:otherwise>
								</c:choose>
							</td>
							<td>${dto.pointBalance}</td>
							<td class="sa-nowrap">${dto.createdAt}</td>
							<td><a class="sa-button btn" href="${viewUrl}">상세</a></td>
						</tr>
					</c:forEach>
					<c:if test="${empty list}">
						<tr>
							<td colspan="7" class="sa-empty-cell">
								<div class="sa-empty empty">
									<c:choose>
										<c:when test="${not empty search.keyword or not empty search.status}">
											<strong>검색 조건에 맞는 회원이 없습니다.</strong>
										</c:when>
										<c:otherwise>
											<strong>회원이 없습니다.</strong>
										</c:otherwise>
									</c:choose>
								</div>
							</td>
						</tr>
					</c:if>
				</tbody>
			</table>
		</div>
	</section>

	</main><%@ include file="/WEB-INF/views/admin/inc/footer.jsp" %>
</div>
</body>
</html>
