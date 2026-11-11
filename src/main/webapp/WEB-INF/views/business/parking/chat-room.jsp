<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<c:set var="pageTitle" value="주차장 그룹톡"/>
<%@ include file="/WEB-INF/views/inc/user-head.jsp"%>
<link rel="stylesheet" href="<c:url value='/resources/css/business/business.css'/>">
<link rel="stylesheet" href="<c:url value='/resources/css/business/chat-room.css'/>">
</head>
<body>
<%@ include file="/WEB-INF/views/inc/header.jsp"%>
<div class="wrap">
	<%@ include file="/WEB-INF/views/business/inc/sidebar.jsp"%>
	<main class="business-main">
		<div class="business-head">
			<div>
				<h1>주차장 그룹톡</h1>
				<p>이용자 질문에 답하고 운영 상황을 안내하세요. 업체 메시지에는 업체 표시가 붙어요.</p>
			</div>
			<a class="btn primary" href="<c:url value='/business/parking/status'/>">현황 갱신</a>
		</div>
		<div class="chat-layout">
			<c:choose>
			<c:when test="${empty room}">
				<section class="business-card talk-card"><p class="chat-empty">이 주차장의 그룹톡 방이 없습니다.</p></section>
			</c:when>
			<c:otherwise>
				<section class="business-card talk-card">
					<div class="card-head">
						<h2><c:out value="${room.roomName}" default="${fdto.facilityName}"/></h2>
						<span class="badge park">담당 업체</span>
					</div>
					<ul class="chat-body" id="chatMessages">
						<c:forEach var="message" items="${messages}">
							<li data-id="${message.messageId}" class="${message.memberId eq loginMemberId ? 'mine' : ''}">
								<b><c:out value="${message.nickname}"/></b>
								<c:if test="${message.memberId eq loginMemberId}"><span class="tag owner">업체</span></c:if>
								<span class="time"><c:out value="${message.sentTime}"/></span>
								<p class="bubble"><c:out value="${message.content}"/></p>
							</li>
						</c:forEach>
						<c:if test="${empty messages}"><li class="empty">최근 30일 메시지가 없습니다.</li></c:if>
					</ul>
					<form class="chat-input" id="chatForm">
						<label class="visually-hidden" for="chatContent">메시지</label>
						<textarea id="chatContent" maxlength="300" rows="1" required placeholder="주차 정보와 이용 안내를 입력하세요 (300자 이내)"></textarea>
						<button type="submit">전송</button>
					</form>
					<p class="help" id="chatFeedback"></p>
					<p class="chat-rule">최근 30일 내역 · 텍스트 300자 · 업체 표시는 GPS 확인과 별개예요. 채팅은 도면 색을 바꾸지 않아요.</p>
				</section>
				<script>
				(function () {
					const list = document.getElementById('chatMessages');
					const loginMemberId = '<c:out value="${loginMemberId}"/>';
					const seen = new Set(Array.from(list.querySelectorAll('[data-id]'), function (item) { return item.dataset.id; }));
					const messagesUrl = '<c:url value="/chat/api/rooms/${room.roomId}/messages"/>';

					function appendMessage(message) {
						if (!message || message.messageId == null || seen.has(String(message.messageId))) return;
						seen.add(String(message.messageId));
						const empty = list.querySelector('.empty');
						if (empty) empty.remove();
						const item = document.createElement('li');
						item.dataset.id = message.messageId;
						const nickname = document.createElement('b');
						nickname.textContent = message.nickname || '';
						item.appendChild(nickname);
						if (String(message.memberId) === loginMemberId) {
							item.classList.add('mine');
							const badge = document.createElement('span');
							badge.className = 'tag owner';
							badge.textContent = '업체';
							item.appendChild(badge);
						}
						const time = document.createElement('span');
						time.className = 'time';
						time.textContent = message.sentTime || '';
						item.appendChild(time);
						const content = document.createElement('p');
						content.className = 'bubble';
						content.textContent = message.content || '';
						item.appendChild(content);
						list.appendChild(item);
						list.scrollTop = list.scrollHeight;
					}

					function loadMessages() {
						fetch(messagesUrl).then(function (response) {
							if (!response.ok) return null;
							return response.json();
						}).then(function (messages) {
							if (messages) messages.forEach(appendMessage);
						}).catch(function () {});
					}

					const scheme = location.protocol === 'https:' ? 'wss' : 'ws';
					const socket = new WebSocket(scheme + '://' + location.host + '<c:url value="/chat/ws"/>?roomId=<c:out value="${room.roomId}"/>');
					let pollTimer = null;
					socket.onopen = function () { list.dataset.live = 'on'; };
					socket.onmessage = function (event) { appendMessage(JSON.parse(event.data)); };
					socket.onclose = function () {
						list.dataset.live = 'off';
						if (pollTimer) return;
						loadMessages();
						pollTimer = setInterval(loadMessages, 4000);
					};

					document.getElementById('chatForm').addEventListener('submit', async function (event) {
						event.preventDefault();
						const input = document.getElementById('chatContent');
						const content = input.value.trim();
						const feedback = document.getElementById('chatFeedback');
						if (!content || Array.from(content).length > 300) {
							feedback.textContent = '메시지는 300자까지 입력해 주세요.';
							return;
						}
						const response = await fetch(messagesUrl, {
							method: 'POST',
							headers: {'Content-Type': 'application/json'},
							body: JSON.stringify({messageType: 'CHAT', content: content, requestKey: crypto.randomUUID()})
						});
						if (!response.ok) {
							feedback.textContent = '메시지를 보내지 못했습니다.';
							return;
						}
						appendMessage(await response.json());
						input.value = '';
						feedback.textContent = '';
					});
					list.scrollTop = list.scrollHeight;
				})();
				</script>
			</c:otherwise>
			</c:choose>
			<div class="chat-side">
				<section class="business-card">
					<div class="card-head"><h2>최근 이용자 제보</h2><span class="help">최근 20분</span></div>
					<div class="pk-kv"><span>자리 있음</span><b><c:out value="${liveFacility.reportSeatYes}" default="0"/>명</b></div>
					<div class="pk-kv"><span>자리 없음</span><b><c:out value="${liveFacility.reportSeatNo}" default="0"/>명</b></div>
					<div class="pk-kv"><span>체감 혼잡도</span>
						<b>
							<span class="badge <c:choose><c:when test="${reportSummary.crowdLevel eq 'LOW'}">success</c:when><c:when test="${reportSummary.crowdLevel eq 'HIGH'}">danger</c:when><c:otherwise>warning</c:otherwise></c:choose>">
								<c:choose>
									<c:when test="${reportSummary.crowdLevel eq 'LOW'}">여유</c:when>
									<c:when test="${reportSummary.crowdLevel eq 'MEDIUM'}">보통</c:when>
									<c:when test="${reportSummary.crowdLevel eq 'HIGH'}">혼잡</c:when>
									<c:otherwise>미확인</c:otherwise>
								</c:choose>
							</span>
							· <c:out value="${reportSummary.memberCount}" default="0"/>명
						</b>
					</div>
					<p class="help">회원마다 가장 최근 제보 하나만 집계해요.</p>
				</section>
				<section class="business-card">
					<div class="card-head"><h2>업체 입력 현황</h2></div>
					<div class="pk-kv"><span>입력 방식</span>
						<b><c:choose>
							<c:when test="${publishedStatus.inputMode eq 'SPACE'}">자리별 상태</c:when>
							<c:when test="${publishedStatus.inputMode eq 'MANUAL'}">빈자리 수</c:when>
							<c:when test="${publishedStatus.inputMode eq 'PRESENCE'}">있음 · 없음</c:when>
							<c:otherwise>없음</c:otherwise>
						</c:choose></b>
					</div>
					<div class="pk-kv"><span>마지막 갱신</span><b><c:choose><c:when test="${empty publishedStatus.checkedAt}">-</c:when><c:otherwise><fmt:formatDate value="${publishedStatus.checkedAt}" pattern="yyyy-MM-dd HH:mm"/></c:otherwise></c:choose></b></div>
					<a class="btn line sm chat-status-link" href="<c:url value='/business/parking/status'/>">자리 상태 관리 →</a>
					<p class="help">채팅 답변만으로는 도면의 자리 색이 바뀌지 않아요.</p>
				</section>
			</div>
		</div>
	</main>
</div>
</body>
</html>
