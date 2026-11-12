/* ==========================================================
   한끼주차 - 사용자 메인 (시설, 그룹톡, 리뷰는 서버 값)
   순서도 기준: 맛집찾기 · 주차장찾기 · 상세 · 그룹톡(자유 채팅 · 현장 제보)
   ========================================================== */

// 맛집과 주차장은 지금 지도 영역이나 검색어에 맞는 것만 서버에서 읽어 채운다 (GET /map/facilities)
// extra 표시가 붙은 시설은 목록에 넣지 않고 상세, 그룹톡, 주변 장소를 잇기 위해 남겨 둔 것이다
let FOODS = [];
let PARKS = [];

const FOOD_FILTERS = [['open', '영업 중'], ['rate', '평점 4.5 이상'], ['group', '단체석'], ['room', '개별 룸'], ['baby', '유아용 의자'], ['stroller', '유모차'], ['pet', '반려동물']];
// now: 지금이 운영시간 안인지 (빈자리 여부와는 다름)
const PARK_FILTERS = [['free', '무료 주차'], ['large', '대형차'], ['now', '지금 운영 중']];

const state = { mode: 'food', filters: {}, selected: null, secondarySelected: null, area: null, show: 'all', radius: 300, zoom: 1, tab: 0, secondaryTab: 0, chatFor: null, report: {}, star: 0, more: { food: false, park: false } };

