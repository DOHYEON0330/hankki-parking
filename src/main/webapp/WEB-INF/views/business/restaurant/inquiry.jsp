<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="건의" />
<!DOCTYPE html>
<html lang="ko" class="business-page">
<head>
<%@ include file="/WEB-INF/views/inc/user-head.jsp" %>
	<link rel="stylesheet" href="${path}/resources/css/business/business.css?v=${ver}">
	<link rel="stylesheet" href="${path}/resources/css/business/restaurant.css?v=${ver}">
</head>
<body class="business">

<%@ include file="/WEB-INF/views/inc/header.jsp" %>

<div class="wrap">
	<%@ include file="/WEB-INF/views/business/inc/sidebar.jsp" %>

	<%-- 건의 (시안 food/suggest.do, F-28-06): 왼쪽 새 건의 작성, 오른쪽 내 건의와 관리자 답변.
	     저장 · 수정 · 삭제는 팀 건의게시판(/inquiry)과 같은 표 · 같은 검사를 쓴다 --%>
	<main class="business-main">
		<div class="business-head">
			<h1>건의</h1>
			<p>서비스 관리자에게 정보 오류나 개선 의견을 전해요. 건의게시판에 함께 등록돼요.</p>
		</div>

		<div class="rm-grid">
			<form class="business-card rm-form" method="post" action="${path}/business/restaurant/inquiry">
				<div class="card-head"><h2>새 건의 작성</h2></div>
				<div class="rm-row">
					<label for="title">제목</label>
					<input type="text" id="title" name="title" maxlength="200" required data-bytes="200" placeholder="예) 식당 위치 확인 요청" value="${fn:escapeXml(form.title)}">
					<span class="help" data-count-for="title"></span>
				</div>
				<div class="rm-row">
					<label for="content">내용</label>
					<textarea id="content" name="content" rows="6" maxlength="5000" required placeholder="확인할 내용을 입력하세요"><c:out value="${form.content}" /></textarea>
				</div>
				<div class="rm-row">
					<label for="open">공개 설정</label>
					<select id="open" name="open">
						<option value="false" ${form.open ? '' : 'selected'}>비공개 · 작성자와 관리자만</option>
						<option value="true" ${form.open ? 'selected' : ''}>공개 · 모두</option>
					</select>
				</div>
				<p class="rm-err" role="alert"><c:out value="${inquiryError}" /></p>
				<div class="rm-foot">
					<span class="help">공개 여부는 등록 뒤에도 건의게시판에서 바꿀 수 있어요.</span>
					<button type="submit" class="btn primary">건의 등록</button>
				</div>
			</form>

			<section class="business-card">
				<div class="card-head">
					<h2>내 건의 <span class="help">${fn:length(mine)}개</span></h2>
					<a href="${path}/inquiry/list" class="help">건의게시판 전체 보기 ›</a>
				</div>
				<c:choose>
					<c:when test="${empty mine}">
						<p class="rm-empty">아직 보낸 건의가 없어요.</p>
					</c:when>
					<c:otherwise>
						<ul class="sg-list">
							<c:forEach var="q" items="${mine}">
								<li class="sg-item">
									<div class="sg-badges">
										<span class="badge">${q.open ? '공개' : '비공개'}</span>
										<span class="badge ${q.answered ? 'success' : ''}">${q.answered ? '답변 완료' : '답변 대기'}</span>
									</div>
									<a href="${path}/inquiry/view?inquiryId=${q.inquiryId}" class="sg-title"><c:out value="${q.title}" /></a>
									<c:if test="${q.answered}">
										<p class="sg-answer"><b>운영자 답변</b> · <c:out value="${q.replyText}" /></p>
									</c:if>
									<span class="help">${q.createdAt}</span>
								</li>
							</c:forEach>
						</ul>
						<p class="help" style="margin-top:10px;">제목을 누르면 건의게시판에서 내용을 보고 고치거나 지울 수 있어요. 최근 20개까지 보여요.</p>
					</c:otherwise>
				</c:choose>
			</section>
		</div>
	</main>
</div>

<script src="${path}/resources/js/business/restaurant.js?v=${ver}"></script>
</body>
</html>
