<%@ page pageEncoding="UTF-8" %>
<%-- 업체 신청 관리의 세 탭이 함께 쓰는 윗부분. 쓰기 전에 businessTab(wait · owner · history)을 지정.
     탭이 들어 있는 카드를 여기서 열고, 쓰는 화면이 닫는다 --%>
<div class="page-head">
	<div>
		<h1>업체 신청 관리</h1>
		<p>일반 회원의 업체 신청을 검토해 승인 · 반려하고, 업체 권한을 회수합니다. (F-03-02, F-03-03)</p>
	</div>
</div>

<div class="stats">
	<a class="stat alert" href="<c:url value='/admin/business/application/list'/>">
		<div class="label">승인 대기</div>
		<div class="value"><fmt:formatNumber value="${stats.pendingCount}"/><small>건</small></div>
		<c:if test="${stats.sameFacilityCount gt 0}"><div class="delta">같은 시설 신청 ${stats.sameFacilityCount}건 포함</div></c:if>
	</a>
	<a class="stat" href="<c:url value='/admin/business/manager/list?facilityType=RESTAURANT&status=active'/>"><div class="label">식당 업체</div><div class="value"><fmt:formatNumber value="${stats.restaurantCount}"/><small>개</small></div></a>
	<a class="stat" href="<c:url value='/admin/business/manager/list?facilityType=PARKING&status=active'/>"><div class="label">주차장 업체</div><div class="value"><fmt:formatNumber value="${stats.parkingCount}"/><small>개</small></div></a>
	<a class="stat" href="<c:url value='/admin/business/application/list?tab=done&period=month'/>"><div class="label">이번 달 반려 · 회수</div><div class="value">${stats.rejectedCount}<small>/ ${stats.revokedCount}건</small></div></a>
</div>

<div class="card">
<nav class="sa-tabs tabs" aria-label="업체 신청 관리 분류">
	<a class="${businessTab eq 'wait' ? 'is-active' : ''}" href="<c:url value='/admin/business/application/list'/>">신청 대기 <span class="count"><fmt:formatNumber value="${stats.pendingCount}"/></span></a>
	<a class="${businessTab eq 'owner' ? 'is-active' : ''}" href="<c:url value='/admin/business/manager/list'/>">업체 계정 목록 <span class="count"><fmt:formatNumber value="${stats.managerCount}"/></span></a>
	<a class="${businessTab eq 'history' ? 'is-active' : ''}" href="<c:url value='/admin/business/application/list?tab=done'/>">처리 완료</a>
</nav>
