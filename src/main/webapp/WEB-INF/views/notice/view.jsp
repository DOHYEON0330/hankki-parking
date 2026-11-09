<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="${empty notice ? '공지사항' : notice.title}" />
<c:set var="menu" value="notice" />
<!DOCTYPE html>
<html lang="ko">
<head>
<%@ include file="/WEB-INF/views/inc/user-head.jsp" %>
    <link rel="stylesheet" href="${path}/resources/css/notice/notice.css?v=${ver}">
</head>
<body class="sub notice-page">
<%@ include file="/WEB-INF/views/inc/header.jsp" %>
<main class="notice-wrap notice-detail-wrap">
    <c:choose>
        <c:when test="${empty notice}">
            <section class="notice-card notice-missing"><b>공지사항을 찾을 수 없어요.</b><a class="btn line sm" href="${path}/notice/list">목록</a></section>
        </c:when>
        <c:otherwise>
            <article class="notice-card notice-detail">
                <header class="notice-detail-head">
                    <span class="notice-badge">공지</span>
                    <h1><c:out value="${notice.title}" /></h1>
                    <p>한끼주차 운영팀 · <fmt:formatDate value="${notice.updatedAt ne null ? notice.updatedAt : notice.createdAt}" pattern="yyyy-MM-dd"/> 등록</p>
                </header>
                <div class="notice-content"><c:out value="${notice.content}" /></div>
                <div class="notice-detail-actions"><a class="btn line sm" href="${path}/notice/list">목록</a></div>
            </article>
            <nav class="notice-adjacent" aria-label="다른 공지사항">
                <div><span>다음 글</span><c:choose><c:when test="${not empty newer}"><a href="${path}/notice/view/${newer.noticeId}"><c:out value="${newer.title}" /></a><time><fmt:formatDate value="${newer.createdAt}" pattern="yyyy-MM-dd"/></time></c:when><c:otherwise><span class="notice-muted">다음 공지가 없어요.</span></c:otherwise></c:choose></div>
                <div><span>이전 글</span><c:choose><c:when test="${not empty older}"><a href="${path}/notice/view/${older.noticeId}"><c:out value="${older.title}" /></a><time><fmt:formatDate value="${older.createdAt}" pattern="yyyy-MM-dd"/></time></c:when><c:otherwise><span class="notice-muted">이전 공지가 없어요.</span></c:otherwise></c:choose></div>
            </nav>
        </c:otherwise>
    </c:choose>
</main>
</body>
</html>
