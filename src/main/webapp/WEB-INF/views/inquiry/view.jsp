<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${inquiry.title}"/> | 건의게시판 | 한끼주차</title>
    <link rel="icon" href="<c:url value='/resources/favicon.svg'/>">
    <link rel="stylesheet" href="<c:url value='/resources/css/common/layout.css'/>">
    <link rel="stylesheet" href="<c:url value='/resources/css/common/components.css'/>">
    <link rel="stylesheet" href="<c:url value='/resources/css/inquiry/inquiry.css'/>">
</head>
<body class="content-page">
    <%@ include file="/WEB-INF/views/inc/header.jsp" %>
    <main class="sub-wrap post-detail-wrap">
        <a class="post-back-link" href="<c:url value='/suggestion'/>">‹ 건의게시판 목록</a>
        <article class="board-card post-detail-card">
            <c:if test="${not empty writeSuccess}"><p class="write-success"><c:out value="${writeSuccess}"/></p></c:if>
            <header class="post-detail-header inquiry-detail-header">
                <c:choose><c:when test="${inquiry.publicFlag eq 'Y'}"><span class="visibility public">공개</span></c:when><c:otherwise><span class="visibility private">비공개 🔒</span></c:otherwise></c:choose>
                <h1><c:out value="${inquiry.title}"/></h1>
                <div class="post-detail-meta"><span><c:out value="${inquiry.nickname}"/></span><span><c:out value="${inquiry.createdAt}"/> 작성</span></div>
            </header>
            <div class="post-detail-content"><c:out value="${inquiry.content}"/></div>
            <c:choose>
                <c:when test="${not empty inquiry.officialReply}">
                    <jsp:include page="/WEB-INF/views/inquiry/fragment/official-reply.jsp" />
                </c:when>
                <c:otherwise>
                    <p class="inquiry-pending-note" role="status">아직 답변이 없어요. 관리자가 확인하면 답변이 달려요.</p>
                </c:otherwise>
            </c:choose>
            <div class="post-detail-actions inquiry-detail-actions">
                <a class="button button-secondary" href="<c:url value='/suggestion'/>">목록</a>
            </div>
        </article>
    </main>
</body>
</html>
