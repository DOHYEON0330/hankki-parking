<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>회원가입 | 한끼주차</title>
    <link rel="icon" href="<c:url value='/resources/favicon.svg'/>">
    <link rel="stylesheet" href="<c:url value='/resources/css/member/join.css'/>">
</head>
<body class="account-page signup-page">
    <main class="signup-wrap">
        <section class="signup-card" aria-labelledby="signup-title">
            <h1 id="signup-title">회원가입</h1>
            <p class="signup-intro">별표(<b>*</b>)는 꼭 입력해야 해요. 프로필 사진은 선택이에요.</p>
            <c:if test="${not empty errorMessage}">
                <div class="signup-error" role="alert"><c:out value="${errorMessage}"/></div>
            </c:if>

            <form id="signup-form" class="signup-form" action="<c:url value='/signup'/>" method="post" enctype="multipart/form-data"
                  data-check-url="<c:url value='/signup/check-id'/>">
                <label for="loginId">아이디 <b>*</b></label>
                <div class="signup-id-row">
                    <input id="loginId" name="loginId" type="text" value="<c:out value='${signupForm.loginId}'/>"
                           minlength="4" maxlength="20" pattern="[A-Za-z0-9_]{4,20}" autocomplete="username" required>
                    <button id="check-login-id" class="outline-button" type="button">중복 확인</button>
                </div>
                <small id="login-id-help" class="field-help" aria-live="polite">가입한 뒤에는 아이디를 바꿀 수 없어요.</small>

                <div class="signup-field-grid">
                    <div class="signup-field"><label for="password">비밀번호 <b>*</b></label>
                        <input id="password" name="password" type="password" minlength="8" maxlength="72" autocomplete="new-password" required></div>
                    <div class="signup-field"><label for="passwordConfirm">비밀번호 확인 <b>*</b></label>
                        <input id="passwordConfirm" name="passwordConfirm" type="password" minlength="8" maxlength="72" autocomplete="new-password" required></div>
                    <div class="signup-field"><label for="nickname">닉네임 <b>*</b></label>
                        <input id="nickname" name="nickname" type="text" value="<c:out value='${signupForm.nickname}'/>" minlength="2" maxlength="20" required></div>
                    <div class="signup-field"><label for="memberName">이름 <b>*</b></label>
                        <input id="memberName" name="memberName" type="text" value="<c:out value='${signupForm.memberName}'/>" maxlength="50" autocomplete="name" required></div>
                    <div class="signup-field"><label for="email">이메일 <b>*</b></label>
                        <input id="email" name="email" type="email" value="<c:out value='${signupForm.email}'/>" maxlength="254" autocomplete="email" required></div>
                    <div class="signup-field"><label for="phone">전화번호 <b>*</b></label>
                        <input id="phone" name="phone" type="tel" value="<c:out value='${signupForm.phone}'/>" maxlength="30" autocomplete="tel" placeholder="010-0000-0000" required></div>
                </div>

                <div class="profile-upload">
                    <label for="profileImage">프로필 사진 <span>선택</span></label>
                    <div class="profile-upload-row">
                        <div id="profile-preview" class="profile-preview" aria-hidden="true">+</div>
                        <div class="profile-file-info">
                            <label class="outline-button file-pick-button" for="profileImage">파일 선택</label>
                            <span id="profile-file-name">선택된 파일 없음</span>
                            <small>JPG 또는 PNG, 2MB 이하 · 사진이 없으면 이니셜을 사용해요.</small>
                        </div>
                    </div>
                    <input id="profileImage" class="visually-hidden-file" name="profileImage" type="file" accept="image/jpeg,image/png">
                </div>

                <label class="signup-terms"><input type="checkbox" name="termsAccepted" value="Y" <c:if test="${signupForm.termsAccepted eq 'Y'}">checked</c:if> required>
                    <span>이용약관 및 개인정보 처리 안내에 동의합니다. <b>*</b></span></label>
                <button class="signup-submit" type="submit">가입하기</button>
            </form>
            <p class="signup-login-prompt">이미 계정이 있나요? <a href="<c:url value='/login'/>">로그인</a></p>
        </section>
    </main>
    <script src="<c:url value='/resources/js/member/join.js'/>"></script>
</body>
</html>
