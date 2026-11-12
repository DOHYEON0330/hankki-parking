<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>주차 현황 관리 | 한끼주차</title>
<link rel="icon" href="<c:url value='/resources/favicon.svg'/>">
	<%@ include file="/WEB-INF/views/inc/user-head.jsp" %>
<link rel="stylesheet"
	href="<c:url value='/resources/css/business/business.css'/>">
<link rel="stylesheet"
	href="<c:url value='/resources/css/business/parking-status.css'/>">

</head>
<body class="parking-status-page">
	<%@ include file="/WEB-INF/views/inc/header.jsp"%>
	<div class="wrap">
		<%@ include file="/WEB-INF/views/business/inc/sidebar.jsp"%>
		<main class="business-main ps" id="parking-status">
			<div class="business-head">
				<div>
					<h1>주차 현황 관리</h1>
					<p>확인한 현황은 갱신 시각부터 20분 동안 공개됩니다.</p>
				</div>

			</div>
			<div id="ps-banner"
				data-until="<c:out value='${statusValidUntilMillis}'/>"
				data-rate="<c:out value='${occupiedRate}'/>"
				data-free="<c:out value='${published.freeSpaces}'/>"
                data-presence="<c:out value='${published.spaceAvailable}'/>"
                data-mode="<c:out value='${publishedInputMode}'/>">
				<strong>최신 주차 현황 없음</strong>
				<span>이용자 화면에는 도면만 표시됩니다.</span>
			</div>
			<form class="business-card"
				action="<c:url value='/business/parking/status/save'/>"
				method="post" data-parking-id="<c:out value='${pdto.parkingId}'/>"
				data-total="<c:out value='${pdto.totalSpaces}'/>">
				<fieldset>
					<legend>
						현황 입력 방식 <small>주차장 전체 기준</small>
					</legend>
					<div class="ps-controls">
						<label><input type="radio" name="mode" value="SPACE"
							checked> 자리별 상태</label> <label><input type="radio"
							name="mode" value="MANUAL"> 빈자리 수</label> <label><input
							type="radio" name="mode" value="PRESENCE"> 있음 · 없음</label>
					</div>
				</fieldset>
				<p class="ps-help">방식을 바꾸면 이전 방식으로 입력한 값은 현재 현황으로 쓰지 않아요.</p>
				<section data-panel="SPACE">
					<div class="ps-totals" aria-live="polite">
						<c:forTokens items="AVAILABLE,OCCUPIED,UNAVAILABLE,UNKNOWN"
							delims="," var="code" varStatus="i">
							<div>
								<span>${i.index == 0 ? '빈자리' : i.index == 1 ? '사용 중' : i.index == 2 ? '이용 불가' : '미확인'}</span>
								<b data-counter="${code}">0</b>
							</div>
						</c:forTokens>
					</div>
					<div class="ps-layout">
						<div>
							<div id="ps-floor-picker" aria-label="층 선택">
								<c:forEach var="floor" items="${drawingDtoList}" varStatus="idx">
									<button type="button" data-floor-id="${floor.drawingId}"
										aria-pressed="${idx.first}">
										<c:out value="${floor.floorName}" />
									</button>
								</c:forEach>
								<small>층별 도면</small>
							</div>
							<c:if test="${empty drawingDtoList}">
								<p>등록된 도면이 없습니다. 도면을 추가하거나 다른 입력 방식을 선택해주세요.</p>
							</c:if>
							<div class="ps-scroll">
								<c:forEach var="floor" items="${drawingDtoList}" varStatus="idx">
									<div class="ps-floor" data-id="${floor.drawingId}"
										data-width="${floor.width}" data-height="${floor.height}"
										${idx.first ? '' : 'hidden'}></div>
								</c:forEach>
							</div>
							<div class="ps-key">
								<span>빈자리</span><span>사용 중</span><span>이용 불가</span><span>미확인</span><span class="ps-key-dis">장애인</span><span class="ps-key-ev">전기차</span>
							</div>
						</div>
						<aside class="ps-inspector">
							<strong>선택한 자리</strong>
							<fieldset id="ps-states" disabled>
								<legend id="ps-selection">변경할 주차면을 선택하세요.</legend>
								<div class="ps-state-editor">
									<label for="ps-state">상태</label> <select id="ps-state"
										name="state">
										<option value="AVAILABLE">빈자리</option>
										<option value="OCCUPIED">사용 중</option>
										<option value="UNAVAILABLE">이용 불가</option>
										<option value="UNKNOWN">미확인</option>
									</select>
									<button type="button" id="ps-apply-state">선택 자리 갱신</button>
								</div>
							</fieldset>
						</aside>
					</div>
				</section>
				<section data-panel="MANUAL" hidden>
					<div class="ps-manual">
						<label>확인한 빈자리 수 <input id="ps-count" type="number"
							min="0" step="1" placeholder="0"></label>
						<div>
							<b id="ps-number">—</b> <small id="ps-capacity"></small>
							<div id="ps-percent"></div>
						</div>
					</div>
				</section>
				<section data-panel="PRESENCE" hidden>
					<div class="ps-controls">
						<label><input type="radio" name="presence" value="Y">
							빈자리 있음</label> <label><input type="radio" name="presence"
							value="N"> 빈자리 없음</label>
					</div>
				</section>
				<footer class="ps-actions">
					<small id="ps-hint"></small>
					<button type="submit" class="ps-submit">현황 갱신</button>
				</footer>
				<p id="ps-feedback" role="status"></p>

			</form>
			<section class="ps-congestion">
				<div>
					<h2>점유율 기반 혼잡도</h2>
					<small>점유율 40% 미만은 여유, 80% 미만은 보통, 80% 이상은 혼잡입니다. 있음 · 없음
						방식은 혼잡도를 표시하지 않습니다.</small>
				</div>
				<b id="ps-grade">현황 만료 · 숨김</b>
			</section>
			<template id="ps-data">
				<c:forEach var="t" items="${elementTypeDtoList}">
					<i data-type="${t.elementTypeId}"
						data-code="<c:out value='${t.elementCode}'/>"
						data-name="<c:out value='${t.elementName}'/>"></i>
				</c:forEach>
				<c:forEach var="g" items="${groupDtoList}">
					<i data-group="${g.drawingGroupId}" data-floor="${g.drawingId}"
						data-name="<c:out value='${g.groupName}'/>" data-x="${g.posX}"
						data-y="${g.posY}" data-w="${g.width}" data-h="${g.height}"
						data-angle="${g.angle}"></i>
				</c:forEach>
				<c:forEach var="e" items="${elementDtoList}">
					<i data-element="${e.elementId}" data-floor="${e.drawingId}"
						data-parent="${e.drawingGroupId}" data-kind="${e.elementTypeId}"
						data-space="<c:out value='${e.spaceType}'/>"
						data-number="<c:out value='${e.spaceNumber}'/>"
						data-name="<c:out value='${e.displayName}'/>" data-x="${e.posX}"
						data-y="${e.posY}" data-w="${e.width}" data-h="${e.height}"
						data-angle="${e.angle}"
						data-state="<c:out value='${seatStatuses[e.elementId].spaceStatus}'/>"
                        data-version="<c:out value='${seatStatuses[e.elementId].changeNo}' default='0'/>"></i>
				</c:forEach>
			</template>
		</main>
	</div>
	<script>
