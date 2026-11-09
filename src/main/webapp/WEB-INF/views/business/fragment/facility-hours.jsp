<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<section class="business-card" id="hoursCard">
	<div class="card-head">
		<h2>운영시간</h2>
		<span class="help">영업 방식을 고르고 줄마다 시간을 넣으세요</span>
	</div>

	<div class="hr-presets">
	<!-- 모델에 상태값 가져와서 화면 기본값 설정해야함 -->
		<button type="button" id="sameBtn" aria-pressed="false">매일 같아요</button>
		<button type="button" id="weekBtn" aria-pressed="true" class="on">평일 · 주말 달라요</button>
		<button type="button" id="eachBtn" aria-pressed="false">요일별로 달라요</button>
	</div>

	<div id="hoursPanelContainer">		
		<!-- 1. 매일 같아요 모드 패널 -->
		<fieldset class="hr-mode-panel" id="panelSame" hidden disabled>
			<legend>매일 운영시간</legend>
			<div class="hr-row">
				<input type="hidden" name="sameHours.days" value="0,1,2,3,4,5,6">
				<div class="hr-lbl"><b>매일</b></div>
				<label class="hr-switch">
					<input type="checkbox" name="sameHours.on" value="true" checked><i></i><span>영업</span>
				</label>
				<div class="hr-time">
					<input type="time" name="sameHours.open" value="09:00"> <span>~</span> 
					<input type="time" name="sameHours.close" value="22:00">
				</div>
			</div>
		</fieldset>

		<!-- 2. 평일·주말 달라요 모드 패널 -->
		<fieldset class="hr-mode-panel" id="panelWeek">
			<legend>평일·주말 운영시간</legend>
			<div class="hr-row">
				<input type="hidden" name="weekHours[0].days" value="0,1,2,3,4">
				<div class="hr-lbl"><b>평일</b></div>
				<label class="hr-switch">
					<input type="checkbox" name="weekHours[0].on" value="true" checked><i></i><span>영업</span>
				</label>
				<div class="hr-time">
					<input type="time" name="weekHours[0].open" value="09:00"> <span>~</span> 
					<input type="time" name="weekHours[0].close" value="22:00">
				</div>
			</div>
			<div class="hr-row">
				<input type="hidden" name="weekHours[1].days" value="5,6">
				<div class="hr-lbl"><b>주말</b></div>
				<label class="hr-switch">
					<input type="checkbox" name="weekHours[1].on" value="true" checked><i></i><span>영업</span>
				</label>
				<div class="hr-time">
					<input type="time" name="weekHours[1].open" value="10:00"> <span>~</span> 
					<input type="time" name="weekHours[1].close" value="20:00">
				</div>
			</div>
		</fieldset>

		<!-- 3. 요일별로 달라요 모드 패널 -->
		<fieldset class="hr-mode-panel" id="panelEach" hidden disabled>
			<legend>요일별 운영시간</legend>
			<%-- STS 검사기가 EL 목록 문법을 오류로 표시해 forTokens로 같은 7개 요일을 돈다 --%>
			<c:forTokens var="dayName" items="월요일,화요일,수요일,목요일,금요일,토요일,일요일" delims="," varStatus="status">
				<div class="hr-row">
					<input type="hidden" name="eachHours[${status.index}].days" value="${status.index}">
					<div class="hr-lbl"><b>${dayName}</b></div>
					<label class="hr-switch">
						<input type="checkbox" name="eachHours[${status.index}].on" value="true" checked><i></i><span>영업</span>
					</label>
					<div class="hr-time">
						<input type="time" name="eachHours[${status.index}].open" value="09:00"> <span>~</span> 
						<input type="time" name="eachHours[${status.index}].close" value="22:00">
					</div>
				</div>
			</c:forTokens>
		</fieldset>

		<div class="card-title">특별 휴무일 관리 <span class="sub">선택</span></div>
		<p class="help">임시 휴무나 공휴일 휴무 등 정기 휴무 외에 쉬는 날을 등록해 주세요.</p>
		
		<div class="special-holiday-wrap" id="specialHolidayContainer"></div>
		
		<button type="button" class="btn line sm" id="addHolidayBtn" style="margin-top: 4px;">+ 휴무일 추가</button>

	</div>
</section>

<script type="text/javascript">
	$(document).ready(function() {
		// 공통 모드 전환 함수 (ID 기반으로 단순화)
		function switchHoursMode(selectedMode) {
			// 1. 모든 버튼 클래스 및 aria-pressed 초기화 후 선택된 버튼만 활성화
			$('.hr-presets button').removeClass('on').attr('aria-pressed', 'false');
			
			const $targetBtn = $('#' + selectedMode + 'Btn');
			$targetBtn.addClass('on').attr('aria-pressed', 'true');

			// 2. 패널 ID 매핑 (same -> panelSame)
			const targetPanelId = 'panel' + selectedMode.charAt(0).toUpperCase() + selectedMode.slice(1);

			// 3. 패널 표시 및 disabled 처리
			$('.hr-mode-panel').each(function() {
				const isCurrent = (this.id === targetPanelId);
				
				if (isCurrent) {
					$(this).removeAttr('hidden').removeAttr('disabled');
					$(this).find('input').removeAttr('disabled');
				} else {
					$(this).attr('hidden', 'hidden').attr('disabled', 'disabled');
					$(this).find('input').attr('disabled', 'disabled');
				}
			});
		}

		// 버튼 클릭 이벤트 바인딩 (same, week, each)
		$('#sameBtn').click(() => switchHoursMode('same'));
		$('#weekBtn').click(() => switchHoursMode('week'));
		$('#eachBtn').click(() => switchHoursMode('each'));
		
		// 휴무일 추가 버튼 클릭 시
		$('#addHolidayBtn').on('click', function() {
			const container = $('#specialHolidayContainer');
			
			const newRow = `
				<div class="holiday-row" style="display: flex; gap: 8px; margin-bottom: 8px; align-items: center;">
					<input type="date" name="holidayDate[]" class="form-control" style="flex: 1;" required>
					<input type="text" name="holidayReason[]" placeholder="휴무 사유 (예: 내부 수리, 명절 휴무)" class="form-control" style="flex: 2;" required>
					<button type="button" class="btn line sm remove-holiday-btn">삭제</button>
				</div>
			`;
			container.append(newRow);
		});

		// 동적으로 생성된 삭제 버튼 클릭 시 (이벤트 위임)
		$(document).on('click', '.remove-holiday-btn', function() {
			$(this).closest('.holiday-row').remove();
		});
	});
</script>