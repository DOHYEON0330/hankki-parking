<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="공지사항" />
<c:set var="menu" value="notice" />
<!DOCTYPE html>
<html lang="ko">
<head>
<%@ include file="/WEB-INF/views/inc/user-head.jsp" %>
    <link rel="stylesheet" href="${path}/resources/css/notice/notice.css?v=${ver}">
</head>
<body class="sub notice-page">
<%@ include file="/WEB-INF/views/inc/header.jsp" %>
<main class="notice-wrap">
    <div class="notice-page-head">
        <h1>공지사항</h1>
        <p>한끼주차 운영팀이 알려 드리는 소식이에요.</p>
    </div>
    <section class="notice-card" aria-label="공지사항 목록">
        <c:choose>
            <c:when test="${empty notices}">
                <p class="notice-empty">등록된 공지사항이 없어요.</p>
            </c:when>
            <c:otherwise>
                <ol class="notice-list">
                    <c:forEach items="${notices}" var="notice">
                        <li>
                            <a href="${path}/notice/view/${notice.noticeId}">
                                <span class="notice-number"><c:out value="${notice.noticeId}" /></span>
                                <span class="notice-main">
                                    <span class="notice-title"><span class="notice-badge">공지</span><c:out value="${notice.title}" /></span>
                                    <span class="notice-meta">한끼주차 운영팀 · <fmt:formatDate value="${notice.updatedAt ne null ? notice.updatedAt : notice.createdAt}" pattern="yyyy-MM-dd"/><c:if test="${notice.updatedAt ne null}"> · 수정됨</c:if></span>
                                </span>
                            </a>
                        </li>
                    </c:forEach>
                </ol>
                <c:if test="${totalPages gt 1}">
                    <nav class="notice-pager" aria-label="공지사항 페이지">
                        <c:if test="${page gt 1}"><a href="${path}/notice/list?page=${page - 1}" aria-label="이전 페이지">‹</a></c:if>
                        <c:forEach begin="1" end="${totalPages}" var="n">
                            <c:choose><c:when test="${n eq page}"><span aria-current="page">${n}</span></c:when><c:otherwise><a href="${path}/notice/list?page=${n}">${n}</a></c:otherwise></c:choose>
                        </c:forEach>
                        <c:if test="${page lt totalPages}"><a href="${path}/notice/list?page=${page + 1}" aria-label="다음 페이지">›</a></c:if>
                    </nav>
                </c:if>
            </c:otherwise>
        </c:choose>
    </section>
</main>
</body>
</html>
