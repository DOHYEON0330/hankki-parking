// 내 식당 홈: 시간대별 대기시간 · 혼잡도 그래프 (F-38-02, 시안 food/home.do)
// 자료는 서버가 data-hourly에 넣어 준 실제 회원 제보 평균이다. 제보가 없는 시간은 0으로 그리지 않고 비워 둔다
(function () {
	const box = document.getElementById('waitChart');
	if (!box) return;
	let data;
	try { data = JSON.parse(box.dataset.hourly || '{}'); } catch (e) { data = {}; }
	const COLOR = { LOW: '#16a34a', MEDIUM: '#e5a000', HIGH: '#e5484d' };
	const LABEL = { LOW: '여유', MEDIUM: '보통', HIGH: '혼잡' };

	// 보여 줄 시간 범위: 기본 10 ~ 21시, 제보가 그 밖에 있으면 넓힌다
	function hours(rows) {
		let from = 10, to = 21;
		rows.forEach(function (r) { from = Math.min(from, r.hour); to = Math.max(to, r.hour); });
		const list = [];
		for (let h = from; h <= to; h++) list.push(h);
		return list;
	}

	function draw(range) {
		const rows = Array.isArray(data[range]) ? data[range] : [];
		if (!rows.length) {
			box.innerHTML = '<p class="rs-chart-empty">' + (range === 'today' ? '오늘' : '최근 7일') + ' 회원 제보가 아직 없어요. 손님이 그룹톡에서 제보하면 여기에 쌓여요.</p>';
			return;
		}
		const byHour = {};
		rows.forEach(function (r) { byHour[r.hour] = r; });
		const hs = hours(rows);
		const maxWait = Math.max(30, Math.ceil(Math.max.apply(null, rows.map(function (r) { return r.wait || 0; })) / 10) * 10);
		const W = 640, H = 220, L = 38, R = 12, T = 14, B = 26;
		const step = (W - L - R) / Math.max(1, hs.length - 1);
		const x = function (i) { return L + i * step; };
		const y = function (v) { return T + (maxWait - v) * (H - T - B) / maxWait; };

		// 대기시간이 이어지는 구간마다 선을 따로 그린다
		const runs = [];
		let cur = [];
		hs.forEach(function (h, i) {
			const r = byHour[h];
			if (r && r.wait != null) cur.push(i); else { if (cur.length) runs.push(cur); cur = []; }
		});
		if (cur.length) runs.push(cur);
		const lines = runs.filter(function (r) { return r.length > 1; }).map(function (r) {
			return '<polyline points="' + r.map(function (i) { return x(i) + ',' + y(byHour[hs[i]].wait); }).join(' ') + '" fill="none" stroke="#2f6fed" stroke-width="2.5" stroke-linejoin="round"/>';
		}).join('');
		const gaps = hs.map(function (h, i) {
			return byHour[h] ? '' : '<rect class="gapband" x="' + (x(i) - step / 2) + '" y="' + T + '" width="' + step + '" height="' + (H - T - B) + '"/>';
		}).join('');
		const ticks = [];
		for (let v = 0; v <= maxWait; v += maxWait / 3) ticks.push(Math.round(v));
		const grid = ticks.map(function (v) {
			return '<line x1="' + L + '" x2="' + (W - R) + '" y1="' + y(v) + '" y2="' + y(v) + '"/><text x="' + (L - 6) + '" y="' + (y(v) + 3) + '" text-anchor="end">' + v + '분</text>';
		}).join('');
		// 대기시간이 있으면 그 높이에, 혼잡도만 있으면 위쪽 줄에 점을 둔다
		const dots = hs.map(function (h, i) {
			const r = byHour[h];
			if (!r) return '';
			const color = COLOR[r.level] || '#a0a7b4';
			return r.wait != null
				? '<circle cx="' + x(i) + '" cy="' + y(r.wait) + '" r="5" fill="' + color + '" stroke="#fff" stroke-width="2"/>'
				: '<rect x="' + (x(i) - 4) + '" y="' + (T - 4) + '" width="8" height="8" rx="2" fill="' + color + '"/>';
		}).join('');
		const xs = hs.map(function (h, i) { return '<text x="' + x(i) + '" y="' + (H - 6) + '" text-anchor="middle">' + h + '시</text>'; }).join('');
		box.innerHTML = '<svg viewBox="0 0 ' + W + ' ' + H + '" role="img" aria-label="시간대별 대기시간 그래프">' + gaps + '<g class="grid">' + grid + '</g>' + lines + dots + '<g>' + xs + '</g></svg><div class="tip"></div>';

		const tip = box.querySelector('.tip'), svg = box.querySelector('svg');
		svg.addEventListener('mousemove', function (e) {
			const rect = svg.getBoundingClientRect();
			const i = Math.max(0, Math.min(hs.length - 1, Math.round(((e.clientX - rect.left) * W / rect.width - L) / step)));
			const r = byHour[hs[i]];
			const parts = [hs[i] + '시'];
			if (!r) parts.push('제보 없음');
			else {
				parts.push(r.wait != null ? '대기 약 ' + r.wait + '분' : '대기 정보 없음');
				if (r.level) parts.push(LABEL[r.level]);
				parts.push('제보 ' + r.reports + '건');
			}
			tip.textContent = parts.join(' · ');
			tip.style.left = (x(i) * rect.width / W) + 'px';
			tip.style.top = (y(r && r.wait != null ? r.wait : maxWait / 2) * rect.height / H) + 'px';
			tip.classList.add('on');
		});
		svg.addEventListener('mouseleave', function () { tip.classList.remove('on'); });
	}

	document.querySelectorAll('#chartRange button').forEach(function (b) {
		b.addEventListener('click', function () {
			document.querySelectorAll('#chartRange button').forEach(function (o) {
				o.classList.toggle('on', o === b);
				o.setAttribute('aria-pressed', o === b ? 'true' : 'false');
			});
			draw(b.dataset.range);
		});
	});
	draw('today');
})();

// 조회 유입 경로 도넛 (시안 food/home.do). 값은 서버가 그린 목록(li data-views)에서 읽는다
(function () {
	const donut = document.getElementById('donut');
	const legend = document.getElementById('donutLegend');
	if (!donut || !legend) return;
	const COLORS = ['#f0742a', '#2b9a66', '#2f6fed', '#a0a7b4', '#7c5ce0', '#e5a000'];
	const items = Array.from(legend.querySelectorAll('li'));
	const values = items.map(function (li) { return Number(li.dataset.views) || 0; });
	const total = values.reduce(function (s, v) { return s + v; }, 0);
	if (!total) return;
	const C = 2 * Math.PI * 40;
	let off = 0;
	const arcs = values.map(function (v, i) {
		const len = v / total * C;
		const gap = values.length > 1 ? 1.5 : 0;
		const arc = '<circle cx="50" cy="50" r="40" fill="none" stroke="' + COLORS[i % COLORS.length] + '" stroke-width="16" stroke-dasharray="' + Math.max(0, len - gap) + ' ' + (C - len + gap) + '" stroke-dashoffset="' + (-off) + '"/>';
		off += len;
		return arc;
	}).join('');
	items.forEach(function (li, i) { li.querySelector('i').style.background = COLORS[i % COLORS.length]; });
	donut.innerHTML = '<svg viewBox="0 0 100 100" aria-hidden="true">' + arcs + '</svg><div class="mid"><b>' + total.toLocaleString() + '</b><span>이번 달 상세 조회</span></div>';
})();