const $ = (s) => document.querySelector(s);
const won = (n) => n == null ? '가격 정보 없음' : n.toLocaleString() + '원';
const km = (m) => m >= 1000 ? (m / 1000).toFixed(1) + 'km' : m + 'm';
const esc = (t) => String(t).replace(/[<>&"]/g, c => ({ '<': '&lt;', '>': '&gt;', '&': '&amp;', '"': '&quot;' }[c]));

// 로그인 상태 (main.jsp body의 data 값). 화면 표시용이고, 실제 권한 확인은 서버에서 다시 함
const AUTH = {
	path: document.body.dataset.path || '',
	login: document.body.dataset.login === 'true',
	blocked: document.body.dataset.blocked === 'true',
	nick: document.body.dataset.nick || '',
	memberId: Number(document.body.dataset.memberId) || null
};
const canWrite = () => AUTH.login && !AUTH.blocked;
const placeIdPattern = /^[RP]-(\d+)$/;

async function sharePlace(id) {
	if (!placeIdPattern.test(id)) return;
	const url = new URL(AUTH.path + '/map', location.origin);
	url.searchParams.set('place', id);
	url.searchParams.set('source', 'share');
	if (navigator.clipboard && typeof navigator.clipboard.writeText === 'function') {
		try {
			await navigator.clipboard.writeText(url.href);
			showNotice('시설 링크를 복사했어요.');
			return;
		} catch (error) {
			// 복사 권한이 없으면 링크를 직접 복사할 수 있게 보여 준다.
		}
	}
	window.prompt('시설 링크를 복사해 주세요.', url.href);
}
const favoriteIds = new Set();
const isFavorite = (place) => favoriteIds.has(String(place.facilityId));
function favoriteButton(place, compact = false) {
	const active = isFavorite(place);
	return `<button type="button" class="${compact ? 'place-favorite' : 'btn line sm favorite-action'} ${active ? 'on' : ''}" data-favorite-toggle="${place.facilityId}" aria-pressed="${active}" aria-label="${active ? '즐겨찾기 해제' : '즐겨찾기 저장'}" title="${active ? '즐겨찾기 해제' : '즐겨찾기 저장'}">${active ? '♥' : '♡'}</button>`;
}
function loadFavoriteIds() {
	if (!AUTH.login) return;
	fetch(`${AUTH.path}/member/favorites/api/ids`)
		.then(res => { if (!res.ok) throw new Error('HTTP ' + res.status); return res.json(); })
		.then(ids => { favoriteIds.clear(); ids.forEach(id => favoriteIds.add(String(id))); renderAll(); })
		.catch(() => {});
}
function toggleFavorite(facilityId, button) {
	if (!AUTH.login) {
		const place = byId(state.selected) || byId(state.secondarySelected) || all().find(item => String(item.facilityId) === String(facilityId));
		return location.href = loginUrl(place ? `/map?place=${place.id}` : '/map');
	}
	if (AUTH.blocked) return showNotice('차단된 계정은 즐겨찾기를 변경할 수 없어요.');
	button.disabled = true;
	const removing = favoriteIds.has(String(facilityId));
	const request = removing
		? fetch(`${AUTH.path}/member/favorites/api/${encodeURIComponent(facilityId)}`, { method: 'DELETE' })
		: fetch(`${AUTH.path}/member/favorites/api?facilityId=${encodeURIComponent(facilityId)}`, { method: 'POST' });
	request.then(res => res.json().catch(() => ({})).then(data => {
		if (!res.ok) throw new Error(data.message || '즐겨찾기를 변경하지 못했어요.');
		return data;
	})).then(() => {
		if (removing) favoriteIds.delete(String(facilityId)); else favoriteIds.add(String(facilityId));
		renderAll();
		showNotice(removing ? '즐겨찾기를 해제했어요.' : '즐겨찾기에 저장했어요.');
	}).catch(err => showNotice(err.message)).finally(() => { button.disabled = false; });
}
const loginUrl = (back) => AUTH.path + '/auth/login?back=' + encodeURIComponent(back);
// 쓰기를 막을 때 보여 줄 안내 (비회원은 로그인 버튼). what은 조사까지 넣어 넘김 (예: '채팅을')
function lockHtml(what, back) {
	if (!AUTH.login) return `<span>로그인하면 ${what} 쓸 수 있어요.</span><a href="${loginUrl(back)}" class="btn primary sm">로그인</a>`;
	return `<span>차단된 계정은 ${what} 쓸 수 없어요. 읽기는 할 수 있어요.</span>`;
}

// 두 시설 사이 직선거리(m). 좌표가 없으면 반경 계산에서 빠진다
function gap(a, b) {
	if (a.lat == null || a.lng == null || b.lat == null || b.lng == null) return Infinity;
	const rad = (d) => d * Math.PI / 180;
	const dLat = rad(b.lat - a.lat);
	const dLng = rad(b.lng - a.lng);
	const h = Math.pow(Math.sin(dLat / 2), 2) + Math.cos(rad(a.lat)) * Math.cos(rad(b.lat)) * Math.pow(Math.sin(dLng / 2), 2);
	return Math.round(6371000 * 2 * Math.asin(Math.sqrt(h)));
}
const all = () => [...FOODS, ...PARKS];
const byId = (id) => all().find(p => p.id === id);
const isFood = (p) => p.id.startsWith('R-');

/* ---------- 서버 값을 화면 값으로 바꾸기 ---------- */
const CROWD = { LOW: '여유', MEDIUM: '보통', HIGH: '혼잡' };
const textOf = (v) => v == null ? null : String(v);	// 원문은 유지하고 HTML에 넣는 곳에서만 이스케이프한다
const flag = (v) => v === 'Y' ? true : v === 'N' ? false : null;	// 값이 없으면 확인되지 않은 것으로 둔다 (F-10-01)

// 최근 20분 회원 제보 (F-20-01). 제보가 없으면 0으로 보이지 않게 null로 둔다
function reportOf(f) {
	if (!f.reportMemberCount) return null;
	return { level: CROWD[f.reportCrowdLevel] || null, members: f.reportMemberCount, wait: f.reportWaitMinutes, yes: f.reportSeatYes || 0, no: f.reportSeatNo || 0, last: f.reportLastTime };
}

// 식당 업체가 올린 대표 사진. 누구나 볼 수 있는 /uploads/restaurants/ 주소만 쓴다 (F-26-03)
const photoOf = (path) => typeof path === 'string' && path.startsWith('/uploads/restaurants/') ? path : null;
// 식당 썸네일 속: 대표 사진이 있으면 사진, 없으면 그릇 아이콘
const foodPic = (p) => p.photo ? `<img src="${AUTH.path}${esc(p.photo)}" alt="" loading="lazy" data-fallback="${esc(p.emoji)}">` : p.emoji;
// 사진 파일을 못 불러오면 깨진 그림 대신 아이콘(메뉴는 "사진 없음")으로 되돌린다
function restoreBrokenPhoto(img) {
	const box = img.parentElement;
	if (box && box.classList.contains('pic')) box.classList.add('empty');
	img.replaceWith(img.dataset.fallback || '');
}
function toPlace(f) {
	const open = flag(f.openNow);	// 서버가 운영 상태와 오늘 운영시간으로 판단한 값. 모르면 null이다 (F-10-01)
	const base = {
		facilityId: f.facilityId, name: textOf(f.facilityName) || '이름 정보 없음', addr: textOf(f.address), tel: textOf(f.phone),
		hours: textOf(f.operationHours) || '정보 없음', lat: f.latitude, lng: f.longitude,
		report: reportOf(f)
	};
	if (f.facilityType === 'PARKING') {
		let mode = 'none';
		const expired = f.parkingStatusExpired || (f.parkingExpiresAt != null && Date.now() >= f.parkingExpiresAt);
		if (expired) mode = 'expired';
		else if (f.parkingFreeSpaces != null) mode = 'count';
		else if (f.parkingSpaceAvailable === 'Y' || f.parkingSpaceAvailable === 'N') mode = 'yesno';
		const fee = textOf(f.feeText);
		return Object.assign(base, {
			id: 'P-' + f.facilityId, type: '주차장', floor: false, total: null, apiTotal: f.parkingBaseSpaces,
			mode, free: expired ? null : f.parkingFreeSpaces, has: !expired && f.parkingSpaceAvailable === 'Y',
			updated: f.parkingUpdatedMinutes, updatedAt: f.parkingUpdatedAt, expiresAt: f.parkingExpiresAt,
			fee: fee || '정보 없음',
			attr: { free: flag(f.freeFlag), large: flag(f.largeCarFlag), now: open },
			crowd: !expired && CROWD[f.parkingCrowdLevel] ? { level: CROWD[f.parkingCrowdLevel], rate: f.parkingOccupiedRate } : null	// 업체 현황으로 산정한 값. 회원 제보와 섞지 않는다 (F-11-01)
		});
	}
	const services = (f.restaurantServices || '').split(',');	// 식당이 고른 서비스 이름
	const has = (name) => services.includes(name);
	return Object.assign(base, {
		id: 'R-' + f.facilityId, cat: textOf(f.foodType) || '식당', emoji: '🍽', photo: photoOf(f.filePath), rate: f.averageRating, review: f.reviewCount || 0,
		intro: textOf(f.introText), parkingNote: textOf(f.parkingText),	// 업체가 내 식당 화면에서 저장한 값 (F-32-02)
		attr: { open, group: has('단체석'), room: has('개별 룸'), baby: has('유아용 의자'), stroller: has('유모차'), pet: has('반려동물') },
		menu: [], news: []
	});
}
const openText = (p) => p.attr.open === true ? '영업 중' : p.attr.open === false ? '영업 전' : '영업 정보 없음';

/* ---------- 주차 현황 표시 (F-24) ---------- */
// 분 단위 경과 시간을 읽기 쉬운 말로 바꾼다 (59분 전, 3시간 전, 6일 전)
function agoText(minutes) {
	const m = Math.max(0, Math.floor(Number(minutes) || 0));
	if (m < 60) return m + '분 전';
	if (m < 1440) return Math.floor(m / 60) + '시간 전';
	return Math.floor(m / 1440) + '일 전';
}

// 전체 면수: 도면이 있으면 도면 면수, 없으면 공공데이터 면수
const totalOf = (p) => p.floor ? p.total : p.apiTotal;
function availHtml(p) {
	if (p.mode === 'seat' || p.mode === 'count') {
		if (!totalOf(p)) return `<span class="avail">빈자리 ${p.free}</span>`;
		const pct = Math.round(p.free / totalOf(p) * 100);
		return `<span class="avail">빈자리 ${p.free}<small> / ${totalOf(p)}면 · ${pct}%</small></span>`;
	}
	if (p.mode === 'yesno') return `<span class="avail">${p.has ? '빈자리 있음' : '빈자리 없음'}</span>`;
	if (p.mode === 'expired') return `<span class="avail none">최신 주차 현황 없음 · ${agoText(p.updated)} 갱신</span>`;
	return `<span class="avail none">주차 현황 정보 없음</span>`;
}
function pinText(p) {
	if (p.mode === 'seat' || p.mode === 'count') return totalOf(p) ? `${p.free}/${totalOf(p)}` : `${p.free}`;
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

const keyword = () => $('#searchInput').value.trim();

function currentList() {
	let list = (state.mode === 'food' ? FOODS : PARKS).filter(p => !p.extra);
	Object.keys(state.filters).filter(k => state.filters[k]).forEach(k => {
		list = list.filter(p => k === 'rate' ? (p.rate != null && p.rate >= 4.5) : p.attr[k] === true);
	});
	// 이용자 위치는 쓰지 않음. 거리순은 시설을 고른 뒤 '주변 장소'에서만 (F-09-01)
	return list;
}

// 선택한 식당 반경 안 주차장 (F-06-02)
function nearParkIds() {
	const sel = byId(state.selected);
	if (!sel || !isFood(sel) || !state.near || state.near.baseId !== sel.id) return [];
	return state.near.ids;
}

// 화면 움직임: 내용이 바뀔 때만 한 번 (같은 내용을 다시 그릴 때는 움직이지 않음)
const motion = { listKey: '', detailId: null, pinId: null };

// 읽지 못했거나 한 번에 보여 줄 수를 넘었을 때 목록 맨 위에 알린다
function listNote() {
	if (crowdFailed) return `<li class="list-note">최신 장소를 불러오지 못했어요. ${crowdReadAt} 기준이에요.</li>`;
	if (!state.more[state.mode]) return '';
	return `<li class="list-note">${keyword() ? '검색 결과가 더 있어요. 검색어를 더 자세히 입력해 보세요.' : '이 지역에 장소가 더 있어요. 지도를 확대하면 더 보여요.'}</li>`;
}

function renderList() {
	const list = currentList();
	const near = nearParkIds();
	$('#listScope').textContent = keyword() ? '검색 결과' : '지도 영역 안';
	$('#listCount').textContent = list.length;
	const note = listNote();
	if (!list.length) {
		motion.listKey = '';
		$('#placeList').innerHTML = `${note}<li class="empty">조건에 맞는 장소가 없어요.<br>필터를 해제하거나 지도를 옮겨 보세요.</li>`;
		return;
	}
	const key = list.map(p => p.id).join(',');
	const enter = key !== motion.listKey;
	motion.listKey = key;
	$('#placeList').innerHTML = note + list.map((p, i) => {
		const on = state.selected === p.id || state.secondarySelected === p.id ? 'on' : '';
		// 목록이 바뀌었을 때만 위에서부터 차례로 나타남 (10번째 이후는 같은 때)
		const animate = enter && i < 12;
		const cls = animate ? 'in' : '';
		const sty = animate ? ` style="--i:${i}"` : '';
		if (isFood(p)) {
			const chips = FOOD_FILTERS.filter(([k]) => k !== 'rate' && k !== 'open' && p.attr[k]).map(([, l]) => `<span class="chip">${l}</span>`).join('');
			return `
			<li class="place ${on} ${cls}"${sty} data-id="${p.id}">
				<div class="thumb food">${foodPic(p)}</div>
				<div class="body">
					<div class="name"><span>${esc(p.name)}</span><span class="badge food">${esc(p.cat)}</span></div>
					<div class="line">${p.rate != null ? `<span class="star">★</span> ${p.rate} (${p.review.toLocaleString()})` : '리뷰 없음'}</div>
					<div class="line">${openText(p)}${p.report && p.report.level ? ` · 혼잡도 ${p.report.level} (회원 제보)` : ''}</div>
					${chips ? `<div class="chips">${chips}</div>` : ''}
				</div>
				${favoriteButton(p, true)}
			</li>`;
		}
		const chips = PARK_FILTERS.filter(([k]) => k !== 'now' && p.attr[k]).map(([, l]) => `<span class="chip">${l}</span>`).join('');
		return `
		<li class="place ${on} ${cls}"${sty} data-id="${p.id}">
			<div class="thumb park">P</div>
			<div class="body">
				<div class="name"><span>${esc(p.name)}</span><span class="badge park">${p.type}</span></div>
				<div class="line">${availHtml(p)}</div>
				<div class="line">${esc(p.hours)}${near.includes(p.id) ? ' · <span class="near-mark">식당 반경 안</span>' : ''}</div>
				${p.report && p.report.level ? `<div class="line">혼잡도 ${p.report.level} (회원 제보)</div>` : ''}
				${chips ? `<div class="chips">${chips}</div>` : ''}
			</div>
			${favoriteButton(p, true)}
		</li>`;
	}).join('');
}

/* ---------- 지도 ---------- */
// 카카오 지도를 읽지 못해도 목록과 상세는 쓸 수 있게 둔다
const kmap = window.kakao && kakao.maps
	? new kakao.maps.Map($('#kakaoMap'), { center: new kakao.maps.LatLng(37.544, 127.056), level: 5 })
	: null;
if (!kmap) $('#kakaoMap').innerHTML = '<p class="map-error">지도를 불러오지 못했어요.<br>카카오 지도 키와 등록한 도메인을 확인해 주세요.</p>';

const pins = new Map();	// 시설 id → 지도 위 마커
let radiusCircle = null;
let radiusCircleKey = '';
const latLngOf = (p) => new kakao.maps.LatLng(p.lat, p.lng);

// 목록은 서버가 보낸 만큼(종류별 200곳) 보여 주고, 지도에는 겹치지 않게 앞쪽 몇 곳만 찍는다.
// 서버가 리뷰 · 서비스 · 제보가 있는 곳을 먼저 보내므로 앞쪽일수록 볼 만한 곳이다
const MAP_PIN_LIMIT = 40;	// 종류별로 지도에 찍는 마커 수
// 로고(images/logo/logo-mark.svg)의 포크와 P 모양을 그대로 쓴다
const FORK_ICON = '<svg viewBox="5 5.5 11 21" width="9" height="17" aria-hidden="true"><path d="M7.5 7.5v4.2a3 3 0 0 0 6 0V7.5M10.5 7.5v5.6M10.5 14.7v9.8" fill="none" stroke="#fff" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"/></svg>';
const P_ICON = '<svg viewBox="15.5 5.5 12.5 21" width="10" height="17" aria-hidden="true"><path d="M17.5 24.5v-17h4.3a4.4 4.4 0 0 1 0 8.8h-4.3" fill="none" stroke="#fff" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round"/></svg>';

// 목록에 보이는 곳(필터 통과)을 먼저, 그다음 나머지에서 정해진 수만 고른다. 고른 시설과 그룹톡 시설은 늘 찍는다
function pinPick(list, visible) {
	const must = (p) => p.id === state.selected || p.id === state.secondarySelected || p.id === state.chatFor;
	// 고른 시설의 주변 장소를 가까운 순으로 먼저, 그다음 목록에 보이는 곳
	const nearIds = state.near && state.near.baseId === state.selected ? state.near.ids : [];
	const nearSet = new Set(nearIds);
	const byPlaceId = new Map(list.map(p => [p.id, p]));
	const nearby = nearIds.map(id => byPlaceId.get(id)).filter(Boolean);
	// 가까운 40곳만 자르면 넓은 반경으로 바꿔도 안쪽 마커만 남는다. 반경 전체에서 고르게 뽑는다.
	const nearbyPins = nearby.length > MAP_PIN_LIMIT
		? Array.from({ length: MAP_PIN_LIMIT }, (_, i) => nearby[Math.round(i * (nearby.length - 1) / (MAP_PIN_LIMIT - 1))])
		: nearby;
	const rest = list.filter(p => !nearSet.has(p.id));
	const ordered = nearbyPins.concat(rest.filter(p => visible.has(p.id)), rest.filter(p => !visible.has(p.id)));
	const picked = ordered.filter(p => !must(p)).slice(0, MAP_PIN_LIMIT);
	return picked.concat(list.filter(must));
}

function renderMap() {
	if (!kmap) return;
	const visible = currentList().map(p => p.id);
	const visibleSet = new Set(visible);
	const near = nearParkIds();
	const selectedFacility = byId(state.selected);
	const nearbyFoodIds = selectedFacility && !isFood(selectedFacility) && state.near && state.near.baseId === selectedFacility.id
		? new Set(state.near.ids) : new Set();
	// 상세 선택 중에는 기준 시설과 주변 반대 종류만 지도 마커 후보로 유지한다.
	const kept = (p) => !p.extra || !isFood(p) || p.id === state.selected || p.id === state.secondarySelected || p.id === state.chatFor || nearbyFoodIds.has(p.id);
	const usable = (list) => list.filter(p => p.lat != null && p.lng != null && kept(p));
	const inRadius = (list) => selectedFacility && selectedFacility.lat != null && selectedFacility.lng != null
		? list.filter(p => p.id === selectedFacility.id || gap(p, selectedFacility) <= state.radius)
		: list;
	const placed = [];
	const foodPlaces = selectedFacility && isFood(selectedFacility)
		? usable(FOODS).filter(p => p.id === selectedFacility.id)
		: usable(FOODS);
	const parkPlaces = selectedFacility && !isFood(selectedFacility)
		? usable(PARKS).filter(p => p.id === selectedFacility.id)
		: usable(PARKS);
	if (state.show !== 'park') placed.push(...pinPick(inRadius(foodPlaces), visibleSet));
	if (state.show !== 'food') placed.push(...pinPick(inRadius(parkPlaces), visibleSet));
	// 새로 고른 마커만 한 번 튐
	const pop = state.selected !== motion.pinId;
	motion.pinId = state.selected;

	const placedIds = new Set(placed.map(p => p.id));
	pins.forEach((pin, id) => {
		if (!placedIds.has(id)) { pin.overlay.setMap(null); pins.delete(id); }
	});
	placed.forEach(p => {
		let pin = pins.get(p.id);
		if (!pin) {
			const el = document.createElement('div');
			el.addEventListener('click', (e) => { e.stopPropagation(); select(p.id); });
			const overlay = new kakao.maps.CustomOverlay({ position: latLngOf(p), content: el, xAnchor: 0, yAnchor: 0, clickable: true, map: kmap });
			pin = { el, overlay };
			pins.set(p.id, pin);
		}
		const kind = isFood(p) ? 'food' : 'park';
		const selected = state.selected === p.id || state.secondarySelected === p.id;
		const dim = kind === state.mode && !visibleSet.has(p.id) && !selected ? 'dim' : '';
		const on = selected ? (state.selected === p.id && pop ? 'on pop' : 'on') : '';
		const zIndex = selected ? 5 : 1;
		if (pin.zIndex !== zIndex) {
			pin.overlay.setZIndex(zIndex);
			pin.zIndex = zIndex;
		}
		// 아이콘 아래에 이름을 적는다. 혼잡도와 빈자리는 이름 뒤에 작게
		let className;
		let content;
		let title = '';
		if (kind === 'food') {
			className = `mk food ${on} ${dim}`;
			content = `<div class="ic">${FORK_ICON}</div><div class="nm">${esc(p.name)}${p.report && p.report.level ? `<em>${p.report.level}</em>` : ''}</div>`;
			title = p.report && p.report.level ? `회원 제보 기준 혼잡도 ${p.report.level}` : '';
		} else {
			className = `mk park ${hasLive(p) ? '' : 'none'} ${near.includes(p.id) ? 'near' : ''} ${on} ${dim}`;
			content = `<div class="ic">${P_ICON}</div><div class="nm">${esc(p.name)}${hasLive(p) ? `<em>${pinText(p)}</em>` : ''}</div>`;
		}
		if (pin.className !== className) { pin.el.className = className; pin.className = className; }
		if (pin.content !== content) { pin.el.innerHTML = content; pin.content = content; }
		if (pin.title !== title) { pin.el.title = title; pin.title = title; }
		const positionKey = `${p.lat},${p.lng}`;
		if (pin.positionKey !== positionKey) {
			pin.overlay.setPosition(latLngOf(p));
			pin.positionKey = positionKey;
		}
	});

	const circleKey = selectedFacility && selectedFacility.lat != null && selectedFacility.lng != null
		? `${selectedFacility.id}:${selectedFacility.lat}:${selectedFacility.lng}:${state.radius}` : '';
	if (circleKey !== radiusCircleKey) {
		if (radiusCircle) { radiusCircle.setMap(null); radiusCircle = null; }
		radiusCircleKey = circleKey;
	}
	if (circleKey && !radiusCircle) {
		radiusCircle = new kakao.maps.Circle({
			center: latLngOf(selectedFacility), radius: state.radius, map: kmap,
			strokeWeight: 1.5, strokeColor: '#2f6fed', strokeOpacity: .5, strokeStyle: 'dashed',
			fillColor: '#2f6fed', fillOpacity: .07
		});
	}
}

// 상세 패널과 그룹톡이 열리고 닫히면 지도 크기가 바뀐다
let relayoutTimer = null;
function relayoutMap() {
	if (!kmap) return;
	clearTimeout(relayoutTimer);
	kmap.relayout();
	relayoutTimer = setTimeout(() => { kmap.relayout(); relayoutTimer = null; }, 260);
}

// 검색 결과가 모두 보이게 지도를 맞춘다
function fitMap() {
	if (!kmap) return;
	const placed = all().filter(p => !p.extra && p.lat != null && p.lng != null);
	if (!placed.length) return;
	kmap.relayout();	// 지도 크기를 먼저 맞춰야 확대 수준이 제대로 계산된다
	const bounds = new kakao.maps.LatLngBounds();
	placed.forEach(p => bounds.extend(latLngOf(p)));
	if (placed.length > 1) kmap.setBounds(bounds, 90, 60, 60, 60);	// 위쪽 버튼에 마커가 가리지 않게 위 여백을 더 둔다
	else kmap.setCenter(latLngOf(placed[0]));
}

/* ---------- 상세 ---------- */
function tabs(names, panel = 'primary') {
	const active = panel === 'secondary' ? state.secondaryTab : state.tab;
	return `<div class="d-tabs">${names.map((n, i) => `<button type="button" class="${i === active ? 'on' : ''}" data-panel="${panel}" data-tab="${i}">${n}</button>`).join('')}</div>`;
}

/* ---------- 제보 혼잡도 (F-11-01, F-21-01) ---------- */
let crowdFailed = false;	// 마지막으로 다시 읽기에 실패했는지
let crowdReadAt = '';		// 마지막으로 읽은 시각

// 다시 읽지 못했으면 마지막 값이 지금 값처럼 보이지 않게 시각과 함께 알린다
function crowdStale() {
	return crowdFailed ? `<p class="notice">최신 정보를 불러오지 못했어요. ${crowdReadAt} 기준이에요.</p>` : '';
}

// 업체 현황으로 서버가 산정한 혼잡도. 점유율과 갱신 시각을 함께 보여 준다 (F-11-01)
function companyCrowdBox(p) {
	if (!p.crowd) return '';
	const rate = p.crowd.rate != null ? ` <span class="sub">점유율 ${Math.round(p.crowd.rate)}%</span>` : '';
	return `<div class="box"><div class="head"><span>점유율 기반 혼잡도 · 업체 현황으로 산정</span><span>${agoText(p.updated)} 갱신</span></div>${crowdBadge(p.crowd.level)}${rate}</div>`;
}

function reportBox(p) {
	const r = p.report;
	if (!r) return `<div class="box"><div class="head"><span>회원 제보 기준</span></div><span class="sub">정보 없음 · 최근 20분 제보가 없어요</span></div>${crowdStale()}`;
	const lines = [];
	if (r.wait != null) lines.push(`대기 약 ${r.wait}분`);
	if (r.yes || r.no) lines.push(`빈자리 있음 ${r.yes}명 · 없음 ${r.no}명`);
	return `
	<div class="box">
		<div class="head"><span>회원 제보 기준 · 최근 20분</span><span>${r.members}명</span></div>
		${r.level ? crowdBadge(r.level) : ''}
		${lines.map(l => `<div class="sub" style="margin-top:4px;">${l}</div>`).join('')}
		<div class="sub" style="margin-top:4px;">마지막 제보 ${esc(r.last.slice(5))}</div>
	</div>${crowdStale()}`;
}

/* ---------- 시설 읽기 ---------- */
const SEOUL_AREA = { swLat: 37.42, swLng: 126.76, neLat: 37.7, neLng: 127.18 };	// 카카오 지도를 읽지 못했을 때 쓰는 영역
const NEAR_LIST_LIMIT = 20;	// 주변 탭에 보여 줄 수
let loadSeq = 0;		// 늦게 온 이전 응답을 버리기 위한 번호
let mapRequestController = null;	// 지도 이동이 빠를 때 지난 영역 조회를 취소해 요청이 쌓이지 않게 한다
let nearSeq = 0;		// 늦게 온 이전 주변 장소를 버리기 위한 번호
let secondaryNearSeq = 0;
let lastQuery = '';		// 마지막으로 읽은 조건. 지도 크기만 다시 맞출 때 같은 조건을 또 읽지 않는다
let ignoreIdleUntil = 0;	// 시설을 골라 지도가 옮겨 가는 동안에는 목록을 바꾸지 않는다
let idleTimer = null;
let searchTimer = null;

function boundsArea(bounds) {
	const sw = bounds.getSouthWest();
	const ne = bounds.getNorthEast();
	return { swLat: sw.getLat(), swLng: sw.getLng(), neLat: ne.getLat(), neLng: ne.getLng() };
}

// 검색어가 있으면 서울 전체에서 찾고, '이 지역에서 검색'을 누른 뒤에는 그 영역 안에서만 찾는다
function placesQuery() {
	const q = keyword();
	const params = new URLSearchParams();
	if (q) params.set('keyword', q);
	const area = q ? (state.area && boundsArea(state.area)) : (kmap ? boundsArea(kmap.getBounds()) : SEOUL_AREA);
	if (area) Object.keys(area).forEach(k => params.set(k, area[k]));
	Object.keys(state.filters).filter(k => state.filters[k]).sort().forEach(k => params.append('filter', k));	// 서버가 지역 안의 모든 시설에서 찾는다
	return params.toString();
}

function fetchPage(query, signal) {
	return fetch(AUTH.path + '/map/facilities?' + query, { signal }).then(res => {
		if (!res.ok) throw new Error('HTTP ' + res.status);
		return res.json();
	});
}

function fetchPlace(facilityId) {	// 없는 시설이면 null을 돌려준다
	return fetch(`${AUTH.path}/map/facilities/${facilityId}`).then(res => {
		if (res.status === 404) return null;
		if (!res.ok) throw new Error('HTTP ' + res.status);
		return res.json();
	});
}

function setPlaces(places) {
	FOODS = places.filter(isFood);
	PARKS = places.filter(p => !isFood(p));
}

// 시설 상세를 연 경로를 관리자 통계에 기록한다.
function recordFacilityView(place, viewPath) {
	if (!place || !place.facilityId) return;
	fetch(`${AUTH.path}/map/facilities/${place.facilityId}/view?viewPath=${encodeURIComponent(viewPath || 'MAP')}`, {
		method: 'POST'
	}).catch(() => {});
}

// 새로 읽은 시설로 바꾸되, 열어 둔 상세와 그룹톡, 고른 시설의 주변 장소는 남긴다
function applyPlaces(page) {
	const fresh = page.facilities.map(toPlace);
	const ids = new Set(fresh.map(p => p.id));
	const sel = byId(state.selected);
	const nearIds = new Set([...(state.near ? state.near.ids : []), ...(state.secondaryNear ? state.secondaryNear.ids : [])]);
	const kept = all().filter(p => !ids.has(p.id) && (p.id === state.selected || p.id === state.secondarySelected || p.id === state.chatFor || nearIds.has(p.id)));
	kept.forEach(p => { p.extra = true; });
	setPlaces(fresh.concat(kept));
	state.more = { food: page.moreFoods, park: page.moreParks };
}

function loadPlaces() {	// 읽은 값을 썼으면 true, 더 새 요청이 있어 버렸으면 false
	const seq = ++loadSeq;
	const query = placesQuery();
	lastQuery = query;
	if (mapRequestController) mapRequestController.abort();
	mapRequestController = new AbortController();
	return fetchPage(query, mapRequestController.signal)
		.then(page => {
			if (seq !== loadSeq) return false;
			applyPlaces(page);
			return true;
		})
		.catch(err => {
			if (err.name === 'AbortError') return false;
			lastQuery = '';	// 실패한 조건은 다음에 다시 읽는다
			throw err;
		});
}

// 서버 갱신을 기다리는 동안에도 오래된 주차 현황은 숨긴다.
function expireParkingPlaces() {
	let changed = false;
	PARKS.forEach(p => {
		if (p.mode !== 'expired' && p.expiresAt != null && Date.now() >= p.expiresAt) {
			p.mode = 'expired'; p.free = null; p.has = false; p.crowd = null;
			p.updated = Math.max(0, Math.floor((Date.now() - new Date(p.updatedAt).getTime()) / 60000));
			changed = true;
		}
	});
	if (changed) {
		renderList(); renderMap();
		const selected = byId(state.selected);
		if (selected && !isFood(selected)) renderDetail();
	}
}

// 지금 영역 밖에 남겨 둔 시설의 제보 값도 다시 읽는다
function refreshKept() {
	const list = all().filter(p => p.extra && (p.id === state.selected || p.id === state.secondarySelected || p.id === state.chatFor));
	return Promise.all(list.map(p => fetchPlace(p.facilityId).then(f => {
		if (!f) return;
		const fresh = toPlace(f);
		p.report = fresh.report;
		p.crowd = fresh.crowd;
		if (!isFood(p)) ['mode', 'free', 'has', 'updated', 'updatedAt', 'expiresAt'].forEach(key => { p[key] = fresh[key]; });
	})));
}

// 고른 시설의 주변 장소는 지도 영역과 상관없이 서버에서 가까운 순으로 읽는다 (F-06-02)
function loadNear(p, panel = 'primary') {
	const secondary = panel === 'secondary';
	if (secondary) state.secondaryNear = null;
	else state.near = null;
	if (p.lat == null) return;
	const query = new URLSearchParams({ lat: p.lat, lng: p.lng, radius: state.radius, kind: isFood(p) ? 'park' : 'food' });
	const seq = secondary ? ++secondaryNearSeq : ++nearSeq;
	const current = () => secondary ? state.secondarySelected === p.id : state.selected === p.id;
	fetch(`${AUTH.path}/map/facilities/near?${query}`)
		.then(res => {
			if (!res.ok) throw new Error('HTTP ' + res.status);
			return res.json();
		})
		.then(page => {
			if (seq !== (secondary ? secondaryNearSeq : nearSeq) || !current()) return;
			const places = page.facilities.map(toPlace);
			const ids = new Set(all().map(x => x.id));
			const added = places.filter(x => !ids.has(x.id));
			added.forEach(x => { x.extra = true; });
			setPlaces(all().concat(added));
			const summary = { baseId: p.id, ids: places.map(x => x.id), total: page.total };
			if (secondary) state.secondaryNear = summary;
			else state.near = summary;
			renderPlaces();
			const btn = secondary ? $('#secondaryNearBtn') : $('#nearBtn');
			if (btn) btn.textContent = `주변 ${isFood(p) ? '주차장' : '식당'} ${page.total.toLocaleString()}곳`;
		})
		.catch(() => {
			if (seq === (secondary ? secondaryNearSeq : nearSeq) && current()) secondary ? renderSecondaryDetail() : renderDetail();
		});
}

// 새 제보가 없어도 다시 읽어 20분이 지난 제보가 빠지게 한다
function reloadPlaces() {
	return loadPlaces()
		.then(applied => refreshKept().then(() => applied))
		.then(applied => {
			crowdFailed = false;
			crowdReadAt = nowTime();
			return applied;
		})
		.catch(() => {
			crowdFailed = true;
			return false;
		})
		.then(applied => {
			renderPlaces();
			return applied;
		});
}

function renderPlaces() {
	renderList();
	renderMap();
	const p = byId(state.selected);
	if (p && (isFood(p) ? [0, 5] : [2, 3]).includes(state.tab)) renderDetail();	// 새 값이 보이는 탭만 다시 그린다
	if (state.secondarySelected) renderSecondaryDetail();
}

function renderDetail() {
	closeRouteMenus();
	closeParkingDrawingZoom();
	const p = byId(state.selected);
	const close = `<button type="button" class="d-close" id="detailClose" title="닫기">×</button>`;
	// 다른 시설을 골랐을 때만 패널 전체가 들어옴. 탭을 바꿀 때는 내용만 바뀜
	const enter = !!p && p.id !== motion.detailId;
	motion.detailId = p ? p.id : null;
	$('#detail').classList.toggle('enter', enter);
	if (!p) return $('#detail').innerHTML = '';
	$('#detail').innerHTML = close + (isFood(p) ? foodDetail(p) : parkDetail(p));
	if (isFood(p) && state.tab === 1) fetchReviews(p);
	if (isFood(p) && (state.tab === 2 || state.tab === 3 || state.tab === 4) && !p.extrasLoaded) fetchRestaurantExtras(p);
	if (!isFood(p) && state.tab === 1) loadParkingDrawing(p, 'primary');
}

function renderSecondaryDetail() {
	closeRouteMenus();
	closeParkingDrawingZoom();
	const p = byId(state.secondarySelected);
	const pane = $('#detailSecondary');
	const primary = byId(state.selected);
	if (!p || !primary || isFood(p) === isFood(primary)) {
		pane.innerHTML = '';
		return;
	}
	pane.innerHTML = `<button type="button" class="d-close" id="secondaryDetailClose" title="닫기">×</button>` +
		(isFood(p) ? foodDetail(p, 'secondary') : parkDetail(p, 'secondary'));
	if (isFood(p) && state.secondaryTab === 1) fetchReviews(p, 'secondary');
	if (isFood(p) && (state.secondaryTab === 2 || state.secondaryTab === 3 || state.secondaryTab === 4) && !p.extrasLoaded) fetchRestaurantExtras(p);
	if (!isFood(p) && state.secondaryTab === 1) loadParkingDrawing(p, 'secondary');
}

/* ---------- 업체가 등록한 메뉴와 소식 (F-26-01, F-26-02) ---------- */
function fetchRestaurantExtras(f) {
	if (f.extrasLoading) return;
	f.extrasLoading = true;
	fetch(`${AUTH.path}/map/facilities/${f.facilityId}/restaurant`)
		.then(res => {
			if (!res.ok) throw new Error('HTTP ' + res.status);
			return res.json();
		})
		.then(data => {
			f.menu = (data.menus || []).map(m => [m.name, m.price, m.description, m.photo]);
			f.news = (data.news || []).map(n => [n.title, n.date, n.content]);
			f.photos = (data.photos || []).map(p => [p.url, p.caption]);	// 대표 사진 · 메뉴 사진 (F-26-03)
			f.extrasFailed = false;
		})
		.catch(() => { f.menu = []; f.news = []; f.photos = []; f.extrasFailed = true; })	// 등록된 내용이 없는 것과 구분해 안내한다
		.finally(() => {
			f.extrasLoading = false;
			f.extrasLoaded = true;
			if (state.selected === f.id && (state.tab === 2 || state.tab === 3 || state.tab === 4)) renderDetail();	// 그사이 다른 식당이나 탭으로 옮겼으면 그리지 않는다
			if (state.secondarySelected === f.id && (state.secondaryTab === 2 || state.secondaryTab === 3 || state.secondaryTab === 4)) renderSecondaryDetail();
		});
}

/* ---------- 리뷰 (F-25-01) ---------- */
function reviewHtml(r, allowActions = true) {
	const date = r.updatedAt ? `${r.createdAt} 작성 · ${r.updatedAt} 수정` : r.createdAt;
	return `
	<div class="review">
		<div class="who"><b>${esc(r.nickname)}</b>${r.authorBlockedFlag === 'Y' ? ' <span class="badge danger author-blocked">차단된 회원</span>' : ''}<span>${date}</span></div>
		<div class="star">${'★'.repeat(r.score)}${'☆'.repeat(5 - r.score)}</div>
		<p>${esc(r.content)}</p>
		${r.photoPath ? `<img class="review-photo" src="${AUTH.path}${esc(r.photoPath)}" alt="리뷰 사진">` : ''}
		${allowActions && r.mine && canWrite() ? `<div class="review-actions"><button type="button" class="btn line sm" data-review-edit="${r.reviewId}">수정</button><button type="button" class="btn line sm" data-review-del="${r.reviewId}">삭제</button></div>` : ''}
	</div>`;
}

// 카카오 지도 길찾기 링크. 시설을 두 개 선택한 경우 반대편 시설을 출발지로 쓰고,
// 하나만 선택한 경우 브라우저 위치를 출발지로 사용한다.
const routeOrigins = new Map();
function closeRouteMenus() {
	document.querySelectorAll('.route-menu').forEach(menu => {
		menu.hidden = true;
		menu.removeAttribute('style');
		if (menu._routePlaceholder && menu._routePlaceholder.parentNode) {
			menu._routePlaceholder.parentNode.insertBefore(menu, menu._routePlaceholder);
			menu._routePlaceholder.remove();
			menu._routePlaceholder = null;
		}
	});
	document.querySelectorAll('[data-route-open]').forEach(button => button.setAttribute('aria-expanded', 'false'));
}

function showRouteMenu(button, menu) {
	const placeholder = document.createComment('route-menu');
	menu.parentNode.insertBefore(placeholder, menu);
	menu._routePlaceholder = placeholder;
	document.body.appendChild(menu); // 상세 패널의 overflow에 잘리지 않도록 body 레이어로 띄운다.
	menu.hidden = false;
	const rect = button.getBoundingClientRect();
	const width = Math.min(280, window.innerWidth - 24);
	const left = Math.max(12, Math.min(rect.left, window.innerWidth - width - 12));
	const menuHeight = menu.offsetHeight;
	const below = rect.bottom + 6;
	const top = below + menuHeight <= window.innerHeight - 12 ? below : Math.max(12, rect.top - menuHeight - 6);
	menu.style.left = `${left}px`;
	menu.style.top = `${top}px`;
	menu.style.width = `${width}px`;
}

function routeAction(p) {
	if (p.lat == null || p.lng == null) return '';
	const otherId = state.selected === p.id ? state.secondarySelected : state.selected;
	const otherPlace = otherId && otherId !== p.id ? byId(otherId) : null;
	const modes = [['car', '자동차'], ['traffic', '대중교통'], ['walk', '도보'], ['bicycle', '자전거']];
	return `<div class="route-action">
		<button type="button" class="btn line sm" data-route-open="${p.id}" aria-expanded="false">길찾기</button>
		<div class="route-menu" data-route-menu="${p.id}" hidden role="group" aria-label="이동수단 선택">
			<div class="route-endpoints">
				<div><small>출발</small><b data-route-origin-label="${p.id}">${otherPlace ? esc(otherPlace.name) : '내 현재 위치 확인 전'}</b><span>${otherPlace ? esc(otherPlace.addr || '주소 정보 없음') : '메뉴를 열면 위치를 확인해요'}</span></div>
				<i aria-hidden="true">→</i>
				<div><small>도착</small><b>${esc(p.name)}</b><span>${esc(p.addr || '주소 정보 없음')}</span></div>
			</div>
			${modes.map(([mode, label]) => `<button type="button" data-route-mode="${mode}" data-route-target="${p.id}">${label}</button>`).join('')}
		</div>
	</div>`;
}

function prepareRouteOrigin(destinationId, menu) {
	const label = menu && menu.querySelector(`[data-route-origin-label="${destinationId}"]`);
	const otherId = state.selected === destinationId ? state.secondarySelected : state.selected;
	const otherPlace = otherId && otherId !== destinationId ? byId(otherId) : null;
	if (otherPlace && otherPlace.lat != null && otherPlace.lng != null) {
		routeOrigins.set(destinationId, { name: otherPlace.name, lat: otherPlace.lat, lng: otherPlace.lng });
		return;
	}
	routeOrigins.delete(destinationId);
	if (label) label.textContent = '현재 위치 확인 중…';
	const detail = label && label.nextElementSibling;
	if (detail) detail.textContent = '브라우저 위치 권한을 확인해 주세요';
	if (!navigator.geolocation) {
		if (label) label.textContent = '현재 위치를 확인할 수 없음';
		return;
	}
	navigator.geolocation.getCurrentPosition((position) => {
		const origin = { name: '내 현재 위치', lat: position.coords.latitude, lng: position.coords.longitude };
		routeOrigins.set(destinationId, origin);
		if (label && label.isConnected) label.textContent = `내 위치 (${origin.lat.toFixed(5)}, ${origin.lng.toFixed(5)})`;
		if (detail && detail.isConnected) detail.textContent = '현재 위치 좌표';
	}, () => {
		routeOrigins.delete(destinationId);
		if (label && label.isConnected) label.textContent = '현재 위치 확인 실패';
		if (detail && detail.isConnected) detail.textContent = '위치 권한을 허용하거나 다른 시설을 선택해 주세요';
	}, { enableHighAccuracy: true, timeout: 10000, maximumAge: 60000 });
}

function kakaoRouteUrl(origin, destination, mode) {
	const plain = (value) => {
		const node = document.createElement('textarea');
		node.innerHTML = String(value || '');
		return node.value;
	};
	const point = (place) => `${encodeURIComponent(plain(place.name))},${place.lat},${place.lng}`;
	return `https://map.kakao.com/link/by/${mode}/${point(origin)}/${point(destination)}`;
}

function openDirections(destinationId, mode) {
	closeRouteMenus();
	const destination = byId(destinationId);
	if (!destination || destination.lat == null || destination.lng == null) return showNotice('시설 위치 정보가 없어 길찾기를 할 수 없어요.');
	const otherId = state.selected === destinationId ? state.secondarySelected : state.selected;
	const originPlace = otherId && otherId !== destinationId ? byId(otherId) : null;
	if (originPlace && originPlace.lat != null && originPlace.lng != null) {
		const tab = window.open(kakaoRouteUrl(originPlace, destination, mode), '_blank');
		if (!tab) showNotice('새 탭이 차단됐어요. 주소창의 팝업 차단을 해제해 주세요.');
		else tab.opener = null;
		return;
	}
	const origin = routeOrigins.get(destinationId);
	if (!origin) return showNotice('현재 위치를 확인하지 못했어요. 브라우저 위치 권한을 허용하거나 다른 시설을 출발지로 선택해 주세요.');
	const tab = window.open(kakaoRouteUrl(origin, destination, mode), '_blank');
	if (!tab) showNotice('새 탭이 차단됐어요. 주소창의 팝업 차단을 해제해 주세요.');
	else tab.opener = null;
}

function fetchReviews(f, panel = 'primary') {
	const secondary = panel === 'secondary';
	const target = secondary ? '#secondaryReviewList' : '#reviewList';
	const same = () => (secondary ? state.secondarySelected === f.id && state.secondaryTab === 1 : state.selected === f.id && state.tab === 1) && $(target);	// 그사이 다른 식당이나 탭으로 옮겼으면 그리지 않는다
	fetch(`${AUTH.path}/review/api/facilities/${f.facilityId}`)
		.then(res => {
			if (!res.ok) throw new Error('HTTP ' + res.status);
			return res.json();
		})
		.then(list => {
			if (!same()) return;
			if (!secondary) state.reviews = list;	// 기본 상세의 수정 창만 현재 값을 참조한다
			$(target).innerHTML = list.length ? list.map(r => reviewHtml(r, !secondary)).join('') : '<div class="empty">리뷰 없음</div>';
		})
		.catch(() => {
			if (same()) $(target).innerHTML = '<div class="empty">리뷰를 불러오지 못했어요. 잠시 후 다시 시도해 주세요.</div>';
		});
}

// 화면 안 안내와 확인창(common/notice.js)이 있으면 그것을 쓰고, 없으면 브라우저 기본 창을 쓴다
const reviewNotice = (message) => (window.showNotice || alert)(message);
const reviewConfirm = (message, onOk) => window.askConfirm ? window.askConfirm(message, onOk) : (confirm(message) && onOk());

function openReviewEdit(id) {	// 본인 리뷰 수정 창을 지금 값으로 연다 (F-25-03)
	const r = (state.reviews || []).find(x => String(x.reviewId) === id);
	if (!r) return;
	state.editReview = r.reviewId;
	state.star = r.score;
	renderStars();
	$('#reviewEditForm').reset();
	$('#editContent').value = r.content;
	$('#editPhotoRemoveRow').classList.toggle('hide', !r.photoPath);	// 사진이 있는 리뷰만 지울 수 있다
	$('#reviewEditModal').classList.add('open');
}

function sendReviewChange(url, data) {	// 수정과 삭제의 공통 전송. 별점과 리뷰 수, 목록을 저장된 값으로 다시 그린다
	const f = byId(state.selected);
	return fetch(AUTH.path + url, { method: 'POST', body: data })
		.then(res => res.json().catch(() => ({})).then(d => {
			if (!res.ok) throw new Error(d.message || '');
			return d;
		}))
		.then(summary => {
			if (f) {
				f.rate = summary.averageRating;
				f.review = summary.reviewCount;
			}
			$('#reviewEditModal').classList.remove('open');
			renderAll();
		})
		.catch(err => reviewNotice(err.message || '리뷰를 저장하지 못했어요. 잠시 후 다시 시도해 주세요.'));
}

function deleteMyReview(id) {	// 본인 리뷰 삭제 (F-25-04)
	reviewConfirm('리뷰를 삭제할까요? 삭제해도 같은 식당에는 마지막 리뷰로부터 30일이 지나야 새 리뷰를 쓸 수 있어요.', () => sendReviewChange(`/review/api/reviews/${id}/delete`));
}

$('#reviewEditForm').addEventListener('submit', (e) => {
	e.preventDefault();
	const content = $('#editContent').value.trim();
	const photo = $('#editPhoto').files[0];
	if (!content) return reviewNotice('리뷰 내용을 입력해 주세요.');
	if (photo && photo.type !== 'image/jpeg' && photo.type !== 'image/png') return reviewNotice('리뷰 사진은 JPG 또는 PNG 파일만 등록할 수 있어요.');
	if (photo && photo.size > 2 * 1024 * 1024) return reviewNotice('리뷰 사진은 2MB 이하로 선택해 주세요.');

	const data = new FormData();
	data.append('score', state.star);
	data.append('content', content);
	if (photo) data.append('photo', photo);
	if ($('#editPhotoRemove').checked) data.append('removePhoto', 'true');

	const submit = $('#reviewEditForm button[type=submit]');
	submit.disabled = true;	// 두 번 눌러도 한 번만 보낸다
	sendReviewChange(`/review/api/reviews/${state.editReview}`, data).finally(() => { submit.disabled = false; });
});


function foodDetail(f, panel = 'primary') {
	const secondary = panel === 'secondary';
	const tab = secondary ? state.secondaryTab : state.tab;
	const names = ['기본정보', `리뷰 ${f.review ? f.review.toLocaleString() : ''}`.trim(), '메뉴', '사진', '소식', '주변 주차장'];
	let body = '';
	if (tab === 0) {
		body = `
		<div class="sec-title">혼잡도 <span class="sub">최근 20분 회원 제보</span></div>
		${reportBox(f)}
		<div class="sec-title">기본정보</div>
		<table class="info-tbl">
			<tr><th>주소</th><td>${esc(f.addr || '정보 없음')}</td></tr>
			<tr><th>영업시간</th><td>${esc(f.hours)}</td></tr>
			<tr><th>전화</th><td>${esc(f.tel || '정보 없음')}</td></tr>
			<tr><th>분류</th><td>${esc(f.cat)}</td></tr>
			${f.intro ? `<tr><th>소개</th><td style="white-space:pre-line;">${esc(f.intro)}</td></tr>` : ''}
			${f.parkingNote ? `<tr><th>주차 안내</th><td style="white-space:pre-line;">${esc(f.parkingNote)}</td></tr>` : ''}
		</table>`;
	}
	if (tab === 1) {
		// 리뷰 작성은 회원만. 본인 리뷰 수정 · 삭제는 마이페이지 > 내 활동에서 함
		body = secondary
			? '<div id="secondaryReviewList"><div class="empty">리뷰를 불러오는 중이에요.</div></div>'
			: (canWrite()
				? `<div class="sec-title">리뷰 <button type="button" class="btn primary sm" data-open="reviewModal">리뷰 작성</button></div>`
				: `<div class="sec-title">리뷰</div><div class="write-lock">${lockHtml('리뷰를', '/map?place=' + f.id)}</div>`)
				+ '<div id="reviewList"><div class="empty">리뷰를 불러오는 중이에요.</div></div>';
	}
	if (tab === 2) {	// 업체가 쓴 글이라 esc로 감싼다
		body = !f.extrasLoaded ? '<div class="empty">메뉴를 불러오는 중이에요.</div>'
			: f.extrasFailed ? '<div class="empty">메뉴를 불러오지 못했어요. 잠시 후 다시 시도해 주세요.</div>'
			// 왼쪽에 이름 · 설명 · 가격을 세로로, 오른쪽에 메뉴 사진 (m: [이름, 가격, 설명, 사진 주소])
			: f.menu.length ? f.menu.map(m => `<div class="menu-item">
				<div class="txt"><b>${esc(m[0])}</b>${m[2] ? `<span class="desc">${esc(m[2])}</span>` : ''}<span class="price${m[1] == null ? ' none' : ''}">${won(m[1])}</span></div>
				${m[3] ? `<div class="pic"><img src="${AUTH.path}${esc(m[3])}" alt="${esc(m[0])} 사진" loading="lazy" data-fallback="사진 없음"></div>` : '<div class="pic empty">사진 없음</div>'}
			</div>`).join('') : '<div class="empty">등록된 메뉴가 없어요</div>';
	}
	if (tab === 3) {	// 업체가 올린 대표 사진 · 메뉴 사진. 주소와 설명 모두 esc로 감싼다
		body = !f.extrasLoaded ? '<div class="empty">사진을 불러오는 중이에요.</div>'
			: f.extrasFailed ? '<div class="empty">사진을 불러오지 못했어요. 잠시 후 다시 시도해 주세요.</div>'
			: f.photos.length ? `<div class="photo-grid">${f.photos.map(p => `<figure class="photo-cell"><img src="${AUTH.path}${esc(p[0])}" alt="${esc(p[1] || '')}" loading="lazy"><figcaption>${esc(p[1] || '')}</figcaption></figure>`).join('')}</div>`
			: '<div class="empty">등록된 사진이 없어요</div>';
	}
	if (tab === 4) {
		body = !f.extrasLoaded ? '<div class="empty">소식을 불러오는 중이에요.</div>'
			: f.extrasFailed ? '<div class="empty">소식을 불러오지 못했어요. 잠시 후 다시 시도해 주세요.</div>'
			: f.news.length ? f.news.map(n => `<div class="news"><b>${esc(n[0])}</b>${n[2] ? `<p>${esc(n[2])}</p>` : ''}<span>${esc(n[1] || '')} · 업체 등록</span></div>`).join('') : '<div class="empty">등록된 소식이 없어요</div>';
	}
	if (tab === 5) body = nearList(f, '주차장', panel);

	return `
	<div class="d-photo thumb food">${foodPic(f)}</div>
	<div class="d-head">
		<div class="d-title-row"><h2>${esc(f.name)} <span class="badge food">${esc(f.cat)}</span></h2>${favoriteButton(f)}<button type="button" class="btn line sm" data-share-place="${esc(f.id)}" aria-label="시설 링크 복사">공유</button></div>
		<div class="line">${f.rate != null ? `<span class="star">★</span> ${f.rate} (${f.review.toLocaleString()})` : '리뷰 없음'} · ${openText(f)}</div>
		${noPinNote(f)}
	</div>
	<div class="d-actions">
		<button type="button" class="btn line sm" data-panel="${panel}" data-tab="5" id="${secondary ? 'secondaryNearBtn' : 'nearBtn'}">주변 주차장${(secondary ? state.secondaryNear : state.near) && (secondary ? state.secondaryNear : state.near).baseId === f.id ? ` ${(secondary ? state.secondaryNear : state.near).total.toLocaleString()}곳` : ''}</button>
		${routeAction(f)}
		<button type="button" class="btn primary sm" data-chat="${f.id}">그룹톡</button>
	</div>
	${tabs(names, panel)}
	<div class="d-body">${body}</div>`;
}

// 좌표가 없는 시설은 마커와 주변 장소를 보여 줄 수 없어 상세에서 알린다
const noPinNote = (p) => p.lat == null ? '<p class="notice no-pin">지도 위치 정보가 없어 지도에 표시되지 않아요. 주소를 참고해 주세요.</p>' : '';

function nearList(base, label, panel = 'primary') {
	const near = panel === 'secondary' ? state.secondaryNear : state.near;
	if (base.lat == null) return '<div class="empty">지도 위치 정보가 없어 주변 장소를 찾을 수 없어요</div>';
	if (!near || near.baseId !== base.id) return '<div class="empty">주변 장소를 찾는 중이에요.</div>';
	const list = near.ids.map(byId).filter(Boolean).slice(0, NEAR_LIST_LIMIT).map(p => ({ p, d: gap(p, base) }));
	if (!list.length) return `<div class="empty">반경 ${km(state.radius)} 안에 ${label}이 없어요</div>`;
	const shown = near.total > list.length ? ` · 전체 ${near.total.toLocaleString()}곳 중 가까운 ${list.length}곳` : '';
	return `<div class="sec-title">주변 ${label} <span class="sub">반경 ${km(state.radius)} · 직선거리 순${shown}</span></div>` +
		list.map(({ p, d }) => `
		<div class="near-item" data-go="${p.id}">
			<div class="thumb ${isFood(p) ? 'food' : 'park'}">${isFood(p) ? foodPic(p) : 'P'}</div>
			<div class="body">
				<b>${esc(p.name)}</b>
				<div class="line">직선 ${km(d)} · ${isFood(p) ? esc(p.cat) : availHtml(p)}</div>
			</div>
			<span class="go">보기 ›</span>
		</div>`).join('');
}

function parkDetail(p, panel = 'primary') {
	const secondary = panel === 'secondary';
	const tab = secondary ? state.secondaryTab : state.tab;
	const names = ['기본정보', '주차 현황', '혼잡도', '주변 식당'];
	let body = '';
	if (tab === 0) {
		body = `
		<table class="info-tbl">
			<tr><th>구분</th><td>${p.type}</td></tr>
			<tr><th>운영시간</th><td>${esc(p.hours)}</td></tr>
			<tr><th>요금</th><td>${esc(p.fee)}</td></tr>
			<tr><th>주차면</th><td>${p.apiTotal ? p.apiTotal + '면' : '정보 없음'}</td></tr>
			<tr><th>전화</th><td>${esc(p.tel || '정보 없음')}</td></tr>
		</table>`;
	}
	if (tab === 1) body = liveBlock(p);
	if (tab === 2) {
		// 업체 현황과 회원 제보는 서로 채우지 않는다. 둘 다 없을 때만 정보 없음 하나를 보여 준다 (F-11-01)
		const company = companyCrowdBox(p);
		body = `
		${company}
		${company && !p.report ? crowdStale() : reportBox(p)}
		<p class="notice">점유율 40% 미만 여유 · 80% 미만 보통 · 80% 이상 혼잡이에요. 체감 혼잡도는 회원이 느낀 정도라 따로 보여 줘요.</p>`;
	}
	if (tab === 3) body = nearList(p, '식당', panel);

	return `
	<div class="d-photo thumb park">P</div>
	<div class="d-head">
		<div class="d-title-row"><h2>${esc(p.name)} <span class="badge park">${p.type}</span></h2>${favoriteButton(p)}<button type="button" class="btn line sm" data-share-place="${esc(p.id)}" aria-label="시설 링크 복사">공유</button></div>
		<div class="line">${availHtml(p)}</div>
		${noPinNote(p)}
	</div>
	<div class="d-actions">
		<button type="button" class="btn line sm" data-panel="${panel}" data-tab="1">주차 현황</button>
		${routeAction(p)}
		<button type="button" class="btn primary sm" data-chat="${p.id}">그룹톡</button>
	</div>
	${tabs(names, panel)}
	<div class="d-body">${body}</div>`;
}

// 업체 현황 요약은 기존처럼 보여 주고, 등록된 도면과 자리별 상태는 서버 JSP 조각으로 읽는다.
function liveBlock(p) {
	const status = hasLive(p)
		? `<div class="box"><div class="head"><span>업체 현황 · ${p.mode === 'count' ? '빈자리 수' : p.mode === 'seat' ? '자리별 상태' : '있음 · 없음'}</span><span>${agoText(p.updated)} 갱신</span></div>${availHtml(p)}</div>`
		: `<div class="box"><div class="head"><span>업체 현황</span><span>${p.mode === 'expired' ? `마지막 갱신 ${agoText(p.updated)}` : ''}</span></div><span class="sub">${p.mode === 'expired' ? '최신 주차 현황 없음 · 20분이 지나 숨겼어요' : '주차 현황 정보 없음'}</span></div>`;
	return `${status}<div class="parking-drawing-content" data-parking-drawing="${p.facilityId}"><div class="empty">도면을 불러오는 중이에요.</div></div>`;
}

const parkingDrawingSequence = { primary: 0, secondary: 0 };
const parkingDrawingCache = new Map();
function loadParkingDrawing(place, panel = 'primary') {
	const container = document.querySelector(`#${panel === 'secondary' ? 'detailSecondary' : 'detail'} [data-parking-drawing]`);
	if (!container) return;
	const seq = ++parkingDrawingSequence[panel];
	const selected = () => panel === 'secondary'
		? state.secondarySelected === place.id && state.secondaryTab === 1
		: state.selected === place.id && state.tab === 1;
	const cached = parkingDrawingCache.get(String(place.facilityId));
	if (cached && Date.now() - cached.savedAt < 15000) {
		container.innerHTML = cached.html;
		return;
	}
	fetch(`${AUTH.path}/parking/facilities/${encodeURIComponent(place.facilityId)}/drawing`)
		.then(response => {
			if (!response.ok) throw new Error(`HTTP ${response.status}`);
			return response.text();
		})
		.then(html => {
			parkingDrawingCache.set(String(place.facilityId), { html, savedAt: Date.now() });
			if (seq === parkingDrawingSequence[panel] && selected() && container.isConnected) container.innerHTML = html;
		})
		.catch(() => {
			if (seq === parkingDrawingSequence[panel] && selected() && container.isConnected) {
				container.innerHTML = '<div class="empty">도면을 불러오지 못했어요. 잠시 후 다시 열어 주세요.</div>';
			}
		});
}

let parkingDrawingZoomFocus = null;
function closeParkingDrawingZoom() {
	const overlay = document.querySelector('.pv-zoom-overlay');
	if (!overlay) return;
	overlay.remove();
	document.body.classList.remove('pv-zoom-open');
	if (parkingDrawingZoomFocus && parkingDrawingZoomFocus.isConnected) parkingDrawingZoomFocus.focus();
	parkingDrawingZoomFocus = null;
}

function parkingZoomBounds(map) {	// 지도가 화면 안에 다 보일 때만 지도 위에 띄운다. 지도가 아래로 내려간 화면에서는 화면 전체를 쓴다
	const width = document.documentElement.clientWidth;
	const height = window.innerHeight;
	const visible = map.width > 0 && map.height > 0 && map.left >= 0 && map.top >= 0 && map.right <= width && map.bottom <= height;
	return visible ? map : { left: 0, top: 0, width, height };
}

function openParkingDrawingZoom(button) {
	const details = button.closest('details');
	const sourceSvg = details && details.querySelector('.pv-scroll svg');
	const mapPane = $('#map');
	if (!sourceSvg || !mapPane) return;
	closeParkingDrawingZoom();
	const bounds = parkingZoomBounds(mapPane.getBoundingClientRect());
	const overlay = document.createElement('div');
	overlay.className = 'pv-zoom-overlay';
	overlay.setAttribute('role', 'presentation');
	overlay.style.left = `${bounds.left}px`;
	overlay.style.top = `${bounds.top}px`;
	overlay.style.width = `${bounds.width}px`;
	overlay.style.height = `${bounds.height}px`;

	const dialog = document.createElement('section');
	dialog.className = 'pv-zoom-dialog';
	dialog.setAttribute('role', 'dialog');
	dialog.setAttribute('aria-modal', 'true');
	dialog.setAttribute('aria-label', `${button.dataset.drawingZoom} 주차장 도면 확대 보기`);
	const header = document.createElement('header');
	header.className = 'pv-zoom-header';
	const title = document.createElement('strong');
	title.textContent = `${button.dataset.drawingZoom} 주차장 도면`;
	const close = document.createElement('button');
	close.type = 'button';
	close.className = 'pv-zoom-close';
	close.setAttribute('aria-label', '도면 확대 창 닫기');
	close.textContent = '×';
	close.addEventListener('click', closeParkingDrawingZoom);
	header.append(title, close);

	const content = document.createElement('div');
	content.className = 'pv-zoom-content parking-viewer';
	const svg = sourceSvg.cloneNode(true);
	svg.removeAttribute('height');
	svg.style.width = '100%';
	svg.style.height = 'auto';
	svg.style.maxWidth = '100%';
	content.appendChild(svg);
	dialog.append(header, content);
	overlay.appendChild(dialog);
	overlay.addEventListener('click', event => {
		if (event.target === overlay) closeParkingDrawingZoom();
	});
	document.body.appendChild(overlay);
	document.body.classList.add('pv-zoom-open');
	parkingDrawingZoomFocus = button;
	close.focus();
}

document.addEventListener('keydown', event => {
	if (event.key === 'Escape' && document.querySelector('.pv-zoom-overlay')) closeParkingDrawingZoom();
});

/* ---------- 그룹톡 ---------- */
// 보낸 사람 표시는 서버가 DB로 정한 senderRole만 따른다. 닉네임으로는 구분하지 않는다
function msgHtml(m) {
	const cls = m.mine ? 'mine' : m.admin ? 'admin' : m.owner ? 'owner' : '';
	const tags = (m.admin ? '<span class="tag admin">운영자</span>' : '') + (m.owner ? '<span class="tag owner">사장님</span>' : '') + (m.report ? '<span class="tag report">현장 제보</span>' : '') + (m.gps ? '<span class="tag gps">GPS 통과</span>' : '');
	const st = !m.mine ? '' : m.state === 'fail'
		? `<div class="state fail">전송 실패 · <button type="button" data-resend="${esc(m.requestKey || '')}">다시 보내기</button></div>`
		: `<div class="state">${m.state === 'sending' ? '전송 중…' : '전송됨'}</div>`;
	return `<div class="msg ${cls}"><div class="who">${esc(m.who)} · ${m.time} ${tags}</div><div class="bubble">${esc(m.text)}</div>${st}</div>`;
}

let chatRoom = null;		// 지금 열린 그룹톡 방
let chatSocket = null;	// 새 메시지를 받는 연결
let chatVersion = 0;		// 방을 다시 열 때 이전 응답을 구분한다
let chatLoading = false;
let chatBefore = null, chatHasMore = false, chatOlderLoading = false, chatOlderFailed = false;
let reportSending = false;
const outgoingMessages = new Map();	// 실패한 요청도 같은 키와 내용으로 다시 보낸다
const shownMessages = new Set();		// 이미 화면에 있는 메시지 번호
const pendingMessages = new Map();		// 요청 키 → 전송 중인 말풍선
const CHAT_POLL_MS = 4000;		// 그룹톡을 열어 둔 동안 새 메시지를 읽는 간격
let chatPollTimer = null;		// 다른 PC 서버로 들어온 메시지와 연결이 끊긴 동안의 메시지를 읽는 타이머
let reportSummary = null;		// 최근 20분 제보 집계
let reportSummaryFailed = false;	// 집계를 다시 읽지 못했는지
let reportSummaryTimer = null;	// 현장 제보 탭을 보는 동안 집계를 다시 읽는 타이머

function closeChatSocket() {
	chatVersion++;
	chatLoading = false;
	chatBefore = null; chatHasMore = false; chatOlderLoading = false; chatOlderFailed = false;
	$('#chatHistory').classList.add('hide');
	reportSending = false;
	state.chatFor = null;
	if (chatSocket) {
		chatSocket.onmessage = null;
		chatSocket.onclose = null;
		chatSocket.close();
	}
	chatSocket = null;
	chatRoom = null;
	clearInterval(chatPollTimer);
	chatPollTimer = null;
	clearInterval(reportSummaryTimer);
	reportSummaryTimer = null;
	reportSummary = null;
	reportSummaryFailed = false;
	shownMessages.clear();
	pendingMessages.clear();
	outgoingMessages.clear();
}

function renderChatHistory() {
	const visible = chatRoom && chatHasMore && $('#chatTabs button.on').dataset.ctab === 'talk';
	$('#chatHistory').classList.toggle('hide', !visible);
	$('#chatOlder').disabled = chatOlderLoading;
	$('#chatOlder').textContent = chatOlderLoading ? '불러오는 중…' : chatOlderFailed ? '이전 대화 다시 불러오기' : '이전 대화 더 보기 · 최근 30일';
}

function loadEarlierMessages() {
	if (!chatRoom || !chatHasMore || chatOlderLoading || chatBefore == null) return;
	const roomId = chatRoom.roomId, version = chatVersion, before = chatBefore;
	chatOlderLoading = true; chatOlderFailed = false;
	renderChatHistory();
	return fetch(`${AUTH.path}/chat/api/rooms/${roomId}/messages?before=${before}`)
		.then(res => {
			if (!res.ok) throw new Error('HTTP ' + res.status);
			return res.json();
		})
		.then(list => {
			if (!isChatCurrent(version, roomId)) return;
			const talk = $('#chatTalk'), height = talk.scrollHeight, top = talk.scrollTop, first = talk.firstChild;
			list.forEach(d => {
				if (d.roomId !== roomId || shownMessages.has(d.messageId)) return;
				shownMessages.add(d.messageId);
				const box = document.createElement('div');
				box.innerHTML = msgHtml(toMsg(d));
				talk.insertBefore(box.firstChild, first);
			});
			talk.scrollTop = top + talk.scrollHeight - height;
			chatHasMore = list.length === 100;
			if (list.length) chatBefore = list[0].messageId;
		})
		.catch(() => { if (isChatCurrent(version, roomId)) chatOlderFailed = true; })
		.finally(() => {
			if (!isChatCurrent(version, roomId)) return;
			chatOlderLoading = false; renderChatHistory();
		});
}

function fetchChatMessages() {
	if (!chatRoom) return;
	const roomId = chatRoom.roomId;
	const version = chatVersion;
	fetch(`${AUTH.path}/chat/api/rooms/${roomId}/messages`)
		.then(res => {
			if (!res.ok) throw new Error('HTTP ' + res.status);
			return res.json();
		})
		.then(list => {
			if (version === chatVersion && chatRoom && chatRoom.roomId === roomId) list.forEach(receiveMessage);
		})
		.catch(() => { /* 다음 차례에 다시 읽는다 */ });
}

function fetchReportSummary() {
	if (!chatRoom) return;
	const roomId = chatRoom.roomId;
	const version = chatVersion;
	fetch(`${AUTH.path}/chat/api/rooms/${roomId}/report-summary`)
		.then(res => {
			if (!res.ok) throw new Error('HTTP ' + res.status);
			return res.json();
		})
		.then(summary => {
			if (version !== chatVersion || !chatRoom || chatRoom.roomId !== roomId) return;
			reportSummary = summary;
			reportSummaryFailed = false;
			renderReportSummary();
		})
		.catch(() => {
			if (version !== chatVersion || !chatRoom || chatRoom.roomId !== roomId) return;
			reportSummaryFailed = true;
			renderReportSummary();
		});
}

// 집계 칸만 다시 그린다. 입력 중인 제보 값은 그대로 둔다 (F-20-01, F-21-01)
function renderReportSummary() {
	const box = $('#rpSummary');
	if (!box) return;
	const s = reportSummary;
	const level = s && CROWD[s.crowdLevel];
	const time = s && s.lastReportTime ? `<div class="sub" style="margin-top:4px;">마지막 제보 ${esc(s.lastReportTime.slice(5, 16))}</div>` : '';
	box.innerHTML = `
		<div class="head"><span>최근 20분 집계 · 회원별 최신 제보</span>${level ? `<span>${s.memberCount}명</span>` : ''}</div>
		${level ? crowdBadge(level) : '<span class="sub">정보 없음</span>'}
		${time}
		${reportSummaryFailed ? '<div class="sub" style="margin-top:4px;">최신 집계를 불러오지 못했어요. 위 내용은 이전 값일 수 있어요.</div>' : ''}`;
}

function toMsg(d) {
	return {
		who: d.nickname, time: (d.sentTime || '').slice(11, 16), text: d.content,
		mine: AUTH.memberId != null && d.memberId === AUTH.memberId,
		owner: d.senderRole === 'OWNER', admin: d.senderRole === 'ADMIN',
		report: d.messageType === 'REPORT', gps: d.gpsStatus === 'VERIFIED', state: 'sent'
	};
}

// 목록, 내 전송 응답, 실시간 연결 어디에서 받아도 한 번만 보여 준다
function receiveMessage(d) {
	if (!chatRoom || (d.roomId != null && d.roomId !== chatRoom.roomId)) return;
	const operation = outgoingMessages.get(d.requestKey);
	if (shownMessages.has(d.messageId)) {
		if (operation) {
			operation.delivered = true;
			operation.el.remove();
			pendingMessages.delete(d.requestKey);
			outgoingMessages.delete(d.requestKey);
		}
		return;
	}
	shownMessages.add(d.messageId);
	const el = pendingMessages.get(d.requestKey) || (operation && operation.el);
	pendingMessages.delete(d.requestKey);
	outgoingMessages.delete(d.requestKey);
	if (operation) operation.delivered = true;
	if (el) replaceMsg(el, toMsg(d));
	else appendMsg(toMsg(d));
}

function openChat(id) {
	const p = byId(id);
	if (!p) return;
	if (state.chatFor === id && (chatLoading || chatRoom)) return;
	closeChatSocket();
	state.chatFor = id;
	state.report = {};
	chatLoading = true;
	const version = chatVersion;
	const current = () => version === chatVersion && state.chatFor === id;
	const food = isFood(p);
	$('#chatThumb').className = 'chat-thumb thumb ' + (food ? 'food' : 'park');
	$('#chatThumb').textContent = food ? p.emoji : 'P';
	$('#chatTitle').textContent = p.name + ' 그룹톡';
	$('#chatTalk').innerHTML = '<div class="empty">그룹톡을 불러오는 중이에요.</div>';
	renderReport();
	setChatTab('talk');
	$('#chat').classList.add('open');
	$('#layout').classList.add('chat-open');
	relayoutMap();
	const fail = (msg) => {
		if (!current()) return;
		chatLoading = false;
		$('#chatTalk').innerHTML = `<div class="empty">${esc(msg)}</div>`;
		$('#chatForm').classList.add('hide');
	};
	return fetch(`${AUTH.path}/chat/api/rooms?facilityId=${p.facilityId}`)
		.then(roomRes => {
			if (!current()) return null;
			if (roomRes.status === 404) { fail('이 시설의 그룹톡 방이 아직 없어요.'); return null; }
			if (!roomRes.ok) throw new Error('HTTP ' + roomRes.status);
			return roomRes.json();
		})
		.then(room => {
			if (!room || !current()) return null;
			return fetch(`${AUTH.path}/chat/api/rooms/${room.roomId}/messages`)
				.then(listRes => {
					if (!listRes.ok) throw new Error('HTTP ' + listRes.status);
					return listRes.json();
				})
				.then(list => {
					if (!current()) return;
					chatLoading = false;
					chatRoom = room;
					chatBefore = list.length ? list[0].messageId : null;
					chatHasMore = list.length === 100;
					setChatTab($('#chatTabs button.on').dataset.ctab);
					$('#chatTalk').innerHTML = list.length ? '' : '<div class="empty">첫 메시지를 남겨 보세요.</div>';
					list.forEach(receiveMessage);
					$('#chatTalk').scrollTop = 99999;
					clearInterval(chatPollTimer);
					chatPollTimer = setInterval(fetchChatMessages, CHAT_POLL_MS);	// 실시간 연결은 같은 서버의 접속자에게만 닿아서, 연결되어 있어도 계속 읽는다
					const scheme = location.protocol === 'https:' ? 'wss' : 'ws';
					const socket = new WebSocket(`${scheme}://${location.host}${AUTH.path}/chat/ws?roomId=${room.roomId}`);
					chatSocket = socket;
					socket.onmessage = (e) => {
						if (!current() || chatSocket !== socket) return;
						let d;
						try { d = JSON.parse(e.data); } catch (ignored) { return; }
						receiveMessage(d);
						if (d.messageType === 'REPORT') fetchReportSummary();
					};
					socket.onclose = () => {
						if (!current() || chatSocket !== socket || !chatRoom) return;
						chatSocket = null;
						fetchChatMessages();	// 끊기는 동안 놓친 메시지를 바로 읽는다. 이후에는 위의 타이머가 이어서 읽는다
					};
				});
		})
		.catch(() => fail('그룹톡을 불러오지 못했어요. 잠시 후 다시 시도해 주세요.'));
}

function renderReport() {
	const p = byId(state.chatFor);
	if (!p) return;
	const food = isFood(p);
	const opt = (key, vals) => vals.map(v => `<button type="button" class="${state.report[key] === v ? 'on' : ''}" data-rp="${key}" data-val="${v}">${v}</button>`).join('');
	$('#chatReport').innerHTML = `
		<div class="box" id="rpSummary" style="margin-bottom:14px;"></div>
		<div class="rp-group"><label>혼잡도</label><div class="rp-opts">${opt('crowd', ['여유', '보통', '혼잡'])}</div></div>
		${food
			? `<div class="rp-group"><label>대기시간 (선택)</label><div class="rp-opts"><input type="number" min="0" max="240" id="rpWait" value="${esc(state.report.wait || '')}" placeholder="분"> <span class="help">모르면 비워 두세요</span></div></div>`
			: `<div class="rp-group"><label>자리 여부</label><div class="rp-opts">${opt('seat', ['있음', '없음', '모름'])}</div></div>`}
		${canWrite()
			? `<button type="button" class="btn primary" style="width:100%;" id="rpSubmit" ${reportSending ? 'disabled' : ''}>${reportSending ? '전송 중…' : '제보하기'}</button>`
			: `<div class="write-lock">${lockHtml('제보를', '/map?place=' + p.id)}</div>`}
		<p class="help" style="margin-top:10px;">시설 150m 안에서 제보하면 GPS 통과 표시가 붙어요. 위치를 확인하지 못해도 제보는 저장돼요.</p>`;
	renderReportSummary();
}

// 비회원 · 차단 회원은 그룹톡을 읽기만 함 (F-12-01, F-04-01)
function setChatTab(t) {
	document.querySelectorAll('#chatTabs button').forEach(b => b.classList.toggle('on', b.dataset.ctab === t));
	$('#chatTalk').classList.toggle('hide', t !== 'talk');
	renderChatHistory();
	$('#chatReport').classList.toggle('hide', t !== 'report');
	$('#chatForm').classList.toggle('hide', t !== 'talk' || !canWrite() || !chatRoom);	// 방이 없으면 입력창을 보여 주지 않는다
	$('#chatLock').classList.toggle('hide', t !== 'talk' || canWrite());
	if (!canWrite()) $('#chatLock').innerHTML = lockHtml('채팅을', '/map?place=' + state.chatFor);

	clearInterval(reportSummaryTimer);	// 현장 제보 탭을 보는 동안만 집계를 다시 읽는다 (F-21-01)
	reportSummaryTimer = null;
	if (t === 'report') {
		fetchReportSummary();
		reportSummaryTimer = setInterval(fetchReportSummary, 30000);
	}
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
	const empty = $('#chatTalk .empty');
	if (empty) empty.remove();
	$('#chatTalk').appendChild(el);
	$('#chatTalk').scrollTop = 99999;
	return el;
}

// 메시지 저장은 서버가 하고, 저장된 값이 돌아오면 말풍선을 바꾼다. report에는 제보 항목과 위치가 들어온다
function replaceMsg(el, message) {
	const box = document.createElement('div');
	box.innerHTML = msgHtml(message);
	const replacement = box.firstChild;
	el.replaceWith(replacement);
	return replacement;
}
function isChatCurrent(version, roomId) {
	return version === chatVersion && chatRoom && chatRoom.roomId === roomId;
}
// 다시 보내기도 최초 요청의 방, 내용, 요청 키를 유지한다 (F-17-02).
function sendMine(text, report, operation) {
	if (!canWrite() || !chatRoom) return Promise.resolve(false);
	if (!operation) {
		operation = {
			requestKey: window.crypto && crypto.randomUUID ? crypto.randomUUID() : Date.now() + '-' + Math.random().toString(36).slice(2),
			roomId: chatRoom.roomId, version: chatVersion, text,
			report: report ? Object.assign({}, report) : null, busy: false, delivered: false, el: null
		};
		outgoingMessages.set(operation.requestKey, operation);
	}
	if (operation.busy || operation.delivered || !isChatCurrent(operation.version, operation.roomId)) return Promise.resolve(false);
	operation.busy = true;
	if (operation.el) operation.el.remove();
	const requestKey = operation.requestKey;
	operation.el = appendMsg({ who: AUTH.nick, time: nowTime(), text: operation.text, mine: true, report: !!operation.report, state: 'sending' });
	pendingMessages.set(requestKey, operation.el);
	return fetch(`${AUTH.path}/chat/api/rooms/${operation.roomId}/messages`, {
		method: 'POST',
		headers: { 'Content-Type': 'application/json' },
		body: JSON.stringify(Object.assign({ messageType: operation.report ? 'REPORT' : 'CHAT', content: operation.text, requestKey }, operation.report || {}))
	})
		.then(res => res.json().catch(() => ({})).then(data => {
			if (!res.ok) throw new Error(data.message || '메시지를 보내지 못했어요. 다시 시도해 주세요.');
			if (!data.messageId) throw new Error('전송 결과를 확인하지 못했어요. 다시 보내기를 눌러 주세요.');
			return data;
		}))
		.then(data => {
			operation.busy = false;
			if (!isChatCurrent(operation.version, operation.roomId)) return false;
			receiveMessage(data);
			if (operation.report) {
				fetchReportSummary();
				reloadPlaces();
				if (data.reportNotice) showNotice(data.reportNotice);
			}
			return true;
		})
		.catch(err => {
			operation.busy = false;
			if (operation.delivered) return true;
			if (!isChatCurrent(operation.version, operation.roomId)) return false;
			pendingMessages.delete(requestKey);
			operation.el = replaceMsg(operation.el, { who: AUTH.nick, time: nowTime(), text: operation.text, mine: true,
				report: !!operation.report, state: 'fail', requestKey });
			showNotice(err.message || '메시지를 보내지 못했어요. 다시 시도해 주세요.');
			return false;
		});
}
function submitReport() {
	if (reportSending) return;
	if (!canWrite()) return showNotice('로그인 후 이용해 주세요.');
	if (!chatRoom) return showNotice('이 시설의 그룹톡 방이 아직 없어서 제보할 수 없어요.');
	const crowd = state.report.crowd;
	const waitInput = $('#rpWait');
	const wait = waitInput ? waitInput.value.trim() : '';
	const seat = state.report.seat === '모름' ? null : state.report.seat;
	if (wait && (!/^\d+$/.test(wait) || Number(wait) > 240)) return showNotice('대기시간은 0~240분의 정수로 입력해 주세요.');
	if (!crowd && !wait && !seat) return showNotice('아는 항목을 하나 이상 골라 주세요.');
	state.report.wait = wait;
	const parts = [];
	if (crowd) parts.push('혼잡도 ' + crowd);
	if (wait) parts.push('대기 ' + wait + '분');
	if (seat) parts.push('자리 ' + seat);
	const report = {
		crowdLevel: { '여유': 'LOW', '보통': 'MEDIUM', '혼잡': 'HIGH' }[crowd] || null,
		waitMinutes: wait ? Number(wait) : null,
		seat: seat ? (seat === '있음' ? 'YES' : 'NO') : null
	};
	const version = chatVersion;
	const roomId = chatRoom.roomId;
	reportSending = true;
	renderReport();
	let located = false;
	const send = pos => {
		if (located) return;
		located = true;
		if (!isChatCurrent(version, roomId)) return;
		if (pos) Object.assign(report, { latitude: pos.coords.latitude, longitude: pos.coords.longitude, gpsTimestamp: pos.timestamp });
		setChatTab('talk');
		return sendMine(parts.join(' · '), report)
			.then(sent => { if (sent && isChatCurrent(version, roomId)) state.report = {}; })
			.finally(() => {
				if (!isChatCurrent(version, roomId)) return;
				reportSending = false;
				renderReport();
			});
	};
	if (!navigator.geolocation) return send(null);
	navigator.geolocation.getCurrentPosition(send, () => send(null), { timeout: 8000 });
}

/* ---------- 동작 ---------- */
// 이미지 오류는 위로 전파되지 않아 캡처 단계에서 받는다. data-fallback이 있는 사진만 되돌린다
document.addEventListener('error', (e) => {
	const img = e.target;
	if (img && img.tagName === 'IMG' && img.dataset && img.dataset.fallback !== undefined) restoreBrokenPhoto(img);
}, true);
let placeNavigation = 0;

function updatePlaceUrl() {
	const url = new URL(location.href);
	const id = state.secondarySelected || state.selected;
	url.searchParams.delete('source');
	if (id) url.searchParams.set('place', id);
	else url.searchParams.delete('place');
	if (!id && state.mode === 'park') url.searchParams.set('mode', 'park');
	else url.searchParams.delete('mode');
	if (url.href !== location.href) history.pushState(null, '', url);
}

function clearPlaceSelection(secondaryOnly = false) {
	if (!secondaryOnly) {
		state.selected = null;
		state.near = null;
		state.tab = 0;
		nearSeq++;
	}
	state.secondarySelected = null;
	state.secondaryNear = null;
	state.secondaryTab = 0;
	secondaryNearSeq++;
}

function closePlaceDetail(secondaryOnly = false) {
	placeNavigation++;
	clearPlaceSelection(secondaryOnly);
	updatePlaceUrl();
	renderAll();
}

async function fetchLinkedPlace(id) {
	const match = placeIdPattern.exec(id || '');
	if (!match) return null;
	const data = await fetchPlace(match[1]);
	const place = data && toPlace(data);
	return place && place.id === id ? place : null;
}

async function restorePlaceFromUrl() {
	const navigation = ++placeNavigation;
	const params = new URLSearchParams(location.search);
	const id = params.get('place');
	let place = byId(id);
	let message = '찾을 수 없는 시설이에요. 지도에서 다시 골라 주세요.';
	if (!place && id) {
		place = await fetchLinkedPlace(id).catch(() => {
			message = '시설 정보를 불러오지 못했어요. 잠시 후 다시 시도해 주세요.';
			return null;
		});
		if (navigation !== placeNavigation) return;
		if (place && !byId(id)) setPlaces(all().concat({ ...place, extra: true }));
	}
	if (place) {
		if (kmap && place.lat != null && place.lng != null) {
			ignoreIdleUntil = Date.now() + 800;
			kmap.setCenter(latLngOf(place));
		}
		select(id, true);
		if (placesQuery() !== lastQuery) reloadPlaces();
		return;
	}
	clearPlaceSelection();
	const mode = params.get('mode') === 'park' ? 'park' : 'food';
	if (mode !== state.mode) setMode(mode, true);
	else renderAll();
	if (id) showNotice(message);
}

function select(id, fromUrl = false, viewPath = 'MAP') {
	const picked = byId(id);
	if (!picked) return;
	if (!fromUrl) placeNavigation++;
	const primary = byId(state.selected);
	// 상세가 열린 상태에서 반경 안의 반대 종류 시설을 고르면 기존 상세를 유지하고 옆 패널로 연다.
	if (!fromUrl && primary && isFood(picked) !== isFood(primary) && primary.lat != null && picked.lat != null && gap(picked, primary) <= state.radius) {
		if (state.secondarySelected !== id) recordFacilityView(picked, viewPath);
		state.secondarySelected = id;
		state.secondaryTab = 0;
		updatePlaceUrl();
		renderAll();
		if (kmap && picked.lat != null) {
			ignoreIdleUntil = Date.now() + 800;
			kmap.panTo(latLngOf(picked));
		}
		loadNear(picked, 'secondary');
		$('#detailSecondary').scrollTop = 0;
		return;
	}
	const food = isFood(picked);
	if ((food ? 'food' : 'park') !== state.mode) setMode(food ? 'food' : 'park', true);
	if (state.selected !== id) recordFacilityView(picked, viewPath);
	state.selected = id;
	state.secondarySelected = null;
	state.secondaryNear = null;
	secondaryNearSeq++;
	state.tab = 0;
	if (!fromUrl) updatePlaceUrl();
	renderAll();
	if (kmap && picked.lat != null) {
		ignoreIdleUntil = Date.now() + 800;
		kmap.panTo(latLngOf(picked));
	}
	loadNear(picked);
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
		placeNavigation++;
		clearPlaceSelection();
		updatePlaceUrl();
	}
	renderFilters();
	renderAll();
	if (placesQuery() !== lastQuery) reloadPlaces();	// 지운 필터를 조회에도 반영한다
}

function renderAll() {
	renderList();
	renderMap();
	renderDetail();
	renderSecondaryDetail();
	const layoutKey = `${state.selected != null}|${state.secondarySelected != null}|${$('#chat').classList.contains('open')}`;
	if (motion.layoutKey !== layoutKey) {
		motion.layoutKey = layoutKey;
		relayoutMap();
	}
}

function updateFilterNav() {
	const row = $('#filterRow');
	$('.filter-nav.prev').hidden = row.scrollLeft <= 2;
	$('.filter-nav.next').hidden = row.scrollLeft + row.clientWidth >= row.scrollWidth - 2;
}

function changeRadius(button) {
	const radius = Number(button.dataset.r);
	if (![300, 500, 1000].includes(radius)) return;
	state.radius = radius;
	$('#radiusLabel').textContent = `반경 ${km(radius)}`;
	$('#radiusBar').querySelectorAll('[data-r]').forEach(b => b.classList.toggle('on', b === button));
	// 원과 이미 읽어 둔 마커는 즉시 새 범위로 다시 그리고, 서버 주변 목록은 이어서 갱신한다.
	renderAll();
	const picked = byId(state.selected);
	if (picked) loadNear(picked);
	const secondary = byId(state.secondarySelected);
	if (secondary) loadNear(secondary, 'secondary');
}

// 지도 위 반경 버튼은 지도의 다른 클릭 동작과 분리해 직접 처리한다.
$('#radiusBar').addEventListener('click', (e) => {
	const button = e.target.closest('[data-r]');
	if (!button) return;
	e.preventDefault();
	e.stopPropagation();
	changeRadius(button);
});

document.addEventListener('click', (e) => {
	const t = e.target;
	let el;
	if ((el = t.closest('[data-drawing-zoom]'))) {
		e.preventDefault();
		e.stopPropagation();
		openParkingDrawingZoom(el);
		return;
	}
	if (!t.closest('.route-menu, [data-route-open]')) closeRouteMenus();
	if ((el = t.closest('[data-route-open]'))) {
		const id = el.dataset.routeOpen;
		const menu = document.querySelector(`[data-route-menu="${id}"]`);
		const opening = menu && menu.hidden;
		closeRouteMenus();
		if (menu && opening) {
			showRouteMenu(el, menu);
			el.setAttribute('aria-expanded', 'true');
			prepareRouteOrigin(id, menu);
		}
		return;
	}
	if ((el = t.closest('[data-route-mode]'))) return openDirections(el.dataset.routeTarget, el.dataset.routeMode);
	if ((el = t.closest('[data-favorite-toggle]'))) { e.preventDefault(); e.stopPropagation(); return toggleFavorite(el.dataset.favoriteToggle, el); }
	if ((el = t.closest('[data-share-place]'))) return sharePlace(el.dataset.sharePlace);
	if ((el = t.closest('[data-mode]'))) { e.preventDefault(); return setMode(el.dataset.mode); }
	if ((el = t.closest('[data-filter]'))) { state.filters[el.dataset.filter] = !state.filters[el.dataset.filter]; renderFilters(); renderAll(); return reloadPlaces(); }
	if ((el = t.closest('[data-fnav]'))) { $('#filterRow').scrollBy({ left: +el.dataset.fnav * 160 }); return; }
	if (t.closest('#filterReset')) { state.filters = {}; state.area = null; renderFilters(); renderAll(); return reloadPlaces(); }
	if ((el = t.closest('.place, .mk'))) return select(el.dataset.id, false, el.classList.contains('mk') ? 'MAP' : keyword() ? 'SEARCH' : 'MAP');
	if ((el = t.closest('.near-item'))) return select(el.dataset.go, false, 'NEARBY');
	if ((el = t.closest('[data-go]'))) return select(el.dataset.go, false, keyword() ? 'SEARCH' : 'MAP');
	if ((el = t.closest('[data-tab]'))) {
		if (el.dataset.panel === 'secondary') {
			state.secondaryTab = +el.dataset.tab;
			const secondary = byId(state.secondarySelected);
			renderSecondaryDetail();
			if (secondary && state.secondaryTab === (isFood(secondary) ? 5 : 3)) loadNear(secondary, 'secondary');
			return;
		}
		state.tab = +el.dataset.tab;
		if (state.tab === 5 && byId(state.selected) && isFood(byId(state.selected))) loadNear(byId(state.selected));
		return renderDetail();
	}
	if ((el = t.closest('[data-chat]'))) return openChat(el.dataset.chat);
	if ((el = t.closest('[data-ctab]'))) return setChatTab(el.dataset.ctab);
	if ((el = t.closest('[data-rp]'))) {
		const wait = $('#rpWait');
		if (wait) state.report.wait = wait.value;
		state.report[el.dataset.rp] = el.dataset.val;
		return renderReport();
	}
	if (t.closest('#rpSubmit')) return submitReport();
	if (t.closest('#chatOlder')) return loadEarlierMessages();
	if ((el = t.closest('[data-resend]'))) {
		const operation = outgoingMessages.get(el.dataset.resend);
		if (operation) return sendMine(operation.text, operation.report, operation);
		return;
	}
	if ((el = t.closest('[data-show]'))) {
		state.show = el.dataset.show;
		document.querySelectorAll('[data-show]').forEach(b => b.classList.toggle('on', b === el));
		return renderMap();
	}
	if ((el = t.closest('[data-zoom]'))) {
		if (kmap) kmap.setLevel(kmap.getLevel() - (+el.dataset.zoom), { animate: true });
		return;
	}
	if (t.closest('#areaSearch')) { state.area = kmap && keyword() ? kmap.getBounds() : null; return reloadPlaces(); }
	if (t.closest('#secondaryDetailClose')) return closePlaceDetail(true);
	if (t.closest('#detailClose')) return closePlaceDetail();
	if (t.closest('#chatClose')) { closeChatSocket(); $('#chat').classList.remove('open'); $('#layout').classList.remove('chat-open'); return relayoutMap(); }
	if ((el = t.closest('[data-open]'))) { state.star = 0; renderStars(); $('#reviewForm').reset(); return $('#' + el.dataset.open).classList.add('open'); }
	if ((el = t.closest('[data-star]'))) { state.star = +el.dataset.star; return renderStars(); }
	if ((el = t.closest('[data-review-edit]'))) return openReviewEdit(el.dataset.reviewEdit);
	if ((el = t.closest('[data-review-del]'))) return deleteMyReview(el.dataset.reviewDel);
	if (t.closest('[data-close]') || t.classList.contains('modal')) document.querySelectorAll('.modal.open').forEach(m => m.classList.remove('open'));
});

function renderStars() {
	document.querySelectorAll('#starInput button, #editStarInput button').forEach(b => b.classList.toggle('on', +b.dataset.star <= state.star));
}

$('#reviewForm').addEventListener('submit', (e) => {
	e.preventDefault();
	const f = byId(state.selected);
	const content = $('#reviewContent').value.trim();
	const photo = $('#reviewPhoto').files[0];
	if (!f || !isFood(f)) return;
	if (!state.star) return showNotice('별점을 1~5점 중에서 골라 주세요.');
	if (!content) return showNotice('리뷰 내용을 입력해 주세요.');
	if (photo && photo.type !== 'image/jpeg' && photo.type !== 'image/png') return showNotice('리뷰 사진은 JPG 또는 PNG 파일만 등록할 수 있어요.');
	if (photo && photo.size > 2 * 1024 * 1024) return showNotice('리뷰 사진은 2MB 이하로 선택해 주세요.');

	const data = new FormData();
	data.append('score', state.star);
	data.append('content', content);
	if (photo) data.append('photo', photo);

	const submit = $('#reviewForm button[type=submit]');
	submit.disabled = true;	// 두 번 눌러도 한 번만 보낸다
	fetch(`${AUTH.path}/review/api/facilities/${f.facilityId}`, { method: 'POST', body: data })
		.then(res => res.json().catch(() => ({})).then(d => {
			if (!res.ok) throw new Error(d.message || '');
			return d;
		}))
		.then(summary => {
			f.rate = summary.averageRating;
			f.review = summary.reviewCount;
			$('#reviewModal').classList.remove('open');
			renderAll();	// 별점과 리뷰 수, 목록을 저장된 값으로 다시 그린다
			if (summary.earnedPoint > 0) showNotice(`리뷰를 등록했어요. ${summary.earnedPoint.toLocaleString()}P를 받았어요.`);
		})
		.catch(err => showNotice(err.message || '리뷰를 저장하지 못했어요. 잠시 후 다시 시도해 주세요.'))
		.finally(() => { submit.disabled = false; });
});

$('#chatForm').addEventListener('submit', (e) => {
	e.preventDefault();
	const text = $('#chatText').value.trim();
	if (!text) return;
	sendMine(text, null);
	$('#chatText').value = '';
});

$('#filterRow').addEventListener('scroll', updateFilterNav);
window.addEventListener('resize', () => { updateFilterNav(); relayoutMap(); });
$('#searchInput').addEventListener('input', () => {
	$('#areaSearch').hidden = !keyword();	// 검색어가 있을 때만 '이 지역에서 검색'을 보인다
	clearTimeout(searchTimer);
	searchTimer = setTimeout(() => {
		if (!keyword()) state.area = null;
		const searching = !!keyword();
		reloadPlaces().then(applied => { if (applied && searching) fitMap(); });
	}, 300);
});

// 지도를 옮기거나 확대하면 그 영역의 시설을 다시 읽는다. 검색 중에는 조건이 같아 읽지 않는다
if (kmap) kakao.maps.event.addListener(kmap, 'idle', () => {
	if (Date.now() < ignoreIdleUntil) return;
	clearTimeout(idleTimer);
	idleTimer = setTimeout(() => { if (placesQuery() !== lastQuery) reloadPlaces(); }, 400);
});

// 주소 값으로 첫 화면 정하기
// /map?mode=park 는 주차장찾기, /map?place=R-1 은 그 시설 상세 (음식점 업체의 '매장 페이지 보기'가 이 주소로 옴)
const startPlace = document.body.dataset.startPlace;
const startViewPath = new URLSearchParams(location.search).get('source') === 'share' ? 'ETC' : null;
const startMode = document.body.dataset.startMode === 'park' ? 'park' : 'food';
renderFilters();
renderAll();
loadFavoriteIds();

const initialNavigation = placeNavigation;
window.addEventListener('popstate', restorePlaceFromUrl);
fetchLinkedPlace(startPlace).catch(() => null)
	.then(place => {
		if (initialNavigation === placeNavigation) {
			if (place) {	// 주소로 연 시설이 지금 영역에 들도록 지도를 먼저 옮긴다
				setPlaces([place]);
				state.selected = place.id;
				if (startViewPath === 'ETC') recordFacilityView(place, startViewPath);
				if (kmap && place.lat != null && place.lng != null) kmap.setCenter(latLngOf(place));
			} else if (startPlace) {
				showNotice('찾을 수 없는 시설이에요. 지도에서 다시 골라 주세요.');
			}
		}
		return loadPlaces();
	})
	.then(() => {
		crowdReadAt = nowTime();
		setInterval(reloadPlaces, 60000);
		setInterval(expireParkingPlaces, 1000);
		if (initialNavigation !== placeNavigation) {
			renderAll();
		} else if (state.selected) {
			select(state.selected, true);
		} else if (startMode === 'park') {
			setMode('park', true);
		} else {
			renderAll();
		}
	})
	.catch(() => {
		$('#placeList').innerHTML = '<li class="empty">시설 정보를 불러오지 못했어요.<br>잠시 후 다시 시도해 주세요.</li>';
	});
