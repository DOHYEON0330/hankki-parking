<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
    <title>글쓰기 | 커뮤니티 | 한끼주차</title>
    <link rel="icon" href="<c:url value='/resources/favicon.svg'/>">
    <link rel="stylesheet" href="<c:url value='/resources/css/common/layout.css'/>">
    <link rel="stylesheet" href="<c:url value='/resources/css/common/components.css'/>">
    <link rel="stylesheet" href="<c:url value='/resources/css/post/post.css'/>">
</head>
<body class="content-page">
    <%@ include file="/WEB-INF/views/inc/header.jsp" %>
    <main class="sub-wrap write-wrap">
        <a class="post-back-link" href="<c:url value='/community'/>">‹ 커뮤니티 목록</a>
        <section class="board-card write-card">
            <header class="write-heading"><span class="eyebrow">HANKKI COMMUNITY</span><h2>게시글 작성</h2><p>맛집과 주차장에 관한 질문이나 정보를 나눠보세요.</p></header>
            <c:if test="${not empty errorMessage}"><p class="write-error" role="alert"><c:out value="${errorMessage}"/></p></c:if>
            <form action="<c:url value='/community/write'/>" method="post">
                <jsp:include page="/WEB-INF/views/post/fragment/post-form.jsp"/>
                <div class="write-actions">
                    <a class="button button-secondary" href="<c:url value='/community'/>">취소</a>
                    <button class="button button-primary" type="submit">등록하기</button>
                </div>
            </form>
        </section>
    </main>
</body>
</html>
