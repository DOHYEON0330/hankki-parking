<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>건의게시판 | 한끼주차</title>
    <link rel="icon" href="<c:url value='/resources/favicon.svg'/>">
    <link rel="stylesheet" href="<c:url value='/resources/css/common/layout.css'/>">
    <link rel="stylesheet" href="<c:url value='/resources/css/common/components.css'/>">
</head>
<body class="content-page">
    <%@ include file="/WEB-INF/views/inc/header.jsp" %>
    <main class="sub-wrap">
        <section class="page-head">
            <div>
                <span class="eyebrow">YOUR VOICE MATTERS</span>
                <h2>건의게시판</h2>
                <p>서비스를 이용하며 느낀 점이나 개선 의견을 운영자에게 전달해 주세요.</p>
            </div>
            <c:choose>
                <c:when test="${not empty pageContext.request.userPrincipal}"><a class="button button-primary" href="<c:url value='/suggestion/write'/>">건의하기 <span aria-hidden="true">＋</span></a></c:when>
                <c:otherwise><a class="button button-primary" href="<c:url value='/login'/>">로그인하고 건의하기 <span aria-hidden="true">＋</span></a></c:otherwise>
            </c:choose>
        </section>
        <section class="notice-banner">
            <span class="notice-icon" aria-hidden="true">i</span>
            <div><strong>건의 내용은 운영자에게 전달됩니다.</strong><p>비공개로 작성한 건의는 작성자와 관리자만 내용을 확인할 수 있습니다.</p></div>
        </section>
        <section class="board-card" aria-label="건의 목록">
            <div class="board-toolbar">
                <div class="board-tabs" role="group" aria-label="답변 상태">
                    <button class="board-tab is-active" type="button" data-board-filter="all">전체 <span><c:out value="${fn:length(inquiries)}"/></span></button>
                    <button class="board-tab" type="button" data-board-filter="waiting">답변 대기</button>
                    <button class="board-tab" type="button" data-board-filter="answered">답변 완료</button>
                </div>
                <label class="board-search"><span aria-hidden="true">⌕</span><input type="search" placeholder="건의 제목 검색" data-board-search><span class="visually-hidden">건의 제목 검색</span></label>
            </div>
            <div class="board-meta"><span>전체 <b><c:out value="${fn:length(inquiries)}"/></b>개의 건의</span><span>최신순</span></div>
            <ul class="post-list suggestion-list" id="board-list">
                <c:forEach var="inquiry" items="${inquiries}">
                    <c:url var="inquiryDetailUrl" value="/suggestion/view/${inquiry.inquiryId}"/>
                    <c:set var="canOpenInquiry" value="${inquiry.publicFlag eq 'Y' or (not empty pageContext.request.userPrincipal and inquiry.ownerLoginId eq pageContext.request.userPrincipal.name)}"/>
                    <li class="post-row" data-board-type="${inquiry.answerStatus eq 'ANSWERED' ? 'answered' : 'waiting'}">
                        <c:choose>
                            <c:when test="${canOpenInquiry}">
                                <span class="post-kind kind-suggestion"><c:choose><c:when test="${inquiry.inquiryType eq 'SERVICE'}">서비스 건의</c:when><c:when test="${inquiry.inquiryType eq 'INFO'}">정보 수정 요청</c:when><c:when test="${inquiry.inquiryType eq 'ERROR'}">오류 신고</c:when><c:when test="${inquiry.inquiryType eq 'OTHER'}">기타</c:when><c:otherwise><c:out value="${inquiry.inquiryType}"/></c:otherwise></c:choose></span>
                                <div class="post-main">
                                    <a class="post-title" href="<c:out value='${inquiryDetailUrl}'/>"><c:out value="${inquiry.title}"/></a>
                                    <div class="post-meta">
                                        <span><c:out value="${inquiry.nickname}"/></span>
                                        <span><c:out value="${inquiry.createdAt}"/></span>
                                        <c:choose><c:when test="${inquiry.publicFlag eq 'Y'}"><span class="visibility public">공개</span></c:when><c:otherwise><span class="visibility private">비공개 🔒</span></c:otherwise></c:choose>
                                    </div>
                                </div>
                                <c:choose>
                                    <c:when test="${inquiry.answerStatus eq 'ANSWERED'}"><span class="answer-status answered">답변 완료</span></c:when>
                                    <c:otherwise><span class="answer-status waiting">답변 대기</span></c:otherwise>
                                </c:choose>
                                <a class="post-arrow" href="<c:out value='${inquiryDetailUrl}'/>" aria-label="건의 상세 보기">›</a>
                            </c:when>
                            <c:otherwise>
                                <div class="post-main private-inquiry-title">
                                    <span class="post-title locked-title"><c:out value="${inquiry.title}"/></span>
                                    <span class="private-inquiry-lock" aria-label="비공개 건의">비공개 · 🔒</span>
                                </div>
                                <c:choose>
                                    <c:when test="${inquiry.answerStatus eq 'ANSWERED'}"><span class="answer-status answered">답변 완료</span></c:when>
                                    <c:otherwise><span class="answer-status waiting">답변 대기</span></c:otherwise>
                                </c:choose>
                            </c:otherwise>
                        </c:choose>
                    </li>
                </c:forEach>
            </ul>
            <p class="empty-board" <c:if test="${not empty inquiries}">hidden</c:if>>등록된 건의가 없습니다.</p>
        </section>
        <p class="guest-note"><span aria-hidden="true">ⓘ</span> 비회원은 공개 건의를 읽을 수 있으며, 건의 작성과 비공개 글 확인은 로그인 후 이용할 수 있습니다.</p>
    </main>
    <script src="<c:url value='/resources/js/post/board.js'/>"></script>
</body>
</html>
