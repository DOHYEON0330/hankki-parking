<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<div class="business-live" id="liveBanner"
	data-until="<c:out value='${statusValidUntilMillis}'/>"
	data-mode="<c:out value='${publishedStatus.inputMode}'/>">
	<b>최신 주차 현황 없음</b><span class="t"></span>
	<div class="bar">
		<i style="width: 0%"></i>
	</div>
	<span class="t" data-remaining>현황을 갱신해주세요.</span> <a
		href="<c:url value='/business/parking/status'/>">현황 갱신</a>
</div>
<script>
(() => {
    const banner = document.getElementById('liveBanner');
    const labels = {SPACE:'자리별 상태', MANUAL:'빈자리 수', PRESENCE:'있음 · 없음'};
    function refresh() {
        const until = Number(banner.dataset.until);
        const remaining = until - Date.now();
        const live = remaining > 0;
        banner.querySelector('b').textContent = live ? '현황 공개 중' : '최신 주차 현황 없음';
        banner.querySelector('.t').textContent = until ? '마지막 갱신 ' +
            Math.max(0, Math.floor((Date.now() - until + 1200000) / 60000)) +
            '분 전 · ' + (labels[banner.dataset.mode] || '') : '등록된 현황이 없습니다.';
        banner.querySelector('.bar i').style.width = Math.max(0, Math.min(100, remaining / 12000)) + '%';
        banner.querySelector('[data-remaining]').textContent = live ?
            Math.ceil(remaining / 60000) + '분 뒤 숨김' : '현황이 만료되어 이용자 화면에서 숨겨졌습니다.';
    }
    refresh();
    setInterval(refresh, 1000);
})();
</script>
