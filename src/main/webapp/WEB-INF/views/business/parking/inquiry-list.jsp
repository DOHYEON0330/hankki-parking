<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<c:set var="pageTitle" value="건의"/>
<%@ include file="/WEB-INF/views/inc/user-head.jsp"%>
<link rel="stylesheet" href="<c:url value='/resources/css/business/business.css'/>">
<link rel="stylesheet" href="<c:url value='/resources/css/business/inquiry.css'/>">
</head>
<body>
<%@ include file="/WEB-INF/views/inc/header.jsp"%>
<div class="wrap">
	<%@ include file="/WEB-INF/views/business/inc/sidebar.jsp"%>
	<main class="business-main">
		<div class="business-head">
			<div>
				<h1>건의</h1>
				<p>서비스 관리자에게 정보 오류나 개선 의견을 전해요. 건의게시판에 함께 등록돼요.</p>
			</div>
		</div>
		<c:if test="${not empty flash}"><p class="inquiry-note">${flash}</p></c:if>
		<c:if test="${not empty error}"><p class="inquiry-note error">${error}</p></c:if>
		<div class="inquiry-grid">
		<section class="business-card">
			<div class="card-head"><h2>새 건의 작성</h2></div>
			<form method="post" action="<c:url value='/business/parking/inquiry/save'/>">
				<div class="info-field">
					<label for="title">제목</label>
					<input id="title" name="title" type="text" required placeholder="예) 주차장 좌표 확인 요청">
				</div>
				<div class="info-field">
					<label for="content">내용</label>
					<textarea id="content" name="content" rows="6" required placeholder="확인할 내용을 입력하세요"></textarea>
				</div>
				<fieldset class="info-field">
					<legend>공개 설정</legend>
					<label><input type="radio" name="open" value="false" checked> 비공개 · 작성자와 관리자만</label>
					<label><input type="radio" name="open" value="true"> 공개 · 모두</label>
				</fieldset>
				<div class="inquiry-foot">
					<p class="help">공개 여부는 등록 뒤에도 바꿀 수 있어요.</p>
					<button class="btn primary" type="submit">건의 등록</button>
				</div>
			</form>
		</section>
		<section class="business-card">
			<div class="card-head"><h2>내 건의</h2></div>
			<c:if test="${empty inquiries}"><p class="inquiry-empty">등록한 건의가 없습니다.</p></c:if>
			<ul class="inquiry-list">
				<c:forEach var="inquiry" items="${inquiries}">
					<li class="inquiry-item">
						<div class="inquiry-badges">
							<span class="badge"><c:out value="${inquiry.open ? '공개' : '비공개'}"/></span>
							<span class="badge ${empty inquiry.answer ? 'warning' : 'success'}"><c:out value="${empty inquiry.answer ? '미답변' : '답변 완료'}"/></span>
						</div>
						<b><c:out value="${inquiry.title}"/></b>
						<c:if test="${not empty inquiry.answer}">
							<p class="inquiry-answer">운영자 답변 · <c:out value="${inquiry.answer}"/></p>
						</c:if>
						<span class="help"><c:out value="${inquiry.createdAt}"/></span>
						<form class="inquiry-visibility" method="post" action="<c:url value='/business/parking/inquiry/visibility'/>">
							<input type="hidden" name="inquiryId" value="${inquiry.inquiryId}">
							<label><input type="radio" name="open" value="false" <c:if test="${not inquiry.open}">checked</c:if>> 비공개</label>
							<label><input type="radio" name="open" value="true" <c:if test="${inquiry.open}">checked</c:if>> 공개</label>
							<button class="btn line sm" type="submit">변경</button>
						</form>
						<a class="inquiry-edit" href="<c:url value='/inquiry/edit'><c:param name='inquiryId' value='${inquiry.inquiryId}'/></c:url>">수정</a>
					</li>
				</c:forEach>
			</ul>
		</section>
		</div>
	</main>
</div>
</body>
</html>
