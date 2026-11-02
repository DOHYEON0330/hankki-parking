/* ==========================================================
   한끼주차 - 사용자 메인 (화면 확인용 시연 데이터)
   순서도 기준: 맛집찾기 · 주차장찾기 · 상세 · 그룹톡(자유 채팅 · 현장 제보)
   ========================================================== */

// 맛집 (x, y: 시안 지도 위 위치 %)
// 필터 속성은 확인된 값만 true. 값이 없으면(null) 만족한 것으로 보지 않음 (F-10-01)
const FOODS = [
	{ id: 'R-1', name: '한끼 파스타', cat: '양식', emoji: '🍝', rate: 4.8, review: 1234, x: 45, y: 46,
	  addr: '서울 성동구 성수동2가 289', hours: '11:30 ~ 21:30', tel: '02-000-1001',
	  attr: { open: true, group: true, room: false, baby: true, stroller: true, pet: false },
	  crowd: { level: '보통', count: 3, time: 6, wait: 10 },
	  menu: [['트러플 크림 파스타', 18000, '대표 메뉴'], ['봉골레', 16000, ''], ['마르게리타 피자', null, '가격은 매장에 문의']],
	  news: [['평일 런치 세트 시작', '10-25'], ['10월 휴무 안내', '10-01']] },
	{ id: 'R-2', name: '성수 브런치카페', cat: '카페', emoji: '🥞', rate: 4.7, review: 523, x: 58, y: 30,
	  addr: '서울 성동구 성수동1가 13', hours: '09:00 ~ 18:00', tel: '02-000-1002',
	  attr: { open: true, group: false, room: false, baby: true, stroller: null, pet: true },
	  crowd: { level: '혼잡', count: 5, time: 3, wait: 25 },
	  menu: [['에그 베네딕트', 15000, ''], ['프렌치 토스트', 13000, '']], news: [] },
	{ id: 'R-3', name: '골목 돈까스', cat: '일식', emoji: '🍛', rate: 4.6, review: 892, x: 30, y: 58,
	  addr: '서울 성동구 성수동2가 301', hours: '11:00 ~ 20:30', tel: '02-000-1003',
	  attr: { open: true, group: true, room: true, baby: null, stroller: null, pet: false },
	  crowd: null,
	  menu: [['등심 돈까스', 11000, ''], ['치즈 돈까스', 13000, '']], news: [['신메뉴 치즈 돈까스', '10-20']] },
	{ id: 'R-4', name: '성수 소곱창', cat: '한식', emoji: '🍲', rate: 4.5, review: 320, x: 72, y: 22,
	  addr: '서울 성동구 성수동1가 685', hours: '17:00 ~ 02:00', tel: '02-000-1004',
	  attr: { open: false, group: true, room: true, baby: false, stroller: false, pet: false },
	  crowd: null,
	  menu: [['소곱창 구이', 22000, '']], news: [] },
	{ id: 'R-5', name: '서울숲 숯불갈비', cat: '고기', emoji: '🥩', rate: 4.5, review: 610, x: 56, y: 44,
	  addr: '서울 성동구 성수동1가 668', hours: '11:30 ~ 22:00', tel: '02-000-1005',
	  attr: { open: true, group: true, room: true, baby: true, stroller: true, pet: false },
	  crowd: { level: '여유', count: 2, time: 12, wait: null },
	  menu: [['돼지갈비', 16000, ''], ['냉면', 8000, '']], news: [] },
	{ id: 'R-6', name: '성수 떡볶이', cat: '분식', emoji: '🍢', rate: null, review: 0, x: 48, y: 36,
	  addr: '서울 성동구 성수동2가 277', hours: '10:30 ~ 21:00', tel: null,
	  attr: { open: true, group: null, room: null, baby: null, stroller: null, pet: null },
	  crowd: null,
	  menu: [], news: [] }
];

