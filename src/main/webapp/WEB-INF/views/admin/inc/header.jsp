<%@ page pageEncoding="UTF-8" %>
<header class="sa-header topbar">
<div class="crumb"><button type="button" class="sa-menu-toggle" data-menu-toggle aria-controls="service-admin-sidebar" aria-expanded="false" aria-label="관리자 메뉴 열기">☰</button>관리자 › <c:choose><c:when test="${activeMenu eq 'dashboard'}">HOME</c:when><c:when test="${activeMenu eq 'points' or activeMenu eq 'point-settings'}">포인트</c:when><c:otherwise>콘텐츠</c:otherwise></c:choose> › <b><c:out value="${pageTitle}"/></b>
</div>
<div class="user"><c:choose><c:when test="${preview}"><span class="btn sm" aria-disabled="true">서비스 화면 보기</span><span class="badge info">화면 미리보기</span><span>화면 검증</span></c:when><c:otherwise><a href="<c:url value='/index'/>" class="btn sm">서비스 화면 보기</a><span>서비스 관리자 <b><c:out value="${adminMemberId}"/></b></span></c:otherwise></c:choose><span class="avatar">A</span>
<%-- Connect the team's confirmed shared logout handler here. No URL or authentication fallback is inferred. --%>
<button class="btn sm" id="admin-logout" type="button" disabled aria-label="로그아웃" aria-describedby="admin-logout-status" title="공통 로그아웃 계약이 미확정되어 현재 사용할 수 없습니다.">로그아웃 <span id="admin-logout-status">· 연동 대기</span></button>
</div>
</header>
