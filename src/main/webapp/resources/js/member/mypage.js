/* ==========================================================
   한끼주차 - 마이페이지 (내 정보 저장, 회원탈퇴, 활동 건수, 포인트, 신청 내역은 DB 값. 업체 신청 제출과 활동 수정은 아직 시연)
   순서도 기준: 내 정보 · 내 활동 · 내 포인트 · 업체 신청 · 회원탈퇴 · 로그아웃
   ========================================================== */

const NOW = new Date();
const TODAY = `${NOW.getFullYear()}-${String(NOW.getMonth() + 1).padStart(2, '0')}-${String(NOW.getDate()).padStart(2, '0')}`;

// 내 리뷰 (hidden: 관리자가 숨긴 리뷰는 수정 · 삭제 불가, F-29-02)
const REVIEWS = [];

// 게시글 · 댓글 · 건의의 seq는 BoardController, SuggestionController의 시연 데이터와 같은 번호
const POSTS = [];

const COMMENTS = [];

const SUGGESTS = [];

const PATH = document.body.dataset.path || '';

// 포인트 거래 (최신순, 시연 데이터). 현재 잔액만 실제 값이고, 거래별 잔액은 거꾸로 계산
const POINT_NOW = Number(document.body.dataset.point || 0);
let POINTS = [];
const KIND = { give: ['지급', 'success'], use: ['사용', 'info'], cancel: ['지급 취소', 'danger'] };

// 업체 신청 대상 시설 (linked: 이미 다른 계정과 연결된 시설)
const PLACES = {
	food: [
		{ id: 'R-1', name: '한끼 파스타', addr: '성동구 성수동2가 289', linked: true },
		{ id: 'R-2', name: '성수 브런치카페', addr: '성동구 성수동1가 13', linked: false },
		{ id: 'R-3', name: '골목 돈까스', addr: '성동구 성수동2가 301', linked: false },
		{ id: 'R-4', name: '성수 소곱창', addr: '성동구 성수동1가 685', linked: false }
	],
	park: [
		{ id: 'P-1', name: '성수역 공영주차장', addr: '성동구 성수동2가 277', linked: true },
		{ id: 'P-2', name: '서울숲 주차장', addr: '성동구 성수동1가 685', linked: false },
		{ id: 'P-3', name: '뚝섬 제1주차장', addr: '성동구 성수동1가 656', linked: false }
	]
};
const APPLY_STATE = {
	none: { badge: ['신청 없음', ''], step: -1, msg: '아직 신청한 업체가 없어요.', locked: false },
	wait: { badge: ['검토 대기', 'warning'], step: 1, msg: '관리자가 신청을 확인하고 있어요. 검토 중에는 새로 신청할 수 없어요.', locked: true },
	ok: { badge: ['승인', 'success'], step: 2, msg: '업체 계정으로 승인되었어요. 담당 시설은 업체 관리 화면에서 관리해요.', locked: true },
	no: { badge: ['반려', 'danger'], step: 2, msg: '신청이 반려되었어요. 내용을 확인한 뒤 다시 신청할 수 있어요.', locked: false }
};
const APPLY_HISTORY = {
	none: [],
	wait: [{ date: '2026-10-28', kind: '식당', name: '골목 돈까스', state: 'wait' }],
	ok: [{ date: '2026-10-20', kind: '식당', name: '골목 돈까스', state: 'ok', done: '2026-10-22' }],
	no: [{ date: '2026-10-20', kind: '주차장', name: '서울숲 주차장', state: 'no', done: '2026-10-21' }]
};

const state = { tab: 'info', act: 'review', period: '1', kind: 'food', pick: null, apply: 'none', editId: null, star: 0, confirm: null };

