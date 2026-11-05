<%@ page pageEncoding="UTF-8" %>
<aside class="sa-sidebar sidebar" id="service-admin-sidebar" aria-label="서비스 관리자 메뉴">
<a href="<c:url value='/admin/dashboard'/>" class="logo"><img src="<c:url value='/resources/images/admin/logo-mark.svg?v=8d335d2647d6'/>" alt="" class="mark"><span>한끼<b class="logo-accent">주차</b><small>서비스 관리자</small></span></a>
<div class="group">
<div class="group-title">HOME</div><a href="<c:url value='/admin/dashboard'/>" class="${activeMenu eq 'dashboard' ? 'active' : ''}" <c:if test="${activeMenu eq 'dashboard'}">aria-current="page"</c:if>>서비스 관리자 홈</a>
</div>
<div class="group">
<div class="group-title">회원 · 업체</div><a href="<c:url value='/admin/member/list'/>" class="${activeMenu eq 'member' ? 'active' : ''}" <c:if test="${activeMenu eq 'member'}">aria-current="page"</c:if>>회원 관리</a><a href="<c:url value='/admin/business/application/list'/>" class="${activeMenu eq 'business' ? 'active' : ''}" <c:if test="${activeMenu eq 'business'}">aria-current="page"</c:if>>업체 신청 관리</a>
</div>
<div class="group">
<div class="group-title">시설 · 데이터</div><a href="<c:url value='/admin/facility/list'/>" class="${activeMenu eq 'facility' ? 'active' : ''}" <c:if test="${activeMenu eq 'facility'}">aria-current="page"</c:if>>시설 관리</a><a href="<c:url value='/admin/data/list'/>" class="${activeMenu eq 'data' ? 'active' : ''}" <c:if test="${activeMenu eq 'data'}">aria-current="page"</c:if>>데이터 수집</a>
</div>
<div class="group">
<div class="group-title">콘텐츠</div><a href="<c:url value='/admin/reviews'/>" class="${activeMenu eq 'reviews' or activeMenu eq 'community' ? 'active' : ''}" <c:if test="${activeMenu eq 'reviews' or activeMenu eq 'community'}">aria-current="page"</c:if>>콘텐츠 관리</a><a href="<c:url value='/admin/suggestions'/>" class="${activeMenu eq 'suggestions' ? 'active' : ''}" <c:if test="${activeMenu eq 'suggestions'}">aria-current="page"</c:if>>건의 관리</a><a href="<c:url value='/admin/notices'/>" class="${activeMenu eq 'notices' ? 'active' : ''}" <c:if test="${activeMenu eq 'notices'}">aria-current="page"</c:if>>공지사항 관리</a>
</div>
<div class="group">
<div class="group-title">포인트</div><a href="<c:url value='/admin/points/settings'/>" class="${activeMenu eq 'point-settings' ? 'active' : ''}" <c:if test="${activeMenu eq 'point-settings'}">aria-current="page"</c:if>>포인트 설정</a><a href="<c:url value='/admin/points'/>" class="${activeMenu eq 'points' ? 'active' : ''}" <c:if test="${activeMenu eq 'points'}">aria-current="page"</c:if>>포인트 관리</a>
</div>
</aside><button type="button" class="sa-sidebar-backdrop" data-menu-close aria-label="관리자 메뉴 닫기" hidden></button>
