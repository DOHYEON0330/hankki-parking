<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<div class="business-card-grid">
<!-- 시간대별 점유율 -->
    <section class="business-card pk-hourly">
        <div class="card-head">
            <div><h2>시간대별 점유율</h2><span class="help">도면 상태의 시간별 평균 · 40% · 80%는 혼잡도 구간</span></div>
        </div>
        <div class="pk-ranges" role="group" aria-label="점유율 조회 기간">
            <button type="button" data-range="today" aria-pressed="true">오늘</button>
            <button type="button" data-range="week" aria-pressed="false">최근 7일 평균</button>
        </div>
        <div id="parking-hourly-chart"></div>
        <p class="help" id="parking-hourly-description" aria-live="polite"></p>
        <template id="parking-hourly-data">
            <c:forEach var="hour" items="${hourlyOccupancy}">
                <i data-hour="${hour.hour}" data-today="${hour.today}" data-week="${hour.week}"></i>
            </c:forEach>
        </template>
        <template id="parking-daily-data">
            <c:forEach var="day" items="${dailyOccupancy}">
                <i data-label="${day.label}" data-rate="${day.rate}"></i>
            </c:forEach>
        </template>
    </section>
<!-- 섹션2 -->
	<section class="business-card">
		<div class="card-head">
			<div>
				<h2>조회 유입 경로</h2>
				<span class="help"> 이번 달 <c:choose>
						<c:when test="${fdto.facilityType eq 'PARKING'}">주차장</c:when>
						<c:otherwise>식당</c:otherwise>
					</c:choose> 상세를 연 경로
				</span>
			</div>
		</div>
		<div class="donut-wrap">
			<div class="donut" id="donut">
				<svg viewBox="0 0 100 100" role="img" aria-label="이번 달 조회 유입 경로 비율">
                <%-- 데이터가 없을 때도 표시되는 배경 링 --%>
                <circle cx="50" cy="50" r="40" fill="none"
						stroke="#edf0f4" stroke-width="16" />
                <c:if test="${viewPathTotal gt 0}">
                    <%-- 지도 --%>
                    <circle cx="50" cy="50" r="40" pathLength="100"
							fill="none" stroke="#2b9a66" stroke-width="16"
							stroke-linecap="butt"
							stroke-dasharray="${viewPathRatios.map} 100"
							stroke-dashoffset="${viewPathOffsets.map}"
							transform="rotate(-90 50 50)" />
                    <%-- 주변 시설 --%>
                    <circle cx="50" cy="50" r="40" pathLength="100"
							fill="none" stroke="#f0742a" stroke-width="16"
							stroke-linecap="butt"
							stroke-dasharray="${viewPathRatios.nearby} 100"
							stroke-dashoffset="${viewPathOffsets.nearby}"
							transform="rotate(-90 50 50)" />
                    <%-- 검색 --%>
                    <circle cx="50" cy="50" r="40" pathLength="100"
							fill="none" stroke="#2f6fed" stroke-width="16"
							stroke-linecap="butt"
							stroke-dasharray="${viewPathRatios.search} 100"
							stroke-dashoffset="${viewPathOffsets.search}"
							transform="rotate(-90 50 50)" />
                    <%-- 기타 --%>
                    <circle cx="50" cy="50" r="40" pathLength="100"
							fill="none" stroke="#a0a7b4" stroke-width="16"
							stroke-linecap="butt"
							stroke-dasharray="${viewPathRatios.etc} 100"
							stroke-dashoffset="${viewPathOffsets.etc}"
							transform="rotate(-90 50 50)" />
                </c:if>
            </svg>
				<div class="mid">
					<b> <fmt:formatNumber value="${viewPathTotal}" pattern="#,##0" />
					</b> <span>이번 달 조회</span>
				</div>
			</div>
			<ul class="donut-legend" id="donutLegend">
				<li><i style="background: #2b9a66"></i> <span>지도에서 마커 선택</span>
					<b> <fmt:formatNumber value="${viewPathRatios.map}"
							pattern="0.#" />%
				</b></li>
				<li><i style="background: #f0742a"></i> <span> <c:choose>
							<c:when test="${fdto.facilityType eq 'PARKING'}">
                            식당 상세 · 주변 주차장
                        </c:when>
							<c:otherwise>
                            주차장 상세 · 주변 식당
                        </c:otherwise>
						</c:choose>
				</span> <b> <fmt:formatNumber value="${viewPathRatios.nearby}"
							pattern="0.#" />%
				</b></li>
				<li><i style="background: #2f6fed"></i> <span>검색어로 찾기</span> <b>
						<fmt:formatNumber value="${viewPathRatios.search}" pattern="0.#" />%
				</b></li>
				<li><i style="background: #a0a7b4"></i> <span>그룹톡 · 기타</span> <b>
						<fmt:formatNumber value="${viewPathRatios.etc}" pattern="0.#" />%
				</b></li>
			</ul>
		</div>
		<c:if test="${viewPathTotal eq 0}">
			<p class="help">이번 달 조회 데이터가 없습니다.</p>
		</c:if>
	</section>
