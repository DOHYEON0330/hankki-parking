/* ==========================================================
   한끼주차 - 마이페이지 (내 정보, 회원탈퇴, 내 활동, 포인트, 업체 신청은 DB 값)
   순서도 기준: 내 정보 · 내 활동 · 내 포인트 · 업체 신청 · 회원탈퇴 · 로그아웃
   ========================================================== */

const NOW = new Date();
const TODAY = `${NOW.getFullYear()}-${String(NOW.getMonth() + 1).padStart(2, '0')}-${String(NOW.getDate()).padStart(2, '0')}`;

// 내 활동 목록 (서버에서 읽는다. hidden: 관리자가 숨긴 자료는 수정, 삭제 불가, F-29-02)
let REVIEWS = [];
let POSTS = [];
let COMMENTS = [];
let SUGGESTS = [];
let FAVORITES = [];

const PATH = document.body.dataset.path || '';
const BLOCKED = document.body.dataset.blocked === 'true';	// 차단 회원은 건의만 고칠 수 있다

// 포인트 거래는 선택 기간을 서버에서 조회하고 30건씩 더 읽는다.
const POINT_NOW = Number(document.body.dataset.point || 0);
let POINTS = [];
let pointVersion = 0, pointLoading = false, pointHasMore = false, pointBefore = null, pointError = false;
const KIND = { give: ['지급', 'success'], use: ['사용', 'info'], cancel: ['지급 취소', 'danger'] };
const POINT_WHY = { REVIEW: '리뷰 작성', REPORT: '현장 제보 인정', REPORT_GPS: 'GPS 통과 추가' };	// 거래의 원인 코드를 화면 이름으로 바꾼다 (F-30-04)

// 업체 신청 대상 시설 (서버에서 읽는다. linked: 이미 다른 계정과 연결된 시설)
let applyPlaces = [];		// 지금 검색어로 찾은 시설
let applySeq = 0;		// 늦게 온 이전 검색 결과를 버리기 위한 번호
let applyTimer = null;
const APPLY_PLACE_LIMIT = 30;	// 서버가 한 번에 보내는 수
const APPLY_STATE = {
	none: { badge: ['신청 없음', ''], step: -1, msg: '아직 신청한 업체가 없어요.', locked: false },
	wait: { badge: ['검토 대기', 'warning'], step: 1, msg: '관리자가 신청을 확인하고 있어요. 검토 중에는 새로 신청할 수 없어요.', locked: true },
	ok: { badge: ['승인', 'success'], step: 2, msg: '업체 계정으로 승인되었어요. 담당 시설은 업체 관리 화면에서 관리해요.', locked: true },
	no: { badge: ['반려', 'danger'], step: 2, msg: '신청이 반려되었어요. 내용을 확인한 뒤 다시 신청할 수 있어요.', locked: false },
	revoked: { badge: ['권한 회수', 'danger'], step: 2, msg: '업체 권한이 회수되었어요. 다시 신청할 수 있어요.', locked: false }
};

const state = { tab: 'info', act: 'review', favoriteKind: 'food', period: '1', kind: 'food', pick: null, pickPlace: null, apply: 'none', history: [], editId: null, star: 0, confirm: null };

