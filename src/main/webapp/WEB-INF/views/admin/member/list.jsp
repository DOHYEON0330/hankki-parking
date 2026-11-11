<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="ko">
<head><c:set var="activeMenu" value="member"/><c:set var="pageTitle" value="회원 관리"/><%@ include file="/WEB-INF/views/admin/inc/head.jsp" %>
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin.css?v=5811686d46d7'/>">
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin-reference.css?v=776731dba626'/>">
<script defer src="<c:url value='/resources/js/admin/admin.js?v=6a1e0d6cd0c2'/>"></script>
</head>
<body class="sa-app admin"><a class="sa-skip" href="#main-content">본문 바로가기</a><%@ include file="/WEB-INF/views/admin/inc/sidebar.jsp" %>
<div class="sa-workspace main"><%@ include file="/WEB-INF/views/admin/inc/header.jsp" %>
<main class="sa-main content" id="main-content" tabindex="-1"><%@ include file="/WEB-INF/views/admin/inc/messages.jsp" %><c:if test="${not empty message}"><div class="sa-alert sa-alert-info" role="status"><c:out value="${message}"/></div></c:if>

<div class="page-head">
	<div>
		<h1>회원 관리</h1>
		<p>전체 회원을 조회하고 역할 · 상태로 검색합니다. 회원을 선택하면 상세 관리 화면으로 이동합니다.</p>
	</div>
</div>

<div class="stats">
	<a class="stat" href="<c:url value='/admin/member/list'/>"><div class="label">전체 회원</div><div class="value"><fmt:formatNumber value="${stats.totalCount}"/><small>명</small></div></a>
	<a class="stat" href="<c:url value='/admin/member/list?role=member'/>"><div class="label">일반 회원</div><div class="value"><fmt:formatNumber value="${stats.generalCount}"/><small>명</small></div></a>
	<a class="stat" href="<c:url value='/admin/member/list?role=business'/>"><div class="label">업체 회원</div><div class="value"><fmt:formatNumber value="${stats.businessCount}"/><small>명</small></div></a>
	<a class="stat alert" href="<c:url value='/admin/member/list?status=blocked'/>"><div class="label">차단 중</div><div class="value"><fmt:formatNumber value="${stats.blockedCount}"/><small>명</small></div></a>
</div>

<div class="card">
	<div class="card-body">
		<form class="filter" id="member-search" method="get" action="<c:url value='/admin/member/list'/>">
			<div class="field">
				<label for="member-role">역할</label>
				<select class="select" id="member-role" name="role">
					<option value="">전체</option>
					<option value="member" ${search.role eq 'member' ? 'selected' : ''}>일반 회원</option>
					<option value="business" ${search.role eq 'business' ? 'selected' : ''}>업체 회원 전체</option>
					<option value="food" ${search.role eq 'food' ? 'selected' : ''}>식당 업체</option>
					<option value="park" ${search.role eq 'park' ? 'selected' : ''}>주차장 업체</option>
					<option value="admin" ${search.role eq 'admin' ? 'selected' : ''}>관리자</option>
				</select>
			</div>
			<div class="field">
				<label for="member-status">상태</label>
				<select class="select" id="member-status" name="status">
					<option value="">전체</option>
					<option value="normal" ${search.status eq 'normal' ? 'selected' : ''}>정상</option>
					<option value="blocked" ${search.status eq 'blocked' ? 'selected' : ''}>차단</option>
					<option value="withdrawn" ${search.status eq 'withdrawn' ? 'selected' : ''}>탈퇴</option>
				</select>
			</div>
			<div class="field">
				<label for="member-from">가입일</label>
				<div class="form-inline">
					<input type="date" class="input" id="member-from" name="from" value="<c:out value='${search.from}'/>" aria-label="가입일 시작">
					<input type="date" class="input" name="to" value="<c:out value='${search.to}'/>" aria-label="가입일 끝">
				</div>
			</div>
			<div class="field">
				<label for="member-field">검색 항목</label>
				<select class="select" id="member-field" name="field">
					<option value="">전체</option>
					<option value="loginId" ${search.field eq 'loginId' ? 'selected' : ''}>아이디</option>
					<option value="name" ${search.field eq 'name' ? 'selected' : ''}>이름</option>
					<option value="email" ${search.field eq 'email' ? 'selected' : ''}>이메일</option>
				</select>
			</div>
			<div class="field grow">
				<label for="member-keyword">검색어</label>
				<input type="text" class="input" id="member-keyword" name="keyword" value="<c:out value='${search.keyword}'/>" placeholder="검색어를 입력하세요">
			</div>
			<button class="btn primary" type="submit">검색</button>
			<a class="btn" href="<c:url value='/admin/member/list'/>">초기화</a>
		</form>
	</div>
</div>