</div>

<!-- 오늘 주차 현황 -->
<section class="business-card pk-current" id="parking-current"
         data-until="<c:out value='${statusValidUntilMillis}'/>"
         data-mode="<c:out value='${publishedStatus.inputMode}'/>"
         data-free="<c:out value='${publishedStatus.freeSpaces}'/>"
         data-total="<c:out value='${publishedStatus.baseSpaces}'/>"
         data-available="<c:out value='${publishedStatus.spaceAvailable}'/>"
         data-rate="<c:out value='${publishedStatus.occupiedRate}'/>">
    <div class="card-head"><div><span class="pk-eyebrow">실시간 현황</span><h2>오늘 주차 현황</h2></div></div>
    <div class="pk-now">
        <div><span>업체가 확인한 빈자리</span><b id="statFree">미확인</b><em id="statFreeSub"></em></div>
        <div><span>점유율 기반 혼잡도</span><b id="statCrowd">숨김</b><em id="statCrowdSub"></em></div>
        <div><span>회원 체감 혼잡도</span>
            <b><c:choose>
                <c:when test="${liveFacility.reportCrowdLevel eq 'LOW'}">여유</c:when>
                <c:when test="${liveFacility.reportCrowdLevel eq 'MEDIUM'}">보통</c:when>
                <c:when test="${liveFacility.reportCrowdLevel eq 'HIGH'}">혼잡</c:when>
                <c:otherwise>미확인</c:otherwise>
            </c:choose></b>
            <em>최근 20분 · 자리 있음 <c:out value="${liveFacility.reportSeatYes}" default="0"/> · 없음 <c:out value="${liveFacility.reportSeatNo}" default="0"/></em>
        </div>
    </div>
</section>

<div class="business-card-grid">
<!-- 섹션1 -->
	<section class="business-card">
		<div class="card-head">
			<div>
				<h2></h2>
				<span class="help"></span>
			</div>
		</div>
		<div>
			<%@ include file="/WEB-INF/views/parking/fragment/drawing-viewer.jsp" %>
		</div>
	</section>
	<div class="business-card-stack">
		<section class="business-card">
			<div class="card-head"><div><h2>빠른 관리</h2></div></div>
			<nav class="pk-quick">
				<a href="<c:url value='/business/parking/status'/>"><span><b>자리 상태 갱신</b><small>업체가 확인한 현재 상황</small></span><i>›</i></a>
				<a href="<c:url value='/business/parking/info'/>"><span><b>기본정보 수정</b><small>운영시간 · 요금 · 연락처</small></span><i>›</i></a>
				<a href="<c:url value='/business/parking/chat/room'><c:param name="seq" value="${fdto.facilityId}"/></c:url>"><span><b>그룹톡 답변</b><small>이용자 메시지 확인</small></span><i>›</i></a>
			</nav>
		</section>
		<section class="business-card">
			<div class="card-head">
				<div><h2>최근 그룹톡</h2></div>
				<a class="pk-more" href="<c:url value='/business/parking/chat/room'><c:param name="seq" value="${fdto.facilityId}"/></c:url>">열기</a>
			</div>
			<ul class="pk-talk">
				<c:forEach var="message" items="${recentMessages}">
					<li>
						<div class="who">
							<b><c:out value="${message.nickname}"/></b>
							<c:choose>
								<c:when test="${message.messageType eq 'REPORT'}"><em class="tag">현장 제보</em></c:when>
								<c:when test="${message.memberId eq loginMemberId}"><em class="tag biz">업체</em></c:when>
							</c:choose>
						</div>
						<p><c:out value="${message.content}"/></p>
					</li>
				</c:forEach>
				<c:if test="${empty recentMessages}"><li>최근 메시지가 없습니다.</li></c:if>
			</ul>
		</section>
	</div>
