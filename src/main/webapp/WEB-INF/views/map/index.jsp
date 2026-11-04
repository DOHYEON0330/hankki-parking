<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>한끼주차 | 지도</title>
    <link rel="icon" href="<c:url value='/resources/favicon.svg'/>">
    <link rel="stylesheet" href="<c:url value='/resources/css/map/map.css'/>">
    <link rel="stylesheet" href="<c:url value='/resources/css/common/layout.css'/>">
</head>
<body>
    <%@ include file="/WEB-INF/views/inc/header.jsp" %>

    <main class="app-layout">
        <aside class="list-pane" aria-labelledby="facility-heading">
            <div class="list-heading">
                <div>
                    <h1 id="facility-heading">주변 맛집과 주차장</h1>
                    <p>장소를 선택해 위치와 정보를 확인하세요.</p>
                </div>
            </div>
            <label class="global-search map-search">
                <span aria-hidden="true">⌕</span>
                <span class="visually-hidden">시설명 또는 주소 검색</span>
                <input id="facility-search" type="search" placeholder="식당 · 주차장 이름, 주소 검색" autocomplete="off">
            </label>
            <div class="facility-filters" role="group" aria-label="시설 종류 필터">
                    <button type="button" class="facility-filter is-active"
                            data-filter="ALL" aria-pressed="true">전체</button>
                    <button type="button" class="facility-filter"
                            data-filter="RESTAURANT" aria-pressed="false">맛집</button>
                    <button type="button" class="facility-filter"
                            data-filter="PARKING" aria-pressed="false">주차장</button>
            </div>
            <div class="list-meta">
                <span>검색 결과 <b id="search-result-count" aria-live="polite">0개</b></span>
            </div>

            <c:if test="${empty facilities}">
                <p class="empty-state">조회된 시설이 없습니다.</p>
            </c:if>
            <c:if test="${not empty facilities}">
                <p id="no-search-results" class="empty-state" hidden>검색 조건에 맞는 시설이 없습니다.</p>
            </c:if>

            <ul class="facility-list">
                <c:forEach var="facility" items="${facilities}">
                    <li class="facility-item"
                        role="button"
                        tabindex="0"
                        aria-pressed="false"
                        data-facility-id="${facility.facilityId}"
                        data-type="${facility.facilityType}"
                        data-lat="${facility.latitude}"
                        data-lng="${facility.longitude}"
                        data-average-rating="${facility.averageRating}"
                        data-review-count="${facility.reviewCount}"
                        data-operation-hours="<c:out value='${facility.operationHours}'/>"
                        data-fee-text="<c:out value='${facility.feeText}'/>"
                        data-restaurant-crowd="${facility.restaurantCrowdLevel}"
                        data-parking-available="${facility.parkingSpaceAvailable}"
                        data-parking-free-spaces="${facility.parkingFreeSpaces}"
                        data-parking-base-spaces="${facility.parkingBaseSpaces}"
                        data-parking-crowd="${facility.parkingCrowdLevel}">
                        <div class="facility-thumb ${facility.facilityType eq 'PARKING' ? 'parking' : 'restaurant'}" aria-hidden="true">
                            <c:choose>
                                <c:when test="${facility.facilityType eq 'PARKING'}">P</c:when>
                                <c:otherwise>🍴</c:otherwise>
                            </c:choose>
                        </div>
                        <div class="facility-copy">
                            <div class="facility-item-heading">
                                <strong><c:out value="${facility.facilityName}"/></strong>
                                <span class="type-badge ${facility.facilityType eq 'PARKING' ? 'parking' : 'restaurant'}">
                                    <c:choose>
                                        <c:when test="${facility.facilityType eq 'PARKING'}">주차장</c:when>
                                        <c:otherwise>맛집</c:otherwise>
                                    </c:choose>
                                </span>
                            </div>
                            <p class="facility-address"><c:out value="${facility.address}"/></p>
                            <small class="facility-coordinates">위도 ${facility.latitude}, 경도 ${facility.longitude}</small>
                        </div>
                    </li>
                </c:forEach>
            </ul>
        </aside>

        <aside id="facility-detail" class="detail-pane" aria-label="선택한 시설 상세 정보" hidden></aside>

        <section class="map-panel" aria-label="맛집과 주차장 지도">
            <div class="map-toolbar">
                <strong>성수동 주변</strong>
                <div class="map-legend">
                    <span><i class="legend-dot restaurant"></i>맛집</span>
                    <span><i class="legend-dot parking"></i>주차장</span>
                </div>
            </div>
            <div id="map" aria-label="카카오 지도"></div>
            <aside id="group-chat-panel" class="group-chat-panel" hidden
                   data-api-base="<c:url value='/chat/api'/>"
                   data-websocket-path="<c:url value='/chat/ws'/>"
                   data-login-url="<c:url value='/login'/>"
                   data-authenticated="${not empty pageContext.request.userPrincipal}"
                   aria-label="시설 그룹톡">
                <header class="group-chat-header">
                    <div class="group-chat-heading">
                        <span id="chat-facility-icon" class="group-chat-facility-icon" aria-hidden="true">🍴</span>
                        <div><strong id="chat-room-name">시설 그룹톡</strong><small id="chat-room-subtitle">장소 정보를 나누는 공간이에요</small></div>
                    </div>
                    <button id="chat-close" type="button" aria-label="그룹톡 닫기">×</button>
                </header>
                <div class="group-chat-modes" role="tablist" aria-label="채팅 종류">
                    <button class="is-active" type="button" role="tab" aria-selected="true" data-chat-mode="CHAT">자유 채팅</button>
                    <button type="button" role="tab" aria-selected="false" data-chat-mode="REPORT">현장 제보</button>
                </div>
                <div id="chat-feed-view" class="chat-feed-view">
                    <div class="group-chat-filters" role="group" aria-label="메시지 필터">
                        <button class="is-active" type="button" data-chat-filter="ALL">전체</button>
                        <button type="button" data-chat-filter="CHAT">자유채팅</button>
                        <button type="button" data-chat-filter="REPORT">현장제보</button>
                        <span id="chat-connection-state" class="chat-connection-state">연결 중</span>
                    </div>
                    <div id="chat-message-list" class="chat-message-list" role="log" aria-live="polite" aria-relevant="additions">
                        <p class="chat-empty">메시지를 불러오는 중입니다.</p>
                    </div>
                </div>
                <div id="chat-report-view" class="chat-report-view" hidden>
                    <section class="chat-report-summary" aria-live="polite">
                        <div class="chat-report-summary-heading">
                            <span>최근 20분 집계 · 회원별 최신 제보</span>
                            <strong id="chat-report-member-count">0명</strong>
                        </div>
                        <span id="chat-report-crowd-level" class="chat-report-crowd is-empty">최근 제보 없음</span>
                        <small id="chat-report-summary-time"></small>
                    </section>
                    <form id="chat-report-compose" class="chat-report-compose" hidden>
                        <fieldset class="chat-crowd-fieldset">
                            <legend>혼잡도</legend>
                            <div class="chat-crowd-options">
                                <label><input type="radio" name="chat-crowd-level" value="LOW"><span>여유</span></label>
                                <label><input type="radio" name="chat-crowd-level" value="MEDIUM" checked><span>보통</span></label>
                                <label><input type="radio" name="chat-crowd-level" value="HIGH"><span>혼잡</span></label>
                            </div>
                        </fieldset>
                        <label class="chat-wait-label" for="chat-wait-minutes">대기시간 <small>(선택)</small></label>
                        <div class="chat-wait-row">
                            <input id="chat-wait-minutes" type="number" min="1" max="240" step="1" placeholder="분">
                            <span>모르면 비워 두세요</span>
                        </div>
                        <button class="chat-report-submit" type="submit" id="chat-report-submit">제보하기</button>
                        <p id="chat-report-feedback" class="chat-report-feedback" role="status" aria-live="polite" hidden></p>
                        <span class="chat-report-hint">GPS로 시설 150m 이내인지 확인해요. 같은 계정의 새로운 제보가 들어오면 집계에서는 이전 제보를 제외하고 최신 제보 하나만 반영해요.</span>
                    </form>
                </div>
                <footer class="group-chat-footer">
                    <div id="chat-guest-prompt" class="chat-guest-prompt" hidden>
                        <span>로그인하면 채팅에 참여할 수 있어요.</span>
                        <a class="chat-login-button" href="<c:url value='/login'/>">로그인</a>
                        <small>비회원은 최근 메시지 읽기만 가능</small>
                    </div>
                    <form id="chat-compose" class="chat-compose" hidden>
                        <div class="chat-compose-row" id="chat-free-compose-row">
                            <input id="chat-message-input" type="text" maxlength="300" placeholder="메시지를 입력하세요" autocomplete="off">
                            <button type="submit" aria-label="메시지 전송">➤</button>
                        </div>
                    </form>
                </footer>
            </aside>
        </section>
    </main>

<script src="https://dapi.kakao.com/v2/maps/sdk.js?appkey=fad2da304f84f3da7c15c369c9fb675a"></script>
<script src="<c:url value='/resources/js/map/chat.js'/>"></script>
<script src="${pageContext.request.contextPath}/resources/js/map/map.js"></script>
</body>
</html>

