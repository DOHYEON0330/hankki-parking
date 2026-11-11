<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="isBlocked" value="${dto.blockedFlag eq 'Y' and dto.withdrawnFlag ne 'Y'}"/>
<c:set var="isWithdrawn" value="${dto.withdrawnFlag eq 'Y'}"/>
<c:set var="isServiceAdmin" value="${dto.roleId eq 4}"/>
<c:set var="roleName" value="${dto.roleId eq 2 ? '식당 업체' : dto.roleId eq 3 ? '주차장 업체' : dto.roleId eq 4 ? '관리자' : '일반 회원'}"/>
<c:set var="roleClass" value="${dto.roleId eq 2 ? 'food' : dto.roleId eq 3 ? 'park' : dto.roleId eq 4 ? 'info' : ''}"/>
<c:set var="stateName" value="${isWithdrawn ? '탈퇴' : isBlocked ? '차단' : '정상'}"/>
<c:set var="stateClass" value="${isWithdrawn ? '' : isBlocked ? 'danger' : 'success'}"/>
<!DOCTYPE html>
<html lang="ko">
<head><c:set var="activeMenu" value="member"/><c:set var="pageTitle" value="회원 상세"/><%@ include file="/WEB-INF/views/admin/inc/head.jsp" %>
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin.css?v=5811686d46d7'/>">
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin-reference.css?v=776731dba626'/>">
<script defer src="<c:url value='/resources/js/admin/admin.js?v=6a1e0d6cd0c2'/>"></script>
</head>
<body class="sa-app admin"><a class="sa-skip" href="#main-content">본문 바로가기</a><%@ include file="/WEB-INF/views/admin/inc/sidebar.jsp" %>
<div class="sa-workspace main"><%@ include file="/WEB-INF/views/admin/inc/header.jsp" %>
<main class="sa-main content" id="main-content" tabindex="-1"><%@ include file="/WEB-INF/views/admin/inc/messages.jsp" %>

<div class="page-head">
	<div>
		<h1>회원 상세 관리</h1>
		<p>회원 정보를 확인하고 차단 · 해제합니다. (F-04-01)</p>
	</div>
	<div class="actions"><a href="<c:url value='/admin/member/list'/>" class="btn">목록으로</a></div>
</div>

<c:if test="${not empty message}"><div class="sa-alert sa-alert-info" role="status"><c:out value="${message}"/></div></c:if>

