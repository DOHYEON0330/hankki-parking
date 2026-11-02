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
<link rel="stylesheet" href="${path}/resources/css/map/map.css?v=${ver}">
</head>
<%-- 로그인 상태와 주소 값(mode, place)을 화면 스크립트에 넘김. 실제 권한 확인은 서버에서 다시 함 --%>
<body data-path="${path}"
	  data-login="${not empty sessionScope.auth}"
	  data-blocked="${sessionScope.auth.blocked eq true}"
	  data-nick="${fn:escapeXml(sessionScope.auth.nickname)}"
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
			<span>지도 영역 안 <b id="listCount">0</b>곳</span>
			<button type="button" class="link-btn" id="filterReset">필터 초기화</button>
		</div>

		<ul class="place-list" id="placeList"></ul>
	</aside>

	<!-- 상세 (목록 옆) -->
	<aside class="detail-pane" id="detail"></aside>

	<!-- 지도 (시안: 실제 구현 시 지도 API로 교체) -->
	<section class="map-pane">
		<div class="map" id="map">
			<div class="map-layer" id="mapLayer">
				<%-- 바탕 지도 그림은 map.css의 .map-layer 배경 (resources/images/defaults/map-sample.svg) --%>
				<span class="map-label" style="left:63%;top:54%;">서울숲</span>
				<span class="map-label" style="left:30%;top:86%;">한강</span>
				<span class="map-label" style="left:15%;top:28%;">성수역</span>

				<div class="radius" id="radius"></div>
				<div id="markers"></div>
			</div>

			<div class="map-top">
				<div class="seg" id="mapFilter">
					<button type="button" class="on" data-show="all">전체</button>
					<button type="button" data-show="food">맛집</button>
					<button type="button" data-show="park">주차장</button>
				</div>
				<button type="button" class="area-btn" id="areaSearch">↻ 이 지역에서 검색</button>
			</div>

			<div class="map-tools">
				<button type="button" data-zoom="1" title="확대">+</button>
				<button type="button" data-zoom="-1" title="축소">−</button>
			</div>

			<div class="legend">
				<div><i class="mk-dot food"></i>맛집</div>
				<div><i class="mk-dot park"></i>주차장 · 업체 현황 있음</div>
				<div><i class="mk-dot none"></i>주차장 · 현황 없음</div>
				<div><i class="mk-dot near"></i>식당 반경 안 주차장</div>
			</div>

			<div class="radius-bar" id="radiusBar">
				<span>반경</span>
				<button type="button" data-r="300">300m</button>
				<button type="button" class="on" data-r="500">500m</button>
				<button type="button" data-r="1000">1km</button>
			</div>

			<p class="map-note">시안 지도 · 실제 구현 시 지도 API로 교체</p>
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
		<div class="chat-body" id="chatTalk"></div>
		<div class="chat-body hide" id="chatReport"></div>
		<form class="chat-input" id="chatForm">
			<input type="text" id="chatText" maxlength="300" placeholder="메시지 입력 (300자 이내)">
			<button type="submit">전송</button>
		</form>
		<!-- 비회원 · 차단 회원에게는 입력창 대신 안내 (F-12-01) -->
		<div class="chat-lock hide" id="chatLock"></div>
		<p class="chat-rule">최근 30일 내역 · 텍스트 300자 · 비회원과 차단 회원은 읽기만 가능</p>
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
				<textarea rows="4" placeholder="방문 경험을 남겨 주세요."></textarea>
			</div>
			<div class="form-row">
				<label>사진 (선택)</label>
				<input type="file" accept="image/*">
			</div>
			<p class="help">같은 식당에는 마지막 리뷰로부터 30일이 지나야 새 리뷰를 쓸 수 있어요.</p>
		</div>
		<div class="dialog-foot">
			<button type="button" class="btn line" data-close>취소</button>
			<button type="submit" class="btn primary">등록</button>
		</div>
	</form>
</div>

	<script src="${path}/resources/js/map/map.js?v=${ver}"></script>
</body>
</html>
