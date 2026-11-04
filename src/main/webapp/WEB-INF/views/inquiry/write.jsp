<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
    <title>건의 작성 | 한끼주차</title>
    <link rel="icon" href="<c:url value='/resources/favicon.svg'/>">
    <link rel="stylesheet" href="<c:url value='/resources/css/common/layout.css'/>">
    <link rel="stylesheet" href="<c:url value='/resources/css/common/components.css'/>">
    <link rel="stylesheet" href="<c:url value='/resources/css/inquiry/inquiry.css'/>">
</head>
<body class="content-page">
    <%@ include file="/WEB-INF/views/inc/header.jsp" %>
    <main class="sub-wrap write-wrap">
        <a class="post-back-link" href="<c:url value='/suggestion'/>">‹ 건의게시판 목록</a>
        <section class="board-card write-card">
            <header class="write-heading"><span class="eyebrow">YOUR VOICE MATTERS</span><h2>건의 작성</h2><p>서비스 개선 의견을 운영자에게 전달해 주세요.</p></header>
            <div class="notice-banner"><span class="notice-icon" aria-hidden="true">i</span><div><strong>비공개 건의는 작성자와 관리자만 볼 수 있어요.</strong><p>공개 여부를 선택해 주세요. 로그인한 회원 계정으로 저장됩니다.</p></div></div>
            <c:if test="${not empty errorMessage}"><p class="write-error" role="alert"><c:out value="${errorMessage}"/></p></c:if>
            <form action="<c:url value='/suggestion/write'/>" method="post">
                <jsp:include page="/WEB-INF/views/inquiry/fragment/inquiry-form.jsp"/>
                <div class="write-actions">
                    <a class="button button-secondary" href="<c:url value='/suggestion'/>">취소</a>
                    <button class="button button-primary" type="submit">건의 등록</button>
                </div>
            </form>
        </section>
    </main>
</body>
</html>
