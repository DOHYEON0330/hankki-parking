/* ==========================================================
   내 식당 > 식당 정보 관리: 운영시간 카드 (시안 food/info.do의 hours.js를 이 화면에 맞춤)
   1) 매일 같아요 · 평일/주말 달라요 · 요일별로 달라요 중에 고르면 그에 맞는 줄과 공휴일 줄이 나온다
   2) 줄마다 영업 · 휴무 스위치, 시간, 24시간
   3) 특별 휴무일(날짜 · 사유)을 더하고 뺀다
   값은 요일마다(월~일 + 공휴일) 따로 가지고 있어 방식을 바꿔도 넣은 시간이 남는다.
   저장할 때는 기존 폼 칸 hours[i].dayType · mode · open · close 와 specials[i].from · to · why 로 바꿔 보낸다.
   DB에 값이 없던 요일은 '정보 없음'으로 두고, 직접 켜거나 끈 요일만 영업 · 휴무로 저장한다.
   브레이크 타임은 운영시간 표에 저장할 칸이 없어 아직 받지 않는다 (data-break="true"면 입력 칸만 보인다).
   ========================================================== */
(function () {
	const card = document.getElementById('hoursCard');
	if (!card) return;

	// 0~6: 월~일, 7: 공휴일. 서버 값(RestaurantHoursDto.DAYS)과 같은 순서
	const DAYS = ['월', '화', '수', '목', '금', '토', '일', '공휴일'];
	const CODES = ['MON', 'TUE', 'WED', 'THU', 'FRI', 'SAT', 'SUN', 'HOLIDAY'];
	const useBreak = card.dataset.break === 'true';
	const useAllDay = card.dataset.allday === 'true';
	const MODES = {
		same: [{ name: '매일', sub: '월~일', days: [0, 1, 2, 3, 4, 5, 6] }],
		week: [{ name: '평일', sub: '월~금', days: [0, 1, 2, 3, 4] }, { name: '토요일', days: [5] }, { name: '일요일', days: [6] }],
		each: DAYS.slice(0, 7).map((d, i) => ({ name: d + '요일', days: [i] }))
	};
	const HOL = { name: '공휴일', sub: '빨간 날', days: [7], hol: true };

	const $c = (s) => card.querySelector(s);
	const esc = (t) => String(t == null ? '' : t).replace(/[<>&"]/g, c => ({ '<': '&lt;', '>': '&gt;', '&': '&amp;', '"': '&quot;' }[c]));
	const clone = (v) => ({ on: v.on, none: v.none, open: v.open, close: v.close, allDay: v.allDay, brk: v.brk && v.brk.slice() });
	const key = (v) => v.on ? JSON.stringify([v.open, v.close, v.allDay, v.brk]) : (v.none ? 'none' : 'off');
	const markDirty = () => { const f = card.closest('form'); if (f) f.dataset.dirty = 'Y'; };

	// 서버 값(data-init): 요일마다 { mode: OPEN | CLOSED | ALLDAY | NONE, open, close }
	function load() {
		const init = JSON.parse(card.dataset.init || '[]');
		return DAYS.map((d, i) => {
			const s = init[i] || { mode: 'NONE' };
			return { on: s.mode === 'OPEN' || s.mode === 'ALLDAY', none: s.mode === 'NONE', open: s.open || '', close: s.close || '',
				allDay: s.mode === 'ALLDAY', brk: null };
		});
	}
	// 지금 값에 맞는 방식: 월~일이 모두 같으면 매일, 월~금이 같으면 평일 · 주말, 아니면 요일별
	function detect() {
		const k = D.slice(0, 7).map(key);
		if (k.every(x => x === k[0])) return 'same';
		if (k.slice(0, 5).every(x => x === k[0])) return 'week';
		return 'each';
	}

	let D = load();
	let special = JSON.parse(card.dataset.special || '[]');	// 특별 휴무일 { from, to, why }
	let mode = detect();
	const rows = () => MODES[mode].concat(HOL);
	const rep = (r) => D[r.days.find(d => D[d].on) ?? r.days[0]];
	const put = (r, v) => r.days.forEach(d => { D[d] = clone(v); });
	const firstOn = () => D.find(v => v.on && (v.open || v.allDay));

	function render() {
		card.querySelectorAll('[data-hmode]').forEach(b => {
			b.classList.toggle('on', b.dataset.hmode === mode);
			b.setAttribute('aria-pressed', b.dataset.hmode === mode);
		});
		const rs = rows();
		$c('#hoursRows').innerHTML = rs.map((r, i) => {
			const v = rep(r);
			return `
			<div class="hr-row${v.on ? '' : ' is-off'}${r.hol ? ' hol' : ''}" data-r="${i}">
				<div class="hr-lbl"><b>${r.name}</b>${r.sub ? `<small>${r.sub}</small>` : ''}</div>
				<label class="hr-switch"><input type="checkbox" data-f="on" ${v.on ? 'checked' : ''} aria-label="${r.name} 영업"><i></i><span>${v.on ? '영업' : '휴무'}</span></label>
				<div class="hr-body">${v.on ? `
					<div class="hr-time">
						<input type="time" data-f="open" value="${esc(v.open)}" ${v.allDay ? 'disabled' : ''} aria-label="${r.name} 시작 시각">
						<span>~</span>
						<input type="time" data-f="close" value="${esc(v.close)}" ${v.allDay ? 'disabled' : ''} aria-label="${r.name} 종료 시각">
					</div>
					${useAllDay ? `<label class="hr-opt"><input type="checkbox" data-f="allDay" ${v.allDay ? 'checked' : ''}> 24시간</label>` : ''}
					${useBreak ? (v.brk
						? `<span class="hr-brk"><em>브레이크</em><input type="time" data-f="brk0" value="${esc(v.brk[0])}" aria-label="브레이크 시작"><span>~</span><input type="time" data-f="brk1" value="${esc(v.brk[1])}" aria-label="브레이크 종료"><button type="button" class="hr-x" data-act="brkDel" title="브레이크 타임 삭제">&times;</button></span>`
						: `<button type="button" class="hr-link" data-act="brkAdd">+ 브레이크 타임</button>`) : ''}`
				: `<span class="hr-offtxt">${v.none ? '정보 없음 · 켜서 시간을 넣어 주세요' : '쉬는 날'}</span>`}
				</div>
			</div>`;
		}).join('')
			+ (rs.length > 2 ? `<div class="hr-copy"><button type="button" class="hr-link" data-act="copy">${rs[0].name} 시간을 다른 요일에도 똑같이 적용</button></div>` : '');
		renderSum();
	}

	function dayText(days) {
		const s = days.filter(d => d < 7).sort((a, b) => a - b);
		const runs = [];
		s.forEach(d => { const r = runs[runs.length - 1]; if (r && r[1] === d - 1) r[1] = d; else runs.push([d, d]); });
		const parts = s.length === 7 ? ['매일'] : runs.map(([a, b]) => a === b ? DAYS[a] : b === a + 1 ? DAYS[a] + '·' + DAYS[b] : DAYS[a] + '~' + DAYS[b]);
		if (days.includes(7)) parts.push('공휴일');
		return parts.join('·');
	}
	function timeText(v) {
		if (v.allDay) return '24시간';
		const next = v.close && v.open && v.close <= v.open ? '다음날 ' : '';
		return `${v.open || '--:--'} ~ ${next}${v.close || '--:--'}` + (v.brk ? ` (브레이크 ${v.brk[0] || '--:--'} ~ ${v.brk[1] || '--:--'})` : '');
	}
	// 요약: 같은 시간인 요일끼리 묶어 '월~금 11:30 ~ 22:00 · 토 11:00 ~ 21:00 · 일·공휴일 휴무'
	function renderSum() {
		const groups = [];
		D.forEach((v, d) => { const k = key(v); const g = groups.find(x => x.k === k); if (g) g.days.push(d); else groups.push({ k, v, days: [d] }); });
		const on = groups.filter(g => g.v.on), off = groups.find(g => g.k === 'off'), none = groups.find(g => g.k === 'none');
		$c('#hoursSum').innerHTML = on.map(g => `<span><b>${dayText(g.days)}</b> ${esc(timeText(g.v))}</span>`).join('')
			+ (off ? `<span class="off"><b>${dayText(off.days)}</b> 휴무</span>` : '')
			+ (none ? `<span class="none"><b>${dayText(none.days)}</b> 정보 없음</span>` : '')
			+ special.map(s => `<span class="off sp"><b>${esc(s.why || '특별 휴무')}</b> ${rangeText(s)} 휴무</span>`).join('');
		renderSpecial();
	}

	card.addEventListener('click', (e) => {
		const m = e.target.closest('[data-hmode]');
		if (m) {
			if (mode === m.dataset.hmode) return;
			mode = m.dataset.hmode;
			rows().forEach(r => put(r, rep(r)));	// 묶인 요일은 대표값으로 맞춘다
			markDirty();
			return render();
		}
		const a = e.target.closest('[data-act]');
		if (!a) return;
		const rs = rows();
		if (a.dataset.act === 'copy') {
			const v = rep(rs[0]);
			rs.slice(1).filter(r => !r.hol).forEach(r => put(r, v));
			markDirty();
			if (window.showNotice) window.showNotice(`${rs[0].name} 시간을 다른 요일에도 적용했어요. 저장해야 반영돼요.`);
			return render();
		}
		const r = rs[+a.closest('[data-r]').dataset.r], v = clone(rep(r));
		if (a.dataset.act === 'brkAdd') v.brk = ['15:00', '17:00'];
		if (a.dataset.act === 'brkDel') v.brk = null;
		put(r, v);
		markDirty();
		render();
	});

	card.addEventListener('change', (e) => {
		const el = e.target, row = el.closest('[data-r]');
		if (!row) return;
		const r = rows()[+row.dataset.r], v = clone(rep(r)), f = el.dataset.f;
		if (f === 'on') {
			v.on = el.checked;
			v.none = false;	// 직접 켜거나 끄면 그때부터는 영업 · 휴무로 저장
			if (v.on && !v.open && !v.allDay) { const o = firstOn(); Object.assign(v, o ? clone(o) : { open: '11:00', close: '21:00' }, { on: true, none: false }); }
		}
		if (f === 'allDay') v.allDay = el.checked;
		if (f === 'open' || f === 'close') v[f] = el.value;
		if (f === 'brk0' || f === 'brk1') v.brk[+f.slice(3)] = el.value;
		put(r, v);
		if (f === 'on' || f === 'allDay') render(); else renderSum();	// 시간만 바꾸면 다시 그리지 않아 입력 중인 칸이 유지된다
	});

	// ---------- 특별 휴무일 ----------
	const WD = ['일', '월', '화', '수', '목', '금', '토'];
	const pad = (n) => String(n).padStart(2, '0');
	const now = new Date();
	const today = `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())}`;
	const lastDay = `${now.getFullYear() + 1}-${pad(now.getMonth() + 1)}-${pad(now.getDate())}`;
	const dayCount = (s) => Math.round((Date.parse(s.to) - Date.parse(s.from)) / 86400000) + 1;
	function dateText(v, withYear) {
		const [y, m, d] = v.split('-').map(Number);
		return `${withYear ? y + '.' : ''}${pad(m)}.${pad(d)}(${WD[new Date(y, m - 1, d).getDay()]})`;
	}
	function rangeText(s) {
		return s.from === s.to ? dateText(s.from, true) : `${dateText(s.from, true)} ~ ${dateText(s.to, s.to.slice(0, 4) !== s.from.slice(0, 4))} · ${dayCount(s)}일`;
	}

	const spBox = $c('#hoursSpecial');
	if (spBox) {
		spBox.innerHTML = `
			<div class="hr-sp-head"><b>특별 휴무일</b><span class="help">날짜를 골라 쉬는 날을 등록하세요. 이 날은 요일 시간과 상관없이 휴무로 보여요</span></div>
			<div class="hr-sp-form">
				<input type="date" id="spFrom" min="${today}" max="${lastDay}" aria-label="휴무 시작일">
				<span>~</span>
				<input type="date" id="spTo" min="${today}" max="${lastDay}" aria-label="휴무 종료일">
				<input type="text" id="spWhy" maxlength="20" placeholder="휴무 사유 (선택)" aria-label="휴무 사유">
				<button type="button" class="btn line sm" id="spAdd">추가</button>
			</div>
			<p class="help hr-err" id="spErr" role="alert"></p>
			<ul class="hr-sp-list" id="spList"></ul>`;
	}
	function renderSpecial() {
		if (!spBox) return;
		$c('#spList').innerHTML = special.length
			? special.map((s, i) => `<li><b>${esc(s.why || '특별 휴무')}</b><span>${rangeText(s)}</span><button type="button" class="hr-del" data-spdel="${i}">삭제</button></li>`).join('')
			: '<li class="empty">등록된 특별 휴무일이 없어요.</li>';
	}
	function addSpecial() {
		const from = $c('#spFrom').value, to = $c('#spTo').value || from, why = $c('#spWhy').value.trim();
		let msg = '';
		if (!from) msg = '휴무 시작일을 골라 주세요. 하루만 쉬면 시작일만 고르면 돼요.';
		else if (from < today) msg = '지난 날짜는 등록할 수 없어요.';
		else if (to < from) msg = '종료일이 시작일보다 빨라요.';
		else if (to > lastDay) msg = '1년 안의 날짜만 등록할 수 있어요.';
		else if (dayCount({ from, to }) > 31) msg = '한 번에 31일까지 등록할 수 있어요.';
		else if (special.some(s => from <= s.to && to >= s.from)) msg = '이미 등록한 휴무일과 날짜가 겹쳐요.';
		$c('#spErr').textContent = msg;
		if (msg) return;
		special.push({ from, to, why });
		special.sort((a, b) => a.from < b.from ? -1 : 1);
		['#spFrom', '#spTo', '#spWhy'].forEach(s => { $c(s).value = ''; });
		markDirty();
		renderSum();
	}
	if (spBox) {
		spBox.addEventListener('click', (e) => {
			const d = e.target.closest('[data-spdel]');
			if (d) { special.splice(+d.dataset.spdel, 1); markDirty(); return renderSum(); }
			if (e.target.closest('#spAdd')) addSpecial();
		});
		spBox.addEventListener('change', (e) => {	// 시작일을 고르면 종료일 달력이 그 날부터 열린다
			if (e.target.id === 'spFrom') { $c('#spTo').min = e.target.value || today; if ($c('#spTo').value && $c('#spTo').value < e.target.value) $c('#spTo').value = ''; }
		});
		spBox.addEventListener('keydown', (e) => {	// 사유 칸에서 Enter를 누르면 폼 저장 대신 추가
			if (e.key === 'Enter' && e.target.matches('input')) { e.preventDefault(); addSpecial(); }
		});
	}

	// 저장 전에 검사: 빈 시간, 같은 시작 · 종료, 운영시간 밖의 브레이크
	function check() {
		for (const r of rows()) {
			const v = rep(r);
			if (!v.on || v.allDay) continue;
			if (!v.open || !v.close) return `${r.name}의 시작 · 종료 시각을 입력해 주세요.`;
			if (v.open === v.close) return `${r.name}의 시작과 종료 시각이 같아요.${useAllDay ? ' 하루 종일이면 24시간을 고르세요.' : ''}`;
			if (v.brk) {
				if (!v.brk[0] || !v.brk[1] || v.brk[0] >= v.brk[1]) return `${r.name}의 브레이크 타임을 다시 확인해 주세요.`;
				if (v.close > v.open && (v.brk[0] < v.open || v.brk[1] > v.close)) return `${r.name}의 브레이크 타임이 운영시간 밖이에요.`;
			}
		}
		if (!D.slice(0, 7).some(v => v.on || v.none)) return '영업하는 요일을 하나 이상 켜 주세요.';
		if (spBox && $c('#spFrom').value) return '특별 휴무일 칸에 고른 날짜가 있어요. [추가]를 누르거나 날짜를 지워 주세요.';
		return '';
	}

	// 서버로 보낼 숨은 칸: 기존 저장 처리(RestaurantInfoForm)가 받는 이름 그대로
	function fill() {
		const box = $c('#hoursFields');
		const field = (name, value) => { const i = document.createElement('input'); i.type = 'hidden'; i.name = name; i.value = value; box.appendChild(i); };
		box.replaceChildren();
		D.forEach((v, i) => {
			field(`hours[${i}].dayType`, CODES[i]);
			field(`hours[${i}].mode`, v.on ? (v.allDay ? 'ALLDAY' : 'OPEN') : (v.none ? 'NONE' : 'CLOSED'));
			field(`hours[${i}].open`, v.on && !v.allDay ? v.open : '');
			field(`hours[${i}].close`, v.on && !v.allDay ? v.close : '');
		});
		if (spBox) {
			field('specialsShown', 'true');
			special.forEach((s, i) => {
				field(`specials[${i}].from`, s.from);
				field(`specials[${i}].to`, s.to);
				field(`specials[${i}].why`, s.why || '');
			});
		}
	}

	const form = card.closest('form');
	if (form) {
		// 화면 공통 저장 처리(restaurant.js)보다 먼저 검사해서, 틀리면 저장하지 않는다
		form.addEventListener('submit', (e) => {
			const msg = check();
			$c('#hoursErr').textContent = msg;
			if (msg) {
				e.preventDefault();
				e.stopImmediatePropagation();
				card.scrollIntoView({ behavior: 'smooth', block: 'center' });
				return;
			}
			fill();
		}, true);
	}

	render();
})();
