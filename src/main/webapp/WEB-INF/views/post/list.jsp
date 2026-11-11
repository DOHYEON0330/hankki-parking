<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="커뮤니티" />
<c:set var="menu" value="board" />
<!DOCTYPE html>
<html lang="ko">
<head>
<%@ include file="/WEB-INF/views/inc/user-head.jsp" %>
	<link rel="stylesheet" href="${path}/resources/css/post/post.css?v=${ver}">
</head>
<body class="sub">

<%@ include file="/WEB-INF/views/inc/header.jsp" %>

<main class="sub-wrap">

	<!-- 커뮤니티 목록 (F-27-01) -->
	<div class="page-head">
		<div>
			<h1>커뮤니티</h1>
			<p>맛집과 주차 정보를 묻고 나눠요.</p>
		</div>
		<%-- 글쓰기는 회원만. 차단 회원은 버튼 대신 안내 (F-27-02, F-04-01) --%>
		<c:choose>
			<c:when test="${empty sessionScope.auth}">
				<c:url var="loginWrite" value="/auth/login"><c:param name="back" value="/post/write?type=${type}" /></c:url>
				<a href="${loginWrite}" class="btn line">로그인하고 글쓰기</a>
			</c:when>
			<c:when test="${sessionScope.auth.blocked}">
				<span class="write-lock">차단된 계정은 글을 쓸 수 없어요.</span>
			</c:when>
			<c:otherwise>
				<a href="${path}/post/write?type=${type}" class="btn primary">글쓰기</a>
			</c:otherwise>
		</c:choose>
	</div>

	<div class="card">
		<nav class="board-tabs">
			<a href="${path}/post/list?type=question" class="${type eq 'question' ? 'on' : ''}">질문 게시판</a>
			<a href="${path}/post/list?type=share" class="${type eq 'share' ? 'on' : ''}">공유 게시판</a>
		</nav>

		<c:choose>
			<c:when test="${empty list}">
				<p class="empty">아직 글이 없어요.</p>
			</c:when>
			<c:otherwise>
				<ul class="post-list">
					<c:forEach items="${list}" var="dto" varStatus="st">
						<li style="--i:${st.index}">
							<a href="${path}/post/view?postId=${dto.postId}">
								<span class="num">${dto.postId}</span>
								<div class="main">
									<div class="title">
										<c:out value="${dto.title}" />
										<c:if test="${dto.commentCount > 0}"><em>[${dto.commentCount}]</em></c:if>
									</div>
									<div class="meta">
										<c:out value="${dto.nickname}" /><c:if test="${dto.authorBlockedFlag eq 'Y'}"> <span class="badge danger author-blocked">차단된 회원</span></c:if> · ${dto.createdAt}
										<c:if test="${not empty dto.updatedAt}"> · 수정됨</c:if> · 조회 ${dto.viewCount}
									</div>
								</div>
							</a>
						</li>
					</c:forEach>
				</ul>
			</c:otherwise>
		</c:choose>

		<c:set var="pagerUrl" value="${path}/post/list?type=${type}&page=" />
		<%@ include file="/WEB-INF/views/inc/pager.jsp" %>
	</div>

</main>

</body>
</html>
