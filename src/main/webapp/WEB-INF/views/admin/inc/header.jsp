<%@ page pageEncoding="UTF-8" %>
<header class="sa-header topbar">
<div class="crumb"><button type="button" class="sa-menu-toggle" data-menu-toggle aria-controls="service-admin-sidebar" aria-expanded="false" aria-label="관리자 메뉴 열기">☰</button>관리자 › <c:choose><c:when test="${activeMenu eq 'dashboard'}">HOME</c:when><c:when test="${activeMenu eq 'points' or activeMenu eq 'point-settings'}">포인트</c:when><c:otherwise>콘텐츠</c:otherwise></c:choose> › <b><c:out value="${pageTitle}"/></b>
</div>
<div class="user"><c:choose><c:when test="${preview}"><span class="btn sm" aria-disabled="true">서비스 화면 보기</span><span class="badge info">화면 미리보기</span><span>화면 검증</span></c:when><c:otherwise><a href="<c:url value='/index'/>" class="btn sm">서비스 화면 보기</a><span>서비스 관리자 <b><c:out value="${adminMemberId}"/></b></span></c:otherwise></c:choose><span class="avatar">A</span>
</div>
</header>
