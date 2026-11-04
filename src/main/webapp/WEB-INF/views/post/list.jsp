<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>커뮤니티 | 한끼주차</title>
    <link rel="icon" href="<c:url value='/resources/favicon.svg'/>">
    <link rel="stylesheet" href="<c:url value='/resources/css/common/layout.css'/>">
    <link rel="stylesheet" href="<c:url value='/resources/css/common/components.css'/>">
</head>
<body class="content-page">
    <%@ include file="/WEB-INF/views/inc/header.jsp" %>
    <main class="sub-wrap">
        <section class="page-head">
            <div>
                <span class="eyebrow">HANKKI COMMUNITY</span>
                <h2>커뮤니티</h2>
                <p>맛집과 주차장 정보를 이웃과 나눠보세요.</p>
            </div>
            <c:choose>
                <c:when test="${not empty pageContext.request.userPrincipal}"><a class="button button-primary" href="<c:url value='/community/write'/>">글쓰기 <span aria-hidden="true">＋</span></a></c:when>
                <c:otherwise><a class="button button-primary" href="<c:url value='/login'/>">로그인하고 글쓰기 <span aria-hidden="true">＋</span></a></c:otherwise>
            </c:choose>
        </section>

        <section class="board-card" aria-label="커뮤니티 게시글">
            <div class="board-toolbar">
                <div class="board-tabs" role="group" aria-label="게시글 종류">
                    <button class="board-tab is-active" type="button" data-board-filter="all">전체 <span><c:out value="${fn:length(posts)}"/></span></button>
                    <button class="board-tab" type="button" data-board-filter="question">질문</button>
                    <button class="board-tab" type="button" data-board-filter="share">정보 공유</button>
                </div>
                <label class="board-search"><span aria-hidden="true">⌕</span><input type="search" placeholder="게시글 검색" data-board-search><span class="visually-hidden">게시글 검색</span></label>
            </div>
            <div class="board-meta"><span>전체 <b><c:out value="${fn:length(posts)}"/></b>개의 게시글</span><span>최신순</span></div>
            <ul class="post-list" id="board-list">
                <c:forEach var="post" items="${posts}">
                    <c:url var="postDetailUrl" value="/community/post/${post.postId}"/>
                    <li class="post-row" data-board-type="${post.postType eq 'QUESTION' ? 'question' : 'share'}">
                        <c:choose>
                            <c:when test="${post.postType eq 'QUESTION'}"><span class="post-kind kind-question">질문</span></c:when>
                            <c:otherwise><span class="post-kind kind-share">정보 공유</span></c:otherwise>
                        </c:choose>
                        <div class="post-main">
                            <a class="post-title" href="<c:out value='${postDetailUrl}'/>"><c:out value="${post.title}"/></a>
                            <p class="post-excerpt"><c:out value="${post.content}"/></p>
                            <div class="post-meta"><span><c:out value="${post.nickname}"/></span><span><c:out value="${post.createdAt}"/></span><span>댓글 <c:out value="${post.commentCount}"/></span><span>조회 <c:out value="${post.viewCount}"/></span></div>
                        </div>
                        <span class="post-arrow" aria-hidden="true">›</span>
                    </li>
                </c:forEach>
            </ul>
            <p class="empty-board" <c:if test="${not empty posts}">hidden</c:if>>등록된 게시글이 없습니다.</p>
        </section>
        <p class="guest-note"><span aria-hidden="true">ⓘ</span> 비회원은 게시글을 읽을 수 있으며, 작성·댓글은 로그인 후 이용할 수 있습니다.</p>
    </main>
    <script src="<c:url value='/resources/js/post/board.js'/>"></script>
</body>
</html>