<div class="card">
	<div class="toolbar">
		<span>검색 결과 <b><fmt:formatNumber value="${total}"/></b>명</span>
		<div class="btn-group">
			<select class="select" style="height:30px;" name="sort" form="member-search" aria-label="정렬" onchange="this.form.submit()">
				<option value="">최근 가입순</option>
				<option value="point" ${search.sort eq 'point' ? 'selected' : ''}>포인트 많은순</option>
			</select>
			<select class="select" style="height:30px;" name="size" form="member-search" aria-label="한 페이지 개수" onchange="this.form.submit()">
				<option value="20">20개씩</option>
				<option value="50" ${search.size eq 50 ? 'selected' : ''}>50개씩</option>
			</select>
		</div>
	</div>
	<div class="table-wrap">
		<table class="tbl">
			<thead>
				<tr>
					<th class="check"><input type="checkbox" data-batch-all="member-batch" aria-label="전체 선택"></th>
					<th>아이디</th>
					<th>이름</th>
					<th>이메일</th>
					<th>역할</th>
					<th>상태</th>
					<th class="num">포인트</th>
					<th class="num">게시글 · 리뷰</th>
					<th>가입일</th>
					<th>최근 접속</th>
					<th class="center">관리</th>
				</tr>
			</thead>
			<tbody>
				<c:forEach items="${list}" var="dto">
					<c:url var="viewUrl" value="/admin/member/view"><c:param name="memberId" value="${dto.memberId}"/></c:url>
					<tr>
						<td class="check"><input type="checkbox" name="memberIds" value="${dto.memberId}" form="member-batch" aria-label="선택" ${dto.roleId eq 4 ? 'disabled title="서비스 관리자는 차단할 수 없습니다"' : ''}></td>
						<td><a href="${viewUrl}" class="link"><c:out value="${dto.loginId}"/></a></td>
						<td><c:out value="${dto.memberName}"/></td>
						<td><c:out value="${dto.email}"/></td>
						<td>
							<c:choose>
								<c:when test="${dto.roleId eq 2}"><span class="badge food">식당 업체</span></c:when>
								<c:when test="${dto.roleId eq 3}"><span class="badge park">주차장 업체</span></c:when>
								<c:when test="${dto.roleId eq 4}"><span class="badge info">관리자</span></c:when>
								<c:otherwise><span class="badge">일반 회원</span></c:otherwise>
							</c:choose>
						</td>
						<td>
							<c:choose>
								<c:when test="${dto.withdrawnFlag eq 'Y'}"><span class="badge">탈퇴</span></c:when>
								<c:when test="${dto.blockedFlag eq 'Y'}"><span class="badge danger">차단</span></c:when>
								<c:otherwise><span class="badge success">정상</span></c:otherwise>
							</c:choose>
						</td>
						<td class="num"><fmt:formatNumber value="${dto.pointBalance}"/></td>
						<td class="num">${dto.postCount} · ${dto.reviewCount}</td>
						<td>${dto.createdAt}</td>
						<td class="text-sub" title="최근 접속 시각은 저장하지 않습니다">-</td>
						<td class="center"><a href="${viewUrl}" class="btn sm">상세</a></td>
					</tr>
				</c:forEach>
				<c:if test="${empty list}">
					<tr><td colspan="11"><div class="empty">검색 조건에 맞는 회원이 없습니다.</div></td></tr>
				</c:if>
			</tbody>
		</table>
	</div>
	<div class="list-foot">
		<form id="member-batch" class="btn-group" method="post" action="<c:url value='/admin/member/unblock-batch'/>">
			<input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
			<button type="button" class="btn sm danger" data-modal="member-batch-modal" data-batch-action disabled>선택 회원 차단</button>
			<button type="button" class="btn sm" data-modal="member-unblock-modal" data-batch-action disabled>선택 회원 차단 해제</button>
			<div class="modal" id="member-batch-modal" aria-hidden="true">
				<div class="dialog">
					<div class="dialog-head">
						<h3>선택 회원 차단</h3>
						<button type="button" class="close" data-close aria-label="닫기">&times;</button>
					</div>
					<div class="dialog-body">
						<div class="form-row">
							<label for="member-batch-reason">사유</label>
							<input type="text" class="input" id="member-batch-reason" name="blockReason" maxlength="160" placeholder="예) 광고 게시글 반복">
						</div>
						<p class="help">본인 계정과 이미 차단됐거나 탈퇴한 회원은 건너뜁니다.</p>
					</div>
					<div class="dialog-foot">
						<button type="button" class="btn" data-close>닫기</button>
						<button type="submit" class="btn danger solid" formaction="<c:url value='/admin/member/block-batch'/>">차단</button>
					</div>
				</div>
			</div>
			<div class="modal" id="member-unblock-modal" aria-hidden="true">
				<div class="dialog">
					<div class="dialog-head">
						<h3>선택 회원 차단 해제</h3>
						<button type="button" class="close" data-close aria-label="닫기">&times;</button>
					</div>
					<div class="dialog-body">
						<div class="form-row">
							<label for="member-unblock-reason">해제 사유</label>
							<textarea class="textarea" id="member-unblock-reason" name="unblockReason" maxlength="160" placeholder="예) 소명 확인 후 해제"></textarea>
						</div>
						<p class="help">차단 상태가 아닌 회원은 건너뜁니다.</p>
					</div>
					<div class="dialog-foot">
						<button type="button" class="btn" data-close>닫기</button>
						<button type="submit" class="btn primary">차단 해제</button>
					</div>
				</div>
			</div>
		</form>
		<c:set var="paginationUrl" value="/admin/member/list"/><%@ include file="/WEB-INF/views/admin/inc/list-pagination.jsp" %>
	</div>
</div>

</main><%@ include file="/WEB-INF/views/admin/inc/footer.jsp" %>
</div>
</body>
</html>
