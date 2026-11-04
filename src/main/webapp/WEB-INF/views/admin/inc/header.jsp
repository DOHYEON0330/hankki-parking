<%@ page pageEncoding="UTF-8" %>
<header class="sa-header topbar">
<div class="crumb"><button type="button" class="sa-menu-toggle" data-menu-toggle aria-controls="service-admin-sidebar" aria-expanded="false" aria-label="관리자 메뉴 열기">☰</button>관리자 › <c:choose><c:when test="${activeMenu eq 'dashboard'}">HOME</c:when><c:when test="${activeMenu eq 'points' or activeMenu eq 'point-settings'}">포인트</c:when><c:when test="${activeMenu eq 'member' or activeMenu eq 'business'}">회원 · 업체</c:when><c:when test="${activeMenu eq 'facility' or activeMenu eq 'data'}">시설 · 데이터</c:when><c:otherwise>콘텐츠</c:otherwise></c:choose> › <b><c:out value="${pageTitle}"/></b>
</div>
<div class="user">
<c:if test="${preview}"><span class="badge info">화면 미리보기</span></c:if>
<div class="sa-account" id="admin-account">
<button class="sa-account-trigger" id="admin-account-toggle" type="button" aria-label="관리자 계정 메뉴" aria-expanded="false" aria-controls="admin-account-panel"><span class="sa-account-avatar" aria-hidden="true">관</span><span>관리자</span><span class="sa-account-caret" aria-hidden="true"></span></button>
<div class="sa-account-panel" id="admin-account-panel" role="region" aria-label="관리자 계정" hidden>
<div class="sa-account-head"><span class="sa-account-avatar" aria-hidden="true">관</span><div><b>관리자</b><span>서비스 관리자</span></div></div>
<%-- 공통 로그아웃(POST /auth/logout, 토큰 없음)을 그대로 사용한다. 8096 미리보기에는 실제 세션이 없어 비활성으로 둔다. --%>
<c:choose><c:when test="${preview}"><button class="sa-account-item sa-account-logout" id="admin-logout" type="button" disabled aria-label="로그아웃" aria-describedby="admin-logout-status" title="화면 미리보기에서는 로그아웃할 수 없습니다."><span>로그아웃</span><small id="admin-logout-status">미리보기</small></button></c:when><c:otherwise><form method="post" action="<c:url value='/auth/logout'/>"><button class="sa-account-item sa-account-logout" id="admin-logout" type="submit"><span>로그아웃</span></button></form></c:otherwise></c:choose>
</div>
</div>
<c:choose><c:when test="${preview}"><span class="btn sm" aria-disabled="true">서비스 화면 보기</span></c:when><c:otherwise><a href="<c:url value='/map'/>" class="btn sm">서비스 화면 보기</a></c:otherwise></c:choose>
</div>
</header>
