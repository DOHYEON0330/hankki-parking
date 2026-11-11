<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="${empty dto ? '게시글' : dto.title}" />
<c:set var="menu" value="board" />
<%-- 쓰기는 로그인한 회원 중 차단되지 않은 회원만 --%>
<c:set var="canWrite" value="${not empty sessionScope.auth and not sessionScope.auth.blocked}" />
<!DOCTYPE html>
<html lang="ko">
<head>
<%@ include file="/WEB-INF/views/inc/user-head.jsp" %>
	<link rel="preconnect" href="https://fonts.googleapis.com">
	<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
	<link href="https://fonts.googleapis.com/css2?family=Noto+Sans+KR:wght@400;500&display=swap" rel="stylesheet">
	<link rel="stylesheet" href="${path}/resources/css/post/post.css?v=${ver}">
</head>
<body class="sub">

<%@ include file="/WEB-INF/views/inc/header.jsp" %>

<main class="sub-wrap">

	<c:choose>
		<%-- 없거나 숨긴 글 (F-27-01: 숨긴 글은 직접 주소로도 보이지 않음) --%>
		<c:when test="${empty dto}">
			<div class="card denied">
				<b>글을 볼 수 없어요.</b>
				삭제되었거나 숨겨진 글이에요.
				<div class="btns"><a href="${path}/post/list" class="btn line">목록으로</a></div>
			</div>
		</c:when>

		<c:otherwise>
			<%-- 수정과 삭제는 내 글에만 보인다. 실제 확인은 서버에서 다시 한다 --%>
			<c:set var="mine" value="${canWrite and sessionScope.auth.id eq dto.loginId}" />

			<!-- 게시글 상세 (F-27-01, F-27-03, F-27-04) -->
			<article class="card">
				<div class="post-head">
					<span class="badge info">${dto.typeName}</span>
					<h1><c:out value="${dto.title}" /></h1>
					<div class="meta">
						<c:out value="${dto.nickname}" /><c:if test="${dto.authorBlockedFlag eq 'Y'}"> <span class="badge danger author-blocked">차단된 회원</span></c:if> · ${dto.createdAt} 작성
						<c:if test="${not empty dto.updatedAt}"> · ${dto.updatedAt} 수정</c:if>
						· 조회 ${dto.viewCount} · 댓글 ${dto.commentCount}개
					</div>
				</div>
				<div class="post-body"><c:out value="${dto.content}" /></div>
				<div class="post-acts">
					<a href="${path}/post/list?type=${dto.boardType}" class="btn line sm">목록</a>
					<c:if test="${mine}">
						<div class="right">
							<a href="${path}/post/edit?postId=${dto.postId}" class="btn line sm">수정</a>
							<form method="post" action="${path}/post/delete" data-confirm="글을 삭제할까요? 삭제한 글은 목록과 상세 화면에서 보이지 않아요.">
								<input type="hidden" name="postId" value="${dto.postId}">
								<input type="hidden" name="type" value="${dto.boardType}">
								<button type="submit" class="btn line sm">삭제</button>
							</form>
						</div>
					</c:if>
				</div>
			</article>

			<!-- 댓글과 대댓글 (F-27-05) -->
			<section class="card comments" id="comments">
				<h2>댓글 ${dto.commentCount}</h2>

				<c:forEach items="${comments}" var="cmt">
					<c:choose>
						<%-- 지운 댓글은 답글이 남아 있을 때만 자리를 남긴다 --%>
						<c:when test="${cmt.deleted}">
							<div class="cmt ${cmt.depth eq 1 ? 'reply' : ''}">
								<div class="text deleted">삭제된 댓글이에요.</div>
							</div>
						</c:when>
						<c:otherwise>
							<c:set var="myCmt" value="${canWrite and sessionScope.auth.id eq cmt.loginId}" />
							<div class="cmt ${cmt.depth eq 1 ? 'reply' : ''}">
								<div class="who"><b><c:out value="${cmt.nickname}" /></b><c:if test="${cmt.authorBlockedFlag eq 'Y'}"> <span class="badge danger author-blocked">차단된 회원</span></c:if><span>${cmt.createdAt}<c:if test="${not empty cmt.updatedAt}"> · 수정됨</c:if></span></div>
								<div class="text"><c:out value="${cmt.content}" /></div>
								<div class="acts">
									<c:if test="${canWrite and cmt.depth eq 0}">
										<button type="button" data-toggle="reply-${cmt.commentId}" aria-expanded="false" aria-controls="reply-${cmt.commentId}">답글</button>
									</c:if>
									<c:if test="${myCmt}">
										<button type="button" data-toggle="edit-${cmt.commentId}" aria-expanded="false" aria-controls="edit-${cmt.commentId}">수정</button>
										<form method="post" action="${path}/post/comment/delete" data-confirm="댓글을 삭제할까요?">
											<input type="hidden" name="commentId" value="${cmt.commentId}">
											<input type="hidden" name="postId" value="${dto.postId}">
											<button type="submit">삭제</button>
										</form>
									</c:if>
								</div>

								<c:if test="${myCmt}">
									<form class="cmt-form cmt-inline hide" id="edit-${cmt.commentId}" method="post" action="${path}/post/comment/edit">
										<input type="hidden" name="commentId" value="${cmt.commentId}">
										<input type="hidden" name="postId" value="${dto.postId}">
										<textarea name="content" maxlength="1000" aria-label="댓글 수정" required><c:out value="${cmt.content}" /></textarea>
										<div class="cmt-form-btns">
											<button type="button" class="btn line sm" data-cancel>취소</button>
											<button type="submit" class="btn primary sm">저장</button>
										</div>
									</form>
								</c:if>
								<c:if test="${canWrite and cmt.depth eq 0}">
									<form class="cmt-form cmt-inline hide" id="reply-${cmt.commentId}" method="post" action="${path}/post/comment/write">
										<input type="hidden" name="postId" value="${dto.postId}">
										<input type="hidden" name="parentCommentId" value="${cmt.commentId}">
										<textarea name="content" maxlength="1000" placeholder="${fn:escapeXml(cmt.nickname)}님에게 답글 남기기" aria-label="답글 입력" required></textarea>
										<div class="cmt-form-btns">
											<button type="button" class="btn line sm" data-cancel>취소</button>
											<button type="submit" class="btn primary sm">답글 등록</button>
										</div>
									</form>
								</c:if>
							</div>
						</c:otherwise>
					</c:choose>
				</c:forEach>

				<c:if test="${empty comments}">
					<p class="empty">첫 댓글을 남겨 보세요.</p>
				</c:if>

				<%-- 댓글 쓰기: 회원만. 비회원은 로그인 안내, 차단 회원은 읽기만 --%>
				<c:choose>
					<c:when test="${canWrite}">
						<form class="cmt-form" method="post" action="${path}/post/comment/write">
							<input type="hidden" name="postId" value="${dto.postId}">
							<textarea name="content" maxlength="1000" placeholder="댓글을 입력하세요" required></textarea>
							<button type="submit" class="btn primary">등록</button>
						</form>
					</c:when>
					<c:when test="${empty sessionScope.auth}">
						<c:url var="loginBack" value="/auth/login"><c:param name="back" value="/post/view?postId=${dto.postId}" /></c:url>
						<div class="write-lock"><span>로그인하면 댓글을 쓸 수 있어요.</span><a href="${loginBack}" class="btn primary sm">로그인</a></div>
					</c:when>
					<c:otherwise>
						<div class="write-lock"><span>차단된 계정은 댓글을 쓸 수 없어요. 읽기는 할 수 있어요.</span></div>
					</c:otherwise>
				</c:choose>
			</section>
		</c:otherwise>
	</c:choose>

</main>

<script src="${path}/resources/js/post/post.js?v=${ver}"></script>
</body>
</html>