// 주차장
// floor: 업체가 도면을 등록했는지. total은 도면 면수, apiTotal은 공공데이터 면수
// mode: 업체 현황 입력 방식 - seat(자리별, 도면 필요) / count(빈자리 수) / yesno(있음·없음) / expired(20분 지남) / none(입력 없음)
// 도면이 없어도 빈자리 수 · 있음·없음은 입력할 수 있음 (F-23-03)
const PARKS = [
	{ id: 'P-1', name: '성수역 공영주차장', type: '공영', x: 40, y: 38, floor: true, total: 36, apiTotal: 40, mode: 'seat', free: 14, updated: 4,
	  fee: '5분 250원 · 1일 최대 20,000원', hours: '24시간', tel: '02-2290-0001',
	  attr: { free: false, large: false, now: true },
	  crowdMember: { level: '보통', count: 3, time: 5 }, crowdOwner: { level: '보통', time: 14 } },
	{ id: 'P-2', name: '서울숲 주차장', type: '공영', x: 60, y: 50, floor: true, total: 100, apiTotal: 98, mode: 'count', free: 18, updated: 9,
	  fee: '10분 300원 · 1일 최대 15,000원', hours: '06:00 ~ 24:00', tel: '02-2290-0002',
	  attr: { free: false, large: true, now: true },
	  crowdMember: { level: '혼잡', count: 4, time: 2 }, crowdOwner: { level: '혼잡', time: 30 } },
	{ id: 'P-3', name: '뚝섬 제1주차장', type: '공영', x: 70, y: 70, floor: true, total: 80, apiTotal: 80, mode: 'yesno', has: true, updated: 12,
	  fee: '5분 250원', hours: '24시간', tel: null,
	  attr: { free: false, large: true, now: true },
	  crowdMember: null, crowdOwner: { level: '여유', time: 40 } },
	{ id: 'P-4', name: '성수2가 제3주차장', type: '공영', x: 24, y: 70, floor: true, total: 90, apiTotal: 90, mode: 'expired', updated: 35,
	  fee: '5분 200원', hours: '24시간', tel: null,
	  attr: { free: null, large: null, now: true },
	  crowdMember: null, crowdOwner: null },
	{ id: 'P-5', name: '성수동 무료 공영주차장', type: '공영', x: 36, y: 26, floor: false, total: null, apiTotal: 24, mode: 'count', free: 9, updated: 6,
	  fee: '무료', hours: '09:00 ~ 18:00', tel: null,
	  attr: { free: true, large: false, now: true },
	  crowdMember: { level: '여유', count: 1, time: 8 }, crowdOwner: null },
	{ id: 'P-6', name: '응봉 공영주차장', type: '공영', x: 18, y: 44, floor: false, total: null, apiTotal: 64, mode: 'none',
	  fee: '5분 150원', hours: '24시간', tel: null,
	  attr: { free: false, large: null, now: true },
	  crowdMember: null, crowdOwner: null }
];

const FOOD_FILTERS = [['open', '영업 중'], ['rate', '평점 4.5 이상'], ['group', '단체석'], ['room', '개별 룸'], ['baby', '유아용 의자'], ['stroller', '유모차'], ['pet', '반려동물']];
// now: 지금이 운영시간 안인지 (빈자리 여부와는 다름)
const PARK_FILTERS = [['free', '무료 주차'], ['large', '대형차'], ['now', '지금 운영 중']];

const TALKS = {
	food: [
		{ who: '맛집러버', time: '12:24', text: '지금 대기 몇 팀인가요?' },
		{ who: '파스타왕', time: '12:26', text: '혼잡도 보통 · 대기 10분', report: true, gps: true },
		{ who: '한끼 파스타', time: '12:27', text: '평일 런치 세트 오늘 2시까지 주문 가능합니다.', owner: true },
		{ who: 'hong', time: '12:28', text: '감사합니다! 지금 가볼게요', gps: true, state: 'sent' },
		{ who: 'hong', time: '12:29', text: '주차는 어디가 가까워요?', state: 'fail' }
	],
	park: [
		{ who: '주차하는곰', time: '14:02', text: '혼잡도 보통 · 자리 있음', report: true, gps: true },
		{ who: '성수산책', time: '14:04', text: '입구가 큰길 쪽인가요?' },
		{ who: '성수역 공영주차장', time: '14:05', text: '건물 동쪽 입구를 이용해 주세요.', owner: true },
		{ who: 'hong', time: '14:07', text: '들어가는 줄은 없어요', gps: true, state: 'sent' }
	]
};

const state = { mode: 'food', filters: {}, selected: 'R-1', show: 'all', radius: 500, zoom: 1, tab: 0, floor: 0, chatFor: null, report: {}, star: 0 };

