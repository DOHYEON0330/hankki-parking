<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<script src="https://code.jquery.com/jquery-4.0.0.js"></script>
<div class="side-menu">
		<div class="profile">
			<div class="thumb">
			</div>
			<div class="facility-name">${fdto.facilityName}</div>
			<div class="facility-address">${fdto.address}</div>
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
							<a href="<c:url value='/business/parking/drawing'/>"><img class="menu-icon" src=""><i>▦</i>도면 편집</a>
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
			                <a href="<c:url value='/business/restaurant/dashboard'/>"><img class="menu-icon" src=""><i>⌂</i>내 시설 홈</a>
			    		</li>
						<li class="menu-item">
							<a href="<c:url value='/business/restaurant/info'/>"><img class="menu-icon" src=""><i>✎</i>기본정보 관리</a>
						</li>
						<li class="menu-item">
							<a href="<c:url value='/business/restaurant/menus'/>"><img class="menu-icon" src=""><i>☰</i>메뉴 관리</a>
						</li>
						<li class="menu-item">
							<a href="<c:url value='/business/restaurant/photos'/>"><img class="menu-icon" src=""><i>▣</i>사진 관리</a>
						</li>
						<li class="menu-item">
							<a href="<c:url value='/business/restaurant/news/list'/>"><img class="menu-icon" src=""><i>✦</i>소식 관리</a>
						</li>
						<li class="menu-item">
							<a href="<c:url value='/business/restaurant/reviews'/>"><img class="menu-icon" src=""><i>★</i>리뷰 · 요청</a>
						</li>
						<li class="menu-item">
							<a href="<c:url value='/business/restaurant/chat/room?seq=${fdto.facilityId}'/>"><img class="menu-icon" src=""><i>💬</i>그룹톡 관리</a>
						</li>
						<li class="menu-item">
							<a href="<c:url value='/business/restaurant/inquiry/list'/>"><img class="menu-icon" src=""><i>✉</i>건의</a>
						</li>
					</c:if>
				</ul>
			</div>
		</div>
	</div>
