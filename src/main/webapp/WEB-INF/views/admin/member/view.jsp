<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ko">
<head><c:set var="activeMenu" value="member"/><c:set var="pageTitle" value="회원 상세"/><%@ include file="/WEB-INF/views/admin/inc/head.jsp" %>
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
			<h1>회원 상세</h1>
			<p>회원 정보를 확인하고 차단 · 해제합니다.</p>
		</div>
		<a class="sa-button btn" href="<c:url value='/admin/member/list'/>">← 목록으로</a>
	</section>

	<c:if test="${not empty message}">
		<div class="sa-alert sa-alert-info" role="status"><c:out value="${message}" /></div>
	</c:if>

	<section class="sa-card card">
		<div class="sa-card-head card-head">
			<h2>기본 정보</h2>
			<c:choose>
				<c:when test="${dto.withdrawnFlag eq 'Y'}"><span class="sa-badge sa-badge-neutral badge">탈퇴</span></c:when>
				<c:when test="${dto.blockedFlag eq 'Y'}"><span class="sa-badge sa-badge-warning badge">차단</span></c:when>
				<c:otherwise><span class="sa-badge sa-badge-success badge">정상</span></c:otherwise>
			</c:choose>
		</div>
		<table class="sa-table tbl">
			<tr>
				<th>회원 번호</th>
				<td>${dto.memberId}</td>
			</tr>
			<tr>
				<th>아이디</th>
				<td><c:out value="${dto.loginId}" /></td>
			</tr>
			<tr>
				<th>닉네임</th>
				<td><c:out value="${dto.nickname}" /></td>
			</tr>
			<tr>
				<th>이름</th>
				<td><c:out value="${dto.memberName}" /></td>
			</tr>
			<tr>
				<th>이메일</th>
				<td><c:out value="${dto.email}" /></td>
			</tr>
			<tr>
				<th>전화번호</th>
				<td><c:out value="${dto.phone}" default="-" /></td>
			</tr>
			<tr>
				<th>상태(정상·차단·탈퇴)</th>
				<td>
					<c:choose>
						<c:when test="${dto.withdrawnFlag eq 'Y'}">탈퇴</c:when>
						<c:when test="${dto.blockedFlag eq 'Y'}">차단</c:when>
						<c:otherwise>정상</c:otherwise>
					</c:choose>
				</td>
			</tr>
			<tr>
				<th>차단 사유</th>
				<td><c:out value="${dto.blockReason}" default="-"/></td>
			</tr>
			<tr>
				<th>차단 시각</th>
				<td><c:out value="${dto.blockedAt}" default="-"/></td>
			</tr>
			<tr>
				<th>탈퇴 시각</th>
				<td><c:out value="${dto.withdrawnAt}" default="-"/></td>
			</tr>
			<tr>
				<th>포인트</th>
				<td>${dto.pointBalance}</td>
			</tr>
			<tr>
				<th>가입일</th>
				<td>${dto.createdAt}</td>
			</tr>
			<tr>
				<th>수정일</th>
				<td><c:out value="${dto.updatedAt}" default="-"/></td>
			</tr>
		</table>
	</section>

	<section class="sa-card card">
		<div class="sa-card-head card-head"><h2>차단 · 해제</h2></div>
		<div class="sa-alert sa-alert-warning">
			차단은 기간 없이 관리자가 해제할 때까지 유지됩니다.
			차단 중에는 조회와 건의게시판만 이용할 수 있고,
			그룹톡 · 제보 · 리뷰 · 게시글 · 댓글은 쓸 수 없습니다.
			다음 요청부터 바로 적용됩니다.
		</div>
		<c:choose>
			<c:when test="${dto.withdrawnFlag eq 'Y'}">
				<p class="sa-help">탈퇴한 회원은 차단할 수 없습니다.</p>
			</c:when>
			<c:when test="${dto.blockedFlag eq 'Y'}">
				<form method="post" action="<c:url value='/admin/member/unblock'/>"
						onsubmit="return confirm('차단을 해제할까요?');">
<input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
					<input type="hidden" name="memberId" value="${dto.memberId}">
					<div class="sa-card-actions">
						<button class="sa-button sa-button-primary btn primary" type="submit">차단 해제</button>
					</div>
				</form>
			</c:when>
			<c:otherwise>
				<form method="post" action="<c:url value='/admin/member/block'/>"
						onsubmit="return confirm('이 회원을 차단할까요?');">
<input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
					<input type="hidden" name="memberId" value="${dto.memberId}">
					<div class="sa-field field">
						<label for="block-reason">차단 사유</label>
						<textarea class="textarea" id="block-reason" name="blockReason" maxlength="160" required placeholder="차단 사유 (한글 160자 이내)"></textarea>
					</div>
					<div class="sa-card-actions">
						<button class="sa-button sa-button-danger btn" type="submit">차단하기</button>
					</div>
				</form>
			</c:otherwise>
		</c:choose>
	</section>

	</main><%@ include file="/WEB-INF/views/admin/inc/footer.jsp" %>
</div>
</body>
</html>