const $ = (s) => document.querySelector(s);
const won = (n) => n == null ? '가격 정보 없음' : n.toLocaleString() + '원';
const km = (m) => m >= 1000 ? (m / 1000).toFixed(1) + 'km' : m + 'm';
const esc = (t) => String(t).replace(/[<>&"]/g, c => ({ '<': '&lt;', '>': '&gt;', '&': '&amp;', '"': '&quot;' }[c]));

// 로그인 상태 (main.jsp body의 data 값). 화면 표시용이고, 실제 권한 확인은 서버에서 다시 함
const AUTH = {
	path: document.body.dataset.path || '',
	login: document.body.dataset.login === 'true',
	blocked: document.body.dataset.blocked === 'true',
	nick: document.body.dataset.nick || ''
};
const canWrite = () => AUTH.login && !AUTH.blocked;
const loginUrl = (back) => AUTH.path + '/auth/login?back=' + encodeURIComponent(back);
const isMine = (m) => AUTH.login && m.who === AUTH.nick;
// 쓰기를 막을 때 보여 줄 안내 (비회원은 로그인 버튼). what은 조사까지 넣어 넘김 (예: '채팅을')
function lockHtml(what, back) {
	if (!AUTH.login) return `<span>로그인하면 ${what} 쓸 수 있어요.</span><a href="${loginUrl(back)}" class="btn primary sm">로그인</a>`;
	return `<span>차단된 계정은 ${what} 쓸 수 없어요. 읽기는 할 수 있어요.</span>`;
}

// 시안 지도 좌표 → 직선거리(m)
const gap = (a, b) => Math.round(Math.hypot(a.x - b.x, a.y - b.y) * 22);
const all = () => [...FOODS, ...PARKS];
const byId = (id) => all().find(p => p.id === id);
const isFood = (p) => p.id.startsWith('R-');

/* ---------- 주차 현황 표시 (F-24) ---------- */
// 전체 면수: 도면이 있으면 도면 면수, 없으면 공공데이터 면수
const totalOf = (p) => p.floor ? p.total : p.apiTotal;
function availHtml(p) {
	if (p.mode === 'seat' || p.mode === 'count') {
		const pct = Math.round(p.free / totalOf(p) * 100);
		return `<span class="avail">빈자리 ${p.free}<small> / ${totalOf(p)}면 · ${pct}%</small></span>`;
	}
	if (p.mode === 'yesno') return `<span class="avail">${p.has ? '빈자리 있음' : '빈자리 없음'}</span>`;
	if (p.mode === 'expired') return `<span class="avail none">최신 주차 현황 없음 · ${p.updated}분 전 갱신</span>`;
	return `<span class="avail none">주차 현황 정보 없음</span>`;
}
function pinText(p) {
	if (p.mode === 'seat' || p.mode === 'count') return `${p.free}/${totalOf(p)}`;
	if (p.mode === 'yesno') return p.has ? '있음' : '없음';
	return '-';
}
const hasLive = (p) => ['seat', 'count', 'yesno'].includes(p.mode);

function crowdBadge(level) {
	const cls = { '여유': 'success', '보통': 'warning', '혼잡': 'danger' }[level];
	return `<span class="badge ${cls}">${level}</span>`;
}

/* ---------- 목록 ---------- */
function renderFilters() {
	const list = state.mode === 'food' ? FOOD_FILTERS : PARK_FILTERS;
	$('#filterRow').innerHTML = list.map(([k, label]) => `<button type="button" class="${state.filters[k] ? 'on' : ''}" data-filter="${k}">${label}</button>`).join('');
	$('#filterRow').scrollLeft = 0;
	updateFilterNav();
}

function currentList() {
	const q = $('#searchInput').value.trim();
	let list = state.mode === 'food' ? [...FOODS] : [...PARKS];
	Object.keys(state.filters).filter(k => state.filters[k]).forEach(k => {
		list = list.filter(p => k === 'rate' ? (p.rate != null && p.rate >= 4.5) : p.attr[k] === true);
	});
	if (q) list = list.filter(p => p.name.includes(q) || (p.addr || '').includes(q));
	// 이용자 위치는 쓰지 않음. 거리순은 시설을 고른 뒤 '주변 장소'에서만 (F-09-01)
	return list;
}

// 선택한 식당 반경 안 주차장 (F-06-02)
function nearParkIds() {
	const sel = byId(state.selected);
	if (!sel || !isFood(sel)) return [];
	return PARKS.filter(p => gap(p, sel) <= state.radius).map(p => p.id);
}

// 화면 움직임: 내용이 바뀔 때만 한 번 (같은 내용을 다시 그릴 때는 움직이지 않음)
const motion = { listKey: '', detailId: null, pinId: null };

function renderList() {
	const list = currentList();
	const near = nearParkIds();
	$('#listCount').textContent = list.length;
	if (!list.length) {
		motion.listKey = '';
		$('#placeList').innerHTML = `<li class="empty">조건에 맞는 장소가 없어요.<br>필터를 해제하거나 지도를 옮겨 보세요.</li>`;
		return;
	}
	const key = list.map(p => p.id).join(',');
	const enter = key !== motion.listKey;
	motion.listKey = key;
	$('#placeList').innerHTML = list.map((p, i) => {
		const on = state.selected === p.id ? 'on' : '';
		// 목록이 바뀌었을 때만 위에서부터 차례로 나타남 (10번째 이후는 같은 때)
		const cls = enter ? 'in' : '';
		const sty = enter ? ` style="--i:${Math.min(i, 10)}"` : '';
		if (isFood(p)) {
			const chips = FOOD_FILTERS.filter(([k]) => k !== 'rate' && k !== 'open' && p.attr[k]).map(([, l]) => `<span class="chip">${l}</span>`).join('');
			return `
			<li class="place ${on} ${cls}"${sty} data-id="${p.id}">
				<div class="thumb food">${p.emoji}</div>
				<div class="body">
					<div class="name"><span>${p.name}</span><span class="badge food">${p.cat}</span></div>
					<div class="line">${p.rate != null ? `<span class="star">★</span> ${p.rate} (${p.review.toLocaleString()})` : '리뷰 없음'}</div>
					<div class="line">${p.attr.open ? '영업 중' : '영업 전'}${p.crowd ? ` · 혼잡도 ${p.crowd.level} (${p.crowd.count}명 제보)` : ''}</div>
					${chips ? `<div class="chips">${chips}</div>` : ''}
				</div>
			</li>`;
		}
		return `
		<li class="place ${on} ${cls}"${sty} data-id="${p.id}">
			<div class="thumb park">P</div>
			<div class="body">
				<div class="name"><span>${p.name}</span><span class="badge park">${p.type}</span></div>
				<div class="line">${availHtml(p)}</div>
				<div class="line">${p.hours}${p.floor ? '' : ' · 도면 미등록'}${near.includes(p.id) ? ' · <span class="near-mark">식당 반경 안</span>' : ''}</div>
			</div>
		</li>`;
	}).join('');
}

/* ---------- 지도 ---------- */
function renderMap() {
	const visible = currentList().map(p => p.id);
	const near = nearParkIds();
	const items = [];
	if (state.show !== 'park') FOODS.forEach(f => items.push(f));
	if (state.show !== 'food') PARKS.forEach(p => items.push(p));
	// 새로 고른 마커만 한 번 튐
	const pop = state.selected !== motion.pinId;
	motion.pinId = state.selected;

	$('#markers').innerHTML = items.map(p => {
		const kind = isFood(p) ? 'food' : 'park';
		const dim = kind === state.mode && !visible.includes(p.id) ? 'dim' : '';
		const on = state.selected === p.id ? (pop ? 'on pop' : 'on') : '';
		if (kind === 'food') {
			return `<div class="mk food ${on} ${dim}" style="left:${p.x}%;top:${p.y}%;" data-id="${p.id}"><div class="pin"><i>${p.emoji}</i>${p.name}</div></div>`;
		}
		return `<div class="mk park ${hasLive(p) ? '' : 'none'} ${near.includes(p.id) ? 'near' : ''} ${on} ${dim}" style="left:${p.x}%;top:${p.y}%;" data-id="${p.id}"><div class="pin"><i>P</i>${pinText(p)}</div></div>`;
	}).join('');

	// 반경 원은 식당을 골랐을 때만 (시안 지도 기준 2km = 지도 너비 약 90%)
	const sel = byId(state.selected);
	const r = $('#radius');
	if (sel && isFood(sel)) {
		const size = state.radius / 2000 * 90;
		Object.assign(r.style, { display: 'block', left: sel.x + '%', top: sel.y + '%', width: size + '%', aspectRatio: '1' });
	} else {
		r.style.display = 'none';
	}
	$('#mapLayer').style.transform = `scale(${state.zoom})`;
}

/* ---------- 상세 ---------- */
function tabs(names) {
	return `<div class="d-tabs">${names.map((n, i) => `<button type="button" class="${i === state.tab ? 'on' : ''}" data-tab="${i}">${n}</button>`).join('')}</div>`;
}

function renderDetail() {
	const p = byId(state.selected);
	const close = `<button type="button" class="d-close" id="detailClose" title="닫기">×</button>`;
	// 다른 시설을 골랐을 때만 패널 전체가 들어옴. 탭을 바꿀 때는 내용만 바뀜
	const enter = !!p && p.id !== motion.detailId;
	motion.detailId = p ? p.id : null;
	$('#detail').classList.toggle('enter', enter);
	if (!p) return $('#detail').innerHTML = '';
	$('#detail').innerHTML = close + (isFood(p) ? foodDetail(p) : parkDetail(p));
}

function foodDetail(f) {
	const names = ['기본정보', `리뷰 ${f.review ? f.review.toLocaleString() : ''}`.trim(), '메뉴', '사진', '소식', '주변 주차장'];
	let body = '';
	if (state.tab === 0) {
		body = `
		<div class="sec-title">혼잡도 <span class="sub">최근 20분 회원 제보</span></div>
		${f.crowd
			? `<div class="box"><div class="head"><span>회원 제보 · ${f.crowd.count}명</span><span>${f.crowd.time}분 전 갱신</span></div>
				${crowdBadge(f.crowd.level)}${f.crowd.wait != null ? ` <span class="sub">대기 약 ${f.crowd.wait}분</span>` : ''}</div>`
			: `<div class="box"><div class="head"><span>회원 제보</span></div><span class="sub">정보 없음 · 최근 20분 제보가 없어요</span></div>`}
		<div class="sec-title">기본정보</div>
		<table class="info-tbl">
			<tr><th>주소</th><td>${f.addr}<span class="src api">공식</span></td></tr>
			<tr><th>영업시간</th><td>${f.hours}<span class="src owner">업체</span></td></tr>
			<tr><th>전화</th><td>${f.tel || '정보 없음'}</td></tr>
			<tr><th>분류</th><td>${f.cat}</td></tr>
		</table>`;
	}
	if (state.tab === 1) {
		// 리뷰 작성은 회원만. 본인 리뷰 수정 · 삭제는 마이페이지 > 내 활동에서 함
		body = (canWrite()
			? `<div class="sec-title">리뷰 <button type="button" class="btn primary sm" data-open="reviewModal">리뷰 작성</button></div>`
			: `<div class="sec-title">리뷰</div><div class="write-lock">${lockHtml('리뷰를', '/map?place=' + f.id)}</div>`) +
			(f.review ? reviews() : '<div class="empty">리뷰 없음</div>');
	}
	if (state.tab === 2) {
		body = f.menu.length ? f.menu.map(m => `<div class="menu-item"><div><b>${m[0]}</b><span>${m[2] || ''}</span></div><b>${won(m[1])}</b></div>`).join('') : '<div class="empty">등록된 메뉴가 없어요</div>';
	}
	if (state.tab === 3) {
		body = f.menu.length ? `<div class="photo-grid">${[1, 2, 3, 4, 5].map(() => `<div class="thumb food">${f.emoji}</div>`).join('')}</div>` : '<div class="empty">등록된 사진이 없어요</div>';
	}
	if (state.tab === 4) {
		body = f.news.length ? f.news.map(n => `<div class="news"><b>${n[0]}</b><span>${n[1]} · 업체 등록</span></div>`).join('') : '<div class="empty">등록된 소식이 없어요</div>';
	}
	if (state.tab === 5) body = nearList(f, PARKS, '주차장');

	return `
	<div class="d-photo thumb food">${f.emoji}</div>
	<div class="d-head">
		<h2>${f.name} <span class="badge food">${f.cat}</span></h2>
		<div class="line">${f.rate != null ? `<span class="star">★</span> ${f.rate} (${f.review.toLocaleString()})` : '리뷰 없음'} · ${f.attr.open ? '영업 중' : '영업 전'}</div>
	</div>
	<div class="d-actions">
		<button type="button" class="btn line sm" data-tab="5">주변 주차장 ${nearParkIds().length}곳</button>
		<button type="button" class="btn primary sm" data-chat="${f.id}">그룹톡</button>
	</div>
	${tabs(names)}
	<div class="d-body">${body}</div>`;
}

function reviews() {
	const rs = [['성수산책', 5, '분위기 좋고 음식도 맛있어요. 주차는 근처 공영주차장 이용했어요.', '10-27'],
		['맛집러버', 4, '웨이팅이 조금 있었지만 그룹톡 보고 시간 맞춰 갔어요.', '10-25'],
		['주차하는곰', 5, '양이 넉넉해요.', '10-20']];
	return rs.map(r => `<div class="review"><div class="who"><b>${r[0]} <span class="star">${'★'.repeat(r[1])}</span></b><span>${r[3]}</span></div><p>${r[2]}</p></div>`).join('');
}

function nearList(base, pool, label) {
	const list = pool.map(p => ({ p, d: gap(p, base) })).filter(o => o.d <= state.radius).sort((a, b) => a.d - b.d);
	if (!list.length) return `<div class="empty">반경 ${km(state.radius)} 안에 ${label}이 없어요</div>`;
	return `<div class="sec-title">주변 ${label} <span class="sub">반경 ${km(state.radius)} · 직선거리 순</span></div>` +
		list.map(({ p, d }) => `
		<div class="near-item" data-go="${p.id}">
			<div class="thumb ${isFood(p) ? 'food' : 'park'}">${isFood(p) ? p.emoji : 'P'}</div>
			<div class="body">
				<b>${p.name}</b>
				<div class="line">직선 ${km(d)} · ${isFood(p) ? p.cat : availHtml(p)}</div>
			</div>
			<span class="go">보기 ›</span>
		</div>`).join('');
}

function parkDetail(p) {
	const names = ['기본정보', '주차 현황', '혼잡도', '주변 식당'];
	let body = '';
	if (state.tab === 0) {
		body = `
		<table class="info-tbl">
			<tr><th>구분</th><td>${p.type}주차장</td></tr>
			<tr><th>운영시간</th><td>${p.hours}<span class="src owner">업체</span></td></tr>
			<tr><th>요금</th><td>${p.fee}<span class="src api">공식</span></td></tr>
			<tr><th>주차면</th><td>${p.floor ? `도면 ${p.total}면 · API ${p.apiTotal}면` : `API ${p.apiTotal}면 · 도면 미등록`}</td></tr>
			<tr><th>전화</th><td>${p.tel || '정보 없음'}</td></tr>
		</table>`;
	}
	if (state.tab === 1) body = liveBlock(p);
	if (state.tab === 2) {
		body = `
		<div class="box"><div class="head"><span>회원 제보 · 최근 20분${p.crowdMember ? ` · ${p.crowdMember.count}명` : ''}</span><span>${p.crowdMember ? p.crowdMember.time + '분 전' : ''}</span></div>
			${p.crowdMember ? crowdBadge(p.crowdMember.level) : '<span class="sub">정보 없음</span>'}</div>
		<div class="box"><div class="head"><span>업체 설정</span><span>${p.crowdOwner ? p.crowdOwner.time + '분 전 설정' : ''}</span></div>
			${p.crowdOwner ? crowdBadge(p.crowdOwner.level) : '<span class="sub">정보 없음</span>'}</div>
		<p class="notice">혼잡도는 입출차 · 통행 상황이에요. 빈자리 수와는 따로 봐 주세요.</p>`;
	}
	if (state.tab === 3) body = nearList(p, FOODS, '식당');

	return `
	<div class="d-photo thumb park">P</div>
	<div class="d-head">
		<h2>${p.name} <span class="badge park">${p.type}</span></h2>
		<div class="line">${availHtml(p)}</div>
	</div>
	<div class="d-actions">
		<button type="button" class="btn line sm" data-tab="1">주차 현황</button>
		<button type="button" class="btn primary sm" data-chat="${p.id}">그룹톡</button>
	</div>
	${tabs(names)}
	<div class="d-body">${body}</div>`;
}

// 도면: B1 6 x 3줄, B2 6 x 2줄 (시연용 고정 배치) · f 빈자리 / u 사용 중 / o 이용 불가 / k 미확인
const FLOORS = [
	{ name: 'B1', rows: ['ufffuf', 'ffufff', 'fufouk'] },
	{ name: 'B2', rows: ['uffuuf', 'ufkfff'] }
];
const SPOT = { f: 'free', u: 'used', o: 'off', k: 'unknown' };

function floorHtml(colored) {
	const fl = FLOORS[state.floor];
	const rows = fl.rows.map((r, ri) => {
		const zone = String.fromCharCode(65 + ri);
		const spots = [...r].map((c, ci) => `<div class="spot ${colored ? SPOT[c] : 'plain'}">${zone}-${String(ci + 1).padStart(2, '0')}</div>`).join('');
		return `<div class="row">${spots}</div>${ri < fl.rows.length - 1 ? '<div class="aisle">→ 통로 →</div>' : ''}`;
	}).join('');
	return `<div class="floor-tabs">${FLOORS.map((f, i) => `<button type="button" class="${i === state.floor ? 'on' : ''}" data-floor="${i}">${f.name}</button>`).join('')}</div>
		<div class="floor">${rows}<div class="gate"><span>↑ 입구</span><span>출구 ↓</span></div></div>`;
}

// 도면 등록 여부와 현황 입력 방식을 따로 봄 (F-07-01, F-23-03, F-24-02, F-24-03)
function liveBlock(p) {
	if (!p.floor) {
		const now = hasLive(p)
			? `<div class="box"><div class="head"><span>업체 현황 · ${p.mode === 'count' ? '빈자리 수' : '있음 · 없음'}</span><span>${p.updated}분 전 갱신</span></div>${availHtml(p)}</div>`
			: `<div class="box"><div class="head"><span>업체 현황</span></div><span class="sub">${p.mode === 'expired' ? `최신 주차 현황 없음 · 마지막 갱신 ${p.updated}분 전` : '주차 현황 정보 없음'}</span></div>`;
		return `${now}
			<div class="empty">도면 미등록<br>담당 업체가 도면을 아직 등록하지 않았어요.</div>`;
	}
	if (p.mode === 'none') {
		return `<div class="box"><div class="head"><span>업체 현황</span></div><span class="sub">주차 현황 정보 없음 · 업체가 아직 현황을 입력하지 않았어요</span></div>
			<div style="margin-top:12px;">${floorHtml(false)}</div>`;
	}
	if (p.mode === 'seat') {
		return `
		<div class="box"><div class="head"><span>업체 현황 · 자리별 상태</span><span>${p.updated}분 전 갱신</span></div>${availHtml(p)}</div>
		<div style="margin-top:12px;">${floorHtml(true)}</div>
		<div class="f-legend">
			<span><i style="background:var(--success-soft);border:1px solid #b8e3c8"></i>빈자리</span>
			<span><i style="background:var(--danger-soft);border:1px solid #f2c2c2"></i>사용 중</span>
			<span><i style="background:#e5e7eb"></i>이용 불가</span>
			<span><i style="background:#fff;border:1px dashed #c9ced6"></i>미확인</span>
		</div>
		<p class="notice">이용 불가 · 미확인 자리는 빈자리로 세지 않아요. 갱신 후 20분이 지나면 현황을 숨겨요.</p>`;
	}
	const head = p.mode === 'expired'
		? `<div class="box"><div class="head"><span>업체 현황</span><span>마지막 갱신 ${p.updated}분 전</span></div><span class="sub">최신 주차 현황 없음 · 20분이 지나 숨겼어요</span></div>`
		: `<div class="box"><div class="head"><span>업체 현황 · ${p.mode === 'count' ? '빈자리 수' : '있음 · 없음'}</span><span>${p.updated}분 전 갱신</span></div>${availHtml(p)}</div>`;
	return `${head}
		<div style="margin-top:12px;">${floorHtml(false)}</div>
		<p class="notice">${p.mode === 'expired' ? '도면은 그대로 보여 주고 점유 상태는 숨겨요.' : '이 주차장은 자리별 상태를 입력하지 않아 도면에 색을 칠하지 않아요.'}</p>`;
}

/* ---------- 그룹톡 ---------- */
function msgHtml(m) {
	m = Object.assign({}, m, { mine: m.mine || isMine(m) });
	const cls = m.mine ? 'mine' : m.owner ? 'owner' : '';
	const tags = (m.owner ? '<span class="tag owner">업체</span>' : '') + (m.report ? '<span class="tag report">현장 제보</span>' : '') + (m.gps ? '<span class="tag gps">GPS 통과</span>' : '');
	const st = !m.mine ? '' : m.state === 'fail'
		? `<div class="state fail">전송 실패 · <button type="button" data-resend>다시 보내기</button></div>`
		: `<div class="state">${m.state === 'sending' ? '전송 중…' : '전송됨'}</div>`;
	return `<div class="msg ${cls}"><div class="who">${esc(m.who)} · ${m.time} ${tags}</div><div class="bubble">${esc(m.text)}</div>${st}</div>`;
}

function openChat(id) {
	const p = byId(id);
	const food = isFood(p);
	state.chatFor = id;
	state.report = {};
	$('#chatThumb').className = 'chat-thumb thumb ' + (food ? 'food' : 'park');
	$('#chatThumb').textContent = food ? p.emoji : 'P';
	$('#chatTitle').textContent = p.name + ' 그룹톡';
	$('#chatTalk').innerHTML = TALKS[food ? 'food' : 'park'].map(msgHtml).join('');
	renderReport();
	setChatTab('talk');
	$('#chat').classList.add('open');
	$('#layout').classList.add('chat-open');
	$('#chatTalk').scrollTop = 99999;
}

function renderReport() {
	const p = byId(state.chatFor);
	const food = isFood(p);
	const opt = (key, vals) => vals.map(v => `<button type="button" class="${state.report[key] === v ? 'on' : ''}" data-rp="${key}" data-val="${v}">${v}</button>`).join('');
	const agg = food ? p.crowd : p.crowdMember;
	$('#chatReport').innerHTML = `
		<div class="box" style="margin-bottom:14px;">
			<div class="head"><span>최근 20분 집계 · 회원별 최신 제보</span><span>${agg ? agg.count + '명' : ''}</span></div>
			${agg ? crowdBadge(agg.level) : '<span class="sub">정보 없음</span>'}
		</div>
		<div class="rp-group"><label>혼잡도</label><div class="rp-opts">${opt('crowd', ['여유', '보통', '혼잡'])}</div></div>
		${food
			? `<div class="rp-group"><label>대기시간 (선택)</label><div class="rp-opts"><input type="number" min="0" id="rpWait" placeholder="분"> <span class="help">모르면 비워 두세요</span></div></div>`
			: `<div class="rp-group"><label>자리 여부</label><div class="rp-opts">${opt('seat', ['있음', '없음', '모름'])}</div></div>`}
		${canWrite()
			? '<button type="button" class="btn primary" style="width:100%;" id="rpSubmit">제보하기</button>'
			: `<div class="write-lock">${lockHtml('제보를', '/map?place=' + p.id)}</div>`}
		<p class="help" style="margin-top:10px;">GPS로 시설 150m 이내인지 확인해요. 같은 항목은 10분에 한 번 제보할 수 있어요.</p>`;
}

// 비회원 · 차단 회원은 그룹톡을 읽기만 함 (F-12-01, F-04-01)
function setChatTab(t) {
	document.querySelectorAll('#chatTabs button').forEach(b => b.classList.toggle('on', b.dataset.ctab === t));
	$('#chatTalk').classList.toggle('hide', t !== 'talk');
	$('#chatReport').classList.toggle('hide', t !== 'report');
	$('#chatForm').classList.toggle('hide', t !== 'talk' || !canWrite());
	$('#chatLock').classList.toggle('hide', t !== 'talk' || canWrite());
	if (!canWrite()) $('#chatLock').innerHTML = lockHtml('채팅을', '/map?place=' + state.chatFor);
}

function nowTime() {
	const d = new Date();
	return String(d.getHours()).padStart(2, '0') + ':' + String(d.getMinutes()).padStart(2, '0');
}

function appendMsg(m) {
	const div = document.createElement('div');
	div.innerHTML = msgHtml(m);
	const el = div.firstChild;
	el.classList.add('new');
	$('#chatTalk').appendChild(el);
	$('#chatTalk').scrollTop = 99999;
	return el;
}

function sendMine(text, report) {
	if (!canWrite()) return;
	const el = appendMsg({ who: AUTH.nick, time: nowTime(), text, mine: true, gps: true, report, state: 'sending' });
	setTimeout(() => { el.outerHTML = msgHtml({ who: AUTH.nick, time: nowTime(), text, mine: true, gps: true, report, state: 'sent' }); }, 600);
}

/* ---------- 동작 ---------- */
function select(id) {
	const food = isFood(byId(id));
	if ((food ? 'food' : 'park') !== state.mode) setMode(food ? 'food' : 'park', true);
	state.selected = id;
	state.tab = 0;
	state.floor = 0;
	renderAll();
	const el = document.querySelector(`.place[data-id="${id}"]`);
	if (el) el.scrollIntoView({ block: 'nearest', behavior: 'smooth' });
	$('#detail').scrollTop = 0;
}

function setMode(mode, keep) {
	state.mode = mode;
	state.filters = {};
	document.querySelectorAll('[data-mode]').forEach(b => b.classList.toggle('on', b.dataset.mode === mode));
	$('.mode-tabs').classList.toggle('is-park', mode === 'park');
	if (!keep) {
		state.selected = (currentList()[0] || {}).id || null;
		state.tab = 0;
	}
	renderFilters();
	renderAll();
}

function renderAll() {
	renderList();
	renderMap();
	renderDetail();
}

function updateFilterNav() {
	const row = $('#filterRow');
	$('.filter-nav.prev').hidden = row.scrollLeft <= 2;
	$('.filter-nav.next').hidden = row.scrollLeft + row.clientWidth >= row.scrollWidth - 2;
}

document.addEventListener('click', (e) => {
	const t = e.target;
	let el;
	if ((el = t.closest('[data-mode]'))) { e.preventDefault(); return setMode(el.dataset.mode); }
	if ((el = t.closest('[data-filter]'))) { state.filters[el.dataset.filter] = !state.filters[el.dataset.filter]; renderFilters(); return renderAll(); }
	if ((el = t.closest('[data-fnav]'))) { $('#filterRow').scrollBy({ left: +el.dataset.fnav * 160 }); return; }
	if (t.closest('#filterReset')) { state.filters = {}; renderFilters(); return renderAll(); }
	if ((el = t.closest('.place, .mk'))) return select(el.dataset.id);
	if ((el = t.closest('[data-go]'))) return select(el.dataset.go);
	if ((el = t.closest('[data-tab]'))) { state.tab = +el.dataset.tab; return renderDetail(); }
	if ((el = t.closest('[data-floor]'))) { state.floor = +el.dataset.floor; return renderDetail(); }
	if ((el = t.closest('[data-chat]'))) return openChat(el.dataset.chat);
	if ((el = t.closest('[data-ctab]'))) return setChatTab(el.dataset.ctab);
	if ((el = t.closest('[data-rp]'))) { state.report[el.dataset.rp] = el.dataset.val; return renderReport(); }
	if (t.closest('#rpSubmit')) {
		const p = byId(state.chatFor);
		if (!state.report.crowd && !state.report.seat && !($('#rpWait') && $('#rpWait').value)) return alert('아는 항목을 하나 이상 골라 주세요.');
		const parts = [];
		if (state.report.crowd) parts.push('혼잡도 ' + state.report.crowd);
		if (isFood(p) && $('#rpWait').value) parts.push('대기 ' + $('#rpWait').value + '분');
		if (state.report.seat) parts.push('자리 ' + state.report.seat);
		setChatTab('talk');
		sendMine(parts.join(' · '), true);
		state.report = {};
		return renderReport();
	}
	if ((el = t.closest('[data-resend]'))) {
		const msg = el.closest('.msg');
		const text = msg.querySelector('.bubble').textContent;
		msg.remove();
		return sendMine(text, false);
	}
	if ((el = t.closest('[data-show]'))) {
		state.show = el.dataset.show;
		document.querySelectorAll('[data-show]').forEach(b => b.classList.toggle('on', b === el));
		return renderMap();
	}
	if ((el = t.closest('[data-r]'))) {
		state.radius = +el.dataset.r;
		document.querySelectorAll('[data-r]').forEach(b => b.classList.toggle('on', b === el));
		return renderAll();
	}
	if ((el = t.closest('[data-zoom]'))) {
		state.zoom = Math.min(1.6, Math.max(0.8, state.zoom + (+el.dataset.zoom) * 0.2));
		return renderMap();
	}
	if (t.closest('#areaSearch')) return renderAll();
	if (t.closest('#detailClose')) { state.selected = null; return renderAll(); }
	if (t.closest('#chatClose')) { $('#chat').classList.remove('open'); $('#layout').classList.remove('chat-open'); return; }
	if ((el = t.closest('[data-open]'))) { state.star = 0; renderStars(); return $('#' + el.dataset.open).classList.add('open'); }
	if ((el = t.closest('[data-star]'))) { state.star = +el.dataset.star; return renderStars(); }
	if (t.closest('[data-close]') || t.classList.contains('modal')) document.querySelectorAll('.modal.open').forEach(m => m.classList.remove('open'));
});

function renderStars() {
	document.querySelectorAll('#starInput button').forEach(b => b.classList.toggle('on', +b.dataset.star <= state.star));
}

$('#reviewForm').addEventListener('submit', (e) => {
	e.preventDefault();
	if (!state.star) return alert('별점을 1~5점 중에서 골라 주세요.');
	$('#reviewModal').classList.remove('open');
});

$('#chatForm').addEventListener('submit', (e) => {
	e.preventDefault();
	const text = $('#chatText').value.trim();
	if (!text) return;
	sendMine(text, false);
	$('#chatText').value = '';
});

$('#filterRow').addEventListener('scroll', updateFilterNav);
window.addEventListener('resize', updateFilterNav);
$('#searchInput').addEventListener('input', renderAll);

// 주소 값으로 첫 화면 정하기
// /map?mode=park 는 주차장찾기, /map?place=R-1 은 그 시설 상세 (음식점 업체의 '매장 페이지 보기'가 이 주소로 옴)
const startPlace = document.body.dataset.startPlace;
const startMode = document.body.dataset.startMode === 'park' ? 'park' : 'food';
renderFilters();
if (startPlace && byId(startPlace)) {
	select(startPlace);
} else if (startMode === 'park') {
	setMode('park');
} else {
	renderAll();
}
