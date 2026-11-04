<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<nav class="account-popover" aria-label="마이페이지 바로가기">
    <div class="account-popover-profile">
        <span class="account-avatar"><c:out value="${fn:substring(param.accountName, 0, 1)}"/></span>
        <span><b><c:out value="${param.accountName}"/></b><small>일반 회원</small></span>
    </div>
    <a href="<c:url value='/mypage?tab=info'/>">내 정보</a>
    <a href="<c:url value='/mypage?tab=activity'/>">내 활동</a>
    <a href="<c:url value='/mypage?tab=point'/>">내 포인트</a>
    <a href="<c:url value='/mypage?tab=apply'/>">업체 신청</a>
    <a href="<c:url value='/mypage?tab=withdraw'/>">회원탈퇴</a>
    <form class="account-logout" action="<c:url value='/logout'/>" method="post"><button type="submit">로그아웃</button></form>
</nav>