const $ = (s) => document.querySelector(s);
const esc = (t) => String(t).replace(/[<>&"]/g, c => ({ '<': '&lt;', '>': '&gt;', '&': '&amp;', '"': '&quot;' }[c]));
const dot = (d) => d.replace(/-/g, '.');
const pt = (n) => (n > 0 ? '+' : '') + (n || 0).toLocaleString() + 'P';	// -0이 "-0P"로 보이지 않게 0으로 바꾼다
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

function renderFavorites() {
	const list = $('#favoriteList');
	if (!list) return;
	const restaurants = FAVORITES.filter(f => f.facilityType !== 'PARKING');
	const parkingLots = FAVORITES.filter(f => f.facilityType === 'PARKING');
	const foodCount = $('#cnt-favorite-food');
	const parkingCount = $('#cnt-favorite-park');
	if (foodCount) foodCount.textContent = restaurants.length;
	if (parkingCount) parkingCount.textContent = parkingLots.length;
	document.querySelectorAll('#favoriteTabs [data-favorite-kind]').forEach(button => {
		const selected = button.dataset.favoriteKind === state.favoriteKind;
		button.classList.toggle('on', selected);
		button.setAttribute('aria-selected', String(selected));
	});
	const favorites = state.favoriteKind === 'park' ? parkingLots : restaurants;
	if (!favorites.length) {
		list.innerHTML = state.favoriteKind === 'park'
			? '<li class="empty">저장한 주차장이 없어요.</li>'
			: '<li class="empty">저장한 식당이 없어요.</li>';
		return;
	}
	list.innerHTML = favorites.map(f => `
		<li>
			<div class="favorite-type">${f.facilityType === 'PARKING' ? 'P' : '🍽'}</div>
			<div class="favorite-body">
				<b>${esc(f.facilityName)}</b>
				<span>${f.facilityType === 'PARKING' ? '주차장' : '맛집'} · ${esc(f.address || '주소 정보 없음')}</span>
			</div>
			<div class="favorite-actions">
				<a class="btn line sm" href="${PATH}/map?place=${f.facilityType === 'PARKING' ? 'P' : 'R'}-${f.facilityId}">지도에서 보기</a>
				<button type="button" class="btn line sm" data-favorite-remove="${f.facilityId}">해제</button>
			</div>
		</li>`).join('');
}

function removeFavorite(facilityId, button) {
	button.disabled = true;
	fetch(`${PATH}/member/favorites/api/${encodeURIComponent(facilityId)}`, { method: 'DELETE' })
		.then(res => res.json().catch(() => ({})).then(data => {
			if (!res.ok) throw new Error(data.message || '즐겨찾기를 해제하지 못했어요.');
			return data;
		}))
		.then(() => {
			FAVORITES = FAVORITES.filter(f => String(f.facilityId) !== String(facilityId));
			renderFavorites();
			toast('즐겨찾기를 해제했어요.');
		})
		.catch(err => toast(err.message))
		.finally(() => { button.disabled = false; });
}

/* ---------- 내 정보 ---------- */
const bytes = (t) => new TextEncoder().encode(t).length;	// DB 칸의 크기는 바이트로 잰다

// 닉네임 칸에서 벗어나면 다른 회원이 쓰는지 알려 준다. 최종 확인은 저장할 때 서버가 한다
if ($('#infoNick')) {
	$('#infoNick').addEventListener('change', () => {
		const nickname = $('#infoNick').value.trim();
		if (!nickname) return;
		fetch(`${PATH}/member/check-nickname?nickname=${encodeURIComponent(nickname)}`)
			.then(res => {
				if (!res.ok) throw new Error('HTTP ' + res.status);
				return res.json();
			})
			.then(data => {
				if ($('#infoNick').value.trim() === nickname) $('#infoError').textContent = data.available ? '' : data.message;
			})
			.catch(() => {});	// 확인하지 못해도 저장할 때 서버가 다시 본다
	});
}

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
		$('#actList').innerHTML = `<li class="empty">${empty[state.act]}</li>`;
	} else if (state.act === 'review') {
		$('#actList').innerHTML = REVIEWS.map(r => {
			const next = addDays(r.date, 30);
			const tip = next > TODAY ? `<p class="tip">이 식당에는 ${dot(next)}부터 새 리뷰를 쓸 수 있어요.</p>` : '';
			return `
			<li class="${r.hidden ? 'is-hidden' : ''}">
				<div class="thumb food">${esc(r.place.charAt(0))}</div>
				<div class="body">
					<div class="top">${esc(r.place)}${r.cat ? ` <span class="badge food">${esc(r.cat)}</span>` : ''}${r.hidden ? '<span class="badge danger">숨김 처리됨</span>' : ''}</div>
					<div class="meta">${stars(r.star)} · ${dot(r.date)} 작성${r.edited ? ` · ${dot(r.edited)} 수정` : ''}</div>
					<p class="text">${esc(r.text)}</p>
					${r.hidden ? '<p class="hidden-note">운영 정책에 따라 숨겨진 리뷰예요. 다른 사람에게 보이지 않고 수정할 수 없어요.</p>' : tip}
				</div>
				${r.hidden || BLOCKED ? '' : `<div class="acts">
					<button type="button" class="btn line sm" data-edit-review="${r.id}">수정</button>
					<button type="button" class="btn line sm" data-del="review" data-id="${r.id}">삭제</button>
				</div>`}
			</li>`;
		}).join('');
	} else if (state.act === 'post') {
		$('#actList').innerHTML = POSTS.map(p => `
			<li class="${p.hidden ? 'is-hidden' : ''}">
				<div class="body">
					<div class="top"><span class="badge info">${esc(p.board)}</span> ${p.hidden ? `${esc(p.title)} <span class="badge danger">숨김 처리됨</span>` : `<a href="${PATH}/post/view?postId=${p.id}">${esc(p.title)}</a>`}</div>
					<div class="meta">${dot(p.date)} 작성${p.edited ? ` · ${dot(p.edited)} 수정` : ''} · 댓글 ${p.comments}개</div>
					${p.hidden ? '<p class="hidden-note">운영 정책에 따라 숨겨진 글이에요. 다른 사람에게 보이지 않고 수정할 수 없어요.</p>' : ''}
				</div>
				${p.hidden || BLOCKED ? '' : `<div class="acts">
					<a href="${PATH}/post/edit?postId=${p.id}" class="btn line sm">수정</a>
					<button type="button" class="btn line sm" data-del="post" data-id="${p.id}">삭제</button>
				</div>`}
			</li>`).join('');
	} else if (state.act === 'comment') {
		$('#actList').innerHTML = COMMENTS.map(c => `
			<li class="${c.hidden ? 'is-hidden' : ''}">
				<div class="body">
					<div class="meta">원글 · <a href="${PATH}/post/view?postId=${c.postSeq}#comments">${esc(c.post)}</a>${c.hidden ? ' <span class="badge danger">숨김 처리됨</span>' : ''}</div>
					<p class="text">${esc(c.text)}</p>
					<div class="meta">${dot(c.date)} 작성${c.edited ? ` · ${dot(c.edited)} 수정` : ''}</div>
					${c.hidden ? '<p class="hidden-note">운영 정책에 따라 숨겨진 댓글이에요. 다른 사람에게 보이지 않고 수정할 수 없어요.</p>' : ''}
				</div>
				${c.hidden || BLOCKED ? '' : `<div class="acts">
					<button type="button" class="btn line sm" data-edit-comment="${c.id}">수정</button>
					<button type="button" class="btn line sm" data-del="comment" data-id="${c.id}">삭제</button>
				</div>`}
			</li>`).join('');
	} else {
		$('#actList').innerHTML = SUGGESTS.map(s => `
			<li>
				<div class="body">
					<div class="top"><a href="${PATH}/inquiry/view?inquiryId=${s.id}">${esc(s.title)}</a>
						<span class="badge ${s.open ? '' : 'warning'}">${s.open ? '공개' : '비공개'}</span>
						<span class="badge ${s.answer ? 'success' : ''}">${s.answer ? '답변 완료' : '답변 대기'}</span>
					</div>
					<div class="meta">${dot(s.date)} 작성${s.edited ? ` · ${dot(s.edited)} 수정` : ''}</div>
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

	$('#pointNow').textContent = POINT_NOW.toLocaleString() + 'P';
	$('#pointNow').classList.toggle('minus', POINT_NOW < 0);
	$('#sidePoint').textContent = POINT_NOW.toLocaleString() + 'P';
	$('#sidePoint').classList.toggle('minus', POINT_NOW < 0);
	$('#pointIn').textContent = state.pointSummary ? pt(state.pointSummary.monthEarned) : '—';
	$('#pointCancel').textContent = state.pointSummary ? pt(-state.pointSummary.monthCanceled) : '—';

	document.querySelectorAll('#period button').forEach(b => b.classList.toggle('on', b.dataset.period === state.period));
	const shown = rows;
	$('#pointRows').innerHTML = shown.length ? shown.map(r => `
		<tr>
			<td>${dot(r.at)}</td>
			<td class="desc">${esc(r.why)}<span class="why">${esc(r.target)}</span></td>
			<td><span class="badge ${KIND[r.kind][1]}">${KIND[r.kind][0]}</span></td>
			<td class="num ${r.amount > 0 ? 'plus' : 'minus'}">${pt(r.amount)}</td>
			<td class="num">${r.bal.toLocaleString()}P</td>
		</tr>`).join('') : '<tr><td colspan="5" class="empty">' + (pointLoading ? '거래 내역을 불러오는 중이에요.' : pointError ? '거래 내역을 불러오지 못했어요.' : '이 기간에 거래 내역이 없어요.') + '</td></tr>';
	$('#pointStatus').textContent = pointLoading ? '불러오는 중…' : pointError ? '불러오지 못했어요. 다시 시도해 주세요.' : POINTS.length ? POINTS.length + '건 표시' : '';
	$('#pointMore').classList.toggle('hide', !pointHasMore && !pointError);
	$('#pointMore').disabled = pointLoading;
	$('#pointMore').textContent = pointError ? '다시 시도' : '더 보기';
}

function pointOf(t) {
	return {
		id: t.transactionId, at: t.processedAt.replace(/\./g, '-'),
		kind: t.originalTransactionId != null ? 'cancel' : t.pointAmount > 0 ? 'give' : 'use',
		why: POINT_WHY[t.rewardType || t.sourceType] || t.rewardType || t.sourceType || t.transactionType || '포인트',
		target: [t.targetName, t.cancelReason].filter(Boolean).join(' · '), amount: t.pointAmount, bal: t.balanceAfter
	};
}

function loadPoints(reset) {
	if (reset) {
		pointVersion++; pointLoading = false; pointHasMore = false; pointBefore = null; POINTS = [];
	}
	if (pointLoading) return;
	const version = pointVersion;
	const query = new URLSearchParams({ months: state.period });
	if (pointBefore != null) query.set('before', pointBefore);
	pointLoading = true; pointError = false;
	renderPoint();
	return fetch(PATH + '/member/mypage/points?' + query)
		.then(res => {
			if (!res.ok) throw new Error('HTTP ' + res.status);
			return res.json();
		})
		.then(page => {
			if (version !== pointVersion) return;
			const known = new Set(POINTS.map(p => p.id));
			POINTS = POINTS.concat(page.transactions.filter(t => !known.has(t.transactionId)).map(pointOf));
			pointBefore = page.nextBeforeId;
			pointHasMore = page.hasMore;
		})
		.catch(() => { if (version === pointVersion) pointError = true; })
		.finally(() => {
			if (version !== pointVersion) return;
			pointLoading = false; renderPoint();
		});
}

/* ---------- 업체 신청 ---------- */
function renderApply() {
	const st = APPLY_STATE[state.apply];
	$('#applyBadge').textContent = st.badge[0];
	$('#applyBadge').className = 'badge ' + st.badge[1];
	document.querySelectorAll('#applySteps li').forEach((li, i) => {
		li.className = i < st.step ? 'done' : i === st.step ? 'now' : '';
	});
	// 화면에서도 막고, 저장할 때 서버가 다시 확인한다
	const blocked = document.body.dataset.blocked === 'true';
	const hasRole = document.body.dataset.role !== 'member';
	let msg = st.msg;
	if (blocked) msg = '차단된 계정은 업체를 신청할 수 없어요.';
	else if (hasRole && state.apply !== 'ok') msg = '이미 업체나 관리자 권한이 있는 계정이에요.';
	$('#applyMsg').innerHTML = esc(msg) + (state.apply === 'ok' ? '<a href="#">업체 관리 홈 ›</a>' : '');
	$('#applyForm').classList.toggle('locked', st.locked || blocked || hasRole);

	document.querySelectorAll('#applyKind button').forEach(b => b.classList.toggle('on', b.dataset.kind === state.kind));
	renderApplyPick();
	$('#applyPicked').textContent = state.pickPlace ? `선택한 시설: ${state.pickPlace.name}` : '선택한 시설이 없어요.';
	$('#applyFacilityId').value = state.pickPlace ? state.pickPlace.id : '';

	const hist = state.history;
	$('#applyHistory').innerHTML = hist.length ? hist.map(h => `
		<li>
			<div class="body">
				<div class="top">${esc(h.name)} <span class="badge">${h.kind}</span> <span class="badge ${APPLY_STATE[h.state].badge[1]}">${APPLY_STATE[h.state].badge[0]}</span></div>
				<div class="meta">${dot(h.date)} 신청</div>
				${h.note ? `<p class="text">${esc(h.note)}</p>` : ''}
			</div>
		</li>`).join('') : '<li class="empty">신청 내역이 없어요.</li>';
}

function renderApplyPick() {
	const list = applyPlaces;
	const more = list.length >= APPLY_PLACE_LIMIT ? '<li class="empty">시설이 더 있어요. 이름이나 주소를 더 입력해 주세요.</li>' : '';
	$('#applyPick').innerHTML = list.length ? list.map(p => `
		<li class="${p.linked ? 'off' : ''} ${state.pick === p.id ? 'on' : ''}" ${p.linked ? '' : `data-pick="${p.id}"`}>
			<b>${esc(p.name)}</b>${p.linked ? ' <span class="badge">다른 계정과 연결됨</span>' : ''}
			<span class="addr">${esc(p.addr)}</span>
		</li>`).join('') + more : '<li class="empty">찾는 시설이 없어요.</li>';
}

function loadApplyPlaces() {	// 지금 종류와 검색어에 맞는 시설을 서버에서 찾는다
	const seq = ++applySeq;
	const params = new URLSearchParams({ kind: state.kind, keyword: $('#applySearch').value.trim() });
	return fetch(`${PATH}/member/apply-places?${params}`)
		.then(res => {
			if (!res.ok) throw new Error('HTTP ' + res.status);
			return res.json();
		})
		.then(list => {
			if (seq !== applySeq) return;
			applyPlaces = list.map(f => ({ id: String(f.facilityId), name: f.facilityName, addr: f.address || '', linked: f.linked }));
			renderApplyPick();
		})
		.catch(() => {
			if (seq === applySeq) $('#applyPick').innerHTML = '<li class="empty">시설을 불러오지 못했어요. 잠시 후 다시 시도해 주세요.</li>';
		});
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

// 값을 숨은 폼에 담아 서버로 보낸다. 처리가 끝나면 서버가 내 활동으로 돌려보낸다
function sendForm(action, fields) {
	if (state.submitting) return;
	state.submitting = true;
	const form = document.createElement('form');
	form.method = 'post';
	form.action = PATH + action;
	Object.keys(fields).forEach(name => {
		const input = document.createElement('input');
		input.type = 'hidden';
		input.name = name;
		input.value = fields[name];
		form.appendChild(input);
	});
	document.body.appendChild(form);
	form.submit();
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
	if ((el = t.closest('#favoriteTabs [data-favorite-kind]'))) { state.favoriteKind = el.dataset.favoriteKind; return renderFavorites(); }
	if ((el = t.closest('[data-favorite-remove]'))) return removeFavorite(el.dataset.favoriteRemove, el);
	if ((el = t.closest('[data-act]'))) { state.act = el.dataset.act; return renderActivity(); }
	if ((el = t.closest('[data-period]'))) { state.period = el.dataset.period; return loadPoints(true); }
	if (t.closest('#pointMore')) return loadPoints(false);
	if ((el = t.closest('[data-kind]'))) { state.kind = el.dataset.kind; state.pick = null; state.pickPlace = null; applyPlaces = []; renderApply(); return loadApplyPlaces(); }
	if ((el = t.closest('[data-pick]'))) { state.pick = el.dataset.pick; state.pickPlace = applyPlaces.find(p => p.id === state.pick) || null; return renderApply(); }

	if ((el = t.closest('[data-edit-review]'))) {
		const r = REVIEWS.find(x => String(x.id) === el.dataset.editReview);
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
		state.editPost = c.postSeq;
		$('#commentText').value = c.text;
		return openModal('commentModal');
	}
	if ((el = t.closest('[data-del]'))) {
		const kind = el.dataset.del;
		const id = el.dataset.id;
		// [이름, 을/를, 은/는]
		const NAME = { review: ['리뷰', '를', '는'], post: ['게시글', '을', '은'], comment: ['댓글', '을', '은'] };
		const [name, obj, topic] = NAME[kind];
		return confirmBox(`${name}${obj} 삭제할까요?`, `삭제한 ${name}${topic} 다른 화면에서도 보이지 않아요.`, '삭제', () => {
			if (kind === 'review') return sendForm('/member/mypage/review/delete', { reviewId: id });
			if (kind === 'post') return sendForm('/post/delete', { postId: id, back: 'mypage' });
			const c = COMMENTS.find(x => String(x.id) === id);
			sendForm('/post/comment/delete', { postId: c.postSeq, commentId: id, back: 'mypage' });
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
	if (!state.star) return showNotice('별점을 1~5점 중에서 골라 주세요.');
	if (!text) return showNotice('내용을 입력해 주세요.');
	sendForm('/member/mypage/review/edit', { reviewId: state.editId, score: state.star, content: text });
});

$('#commentForm').addEventListener('submit', (e) => {
	e.preventDefault();
	const text = $('#commentText').value.trim();
	if (!text) return showNotice('내용을 입력해 주세요.');
	sendForm('/post/comment/edit', { postId: state.editPost, commentId: state.editId, content: text, back: 'mypage' });
});

$('#applyForm').addEventListener('submit', (e) => {
	const proof = $('#applyProof').value.trim();
	let err = '';
	if (!state.pick) err = '신청할 시설을 골라 주세요.';
	else if (!proof) err = '증빙 내용을 입력해 주세요.';
	else if (bytes(proof) > 1000) err = '증빙 내용이 너무 길어요. 한글은 333자까지 쓸 수 있어요.';
	if (err) {
		e.preventDefault();
		toast(err);
	}
});

$('#applySearch').addEventListener('input', () => {
	clearTimeout(applyTimer);
	applyTimer = setTimeout(loadApplyPlaces, 300);
});
$('#applySearch').addEventListener('keydown', (e) => { if (e.key === 'Enter') e.preventDefault(); });	// 검색칸의 Enter로 신청되지 않게 한다
$('#wdAgree').addEventListener('change', (e) => { $('#wdBtn').disabled = !e.target.checked; });

const firstAct = new URLSearchParams(location.search).get('act');
if (['review', 'post', 'comment', 'suggest'].includes(firstAct)) state.act = firstAct;	// 내 활동에서 고친 뒤 보던 목록으로 돌아온다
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
	const ymdOf = (d) => (d ? d.replace(/\./g, '-') : '');
	REVIEWS = data.reviews.map(r => ({
		id: r.reviewId, place: r.facilityName, cat: r.foodType, star: r.score, text: r.content, hidden: r.hidden,
		date: ymdOf(r.createdAt), edited: ymdOf(r.updatedAt)
	}));
	POSTS = data.posts.map(p => ({
		id: p.postId, board: p.postType === 'SHARE' ? '공유' : '질문', title: p.title, comments: p.commentCount, hidden: p.hidden,
		date: ymdOf(p.createdAt), edited: ymdOf(p.updatedAt)
	}));
	COMMENTS = data.comments.map(c => ({
		id: c.commentId, postSeq: c.postId, post: c.postTitle, text: c.content, hidden: c.hidden,
		date: ymdOf(c.createdAt), edited: ymdOf(c.updatedAt)
	}));
	SUGGESTS = data.inquiries.map(s => ({
		id: s.inquiryId, title: s.title, open: s.open, answer: s.answer,
		date: ymdOf(s.createdAt), edited: ymdOf(s.updatedAt)
	}));
	FAVORITES = data.favorites || [];
	state.pointSummary = data.pointSummary;
	const stateOf = (code) => /APPROV/.test(code) ? 'ok' : /REJECT/.test(code) ? 'no' : /REVOK/.test(code) ? 'revoked' : 'wait';
	state.history = data.applications.map(a => ({
		date: a.createdAt.replace(/\./g, '-'),
		kind: /PARK/.test(a.placeType) ? '주차장' : '식당',
		name: a.facilityName,
		state: stateOf(a.approvalStatus),
		note: a.reviewNote
	}));
	if (state.history.length) state.apply = state.history[0].state;
	renderActivity();
	renderFavorites();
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
loadApplyPlaces();
loadPoints(true);

// 중복 저장을 막고, 뒤로 가기로 돌아오면 다시 제출할 수 있게 한다.
document.addEventListener('submit', e => {
	if (e.defaultPrevented) return;
	if (state.submitting) { e.preventDefault(); return; }
	state.submitting = true;
});
window.addEventListener('pageshow', () => { state.submitting = false; });
