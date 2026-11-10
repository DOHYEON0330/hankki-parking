<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<div class="side-menu">
		<div class="profile">
			<div class="thumb">
				<%-- 음식점: 대표 사진이 없으면 이름 첫 글자 (시안 food/*.do) --%>
				<c:if test="${fdto.facilityType eq 'RESTAURANT'}">
					<c:choose>
						<c:when test="${not empty fdto.filePath}"><img src="${pageContext.request.contextPath}${fn:escapeXml(fdto.filePath)}" alt=""></c:when>
						<c:otherwise><span class="thumb-initial"><c:out value="${fdto.initial}" /></span></c:otherwise>
					</c:choose>
				</c:if>
			</div>
			<div class="facility-name"><c:out value="${fdto.facilityName}" /></div>
			<div class="facility-address"><c:out value="${fdto.address}" /></div>
			<c:if test="${fdto.facilityType eq 'RESTAURANT'}">
				<div class="side-role"><span class="badge food">승인된 식당 업체</span></div>
			</c:if>
			<div class="menu">
				<ul class="menu-list">
					<c:if test="${fdto.facilityType eq 'PARKING'}">
						<li class="menu-item">
			                <a href="<c:url value='/business/parking/dashboard'/>"><img class="menu-icon" src=""><i>⌂</i>내 시설 홈</a>
			    		</li>
						<li class="menu-item">
							<a href="<c:url value='/business/parking/info'/>"><img class="menu-icon" src=""><i>✎</i>기본정보 관리</a>
						</li>
						<li class="menu-item">
							<a href="<c:url value='/business/parking/drawing/list'/>"><img class="menu-icon" src=""><i>▦</i>도면 편집</a>
						</li>
						<li class="menu-item">
							<a href="<c:url value='/business/parking/status'/>"><img class="menu-icon" src=""><i>◉</i>주차 현황</a>
						</li>
						<li class="menu-item">
							<a href="<c:url value='/business/parking/chat/room?seq=${fdto.facilityId}'/>"><img class="menu-icon" src=""><i>💬</i>그룹톡 관리</a>
						</li>
						<li class="menu-item">
							<a href="<c:url value='/business/parking/inquiry/list'/>"><img class="menu-icon" src=""><i>✉</i>건의</a>
						</li>
					</c:if>
					<c:if test="${fdto.facilityType eq 'RESTAURANT'}">
						<li class="menu-item">
			                <a href="<c:url value='/business/restaurant/dashboard'/>" class="${bizMenu eq 'dashboard' ? 'on' : ''}"><img class="menu-icon" src=""><i>⌂</i>내 식당 홈</a>
			    		</li>
						<li class="menu-item">
							<a href="<c:url value='/business/restaurant/info'/>" class="${bizMenu eq 'info' ? 'on' : ''}"><img class="menu-icon" src=""><i>✎</i>식당 정보 관리</a>
						</li>
						<li class="menu-item">
							<a href="<c:url value='/business/restaurant/menus'/>" class="${bizMenu eq 'menus' ? 'on' : ''}"><img class="menu-icon" src=""><i>☰</i>메뉴 관리</a>
						</li>
						<li class="menu-item">
							<a href="<c:url value='/business/restaurant/photos'/>" class="${bizMenu eq 'photos' ? 'on' : ''}"><img class="menu-icon" src=""><i>▣</i>사진 관리</a>
						</li>
						<li class="menu-item">
							<a href="<c:url value='/business/restaurant/news/list'/>" class="${bizMenu eq 'news' ? 'on' : ''}"><img class="menu-icon" src=""><i>✦</i>소식 관리</a>
						</li>
						<li class="menu-item">
							<a href="<c:url value='/business/restaurant/reviews'/>" class="${bizMenu eq 'reviews' ? 'on' : ''}"><img class="menu-icon" src=""><i>★</i>리뷰 · 요청</a>
						</li>
						<li class="menu-item">
							<a href="<c:url value='/business/restaurant/chat'/>" class="${bizMenu eq 'chat' ? 'on' : ''}"><img class="menu-icon" src=""><i>💬</i>식당 그룹톡</a>
						</li>
						<li class="menu-item">
							<a href="<c:url value='/business/restaurant/inquiry/list'/>" class="${bizMenu eq 'inquiry' ? 'on' : ''}"><img class="menu-icon" src=""><i>✉</i>건의</a>
						</li>
					</c:if>
				</ul>
			</div>
			<c:if test="${fdto.facilityType eq 'RESTAURANT'}">
				<div class="side-foot">
					<p class="side-note">한 계정은 한 업체에만 연결돼요. 담당 식당의 정보만 바꿀 수 있어요.</p>
					<a href="${pageContext.request.contextPath}/map?place=R-${fdto.facilityId}" class="side-back">← 이용자 화면으로</a>
				</div>
			</c:if>
		</div>
	</div>