const $ = (s) => document.querySelector(s);
const esc = (t) => String(t).replace(/[<>&"]/g, c => ({ '<': '&lt;', '>': '&gt;', '&': '&amp;', '"': '&quot;' }[c]));
const dot = (d) => d.replace(/-/g, '.');
const pt = (n) => (n > 0 ? '+' : '') + n.toLocaleString() + 'P';
const ymd = (t) => `${t.getFullYear()}-${String(t.getMonth() + 1).padStart(2, '0')}-${String(t.getDate()).padStart(2, '0')}`;
const addDays = (d, n) => { const t = new Date(d + 'T00:00:00'); t.setDate(t.getDate() + n); return ymd(t); };
const addMonths = (d, n) => { const t = new Date(d + 'T00:00:00'); t.setMonth(t.getMonth() + n); return ymd(t); };

/* ---------- 메뉴 ---------- */
function setTab(tab) {
	if (!document.getElementById('tab-' + tab)) tab = 'info';
	state.tab = tab;
	document.querySelectorAll('#mpMenu button').forEach(b => b.classList.toggle('on', b.dataset.tab === tab));
	document.querySelectorAll('.mp-panel').forEach(p => p.classList.toggle('on', p.id === 'tab-' + tab));
	// 새로고침해도 같은 메뉴가 열리도록 주소에 tab 값을 남김
	try {
		const url = new URL(location.href);
		url.searchParams.set('tab', tab);
		history.replaceState(null, '', url);
	} catch (err) { /* 주소를 바꿀 수 없는 환경이면 그대로 둠 */ }
	window.scrollTo(0, 0);
}

/* ---------- 내 정보 ---------- */
const bytes = (t) => new TextEncoder().encode(t).length;	// DB 칸의 크기는 바이트로 잰다

function checkInfo() {
	const nick = $('#infoNick').value.trim();
	const name = $('#infoName').value.trim();
	const email = $('#infoEmail').value.trim();
	const pw = $('#infoPw').value;
	if (!nick || !name) return '닉네임과 이름은 비워 둘 수 없어요.';
	if (bytes(nick) > 50) return '닉네임이 너무 길어요. 한글은 16자까지 쓸 수 있어요.';
	if (bytes(name) > 50) return '이름이 너무 길어요. 한글은 16자까지 쓸 수 있어요.';
	if (bytes(email) > 254 || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) return '이메일 형식을 확인해 주세요.';
	if (!/^[0-9-]{9,13}$/.test($('#infoTel').value.trim())) return '전화번호 형식을 확인해 주세요.';
	if (bytes(pw) > 72) return '비밀번호는 72바이트까지 쓸 수 있어요.';
	if (pw !== $('#infoPw2').value) return '새 비밀번호가 서로 달라요.';
	return '';
}

// url이 있으면 사진을, 없으면 닉네임 첫 글자를 보여 준다
function showAvatar(url) {
	const box = $('#infoAvatar');
	box.style.backgroundImage = url ? 'url(' + url + ')' : '';
	box.style.backgroundSize = url ? 'cover' : '';
	box.style.backgroundPosition = url ? 'center' : '';
	box.textContent = url ? '' : box.dataset.initial;
}

/* ---------- 내 활동 ---------- */
function stars(n) { return '<span class="star">' + '★'.repeat(n) + '</span>' + '<span style="color:#d6d9de">' + '★'.repeat(5 - n) + '</span>'; }

function renderActivity() {
	const lists = { review: REVIEWS, post: POSTS, comment: COMMENTS, suggest: SUGGESTS };
	Object.keys(lists).forEach(k => { $('#cnt-' + k).textContent = state.counts ? state.counts[k] : lists[k].length; });
	document.querySelectorAll('#actTabs button').forEach(b => b.classList.toggle('on', b.dataset.act === state.act));

	const list = lists[state.act];
	const empty = { review: '쓴 리뷰가 없어요.', post: '쓴 게시글이 없어요.', comment: '쓴 댓글이 없어요.', suggest: '쓴 건의가 없어요.' };
	if (!list.length) {
		const count = state.counts ? state.counts[state.act] : 0;
		$('#actList').innerHTML = `<li class="empty">${count ? `${count}건이 있어요. 목록은 해당 기능을 연결할 때 보여 드려요.` : empty[state.act]}</li>`;
	} else if (state.act === 'review') {
		$('#actList').innerHTML = REVIEWS.map(r => {
			const next = addDays(r.date, 30);
			const tip = next > TODAY ? `<p class="tip">이 식당에는 ${dot(next)}부터 새 리뷰를 쓸 수 있어요.</p>` : '';
			return `
			<li class="${r.hidden ? 'is-hidden' : ''}">
				<div class="thumb food">${r.emoji}</div>
				<div class="body">
					<div class="top">${esc(r.place)} <span class="badge food">${esc(r.cat)}</span>${r.hidden ? '<span class="badge danger">숨김 처리됨</span>' : ''}</div>
					<div class="meta">${stars(r.star)} · ${dot(r.date)} 작성${r.edited ? ` · ${dot(r.edited)} 수정` : ''}</div>
					<p class="text">${esc(r.text)}</p>
					${r.hidden ? '<p class="hidden-note">운영 정책에 따라 숨겨진 리뷰예요. 다른 사람에게 보이지 않고 수정할 수 없어요.</p>' : tip}
				</div>
				${r.hidden ? '' : `<div class="acts">
					<button type="button" class="btn line sm" data-edit-review="${r.id}">수정</button>
					<button type="button" class="btn line sm" data-del="review" data-id="${r.id}">삭제</button>
				</div>`}
			</li>`;
		}).join('');
	} else if (state.act === 'post') {
		$('#actList').innerHTML = POSTS.map(p => `
			<li>
				<div class="body">
					<div class="top"><span class="badge info">${esc(p.board)}</span> <a href="${PATH}/post/view?postId=${p.id}">${esc(p.title)}</a></div>
					<div class="meta">${dot(p.date)} 작성 · 댓글 ${p.comments}개</div>
				</div>
				<div class="acts">
					<a href="${PATH}/post/edit?postId=${p.id}" class="btn line sm">수정</a>
					<button type="button" class="btn line sm" data-del="post" data-id="${p.id}">삭제</button>
				</div>
			</li>`).join('');
	} else if (state.act === 'comment') {
		$('#actList').innerHTML = COMMENTS.map(c => `
			<li>
				<div class="body">
					<div class="meta">원글 · <a href="${PATH}/post/view?postId=${c.postSeq}#comments">${esc(c.post)}</a></div>
					<p class="text">${esc(c.text)}</p>
					<div class="meta">${dot(c.date)} 작성</div>
				</div>
				<div class="acts">
					<button type="button" class="btn line sm" data-edit-comment="${c.id}">수정</button>
					<button type="button" class="btn line sm" data-del="comment" data-id="${c.id}">삭제</button>
				</div>
			</li>`).join('');
	} else {
		$('#actList').innerHTML = SUGGESTS.map(s => `
			<li>
				<div class="body">
					<div class="top"><a href="${PATH}/inquiry/view?inquiryId=${s.id}">${esc(s.title)}</a>
						<span class="badge ${s.open ? '' : 'warning'}">${s.open ? '공개' : '비공개'}</span>
						<span class="badge ${s.answer ? 'success' : ''}">${s.answer ? '답변 완료' : '답변 대기'}</span>
					</div>
					<div class="meta">${dot(s.date)} 작성</div>
					${s.answer ? `<div class="answer"><b>관리자 답변</b>${esc(s.answer)}</div>` : ''}
				</div>
				<div class="acts">
					<a href="${PATH}/inquiry/edit?inquiryId=${s.id}" class="btn line sm">수정</a>
				</div>
			</li>`).join('');
	}

	const help = {
		review: '삭제한 리뷰는 식당 상세와 내 활동에서 보이지 않아요. 같은 식당에는 마지막 리뷰로부터 30일이 지나야 새 리뷰를 쓸 수 있어요.',
		post: '삭제한 게시글은 목록과 상세 화면에서 보이지 않아요.',
		comment: '삭제한 댓글은 게시글에서 보이지 않아요.',
		suggest: '비공개 건의는 나와 관리자만 볼 수 있어요. 차단된 계정도 건의는 쓸 수 있어요.'
	};
	$('#actHelp').textContent = help[state.act];
}

/* ---------- 내 포인트 ---------- */
function renderPoint() {
	const rows = POINTS;
	const month = TODAY.slice(0, 7);
	const inMonth = POINTS.filter(p => p.at.startsWith(month));
	const sum = (arr) => arr.reduce((s, p) => s + p.amount, 0);

	$('#pointNow').textContent = POINT_NOW.toLocaleString() + 'P';
	$('#pointNow').classList.toggle('minus', POINT_NOW < 0);
	$('#sidePoint').textContent = POINT_NOW.toLocaleString() + 'P';
	$('#sidePoint').classList.toggle('minus', POINT_NOW < 0);
	$('#pointIn').textContent = pt(state.pointSummary ? state.pointSummary.monthEarned : sum(inMonth.filter(p => p.kind === 'give')));
	$('#pointCancel').textContent = pt(state.pointSummary ? -state.pointSummary.monthCanceled : sum(inMonth.filter(p => p.kind === 'cancel')));

	document.querySelectorAll('#period button').forEach(b => b.classList.toggle('on', b.dataset.period === state.period));
	const from = state.period === '0' ? '0000' : addMonths(TODAY, -state.period);
	const shown = rows.filter(r => r.at.slice(0, 10) >= from);
	$('#pointRows').innerHTML = shown.length ? shown.map(r => `
		<tr>
			<td>${dot(r.at)}</td>
			<td class="desc">${esc(r.why)}<span class="why">${esc(r.target)}</span></td>
			<td><span class="badge ${KIND[r.kind][1]}">${KIND[r.kind][0]}</span></td>
			<td class="num ${r.amount > 0 ? 'plus' : 'minus'}">${pt(r.amount)}</td>
			<td class="num">${r.bal.toLocaleString()}P</td>
		</tr>`).join('') : '<tr><td colspan="5" class="empty">이 기간에 거래 내역이 없어요.</td></tr>';
}

/* ---------- 업체 신청 ---------- */
function renderApply() {
	const st = APPLY_STATE[state.apply];
	$('#applyBadge').textContent = st.badge[0];
	$('#applyBadge').className = 'badge ' + st.badge[1];
	document.querySelectorAll('#applySteps li').forEach((li, i) => {
		li.className = i < st.step ? 'done' : i === st.step ? 'now' : '';
	});
	$('#applyMsg').innerHTML = esc(st.msg) + (state.apply === 'ok' ? '<a href="#">업체 관리 홈 ›</a>' : '');
	$('#applyForm').classList.toggle('locked', st.locked);

	document.querySelectorAll('#applyKind button').forEach(b => b.classList.toggle('on', b.dataset.kind === state.kind));
	const q = $('#applySearch').value.trim();
	const list = PLACES[state.kind].filter(p => !q || p.name.includes(q) || p.addr.includes(q));
	$('#applyPick').innerHTML = list.length ? list.map(p => `
		<li class="${p.linked ? 'off' : ''} ${state.pick === p.id ? 'on' : ''}" ${p.linked ? '' : `data-pick="${p.id}"`}>
			<b>${esc(p.name)}</b>${p.linked ? ' <span class="badge">다른 계정과 연결됨</span>' : ''}
			<span class="addr">${esc(p.addr)}</span>
		</li>`).join('') : '<li class="empty">찾는 시설이 없어요.</li>';
	const picked = PLACES[state.kind].find(p => p.id === state.pick);
	$('#applyPicked').textContent = picked ? `선택한 시설: ${picked.name}` : '선택한 시설이 없어요.';

	const STATE_TEXT = { wait: ['검토 대기', 'warning'], ok: ['승인', 'success'], no: ['반려', 'danger'] };
	const hist = APPLY_HISTORY[state.apply];
	$('#applyHistory').innerHTML = hist.length ? hist.map(h => `
		<li>
			<div class="body">
				<div class="top">${esc(h.name)} <span class="badge">${h.kind}</span> <span class="badge ${STATE_TEXT[h.state][1]}">${STATE_TEXT[h.state][0]}</span></div>
				<div class="meta">${dot(h.date)} 신청${h.done ? ` · ${dot(h.done)} 처리` : ''}</div>
			</div>
		</li>`).join('') : '<li class="empty">신청 내역이 없어요.</li>';
}

/* ---------- 모달 · 알림 ---------- */
function openModal(id) { $('#' + id).classList.add('open'); }
function closeModals() { document.querySelectorAll('.modal.open').forEach(m => m.classList.remove('open')); }

function confirmBox(title, msg, okText, onOk) {
	$('#confirmTitle').textContent = title;
	$('#confirmMsg').textContent = msg;
	$('#confirmOk').textContent = okText;
	state.confirm = onOk;
	openModal('confirmModal');
}

let toastTimer;
function toast(msg) {
	$('#toast').textContent = msg;
	$('#toast').classList.add('open');
	clearTimeout(toastTimer);
	toastTimer = setTimeout(() => $('#toast').classList.remove('open'), 2000);
}

function renderStars() {
	document.querySelectorAll('#starInput button').forEach(b => b.classList.toggle('on', +b.dataset.star <= state.star));
}

/* ---------- 동작 ---------- */
document.addEventListener('click', (e) => {
	const t = e.target;
	let el;
	if ((el = t.closest('#mpMenu [data-tab]'))) return setTab(el.dataset.tab);
	if ((el = t.closest('[data-act]'))) { state.act = el.dataset.act; return renderActivity(); }
	if ((el = t.closest('[data-period]'))) { state.period = el.dataset.period; return renderPoint(); }
	if ((el = t.closest('[data-kind]'))) { state.kind = el.dataset.kind; state.pick = null; return renderApply(); }
	if ((el = t.closest('[data-pick]'))) { state.pick = el.dataset.pick; return renderApply(); }

	if ((el = t.closest('[data-edit-review]'))) {
		const r = REVIEWS.find(x => x.id === el.dataset.editReview);
		state.editId = r.id;
		state.star = r.star;
		renderStars();
		$('#reviewPlace').textContent = r.place;
		$('#reviewText').value = r.text;
		return openModal('reviewModal');
	}
	if ((el = t.closest('[data-star]'))) { state.star = +el.dataset.star; return renderStars(); }
	if ((el = t.closest('[data-edit-comment]'))) {
		const c = COMMENTS.find(x => String(x.id) === el.dataset.editComment);
		state.editId = c.id;
		$('#commentText').value = c.text;
		return openModal('commentModal');
	}
	if ((el = t.closest('[data-del]'))) {
		const kind = el.dataset.del;
		const id = el.dataset.id;
		// [이름, 을/를, 은/는]
		const NAME = { review: ['리뷰', '를', '는'], post: ['게시글', '을', '은'], comment: ['댓글', '을', '은'] };
		const LIST = { review: REVIEWS, post: POSTS, comment: COMMENTS };
		const [name, obj, topic] = NAME[kind];
		return confirmBox(`${name}${obj} 삭제할까요?`, `삭제한 ${name}${topic} 다른 화면에서도 보이지 않아요.`, '삭제', () => {
			const list = LIST[kind];
			const at = list.findIndex(x => String(x.id) === id);
			if (at > -1) list.splice(at, 1);
			renderActivity();
			toast(`${name}${obj} 삭제했어요. (시안)`);
		});
	}
	if (t.closest('#confirmOk')) {
		const fn = state.confirm;
		state.confirm = null;
		closeModals();
		if (fn) fn();
		return;
	}
	if (t.closest('#infoPhotoDel')) {
		$('#infoPhoto').value = '';
		$('#infoPhotoDelFlag').value = 'true';
		showAvatar('');
		return toast('변경사항을 저장하면 사진이 지워져요.');
	}
	if (t.closest('#wdBtn')) {
		return confirmBox('정말 탈퇴할까요?', '탈퇴하면 같은 아이디로 다시 로그인할 수 없어요.', '탈퇴', () => $('#wdForm').submit());
	}
	if (t.closest('[data-close]') || t.classList.contains('modal')) closeModals();
});

// 프로필 사진 미리보기 (저장은 변경사항 저장을 눌러야 한다)
$('#infoPhoto').addEventListener('change', (e) => {
	const file = e.target.files[0];
	if (!file) return;
	let err = '';
	if (file.type !== 'image/jpeg' && file.type !== 'image/png') err = '프로필 사진은 JPG 또는 PNG 파일만 등록할 수 있어요.';
	else if (file.size > 2 * 1024 * 1024) err = '프로필 사진은 2MB 이하로 선택해 주세요.';
	$('#infoError').textContent = err;
	if (err) {
		e.target.value = '';
		return;
	}
	$('#infoPhotoDelFlag').value = 'false';
	const reader = new FileReader();
	reader.onload = () => showAvatar(reader.result);
	reader.readAsDataURL(file);
});

$('#infoForm').addEventListener('submit', (e) => {
	const err = checkInfo();
	$('#infoError').textContent = err;
	if (err) e.preventDefault();	// 문제가 없으면 폼을 그대로 서버로 보낸다
});
$('#infoForm').addEventListener('reset', () => {
	$('#infoError').textContent = '';
	$('#infoPhotoDelFlag').value = 'false';
	showAvatar($('#infoAvatar').dataset.photo);
});

$('#reviewForm').addEventListener('submit', (e) => {
	e.preventDefault();
	const text = $('#reviewText').value.trim();
	if (!state.star) return alert('별점을 1~5점 중에서 골라 주세요.');
	if (!text) return alert('내용을 입력해 주세요.');
	const r = REVIEWS.find(x => x.id === state.editId);
	Object.assign(r, { star: state.star, text, edited: TODAY });
	closeModals();
	renderActivity();
	toast('리뷰를 수정했어요. (시안)');
});

$('#commentForm').addEventListener('submit', (e) => {
	e.preventDefault();
	const text = $('#commentText').value.trim();
	if (!text) return alert('내용을 입력해 주세요.');
	COMMENTS.find(x => x.id === state.editId).text = text;
	closeModals();
	renderActivity();
	toast('댓글을 수정했어요. (시안)');
});

$('#applyForm').addEventListener('submit', (e) => {
	e.preventDefault();
	if (!state.pick) return toast('신청할 시설을 골라 주세요.');
	const p = PLACES[state.kind].find(x => x.id === state.pick);
	APPLY_HISTORY.wait = [{ date: TODAY, kind: state.kind === 'food' ? '식당' : '주차장', name: p.name, state: 'wait' }];
	state.apply = 'wait';
	state.pick = null;
	$('#applyDemo').value = 'wait';
	renderApply();
	toast('신청했어요. 관리자가 확인하면 알려 드려요. (시안)');
});

$('#applySearch').addEventListener('input', renderApply);
$('#applyDemo').addEventListener('change', (e) => { state.apply = e.target.value; state.pick = null; renderApply(); });
$('#wdAgree').addEventListener('change', (e) => { $('#wdBtn').disabled = !e.target.checked; });

renderActivity();
renderPoint();
renderApply();
setTab(new URLSearchParams(location.search).get('tab') || 'info');

/* ---------- 서버에서 읽은 값 넣기 ---------- */
function applyMyPage(data) {
	state.counts = {
		review: data.activity.reviewCount, post: data.activity.postCount,
		comment: data.activity.commentCount, suggest: data.activity.inquiryCount
	};
	state.pointSummary = data.pointSummary;
	POINTS = data.pointTransactions.map(t => ({
		at: t.processedAt.replace(/\./g, '-'),
		kind: t.originalTransactionId != null ? 'cancel' : t.pointAmount > 0 ? 'give' : 'use',
		why: t.rewardType || t.sourceType || t.transactionType || '포인트',
		target: t.cancelReason || '',
		amount: t.pointAmount,
		bal: t.balanceAfter
	}));
	const stateOf = (code) => /APPROV/.test(code) ? 'ok' : /REJECT/.test(code) ? 'no' : 'wait';
	const hist = data.applications.map(a => ({
		date: a.createdAt.replace(/\./g, '-'),
		kind: /PARK/.test(a.placeType) ? '주차장' : '식당',
		name: a.facilityName,
		state: stateOf(a.approvalStatus)
	}));
	if (hist.length) {
		state.apply = hist[0].state;
		APPLY_HISTORY[state.apply] = hist;
	}
	renderActivity();
	renderPoint();
	renderApply();
}

fetch(PATH + '/member/mypage/data')
	.then(res => {
		if (!res.ok) throw new Error('HTTP ' + res.status);
		return res.json();
	})
	.then(applyMyPage)
	.catch(() => toast('내 활동과 포인트 정보를 불러오지 못했어요.'));