(() => {
    const page = document.getElementById('parking-status');
    const form = page.querySelector('form');
    const records = page.querySelector('template').content;
    const floors = new Map(Array.from(page.querySelectorAll('.ps-floor'), floor => [floor.dataset.id, floor]));
    const types = new Map(Array.from(records.querySelectorAll('[data-type]'), item => [item.dataset.type, item.dataset]));
    const groups = new Map();
    const spaces = new Map();
    const labels = { AVAILABLE:'빈자리', OCCUPIED:'사용 중', UNAVAILABLE:'이용 불가', UNKNOWN:'미확인' };
    const feedback = page.querySelector('#ps-feedback');
    const picker = page.querySelector('#ps-floor-picker');
    const states = page.querySelector('#ps-states');
    const count = page.querySelector('#ps-count');
    const banner = page.querySelector('#ps-banner');
    let selected = null;

    // 저장 좌표를 그대로 사용하고 도면 전체의 표시 배율만 조절한다.
    const diagramViewport = page.querySelector('.ps-scroll');
    function sizeDiagrams() {
        const availableWidth = diagramViewport.clientWidth;
        floors.forEach(floor => {
            const width = Number(floor.dataset.width);
            floor.style.width = width + 'px';
            floor.style.height = floor.dataset.height + 'px';
            floor.style.zoom = availableWidth && width ? Math.min(1, availableWidth / width) : 1;
        });
    }
    new ResizeObserver(sizeDiagrams).observe(diagramViewport);
    sizeDiagrams();

    function place(node, data, parent) {
        node.classList.add('ps-object');
        Object.assign(node.style, {left:data.x+'px', top:data.y+'px', width:data.w+'px',
            height:data.h+'px', transform:'rotate('+Number(data.angle)+'deg)'});
        parent.appendChild(node);
    }

    for (const record of records.querySelectorAll('[data-group]')) {
        const data = record.dataset;
        if (!floors.has(data.floor)) continue;
        const group = document.createElement('div');
        group.className = 'ps-group';
        group.dataset.name = data.name;
        place(group, data, floors.get(data.floor));
        groups.set(data.group, group);
    }
    function publicationExpired() {
        return !(Number(banner.dataset.until) > Date.now());
    }
    function shownState(space) {
        if (publicationExpired() && space.dataset.touched !== '1') return 'UNKNOWN';
        return space.dataset.state;
    }
    function paint(space) {
        const name = document.createElement('b');
        const symbol = {DIS:'♿ ', EV:'⚡ '}[space.dataset.spaceType] || '';
        name.textContent = symbol + space.dataset.name;
        const visible = shownState(space);
        space.dataset.shown = visible;
        const state = document.createElement('small');
        state.textContent = labels[visible];
        space.replaceChildren(name, state);
    }
    function paintSpaces() {
        spaces.forEach(paint);
        updateTotals();
    }
    for (const record of records.querySelectorAll('[data-element]')) {
        const data = record.dataset;
        const parent = data.parent ? groups.get(data.parent) : floors.get(data.floor);
        if (!parent) continue;
        const type = types.get(data.kind) || {};
        const isSpace = type.code === 'space' || Boolean(data.space);
        const node = document.createElement(isSpace ? 'button' : 'span');
        place(node, data, parent);
        if (isSpace) {
            node.type = 'button';
            node.dataset.spaceType = data.space;
            node.dataset.name = data.parent ? parent.dataset.name + '-' + data.number : data.name || '주차면';
            node.dataset.state = Object.hasOwn(labels, data.state) ? data.state : 'UNKNOWN';
            node.dataset.originalState = node.dataset.state;
            node.dataset.changeNo = data.version;
            node.setAttribute('aria-pressed', 'false');
            spaces.set(data.element, node);
            paint(node);
        } else {
            node.classList.add('ps-fixture');
            node.dataset.kind = type.code || '';
            node.textContent = type.code === 'arrow' ? '→' : data.name || type.name;
        }
    }

    function selectSpace(space) {
        if (selected) {
        	selected.setAttribute('aria-pressed','false');
        }
        selected = space;
        states.disabled = !space;
        page.querySelector('#ps-selection').textContent = space ? space.dataset.name : '변경할 주차면을 선택하세요.';
        if (space) {
            space.setAttribute('aria-pressed','true');
            form.elements.state.value = space.dataset.state;
        } else {
            form.elements.state.selectedIndex = -1;
        }
    }
    page.querySelector('.ps-scroll').addEventListener('click', event => {
        const space = event.target.closest('button[data-state]');
        if (space) {
        	selectSpace(space);
        }
    });
    
    page.querySelector('.ps-scroll').addEventListener('dblclick', event => {
        const space = event.target.closest('button[data-state]');
        if (!space) return;

        // 현재 상태가 'AVAILABLE(빈자리)'이면 'OCCUPIED(사용 중)'로 바꾸고, 
        // 그 외의 상태면 모두 'AVAILABLE(빈자리)'로 변경합니다.
        space.dataset.touched = '1';
        space.dataset.state = (space.dataset.state === 'AVAILABLE') ? 'OCCUPIED' : 'AVAILABLE';
        
        // UI 반영 및 전체 통계 업데이트
        paint(space);
        updateTotals();

        // 만약 현재 우측 인스펙터에서 선택 중인 주차면이라면 select 박스의 값도 동기화합니다.
        if (selected === space) {
            form.elements.state.value = space.dataset.state;
        }
    });
    
    page.querySelector('#ps-apply-state').addEventListener('click', () => {
        if (!selected) {
        	return;
        }
        selected.dataset.touched = '1';
        selected.dataset.state = form.elements.state.value;
        paint(selected);
        updateTotals();
    });
    
    function updateTotals() {
        const totals = {AVAILABLE:0, OCCUPIED:0, UNAVAILABLE:0, UNKNOWN:0};
        spaces.forEach(space => totals[shownState(space)]++);
        form.querySelectorAll('[data-counter]').forEach(node => node.textContent = totals[node.dataset.counter]);
    }
    
    updateTotals();

    picker.addEventListener('click', event => {
        const button = event.target.closest('button[data-floor-id]');
        if (!button) return;
        selectSpace(null);
        floors.forEach((floor, id) => floor.hidden = id !== button.dataset.floorId);
        picker.querySelectorAll('button').forEach(item => item.setAttribute('aria-pressed', item === button));
    });
    const capacity = spaces.size || Number(form.dataset.total) || 0;
    if (capacity) count.max = capacity;
    page.querySelector('#ps-capacity').textContent = capacity ? '/ ' + capacity + (spaces.size ? '면 · 도면 기준' : '면 · 등록 기준') : '';
    count.addEventListener('input', () => {
        page.querySelector('#ps-number').textContent = count.validity.valid && count.value !== '' ? count.value : '—';
        page.querySelector('#ps-percent').textContent = capacity && count.validity.valid && count.value !== '' ? Math.round(count.valueAsNumber / capacity * 100) + '%' : '';
    });
    function updatePublication() {
        const remaining = Number(banner.dataset.until) - Date.now();
        const live = remaining > 0;
        banner.classList.toggle('live', live);
        banner.querySelector('strong').textContent = live ? '주차 현황 공개 중' : '최신 주차 현황 없음';
        banner.querySelector('span').textContent = live ? Math.ceil(remaining / 60000) + '분 뒤 숨김' : '이용자 화면에는 도면만 표시됩니다.';
        const rate = Number(banner.dataset.rate);
        let grade = '현황 만료 · 숨김';
        if (live) grade = banner.dataset.mode === 'PRESENCE' || !banner.dataset.rate ? '혼잡도 미산정' : rate < 40 ? '여유' : rate < 80 ? '보통' : '혼잡';
        page.querySelector('#ps-grade').textContent = grade;
        if (spaces.size) paintSpaces();
    }
    
    updatePublication();
    
    setInterval(updatePublication, 1000);
    
    let saving = false;
    
    function showMode() {
        const mode = form.elements.mode.value;
        page.querySelectorAll('[data-panel]').forEach(panel => panel.hidden = panel.dataset.panel !== mode);
        page.querySelector('#ps-hint').textContent = {SPACE:'이용 불가 · 미확인 자리는 빈자리로 세지 않아요.', MANUAL:'확인한 빈자리 수와 비율만 공개해요.', PRESENCE:'정확한 빈자리 수와 비율은 표시하지 않아요.'}[mode];
        form.querySelector('[type=submit]').textContent = mode === 'SPACE' ? '전체 상태 확인 후 갱신' : '현황 갱신';
        count.disabled = mode !== 'MANUAL';
        count.required = !count.disabled;
        feedback.textContent = mode === 'SPACE' && floors.size && !spaces.size ? '도면에 등록된 주차면이 없습니다.' : '';
        form.querySelector('[type=submit]').disabled = saving || !form.dataset.parkingId || (mode === 'SPACE' && !spaces.size);
    }
    
    form.querySelectorAll('[name=mode]').forEach(input => input.addEventListener('change', showMode));
    
    if (['SPACE','MANUAL','PRESENCE'].includes(banner.dataset.mode)) {
        form.elements.mode.value = banner.dataset.mode;
        if (banner.dataset.mode === 'MANUAL') count.value = banner.dataset.free;
        if (banner.dataset.mode === 'PRESENCE') form.elements.presence.value = banner.dataset.presence;
    }
    showMode();
    count.dispatchEvent(new Event('input'));
    const loadedMode = form.elements.mode.value;
    const loadedFree = count.value;
    const loadedPresence = form.elements.presence.value;
    
    form.addEventListener('submit', async event => {
        event.preventDefault();
        if (saving) {
        	return;
        }
        const inputMode = form.elements.mode.value;
        const changedSeat = [...spaces.values()].some(space => space.dataset.touched === '1' && space.dataset.state !== space.dataset.originalState);
        const changedPublication = inputMode !== loadedMode
            || (inputMode === 'MANUAL' && count.value !== loadedFree)
            || (inputMode === 'PRESENCE' && form.elements.presence.value !== loadedPresence);
        if (publicationExpired() && !changedSeat && !changedPublication) {
            feedback.textContent = '20분이 지나 미확인 상태입니다. 저장된 현황은 바꾸지 않습니다. 자리를 다시 확인한 뒤 저장해 주세요.';
            return;
        }
        const payload = {parkingId:form.dataset.parkingId, inputMode};
        if (inputMode === 'SPACE') {
            payload.spaces = [];
            for (const [elementId, space] of spaces) {
                if (space.dataset.state !== space.dataset.originalState) {
                    payload.spaces.push({elementId, spaceStatus: space.dataset.state,
                        changeNo: Number(space.dataset.changeNo)});
                }
            }
        } else if (inputMode === 'MANUAL') {
            payload.freeSpaces = count.valueAsNumber;

        } else {
            if (!form.elements.presence.value) {
                feedback.textContent = '빈자리 유무를 선택해주세요.';
                return;
            }
            payload.hasFreeSpace = form.elements.presence.value;
        }
        const button = form.querySelector('[type=submit]');
        saving = true;
        button.disabled = true;
        try {
            const response = await fetch(form.action, {method:'POST', headers:{'Content-Type':'application/json'}, body:JSON.stringify(payload)});
            if (response.status === 409) {
                feedback.textContent = '다른 변경이 먼저 저장됐습니다. 새로고침 후 해당 자리를 다시 확인해주세요.';
                return;
            }
            if (!response.ok || (await response.text()).trim() !== '1') throw new Error();
            location.reload(); // DB 변경 번호와 서버가 계산한 혼잡도·유효 시각 재조회
        } catch {
            feedback.textContent = '현황을 갱신하지 못했습니다. 입력값과 연결 상태를 확인해주세요.';
        } finally {
            saving = false;
            button.disabled = !form.dataset.parkingId || (form.elements.mode.value === 'SPACE' && !spaces.size);
        }
    });
})();
</script>
</body>
</html>
