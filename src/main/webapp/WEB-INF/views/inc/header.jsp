<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<header class="header">
    <h1><a class="logo" href="<c:url value='/'/>"><img class="logo-image" src="<c:url value='/resources/images/logo.png'/>" alt=""><span class="logo-text">한끼<b>주차</b></span></a></h1>
    <ul class="menu-list">
        <li class="menu-item"><a class="${activeMenu eq 'map' ? 'on' : ''}" href="<c:url value='/'/>">지도</a></li>
        <li class="menu-item"><a class="${activeMenu eq 'community' ? 'on' : ''}" href="<c:url value='/community'/>">커뮤니티</a></li>
        <li class="menu-item"><a class="${activeMenu eq 'suggestion' ? 'on' : ''}" href="<c:url value='/suggestion'/>">건의게시판</a></li>
        <li class="menu-item"><a class="${activeMenu eq 'guide' ? 'on' : ''}" href="<c:url value='/guide'/>">이용안내</a></li>
    </ul>
    <div class="user-menu header-auth">
        <c:choose>
            <c:when test="${not empty pageContext.request.userPrincipal}">
                <a class="business-shortcut" href="<c:url value='/mypage?tab=apply'/>">업체 신청</a>
                <c:set var="accountName" value="${pageContext.request.userPrincipal.name}"/>
                <details class="account-dropdown">
                    <summary class="account-trigger" aria-label="마이페이지 메뉴 열기">
                        <span class="account-avatar"><c:out value="${fn:substring(accountName, 0, 1)}"/></span>
                        <span class="account-login"><c:out value="${accountName}"/></span><span class="account-chevron" aria-hidden="true">⌄</span>
                    </summary>
                    <jsp:include page="/WEB-INF/views/member/fragment/mypage-menu.jsp"><jsp:param name="accountName" value="${accountName}"/></jsp:include>
                </details>
            </c:when>
            <c:otherwise>
                <a class="auth-link" href="<c:url value='/login'/>">로그인</a>
                <a class="auth-link auth-link--primary" href="<c:url value='/signup'/>">회원가입</a>
            </c:otherwise>
        </c:choose>
    </div>
</header>