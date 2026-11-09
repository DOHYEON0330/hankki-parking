<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="맛집과 주차를 한 번에" />
<c:set var="menu" value="map" />
<!DOCTYPE html>
<html lang="ko">
<head>
<%@ include file="/WEB-INF/views/inc/user-head.jsp" %>
<link rel="stylesheet" href="${path}/resources/css/map/map.css?v=${ver}&drawingZoom=20261109">
</head>
<%-- 로그인 상태와 주소 값(mode, place)을 화면 스크립트에 넘김. 실제 권한 확인은 서버에서 다시 함 --%>
<body data-path="${path}"
	  data-login="${not empty sessionScope.auth}"
	  data-blocked="${sessionScope.auth.blocked eq true}"
	  data-nick="${fn:escapeXml(sessionScope.auth.nickname)}"
	  data-member-id="${sessionScope.memberId}"
	  data-start-mode="${fn:escapeXml(param.mode)}"
	  data-start-place="${fn:escapeXml(param.place)}">

<%@ include file="/WEB-INF/views/inc/header.jsp" %>

<main class="layout" id="layout">

	<!-- 목록 -->
	<aside class="list-pane" id="listPane">
		<form class="list-search" onsubmit="return false;">
			<span class="ico">⌕</span>
			<input type="text" id="searchInput" placeholder="식당 · 주차장 이름, 주소 검색">
		</form>

		<div class="mode-tabs">
			<button type="button" class="on" data-mode="food">맛집</button>
			<button type="button" data-mode="park">주차장</button>
		</div>

		<!-- 필터: 고른 조건을 모두 만족하는 결과만 (F-10-01) -->
		<div class="filter-wrap">
			<button type="button" class="filter-nav prev" data-fnav="-1" title="이전">‹</button>
			<div class="filter-row" id="filterRow"></div>
			<button type="button" class="filter-nav next" data-fnav="1" title="다음">›</button>
		</div>

		<div class="list-meta">
			<span><span id="listScope">지도 영역 안</span> <b id="listCount">0</b>곳</span>
			<button type="button" class="link-btn" id="filterReset">필터 초기화</button>
		</div>

		<ul class="place-list" id="placeList"></ul>
	</aside>

	<!-- 상세 (목록 옆) -->
	<aside class="detail-pane" id="detail"></aside>
	<aside class="detail-pane detail-pane-secondary" id="detailSecondary"></aside>

	<!-- 지도 (카카오 지도. 마커와 반경 원은 map.js가 그림) -->
	<section class="map-pane">
		<div class="map" id="map">
			<div class="kakao-map" id="kakaoMap"></div>

			<div class="map-top">
				<div class="seg" id="mapFilter">
					<button type="button" class="on" data-show="all">전체</button>
					<button type="button" data-show="food">맛집</button>
					<button type="button" data-show="park">주차장</button>
				</div>
				<%-- 검색어가 있을 때만 보인다. 검색어 없이 지도를 옮기면 그 지역을 자동으로 다시 읽는다 (map.js) --%>
				<button type="button" class="area-btn" id="areaSearch" hidden>↻ 이 지역에서 검색</button>
			</div>

			<div class="map-tools">
				<button type="button" data-zoom="1" title="확대">+</button>
				<button type="button" data-zoom="-1" title="축소">−</button>
			</div>

			<div class="legend">
				<%-- 지도 마커와 같은 아이콘 (map.js FORK_ICON, P_ICON) --%>
				<div><i class="mk-dot food"><svg viewBox="5 5.5 11 21" width="5" height="10" aria-hidden="true"><path d="M7.5 7.5v4.2a3 3 0 0 0 6 0V7.5M10.5 7.5v5.6M10.5 14.7v9.8" fill="none" stroke="#fff" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round"/></svg></i>맛집</div>
				<div><i class="mk-dot park"><svg viewBox="15.5 5.5 12.5 21" width="6" height="10" aria-hidden="true"><path d="M17.5 24.5v-17h4.3a4.4 4.4 0 0 1 0 8.8h-4.3" fill="none" stroke="#fff" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"/></svg></i>주차장 · 업체 현황 있음</div>
				<div><i class="mk-dot none"><svg viewBox="15.5 5.5 12.5 21" width="6" height="10" aria-hidden="true"><path d="M17.5 24.5v-17h4.3a4.4 4.4 0 0 1 0 8.8h-4.3" fill="none" stroke="#fff" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"/></svg></i>주차장 · 현황 없음</div>
				<div><i class="mk-dot near"></i>식당 반경 안 주차장</div>
			</div>

			<div class="radius-bar" id="radiusBar">
				<span id="radiusLabel">반경 300m</span>
				<button type="button" class="on" data-r="300">300m</button>
				<button type="button" data-r="500">500m</button>
				<button type="button" data-r="1000">1km</button>
			</div>

		</div>
	</section>

	<!-- 그룹톡 (지도 위 팝업) -->
	<aside class="chat" id="chat">
		<div class="chat-head">
			<div class="chat-thumb" id="chatThumb"></div>
			<div>
				<b id="chatTitle">그룹톡</b>
				<span>장소 정보를 나누는 공간이에요</span>
			</div>
			<button type="button" class="x" id="chatClose">×</button>
		</div>
		<div class="chat-tabs" id="chatTabs">
			<button type="button" class="on" data-ctab="talk">자유 채팅</button>
			<button type="button" data-ctab="report">현장 제보</button>
		</div>
		<div class="chat-history hide" id="chatHistory"><button type="button" class="btn line sm" id="chatOlder">이전 대화 더 보기 · 최근 30일</button></div>
		<div class="chat-body" id="chatTalk"></div>
		<div class="chat-body hide" id="chatReport"></div>
		<form class="chat-input" id="chatForm">
			<input type="text" id="chatText" maxlength="300" placeholder="메시지 입력 (300자 이내)">
			<button type="submit">전송</button>
		</form>
		<!-- 비회원 · 차단 회원에게는 입력창 대신 안내 (F-12-01) -->
		<div class="chat-lock hide" id="chatLock"></div>
		<p class="chat-rule">최근 30일 내역 · 텍스트는 300자까지 · 비회원과 차단 회원은 읽기만 가능</p>
	</aside>