</div><script>
(() => {
    const records = document.getElementById('parking-hourly-data').content.querySelectorAll('i');
    const values = new Map(Array.from(records, item => [Number(item.dataset.hour), item.dataset]));
    const days = Array.from(document.getElementById('parking-daily-data').content.querySelectorAll('i'));
    const chart = document.getElementById('parking-hourly-chart');
    const description = document.getElementById('parking-hourly-description');
    const ns = 'http://www.w3.org/2000/svg';
    function svgNode(name, attributes, text) {
        const node = document.createElementNS(ns, name);
        Object.entries(attributes).forEach(([key, value]) => node.setAttribute(key, value));
        if (text != null) node.textContent = text;
        return node;
    }
    function chartFrame(label) {
        const svg = svgNode('svg', {viewBox:'0 0 600 230', role:'img', 'aria-label':label});
        for (const rate of [0, 40, 80, 100]) {
            const y = 190 - rate * 1.6;
            svg.append(svgNode('line', {x1:40,y1:y,x2:585,y2:y,stroke:'#dce3ed','stroke-dasharray':'4 4'}));
            svg.append(svgNode('text', {x:4,y:y+4,'font-size':11,fill:'#637189'},rate+'%'));
        }
        return svg;
    }
    function occupancyBar(x, width, rate) {
        return svgNode('rect', {x,y:190-rate*1.6,width,height:Math.max(rate*1.6,1),
            rx:2,fill:rate<40?'#2b9a66':rate<80?'#f0a13a':'#e36861'});
    }
    function draw(range) {
        const week = range === 'week';
        const svg = chartFrame(week ? '날짜별 평균 점유율' : '시간별 평균 점유율');
        let samples = 0;
        if (week) {
            const slot = 540 / Math.max(days.length, 1);
            days.forEach((day, index) => {
                const raw = day.dataset.rate;
                const barWidth = Math.min(28, slot - 10);
                const x = 48 + index * slot + (slot - barWidth) / 2;
                if (raw != null && raw !== '') {
                    const rate = Number(raw);
                    samples++;
                    const bar = occupancyBar(x, barWidth, rate);
                    bar.append(svgNode('title',{},day.dataset.label+' 평균 '+rate+'%'));
                    svg.append(bar);
                }
                svg.append(svgNode('text',{x,y:214,'font-size':11,fill:'#637189'},day.dataset.label));
            });
        } else {
            for (let hour = 0; hour < 24; hour++) {
                const raw = values.get(hour)?.today;
                const x = 42 + hour * 22.5;
                if (raw != null && raw !== '') {
                    const rate = Number(raw);
                    samples++;
                    const bar = occupancyBar(x, 16, rate);
                    bar.append(svgNode('title',{},hour+'시 평균 '+rate+'%'));
                    svg.append(bar);
                }
                if (hour % 3 === 0) svg.append(svgNode('text',{x,y:214,'font-size':11,fill:'#637189'},hour+'시'));
            }
        }
        chart.replaceChildren(svg);
        description.textContent = samples
            ? (week ? '어제까지 최근 7일의 날짜별 평균' : '오늘 갱신 기록 기준') + ' · 기록이 없는 ' + (week ? '날은' : '시간은') + ' 표시하지 않습니다.'
            : '해당 기간의 점유율 기록이 없습니다.';
    }
    document.querySelectorAll('.pk-ranges button').forEach(button => button.addEventListener('click', () => {
        document.querySelectorAll('.pk-ranges button').forEach(item => item.setAttribute('aria-pressed',item===button));
        draw(button.dataset.range);
    }));
    draw('today');
    const current = document.getElementById('parking-current');
    function refreshCurrent() {
        const data = current.dataset;
        const until = Number(data.until);
        const minutes = Math.max(0, Math.floor((Date.now()-until+1200000)/60000));
        const live = until > Date.now();
        const mode = {SPACE:'자리별 상태',MANUAL:'빈자리 수',PRESENCE:'있음 · 없음'}[data.mode] || '';
        document.getElementById('statFree').textContent = !live ? '미확인' : data.mode==='PRESENCE' ?
            (data.available==='Y'?'있음':'없음') : data.free + '면';
        let summary = until ? mode+' · '+minutes+'분 전 갱신' : '등록된 현황이 없습니다.';
        if (live && data.mode!=='PRESENCE' && Number(data.total)>0 && data.free!=='') summary = mode+' · '+Math.round(Number(data.free)/Number(data.total)*100)+'% · '+minutes+'분 전 갱신';
        document.getElementById('statFreeSub').textContent = summary;
        const hasRate = live && data.mode!=='PRESENCE' && data.rate!=='';
        document.getElementById('statCrowd').textContent = !live ? '미확인' : !hasRate ? '숨김' :
            Number(data.rate)<40?'여유':Number(data.rate)<80?'보통':'혼잡';
        document.getElementById('statCrowdSub').textContent = !live ? '현황 만료로 함께 숨김' :
            hasRate ? '점유율 '+data.rate+'%' : '있음 · 없음 방식은 혼잡도를 산정하지 않습니다.';
    }
    refreshCurrent();
    setInterval(refreshCurrent,1000);
})();
</script>
