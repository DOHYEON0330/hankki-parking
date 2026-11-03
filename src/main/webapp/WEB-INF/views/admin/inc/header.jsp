<%@ page pageEncoding="UTF-8" %>
<header class="sa-header topbar">
<div class="crumb"><button type="button" class="sa-menu-toggle" data-menu-toggle aria-controls="service-admin-sidebar" aria-expanded="false" aria-label="관리자 메뉴 열기">☰</button>관리자 › <c:choose><c:when test="${activeMenu eq 'dashboard'}">HOME</c:when><c:when test="${activeMenu eq 'points' or activeMenu eq 'point-settings'}">포인트</c:when><c:otherwise>콘텐츠</c:otherwise></c:choose> › <b><c:out value="${pageTitle}"/></b>
</div>
<div class="user">
<c:if test="${preview}"><span class="badge info">화면 미리보기</span></c:if>
<div class="sa-account" id="admin-account">
<button class="sa-account-trigger" id="admin-account-toggle" type="button" aria-label="관리자 계정 메뉴" aria-expanded="false" aria-controls="admin-account-panel"><span class="sa-account-avatar" aria-hidden="true">관</span><span>관리자</span><span class="sa-account-caret" aria-hidden="true"></span></button>
<div class="sa-account-panel" id="admin-account-panel" role="region" aria-label="관리자 계정" hidden>
<div class="sa-account-head"><span class="sa-account-avatar" aria-hidden="true">관</span><div><b>관리자</b><span>서비스 관리자</span></div></div>
<%-- Account destinations belong to the member module; connect only confirmed routes. --%>
<button class="sa-account-item" type="button" disabled title="회원 담당자 기능 연동 대기">내 정보</button>
<button class="sa-account-item" type="button" disabled title="회원 담당자 기능 연동 대기">내 활동</button>
<button class="sa-account-item" type="button" disabled title="회원 포인트 화면 연동 대기">내 포인트</button>
<button class="sa-account-item" type="button" disabled title="업체 신청 화면 연동 대기">업체 신청</button>
<button class="sa-account-item" type="button" disabled title="회원탈퇴 화면 연동 대기">회원탈퇴</button>
<%-- Reuse the team's shared logout handler after its contract is confirmed. --%>
<button class="sa-account-item sa-account-logout" id="admin-logout" type="button" disabled aria-label="로그아웃" aria-describedby="admin-logout-status" title="공통 로그아웃 계약이 미확정되어 현재 사용할 수 없습니다."><span>로그아웃</span><small id="admin-logout-status">연동 대기</small></button>
</div>
</div>
<c:choose><c:when test="${preview}"><span class="btn sm" aria-disabled="true">서비스 화면 보기</span></c:when><c:otherwise><a href="<c:url value='/index'/>" class="btn sm">서비스 화면 보기</a></c:otherwise></c:choose>
</div>
</header>
