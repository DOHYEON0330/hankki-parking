<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>로그인 | 한끼주차</title>
    <link rel="icon" href="<c:url value='/resources/favicon.svg'/>">
    <link rel="stylesheet" href="<c:url value='/resources/css/member/join.css'/>">
</head>
<body class="account-page login-page">
    <main class="login-wrap">
        <section class="login-card" aria-labelledby="login-title">
            <h1 id="login-title">로그인</h1>
            <p class="login-intro">맛집과 주차 정보를 함께 확인해요.</p>
            <c:if test="${loginError}">
                <div class="signup-error" role="alert">아이디 또는 비밀번호를 확인해 주세요.</div>
            </c:if>
            <c:if test="${registered}">
                <div class="login-message" role="status">회원가입이 완료됐어요. 로그인해 주세요.</div>
            </c:if>
            <c:if test="${loggedOut}">
                <div class="login-message" role="status">로그아웃했어요.</div>
            </c:if>

            <form class="login-form" action="<c:url value='/login'/>" method="post">
                <label for="username">아이디</label>
                <input id="username" name="username" type="text" autocomplete="username" required autofocus>
                <label for="password">비밀번호</label>
                <input id="password" name="password" type="password" autocomplete="current-password" required>
                <button class="signup-submit" type="submit">로그인</button>
            </form>
            <nav class="login-links" aria-label="계정 메뉴">
                <a href="<c:url value='/signup'/>">회원가입</a>
                <a href="<c:url value='/'/>">로그인 없이 둘러보기</a>
            </nav>
            <div class="demo-account-hint">시연 계정 · 아이디 demo01 / 비밀번호 password</div>
        </section>
    </main>
</body>
</html>
