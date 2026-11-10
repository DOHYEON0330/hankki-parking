// 그룹톡 관리 (음식점 업체): 지도 그룹톡과 같은 API · 실시간 연결을 쓰고, 업체 화면 안에서 읽고 답한다
// 말풍선은 textContent로만 채워 이용자 글이 HTML로 해석되지 않게 한다
(function () {
	const root = document.getElementById('rcChat');
	if (!root) return;
	const path = root.dataset.path;
	const roomId = Number(root.dataset.room);
	const me = Number(root.dataset.member);
	const talk = document.getElementById('rcTalk');
	const form = document.getElementById('rcForm');
	const input = document.getElementById('rcInput');
	const send = document.getElementById('rcSend');
	const count = document.getElementById('rcCount');
	const err = document.getElementById('rcErr');
	const live = document.getElementById('rcLive');
	const olderBox = document.getElementById('rcOlderBox');
	const older = document.getElementById('rcOlder');
	const shown = new Set();	// 이미 그린 메시지 번호 (목록 · 전송 응답 · 실시간이 겹쳐도 한 번만)
	const MAX = 300;
	let before = null, socket = null, pollTimer = null, sending = false;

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
		const owner = d.senderRole === 'OWNER';	// 서버가 DB로 정한 보낸 사람 역할 (지도 그룹톡과 같은 값)
		const admin = d.senderRole === 'ADMIN';
		const box = document.createElement('div');
		box.className = 'rc-msg' + (mine ? ' mine' : admin ? ' admin' : owner ? ' owner' : '');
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
		return box;
	}

	function clearEmpty() {
		const empty = talk.querySelector('.rm-empty');
		if (empty) empty.remove();
	}

	function nearBottom() {
		return talk.scrollHeight - talk.scrollTop - talk.clientHeight < 80;
	}

	function add(d, force) {
		if (!d || d.messageId == null || shown.has(d.messageId) || (d.roomId != null && d.roomId !== roomId)) return;
		shown.add(d.messageId);
		const stick = force || nearBottom();
		clearEmpty();
		talk.appendChild(bubble(d));
		if (stick) talk.scrollTop = talk.scrollHeight;
	}

	function load(url) {
		return fetch(url, { headers: { Accept: 'application/json' } }).then(function (res) {
			if (!res.ok) throw new Error();
			return res.json();
		});
	}

	function setOlder(list) {
		if (list.length) before = list[0].messageId;
		olderBox.classList.toggle('hide', list.length < 100);
	}

	function first() {
		return load(path + '/chat/api/rooms/' + roomId + '/messages').then(function (list) {
			talk.innerHTML = '';
			if (!list.length) talk.innerHTML = '<p class="rm-empty">아직 대화가 없어요. 첫 인사를 남겨 보세요.</p>';
			list.forEach(function (d) { add(d, true); });
			setOlder(list);
			talk.scrollTop = talk.scrollHeight;
		}).catch(function () {
			talk.innerHTML = '<p class="rm-empty">대화를 불러오지 못했어요. 새로고침해 주세요.</p>';
		});
	}

	older.addEventListener('click', function () {
		if (before == null) return;
		older.disabled = true;
		older.textContent = '불러오는 중…';
		load(path + '/chat/api/rooms/' + roomId + '/messages?before=' + before).then(function (list) {
			const height = talk.scrollHeight;
			const top = talk.firstChild;
			list.forEach(function (d) {
				if (shown.has(d.messageId)) return;
				shown.add(d.messageId);
				talk.insertBefore(bubble(d), top);
			});
			talk.scrollTop += talk.scrollHeight - height;	// 보던 자리를 그대로 둔다
			setOlder(list);
			older.textContent = '이전 대화 더 보기';
		}).catch(function () {
			older.textContent = '이전 대화 다시 불러오기';
		}).finally(function () { older.disabled = false; });
	});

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

	function updateCount() {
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
			add(data, true);
			input.value = '';
			pendingKey = null; pendingText = null;
		}).catch(function (error) {
			err.textContent = error.message;
		}).finally(function () {
			sending = false;
			send.textContent = '보내기';
			updateCount();
			input.focus();
		});
	});

	updateCount();
	first().then(connect);
	window.addEventListener('beforeunload', function () { if (socket) { socket.onclose = null; socket.close(); } });
})();
