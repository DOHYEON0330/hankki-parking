<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="건의게시판" />
<c:set var="menu" value="suggest" />
<c:set var="isAdmin" value="${sessionScope.auth.role eq 'admin'}" />
<!DOCTYPE html>
<html lang="ko">
<head>
<%@ include file="/WEB-INF/views/inc/user-head.jsp" %>
	<link rel="stylesheet" href="${path}/resources/css/post/post.css?v=${ver}">
</head>
<body class="sub">

<%@ include file="/WEB-INF/views/inc/header.jsp" %>

<main class="sub-wrap">

	<!-- 건의 목록 (F-27-06) -->
	<div class="page-head">
		<div>
			<h1>건의게시판</h1>
			<p>정보 오류나 개선 의견을 관리자에게 전해요. 비공개 건의는 작성자와 관리자만 볼 수 있어요.</p>
		</div>
		<%-- 건의는 차단 회원도 쓸 수 있음 (F-04-01) --%>
		<c:choose>
			<c:when test="${empty sessionScope.auth}">
				<c:url var="loginWrite" value="/auth/login"><c:param name="back" value="/inquiry/write" /></c:url>
				<a href="${loginWrite}" class="btn line">로그인하고 건의하기</a>
			</c:when>
			<c:otherwise>
				<a href="${path}/inquiry/write" class="btn primary">건의하기</a>
			</c:otherwise>
		</c:choose>
	</div>

	<div class="card">
		<c:choose>
			<c:when test="${empty list}">
				<p class="empty">아직 건의가 없어요.</p>
			</c:when>
			<c:otherwise>
				<ul class="post-list">
					<c:forEach items="${list}" var="dto" varStatus="st">
						<%-- 비공개 건의는 목록에서도 제목과 작성자를 가림 --%>
						<c:set var="see" value="${dto.open or (not empty sessionScope.auth and (sessionScope.auth.id eq dto.loginId or isAdmin))}" />
						<%-- li를 c:choose 안에 둠. a가 li 바로 안에 있어야 STS가 a 안의 div를 잘못된 위치로 표시하지 않음 --%>
						<c:choose>
							<c:when test="${see}">
								<li style="--i:${st.index}">
									<a href="${path}/inquiry/view?inquiryId=${dto.inquiryId}">
										<span class="num">${dto.inquiryId}</span>
										<div class="main">
											<div class="title"><c:out value="${dto.title}" /></div>
											<div class="meta"><c:out value="${dto.nickname}" /> · ${dto.createdAt}</div>
										</div>
										<div class="side">
											<span class="badge ${dto.open ? '' : 'warning'}">${dto.open ? '공개' : '비공개'}</span>
											<span class="badge ${dto.answered ? 'success' : ''}">${dto.answered ? '답변 완료' : '답변 대기'}</span>
										</div>
									</a>
								</li>
							</c:when>
							<c:otherwise>
								<li style="--i:${st.index}">
									<div class="locked">
										<span class="num">${dto.inquiryId}</span>
										<div class="main">
											<div class="title">비공개 건의예요</div>
											<div class="meta">${dto.createdAt}</div>
										</div>
										<div class="side">
											<span class="badge ${dto.answered ? 'success' : ''}">${dto.answered ? '답변 완료' : '답변 대기'}</span>
										</div>
									</div>
								</li>
							</c:otherwise>
						</c:choose>
					</c:forEach>
				</ul>
			</c:otherwise>
		</c:choose>

		<c:set var="pagerUrl" value="${path}/inquiry/list?page=" />
		<%@ include file="/WEB-INF/views/inc/pager.jsp" %>
	</div>

</main>

</body>
</html>
