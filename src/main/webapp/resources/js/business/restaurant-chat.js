// 그룹톡 관리 (음식점 업체): 지도 그룹톡과 같은 API · 실시간 연결을 쓰고, 업체 화면 안에서 읽고 답한다
// 말풍선은 textContent로만 채워 이용자 글이 HTML로 해석되지 않게 한다
// 보낸 사람 표시는 서버가 DB로 정한 senderRole만 따른다 (OWNER 사장님 · ADMIN 운영자). 화면에서 따로 판단하지 않는다
(function () {
	const root = document.getElementById('rcChat');
	if (!root) return;
	const path = root.dataset.path;
	const roomId = Number(root.dataset.room);
	const me = Number(root.dataset.member);
	const $ = function (id) { return document.getElementById(id); };
	const talk = $('rcTalk'), form = $('rcForm'), input = $('rcInput'), send = $('rcSend'), count = $('rcCount');
	const err = $('rcErr'), live = $('rcLive'), olderBox = $('rcOlderBox'), older = $('rcOlder');
	const typeSel = $('rcType'), dateInput = $('rcDate'), reset = $('rcReset'), filterInfo = $('rcFilterInfo');
	const todayEl = $('rcToday');
	const shown = new Set();	// 이미 그린 메시지 번호 (목록 · 전송 응답 · 실시간이 겹쳐도 한 번만)
	const MAX = 300, PAGE = 100;
	let before = null, hasOlder = false, oldestDay = null, socket = null, pollTimer = null, sending = false, ready = false;

	function pad(n) { return (n < 10 ? '0' : '') + n; }
	function day(date) { return date.getFullYear() + '-' + pad(date.getMonth() + 1) + '-' + pad(date.getDate()); }
	const today = day(new Date());
	if (dateInput) {	// 대화는 최근 30일만 읽을 수 있다
		dateInput.max = today;
		dateInput.min = day(new Date(Date.now() - 29 * 86400000));
	}

	function setLive(text, ok) {
		live.textContent = text;
		live.classList.toggle('on', !!ok);
	}

	function tag(text, cls) {
		const span = document.createElement('span');
		span.className = 'rc-tag ' + cls;
		span.textContent = text;
		return span;
	}

	function bubble(d) {
		const mine = d.memberId === me;
		const owner = d.senderRole === 'OWNER';
		const admin = d.senderRole === 'ADMIN';
		const box = document.createElement('div');
		box.className = 'rc-msg' + (mine ? ' mine' : admin ? ' admin' : owner ? ' owner' : '');
		box.dataset.type = d.messageType === 'REPORT' ? 'REPORT' : 'CHAT';
		box.dataset.day = (d.sentTime || '').slice(0, 10);
		const who = document.createElement('div');
		who.className = 'who';
		const name = document.createElement('b');
		name.textContent = mine ? '나' : (d.nickname || '회원');
		who.appendChild(name);
		if (admin) who.appendChild(tag('운영자', 'admin'));
		if (owner) who.appendChild(tag('사장님', 'owner'));
		if (d.messageType === 'REPORT') who.appendChild(tag('현장 제보', 'report'));
		if (d.gpsStatus === 'VERIFIED') who.appendChild(tag('GPS 통과', 'gps'));
		const time = document.createElement('span');
		time.className = 'time';
		time.textContent = (d.sentTime || '').slice(5, 16).replace('-', '.');
		who.appendChild(time);
		const text = document.createElement('div');
		text.className = 'bubble';
		text.textContent = d.content || '';
		box.appendChild(who);
		box.appendChild(text);
		box.hidden = !matches(box);
		return box;
	}

	/* ---------- 거르기: 읽어 온 대화에서 종류 · 날짜로 고른다 ---------- */
	function matches(box) {
		const type = typeSel ? typeSel.value : '';
		const date = dateInput ? dateInput.value : '';
		return (!type || box.dataset.type === type) && (!date || box.dataset.day === date);
	}

	function filtering() { return !!((typeSel && typeSel.value) || (dateInput && dateInput.value)); }

	function note(text) {	// 목록이 비었을 때 안내 한 줄
		let p = talk.querySelector('.rm-empty');
		if (!text) { if (p) p.remove(); return; }
		if (!p) { p = document.createElement('p'); p.className = 'rm-empty'; talk.appendChild(p); }
		p.textContent = text;
	}

	function applyFilter() {
		const boxes = talk.querySelectorAll('.rc-msg');
		let visible = 0;
		boxes.forEach(function (box) { box.hidden = !matches(box); if (!box.hidden) visible++; });
		if (!boxes.length) note(filtering() ? '이 조건에 맞는 대화가 없어요.' : '아직 대화가 없어요. 첫 인사를 남겨 보세요.');
		else note(visible ? '' : '이 조건에 맞는 대화가 없어요.');
		filterInfo.textContent = filtering() ? visible + '건' + (hasOlder ? ' (더 예전 대화는 위에서 더 불러와요)' : '') : '';
		reset.disabled = !filtering();
	}

	// 고른 날짜가 아직 읽지 않은 예전이면 그 날짜까지 이전 대화를 이어서 읽는다 (최대 10번)
	function reachDate(tries) {
		const date = dateInput.value;
		if (!date || !hasOlder || !oldestDay || oldestDay < date || tries <= 0) return Promise.resolve();
		return loadOlder().then(function () { return reachDate(tries - 1); });
	}

	if (typeSel) typeSel.addEventListener('change', applyFilter);
	if (dateInput) dateInput.addEventListener('change', function () {
		applyFilter();
		reachDate(10).then(applyFilter);
	});
	if (reset) reset.addEventListener('click', function () {
		typeSel.value = ''; dateInput.value = '';
		applyFilter();
		talk.scrollTop = talk.scrollHeight;
	});

	function nearBottom() {
		return talk.scrollHeight - talk.scrollTop - talk.clientHeight < 80;
	}

	function add(d, force) {
		if (!d || d.messageId == null || shown.has(d.messageId) || (d.roomId != null && d.roomId !== roomId)) return;
		shown.add(d.messageId);
		const stick = force || nearBottom();
		talk.appendChild(bubble(d));
		if (ready) {	// 처음 목록 뒤에 새로 들어온 메시지만 오늘 수에 더한다 (처음 수는 서버가 셌다)
			if ((d.sentTime || '').slice(0, 10) === today && todayEl) todayEl.textContent = String(Number(todayEl.textContent || 0) + 1);
			if (d.messageType === 'REPORT') summary();
		}
		applyFilter();
		if (stick) talk.scrollTop = talk.scrollHeight;
	}

	function load(url) {
		return fetch(url, { headers: { Accept: 'application/json' } }).then(function (res) {
			if (!res.ok) throw new Error();
			return res.json();
		});
	}

	function setOlder(list) {
		if (list.length) { before = list[0].messageId; oldestDay = (list[0].sentTime || '').slice(0, 10); }
		hasOlder = list.length >= PAGE;
		olderBox.classList.toggle('hide', !hasOlder);
	}

	function first() {
		return load(path + '/chat/api/rooms/' + roomId + '/messages').then(function (list) {
			talk.innerHTML = '';
			list.forEach(function (d) { add(d, true); });
			setOlder(list);
			applyFilter();
			talk.scrollTop = talk.scrollHeight;
		}).catch(function () {
			talk.innerHTML = '';
			note('대화를 불러오지 못했어요. 새로고침해 주세요.');
		}).finally(function () { ready = true; });
	}

	function loadOlder() {
		if (before == null) return Promise.resolve();
		older.disabled = true;
		older.textContent = '불러오는 중…';
		return load(path + '/chat/api/rooms/' + roomId + '/messages?before=' + before).then(function (list) {
			const height = talk.scrollHeight;
			const top = talk.firstChild;
			list.forEach(function (d) {
				if (shown.has(d.messageId)) return;
				shown.add(d.messageId);
				talk.insertBefore(bubble(d), top);
			});
			talk.scrollTop += talk.scrollHeight - height;	// 보던 자리를 그대로 둔다
			setOlder(list);
			applyFilter();
			older.textContent = '이전 대화 더 보기';
		}).catch(function () {
			hasOlder = false;	// 날짜 찾기가 멈추게 한다. 버튼으로 다시 시도할 수 있다
			older.textContent = '이전 대화 다시 불러오기';
		}).finally(function () { older.disabled = false; });
	}
	older.addEventListener('click', function () {
		olderBox.classList.remove('hide');
		loadOlder();
	});

	/* ---------- 현황: 최근 20분 현장 제보 집계 (그룹톡 report-summary를 그대로 쓴다) ---------- */
	const CROWD = { LOW: '여유', MEDIUM: '보통', HIGH: '혼잡' };
	const reporters = $('rcReporters'), reportLast = $('rcReportLast'), crowd = $('rcCrowd'), crowdCounts = $('rcCrowdCounts'), summaryAt = $('rcSummaryAt');
	let summaryBusy = false;
	function summary() {
		if (!reporters || summaryBusy) return;
		summaryBusy = true;
		load(path + '/chat/api/rooms/' + roomId + '/report-summary').then(function (s) {
			s = s || {};
			const n = s.memberCount || 0;
			reporters.textContent = String(n);
			reportLast.textContent = s.lastReportTime ? '마지막 제보 ' + String(s.lastReportTime).slice(11, 16) : '최근 20분 제보 없음';
			crowd.textContent = CROWD[s.crowdLevel] || '정보 없음';
			crowd.className = 'rc-crowd ' + (s.crowdLevel ? s.crowdLevel.toLowerCase() : '');
			crowdCounts.textContent = n ? '여유 ' + (s.lowCount || 0) + ' · 보통 ' + (s.mediumCount || 0) + ' · 혼잡 ' + (s.highCount || 0) : '혼잡도 제보가 없어요';
			const now = new Date();
			summaryAt.textContent = pad(now.getHours()) + ':' + pad(now.getMinutes()) + '에 새로 읽음';
		}).catch(function () {
			reportLast.textContent = '집계를 불러오지 못했어요';
		}).finally(function () { summaryBusy = false; });
	}

	// 새 메시지는 실시간 연결로 받는다. 실시간 연결은 같은 서버의 접속자에게만 닿아서, 연결되어 있어도 4초마다 함께 읽는다
	function poll() {
		load(path + '/chat/api/rooms/' + roomId + '/messages').then(function (list) { list.forEach(function (d) { add(d); }); }).catch(function () {});
	}
	function connect() {
		const scheme = location.protocol === 'https:' ? 'wss' : 'ws';
		pollTimer = setInterval(poll, 4000);
		try { socket = new WebSocket(scheme + '://' + location.host + path + '/chat/ws?roomId=' + roomId); } catch (e) { socket = null; }
		if (!socket) { startPoll(); return; }
		socket.onopen = function () { setLive('실시간 연결됨', true); };
		socket.onmessage = function (e) {
			try { add(JSON.parse(e.data)); } catch (ignored) { /* 형식이 다른 알림은 무시한다 */ }
		};
		socket.onclose = function () { socket = null; startPoll(); };
	}
	function startPoll() {
		setLive('자동 새로고침 중', false);
		poll();	// 끊기는 동안 놓친 메시지를 바로 읽는다. 이후에는 connect의 타이머가 이어서 읽는다
	}

	function chars(text) { return Array.from(text).length; }	// 서버도 코드 포인트로 센다

	function fit() {	// 글 길이에 맞춰 입력 칸 높이를 바꾼다 (CSS max-height까지)
		input.style.height = 'auto';
		input.style.height = input.scrollHeight + 'px';
	}

	function updateCount() {
		fit();
		const n = chars(input.value.trim());
		count.textContent = n + ' / ' + MAX;
		count.classList.toggle('over', n > MAX);
		send.disabled = sending || n === 0 || n > MAX;
	}
	input.addEventListener('input', updateCount);
	input.addEventListener('keydown', function (e) {
		if (e.key === 'Enter' && !e.shiftKey && !e.isComposing) {	// 한글 조합 중 Enter는 글자 확정이라 보내지 않는다
			e.preventDefault();
			if (form.requestSubmit) form.requestSubmit(); else form.dispatchEvent(new Event('submit', { cancelable: true }));
		}
	});

	let pendingKey = null, pendingText = null;	// 실패 후 같은 글을 다시 보내면 같은 요청 키를 써서 두 번 저장되지 않게 한다
	form.addEventListener('submit', function (e) {
		e.preventDefault();
		const text = input.value.trim();
		if (sending || !text || chars(text) > MAX) return;
		if (text !== pendingText) {
			pendingText = text;
			pendingKey = window.crypto && crypto.randomUUID ? crypto.randomUUID() : Date.now() + '-' + Math.random().toString(36).slice(2);
		}
		sending = true;
		err.textContent = '';
		send.textContent = '보내는 중…';
		updateCount();
		fetch(path + '/chat/api/rooms/' + roomId + '/messages', {
			method: 'POST',
			headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
			body: JSON.stringify({ messageType: 'CHAT', content: text, requestKey: pendingKey })
		}).then(function (res) {
			return res.json().catch(function () { return {}; }).then(function (data) {
				if (res.status === 401) throw new Error('로그인이 풀렸어요. 다시 로그인해 주세요.');
				if (!res.ok || !data.messageId) throw new Error(data.message || '메시지를 보내지 못했어요. 다시 시도해 주세요.');
				return data;
			});
		}).then(function (data) {
			if (filtering() && !matches(bubble(data))) reset.click();	// 거른 상태라도 내가 보낸 글은 보이게 한다
			add(data, true);
			input.value = '';
			pendingKey = null; pendingText = null;
		}).catch(function (error) {
			err.textContent = error.message;
		}).finally(function () {
			sending = false;
			send.textContent = '전송';
			updateCount();
			input.focus();
		});
	});

	updateCount();
	summary();
	setInterval(summary, 60000);
	first().then(connect);
	window.addEventListener('beforeunload', function () { if (socket) { socket.onclose = null; socket.close(); } });
})();