</main>

<!-- 리뷰 작성 -->
<div class="modal" id="reviewModal">
	<form class="dialog" id="reviewForm">
		<div class="dialog-head">
			<h3>리뷰 작성</h3>
			<button type="button" class="x" data-close>×</button>
		</div>
		<div class="dialog-body">
			<div class="form-row">
				<label>별점</label>
				<div class="star-input" id="starInput">
					<button type="button" data-star="1">★</button><button type="button" data-star="2">★</button><button type="button" data-star="3">★</button><button type="button" data-star="4">★</button><button type="button" data-star="5">★</button>
				</div>
			</div>
			<div class="form-row">
				<label>내용</label>
				<textarea rows="4" id="reviewContent" maxlength="1000" placeholder="방문 경험을 남겨 주세요."></textarea>
			</div>
			<div class="form-row">
				<label>사진 (선택)</label>
				<input type="file" id="reviewPhoto" accept="image/jpeg,image/png">
				<p class="help">JPG 또는 PNG, 2MB 이하</p>
			</div>
			<p class="help">같은 식당에는 마지막 리뷰로부터 30일이 지나야 새 리뷰를 쓸 수 있어요.</p>
		</div>
		<div class="dialog-foot">
			<button type="button" class="btn line" data-close>취소</button>
			<button type="submit" class="btn primary">등록</button>
		</div>
	</form>
</div>

<!-- 리뷰 수정 -->
<div class="modal" id="reviewEditModal">
	<form class="dialog" id="reviewEditForm">
		<div class="dialog-head">
			<h3>리뷰 수정</h3>
			<button type="button" class="x" data-close>×</button>
		</div>
		<div class="dialog-body">
			<div class="form-row">
				<label>별점</label>
				<div class="star-input" id="editStarInput">
					<button type="button" data-star="1">★</button><button type="button" data-star="2">★</button><button type="button" data-star="3">★</button><button type="button" data-star="4">★</button><button type="button" data-star="5">★</button>
				</div>
			</div>
			<div class="form-row">
				<label>내용</label>
				<textarea rows="4" id="editContent" maxlength="1000"></textarea>
			</div>
			<div class="form-row">
				<label>사진 바꾸기 (선택)</label>
				<input type="file" id="editPhoto" accept="image/jpeg,image/png">
				<p class="help">JPG 또는 PNG, 2MB 이하. 고르지 않으면 지금 사진을 그대로 둬요.</p>
				<label class="review-check" id="editPhotoRemoveRow"><input type="checkbox" id="editPhotoRemove"> 지금 사진 지우기</label>
			</div>
		</div>
		<div class="dialog-foot">
			<button type="button" class="btn line" data-close>취소</button>
			<button type="submit" class="btn primary">저장</button>
		</div>
	</form>
</div>

	<%-- 지도 SDK는 지도 화면에서만 읽는다 (규칙 문서). 키는 등록한 도메인에서만 동작한다 --%>
	<script src="https://dapi.kakao.com/v2/maps/sdk.js?appkey=fad2da304f84f3da7c15c369c9fb675a"></script>
	<script src="${path}/resources/js/map/map.js?v=${ver}&radius=20261106&directions=20261109c&favorite=20261109&drawingZoom=20261109"></script>
</body>
</html>