<div class="grid side-left">
	<div>
		<div class="card">
			<div class="card-body">
				<div class="profile">
					<div class="pic"><c:out value="${fn:substring(dto.memberName, 0, 1)}"/></div>
					<div>
						<div class="name"><c:out value="${dto.memberName}"/> <span class="badge ${stateClass}">${stateName}</span></div>
						<div class="meta"><c:out value="${dto.loginId}"/> · ${roleName}</div>
					</div>
				</div>
			</div>
			<div class="mini-stats">
				<div><b><fmt:formatNumber value="${dto.postCount}"/></b><span>게시글</span></div>
				<div><b><fmt:formatNumber value="${dto.commentCount}"/></b><span>댓글</span></div>
				<div><b><fmt:formatNumber value="${dto.reviewCount}"/></b><span>리뷰</span></div>
				<div><b><fmt:formatNumber value="${dto.reportCount}"/></b><span>제보</span></div>
			</div>
		</div>

		<div class="card">
			<div class="card-head"><h2>기본 정보</h2></div>
			<div class="card-body">
				<table class="info">
					<tr><th>아이디</th><td><c:out value="${dto.loginId}"/></td></tr>
					<tr><th>닉네임</th><td><c:out value="${dto.nickname}"/></td></tr>
					<tr><th>이름</th><td><c:out value="${dto.memberName}"/></td></tr>
					<tr><th>이메일</th><td><c:out value="${dto.email}"/></td></tr>
					<tr><th>연락처</th><td><c:out value="${dto.phone}" default="-"/></td></tr>
					<tr><th>역할</th><td><span class="badge ${roleClass}">${roleName}</span></td></tr>
					<tr><th>가입일</th><td>${dto.createdAt}</td></tr>
					<tr><th>최근 접속</th><td class="text-sub" title="최근 접속 시각은 저장하지 않습니다">-</td></tr>
					<c:if test="${isWithdrawn}"><tr><th>탈퇴 시각</th><td><c:out value="${dto.withdrawnAt}" default="-"/></td></tr></c:if>
				</table>
			</div>
		</div>
	</div>

	<div>
		<div class="grid cols-2">
			<div class="card">
				<div class="card-head">
					<h2>차단 · 해제</h2>
					<span class="badge ${stateClass}">현재 ${stateName}</span>
				</div>
				<form class="card-body" method="post" action="<c:url value='/admin/member/block'/>">
					<input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
					<input type="hidden" name="memberId" value="${dto.memberId}">
					<div class="notice-box warning" style="margin-bottom:12px;">
						차단은 기간 없이 관리자가 해제할 때까지 유지됩니다. 차단 중에는 조회와 건의게시판만 이용할 수 있고,
						그룹톡 · 제보 · 리뷰 · 게시글 · 댓글은 쓸 수 없습니다. 다음 요청부터 바로 적용됩니다.
					</div>
					<div class="form-row">
						<label for="block-reason">${isBlocked ? '해제 사유' : '차단 사유'}</label>
						<input type="text" class="input" id="block-reason" name="${isBlocked ? 'unblockReason' : 'blockReason'}" maxlength="160" placeholder="${isBlocked ? '예) 소명 확인 후 해제' : '예) 광고 게시글 반복'}" ${isWithdrawn ? 'disabled' : 'required'}>
					</div>
					<div class="form-actions">
						<button type="submit" class="btn" formaction="<c:url value='/admin/member/unblock'/>"
						        ${isBlocked ? '' : 'disabled title="차단 상태가 아닙니다"'} data-confirm="차단을 해제할까요?">해제</button>
						<button type="submit" class="btn danger solid" ${isBlocked or isWithdrawn or isServiceAdmin ? 'disabled' : ''} data-confirm="이 회원을 차단할까요?">차단</button>
					</div>
				</form>
			</div>

			<div class="card">
				<div class="card-head">
					<h2>포인트</h2>
					<a href="<c:url value='/admin/points/members/${dto.memberId}'/>" class="btn sm">포인트 내역 보기</a>
				</div>
				<div class="card-body">
					<table class="info">
						<tr><th>잔액</th><td><b class="text-success" style="font-size:16px;"><fmt:formatNumber value="${dto.pointBalance}"/> P</b></td></tr>
						<tr><th>최근 지급</th><td><c:out value="${dto.lastGrant}" default="-"/></td></tr>
						<tr><th>최근 사용</th><td><c:out value="${dto.lastUse}" default="-"/></td></tr>
					</table>
					<p class="help">전체 거래 내역과 지급 취소는 포인트 관리에서 합니다.</p>
				</div>
			</div>
		</div>

		<div class="card" style="margin-top:20px;">
			<div class="card-head"><h2>차단 · 해제 이력</h2></div>
			<c:choose>
				<c:when test="${blockHistory eq null}"><div class="empty">차단 · 해제 이력을 불러오지 못했습니다.</div></c:when>
				<c:when test="${empty blockHistory}"><div class="empty">차단 · 해제 이력이 없습니다.</div></c:when>
				<c:otherwise>
					<div class="table-wrap">
						<table class="tbl">
							<thead><tr><th>일시</th><th>처리</th><th>사유</th><th>처리자</th></tr></thead>
							<tbody>
								<c:forEach items="${blockHistory}" var="history">
									<tr>
										<td><c:out value="${history.createdAt}"/></td>
										<td><span class="badge ${history.actionType eq 'BLOCK' ? 'danger' : 'success'}">${history.actionType eq 'BLOCK' ? '차단' : '해제'}</span></td>
										<td class="wrap"><c:out value="${history.reason}"/></td>
										<td><c:out value="${history.adminLoginId}" default="-"/></td>
									</tr>
								</c:forEach>
							</tbody>
						</table>
					</div>
				</c:otherwise>
			</c:choose>
		</div>
	</div>
</div>

</main><%@ include file="/WEB-INF/views/admin/inc/footer.jsp" %>
</div>
</body>
</html>
