<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${post.title}"/> | 커뮤니티 | 한끼주차</title>
    <link rel="icon" href="<c:url value='/resources/favicon.svg'/>">
    <link rel="stylesheet" href="<c:url value='/resources/css/common/layout.css'/>">
    <link rel="stylesheet" href="<c:url value='/resources/css/common/components.css'/>">
</head>
<body class="content-page">
    <%@ include file="/WEB-INF/views/inc/header.jsp" %>
    <main class="sub-wrap post-detail-wrap">
        <a class="post-back-link" href="<c:url value='/community'/>">‹ 커뮤니티 목록</a>
        <article class="board-card post-detail-card">
            <c:if test="${not empty writeSuccess}"><p class="write-success"><c:out value="${writeSuccess}"/></p></c:if>
            <header class="post-detail-header">
                <span class="post-kind ${post.postType eq 'QUESTION' ? 'kind-question' : 'kind-share'}">
                    <c:choose><c:when test="${post.postType eq 'QUESTION'}">질문</c:when><c:otherwise>정보 공유</c:otherwise></c:choose>
                </span>
                <h1><c:out value="${post.title}"/></h1>
                <div class="post-detail-meta">
                    <span><c:out value="${post.nickname}"/></span>
                    <span><c:out value="${post.createdAt}"/></span>
                    <span>조회 <c:out value="${post.viewCount}"/></span>
                </div>
            </header>
            <div class="post-detail-content"><c:out value="${post.content}"/></div>
            <div class="post-detail-actions">
                <a class="button button-secondary" href="<c:url value='/community'/>">목록으로</a>
                <a class="button button-primary" href="<c:url value='/login'/>">로그인하고 댓글 쓰기</a>
            </div>
            <section class="post-detail-comments" aria-label="댓글 안내">
                <h2>댓글 <span><c:out value="${post.commentCount}"/></span></h2>
                <p>비회원은 게시글을 읽을 수 있어요. 댓글 작성은 로그인 후 이용할 수 있습니다.</p>
            </section>
        </article>
    </main>
</body>
</html>
