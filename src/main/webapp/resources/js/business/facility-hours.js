/**
 * facility-hours.jsp에 대응하는 운영시간 화면 코드.
 * 주차장/식당 info-edit.jsp가 화면을 모두 읽은 다음 이 파일을 한 번 로드합니다.
 * 서버 저장은 하지 않습니다. submit 이벤트에서는 운영시간만 검사합니다.
 *
 * 운영시간 행은 JSTL에서 생성합니다. JS는 모드 전환과 입력 상태, 요약, 특별 휴무를 처리합니다.
 * 요일 번호: 0=월요일, ... 6=일요일, 7=공휴일.
 * 실제 입력값은 각 모드의 input에 보관하고, dailySchedules는 선택된 모드의 요약용입니다.
 */
(function initializeFacilityHours() {
    'use strict';

    // document는 전체 페이지, hoursCard는 운영시간 section 한 개입니다.
    const hoursCard = document.getElementById('hoursCard');
    if (!hoursCard) return;
    // 같은 파일이 실수로 두 번 로드되어도 이벤트를 중복 등록하지 않습니다.
    if (hoursCard.dataset.hoursInitialized === 'true') return;
    hoursCard.dataset.hoursInitialized = 'true';

    const dayNames = ['월', '화', '수', '목', '금', '토', '일', '공휴일'];
    // dataset.break는 HTML의 data-break 속성을 읽습니다. 문자열이므로 'true'와 비교합니다.
    const supportsBreakTime = hoursCard.dataset.break === 'true';
    const supportsAllDay = hoursCard.dataset.allday === 'true';
    // 기존 $c의 역할: 운영시간 section 안에서만 요소를 검색합니다. jQuery가 아닙니다.
    function findHoursElement(selector) {
        return hoursCard.querySelector(selector);
    }

    // 입력값을 innerHTML에 넣기 전에 HTML 특수문자를 문자로 바꿉니다.
    function escapeHtml(value) {
        const replacements = { '<': '&lt;', '>': '&gt;', '&': '&amp;', '"': '&quot;' };
        return String(value).replace(/[<>&"]/g, character => replacements[character]);
    }

    function getScheduleKey(schedule) {
        // 같은 시간인 요일을 묶기 위한 비교용 문자열입니다. 휴무는 시간과 무관하게 같습니다.
        return schedule.on ? JSON.stringify([schedule.open, schedule.close, schedule.allDay, schedule.brk]) : 'off';
    }

    // 입력값의 원본은 JSP가 만든 input입니다. 별도의 요일 상태와 동기화하지 않습니다.
    const modePanels = hoursCard.querySelectorAll('[data-hours-mode]');
    const modeInput = findHoursElement('#hoursMode');
    const initialMode = modeInput.value; // hidden input의 value 변경과 무관하게 초기 모드를 보관합니다.
    let selectedMode = initialMode;
    let dailySchedules = [];
    let specialHolidays = JSON.parse(hoursCard.dataset.special || '[]');

    function getActivePanel() {
        return Array.from(modePanels).find(panel => panel.dataset.hoursMode === selectedMode);
    }

    function readRowSchedule(rowElement) {
        const getInput = fieldName => rowElement.querySelector('[data-f="' + fieldName + '"]');
        return {
            on: getInput('on').checked,
            open: getInput('open').value,
            close: getInput('close').value,
            allDay: Boolean(getInput('allDay') && getInput('allDay').checked),
            brk: getInput('hasBreak') && getInput('hasBreak').checked
                ? [getInput('brk0').value, getInput('brk1').value] : null
        };
    }

    function getVisibleRows() {
        return Array.from(getActivePanel().querySelectorAll('[data-r]')).map(rowElement => ({
            element: rowElement,
            name: rowElement.dataset.label,
            days: rowElement.querySelector('[data-f="days"]').value.split(',').map(Number)
        }));
    }

    function getRepresentativeSchedule(rowDefinition) {
        return readRowSchedule(rowDefinition.element);
    }

    // 행을 다시 만들지 않고 영업 여부·24시간·브레이크 설정에 따라 입력란을 바꿉니다.
    function updateRowVisibility(rowElement) {
        const schedule = readRowSchedule(rowElement);
        rowElement.classList.toggle('is-off', !schedule.on);
        rowElement.querySelector('.hr-switch span').textContent = schedule.on ? '영업' : '휴무';
        rowElement.querySelector('.hr-offtxt').hidden = schedule.on;
        rowElement.querySelector('.hr-time').hidden = !schedule.on;
        rowElement.querySelectorAll('.hr-opt').forEach(label => { label.hidden = !schedule.on; });
        const breakContainer = rowElement.querySelector('.hr-brk');
        if (breakContainer) breakContainer.hidden = !schedule.on || !schedule.brk;
        rowElement.querySelectorAll('[data-f]').forEach(input => {
            const field = input.dataset.f;
            if (field === 'days' || field === 'on') return;
            // 비활성 모드 전체는 부모 fieldset.disabled가 전송을 차단합니다.
            input.disabled = !schedule.on
                || ((field === 'open' || field === 'close') && schedule.allDay)
                || ((field === 'brk0' || field === 'brk1') && !schedule.brk);
        });
    }

    function refreshSummary() {
        // 요약/검증에만 사용할 요일 배열을 현재 보이는 입력란에서 읽습니다.
        dailySchedules = [];
        getVisibleRows().forEach(row => {
            row.days.forEach(day => { dailySchedules[day] = readRowSchedule(row.element); });
        });
        renderScheduleSummary();
    }

    function showSelectedMode() {
        modeInput.value = selectedMode;
        modePanels.forEach(panel => {
            const isSelected = panel.dataset.hoursMode === selectedMode;
            panel.hidden = !isSelected;
            panel.disabled = !isSelected;
            panel.querySelectorAll('[data-r]').forEach(updateRowVisibility);
        });
        hoursCard.querySelectorAll('[data-hmode]').forEach(button => {
            const isSelected = button.dataset.hmode === selectedMode;
            button.classList.toggle('on', isSelected);
            button.setAttribute('aria-pressed', String(isSelected));
        });
        findHoursElement('#hoursErr').textContent = '';
        refreshSummary();
    }

    function formatDayGroup(dayIndexes) {
        // 연속되는 요일을 [시작, 끝] 구간으로 묶어 '월~금', '토·일'처럼 표시합니다.
        const weekdayIndexes = dayIndexes.filter(dayIndex => dayIndex < 7).sort((first, second) => first - second);
        const consecutiveRanges = [];
        weekdayIndexes.forEach(dayIndex => {
            const lastRange = consecutiveRanges[consecutiveRanges.length - 1];
            if (lastRange && lastRange[1] === dayIndex - 1) lastRange[1] = dayIndex;
            else consecutiveRanges.push([dayIndex, dayIndex]);
        });
        const labels = weekdayIndexes.length === 7 ? ['매일'] : consecutiveRanges.map(([startIndex, endIndex]) => {
            if (startIndex === endIndex) return dayNames[startIndex];
            return dayNames[startIndex] + (endIndex === startIndex + 1 ? '·' : '~') + dayNames[endIndex];
        });
        if (dayIndexes.includes(7)) labels.push('공휴일');
        return labels.join('·');
    }

    function formatScheduleTime(schedule) {
        if (schedule.allDay) return '24시간';
        const nextDayLabel = schedule.close && schedule.open && schedule.close <= schedule.open ? '다음날 ' : '';
        const breakLabel = schedule.brk ? ` (브레이크 ${schedule.brk[0] || '--:--'} ~ ${schedule.brk[1] || '--:--'})` : '';
        return `${schedule.open || '--:--'} ~ ${nextDayLabel}${schedule.close || '--:--'}${breakLabel}`;
    }

    function renderScheduleSummary() {
        const summaryGroups = [];
        dailySchedules.forEach((schedule, dayIndex) => {
            const scheduleKey = getScheduleKey(schedule);
            const existingGroup = summaryGroups.find(group => group.scheduleKey === scheduleKey);
            if (existingGroup) existingGroup.dayIndexes.push(dayIndex);
            else summaryGroups.push({ scheduleKey, schedule, dayIndexes: [dayIndex] });
        });
        const openGroups = summaryGroups.filter(group => group.schedule.on);
        const closedGroup = summaryGroups.find(group => !group.schedule.on);
        let summaryHtml = openGroups.map(group => `<span><b>${formatDayGroup(group.dayIndexes)}</b> ${escapeHtml(formatScheduleTime(group.schedule))}</span>`).join('');
        if (closedGroup) summaryHtml += `<span class="off"><b>${formatDayGroup(closedGroup.dayIndexes)}</b> 휴무</span>`;
        summaryHtml += specialHolidays.map(holiday => `<span class="off sp"><b>${escapeHtml(holiday.why || '특별 휴무')}</b> ${formatHolidayRange(holiday)} 휴무</span>`).join('');
        findHoursElement('#hoursSum').innerHTML = summaryHtml;
        renderSpecialHolidayList();
    }

    // 버튼을 누르면 미리 만들어 둔 모드 영역을 선택합니다. 다른 모드 값은 수정하지 않습니다.
    hoursCard.addEventListener('click', event => {
        const modeButton = event.target.closest('[data-hmode]');
        if (modeButton) {
            selectedMode = modeButton.dataset.hmode;
            showSelectedMode();
            return;
        }
        if (!event.target.closest('[data-act="copy"]')) return;
        const rows = getVisibleRows();
        // 명시적으로 복사 버튼을 누른 경우에만 같은 모드의 다른 행을 덮어씁니다.
        rows.slice(1).filter(row => !row.days.includes(7)).forEach(row => {
            row.element.querySelectorAll('[data-f]').forEach(input => {
                if (input.dataset.f === 'days') return;
                const source = rows[0].element.querySelector('[data-f="' + input.dataset.f + '"]');
                if (input.type === 'checkbox') input.checked = source.checked;
                else input.value = source.value;
            });
            updateRowVisibility(row.element);
        });
        refreshSummary();
    });

    hoursCard.addEventListener('change', event => {
        const rowElement = event.target.closest('[data-r]');
        if (!rowElement) return;
        updateRowVisibility(rowElement);
        findHoursElement('#hoursErr').textContent = '';
        refreshSummary();
    });

    // 특별 휴무일은 브라우저의 현지 날짜를 사용합니다. UTC 변환으로 날짜가 바뀌는 일을 피합니다.
    const calendarWeekdays = ['일', '월', '화', '수', '목', '금', '토'];
    const currentDate = new Date();
    const padTwoDigits = number => String(number).padStart(2, '0');
    const todayDate = `${currentDate.getFullYear()}-${padTwoDigits(currentDate.getMonth() + 1)}-${padTwoDigits(currentDate.getDate())}`;
    function formatCalendarDate(dateValue, includeYear) {
        const [year, month, day] = dateValue.split('-').map(Number);
        return `${includeYear ? year + '.' : ''}${padTwoDigits(month)}.${padTwoDigits(day)}(${calendarWeekdays[new Date(year, month - 1, day).getDay()]})`;
    }
    function formatHolidayRange(holiday) {
        const numberOfDays = Math.round((new Date(holiday.to) - new Date(holiday.from)) / 86400000) + 1;
        if (holiday.from === holiday.to) return formatCalendarDate(holiday.from, true);
        return `${formatCalendarDate(holiday.from, true)} ~ ${formatCalendarDate(holiday.to, holiday.to.slice(0, 4) !== holiday.from.slice(0, 4))} · ${numberOfDays}일`;
    }

    const specialHolidayContainer = findHoursElement('#hoursSpecial');
    if (specialHolidayContainer) {
        specialHolidayContainer.innerHTML = `<div class="hr-sp-head"><b>특별 휴무일</b><span class="help">날짜를 골라 쉬는 날을 등록하세요. 이 날은 요일 시간과 상관없이 휴무로 보여요</span></div>
            <div class="hr-sp-form"><input type="date" id="spFrom" min="${todayDate}" aria-label="휴무 시작일"><span>~</span>
            <input type="date" id="spTo" min="${todayDate}" aria-label="휴무 종료일">
            <input type="text" id="spWhy" maxlength="20" placeholder="휴무 사유 (선택)" aria-label="휴무 사유">
            <button type="button" class="btn line sm" id="spAdd">추가</button></div>
            <p class="help hr-err" id="spErr" role="status"></p><ul class="hr-sp-list" id="spList"></ul>`;
    }
    function renderSpecialHolidayList() {
        if (!specialHolidayContainer) return;
        findHoursElement('#spList').innerHTML = specialHolidays.length
            ? specialHolidays.map((holiday, holidayIndex) => `<li><b>${escapeHtml(holiday.why || '특별 휴무')}</b><span>${formatHolidayRange(holiday)}</span><button type="button" class="hr-del" data-spdel="${holidayIndex}">삭제</button></li>`).join('')
            : '<li class="empty">등록된 특별 휴무일이 없어요.</li>';
    }
    function addSpecialHoliday() {
        const startDate = findHoursElement('#spFrom').value;
        const endDate = findHoursElement('#spTo').value || startDate;
        const reason = findHoursElement('#spWhy').value.trim();
        let errorMessage = '';
        if (!startDate) errorMessage = '휴무 시작일을 골라 주세요. 하루만 쉬면 시작일만 고르면 돼요.';
        else if (startDate < todayDate) errorMessage = '지난 날짜는 등록할 수 없어요.';
        else if (endDate < startDate) errorMessage = '종료일이 시작일보다 빨라요.';
        else if (specialHolidays.some(holiday => startDate <= holiday.to && endDate >= holiday.from)) errorMessage = '이미 등록한 휴무일과 날짜가 겹쳐요.';
        findHoursElement('#spErr').textContent = errorMessage;
        if (errorMessage) return;
        specialHolidays.push({ from: startDate, to: endDate, why: reason || '특별 휴무' });
        specialHolidays.sort((first, second) => first.from.localeCompare(second.from));
        ['#spFrom', '#spTo', '#spWhy'].forEach(selector => { findHoursElement(selector).value = ''; });
        findHoursElement('#spTo').min = todayDate;
        renderScheduleSummary();
    }
    if (specialHolidayContainer) {
        specialHolidayContainer.addEventListener('click', event => {
            const deleteButton = event.target.closest('[data-spdel]');
            if (deleteButton) {
                // splice(index, 1)은 해당 위치의 휴무 한 건을 배열에서 제거합니다.
                specialHolidays.splice(Number(deleteButton.dataset.spdel), 1);
                renderScheduleSummary();
            } else if (event.target.closest('#spAdd')) addSpecialHoliday();
        });
        specialHolidayContainer.addEventListener('change', event => {
            if (event.target.id !== 'spFrom') return;
            const endDateInput = findHoursElement('#spTo');
            endDateInput.min = event.target.value || todayDate;
            if (endDateInput.value && endDateInput.value < event.target.value) endDateInput.value = '';
        });
        specialHolidayContainer.addEventListener('keydown', event => {
            if (event.key === 'Enter' && event.target.matches('input')) {
                event.preventDefault(); // Enter로 전체 폼이 제출되지 않게 하고 휴무만 추가합니다.
                addSpecialHoliday();
            }
        });
    }

    function validateSchedules() {
        // 성공은 빈 문자열, 실패는 사용자에게 보여줄 메시지를 반환합니다.
        for (const rowDefinition of getVisibleRows()) {
            const schedule = getRepresentativeSchedule(rowDefinition);
            if (!schedule.on || schedule.allDay) continue;
            if (!schedule.open || !schedule.close) return `${rowDefinition.name}의 시작 · 종료 시각을 입력해 주세요.`;
            if (schedule.open === schedule.close) return `${rowDefinition.name}의 시작과 종료 시각이 같아요.${supportsAllDay ? ' 하루 종일이면 24시간을 고르세요.' : ''}`;
            if (schedule.brk) {
                if (!schedule.brk[0] || !schedule.brk[1] || schedule.brk[0] >= schedule.brk[1]) return `${rowDefinition.name}의 브레이크 타임을 다시 확인해 주세요.`;
                if (schedule.close > schedule.open && (schedule.brk[0] < schedule.open || schedule.brk[1] > schedule.close)) return `${rowDefinition.name}의 브레이크 타임이 운영시간 밖이에요.`;
            }
        }
        if (!dailySchedules.slice(0, 7).some(schedule => schedule.on)) return '영업하는 요일을 하나 이상 켜 주세요.';
        return '';
    }

    const facilityInfoForm = hoursCard.closest('form');
    if (facilityInfoForm) {
        facilityInfoForm.addEventListener('submit', event => {
            const errorMessage = validateSchedules();
            findHoursElement('#hoursErr').textContent = errorMessage;
            if (errorMessage) {
                event.preventDefault(); // 검증 실패 시 제출 취소
                event.stopImmediatePropagation(); // 뒤에 등록된 저장 핸들러도 실행하지 않음
                hoursCard.scrollIntoView({ behavior: 'smooth', block: 'center' });
            }
            // 유효해도 이 파일에서 저장하지 않습니다. 현재 JSP의 onsubmit=false도 유지합니다.
        }, true); // 캡처 단계: 일반 저장 이벤트보다 먼저 검증합니다.
        facilityInfoForm.addEventListener('reset', () => {
            specialHolidays = JSON.parse(hoursCard.dataset.special || '[]');
            selectedMode = initialMode;
            findHoursElement('#hoursErr').textContent = '';
            if (specialHolidayContainer) {
                findHoursElement('#spErr').textContent = '';
                ['#spFrom', '#spTo', '#spWhy'].forEach(selector => { findHoursElement(selector).value = ''; });
                findHoursElement('#spTo').min = todayDate;
            }
            // 브라우저 기본 reset 처리가 끝난 뒤 초기 데이터로 화면을 다시 만듭니다.
            setTimeout(showSelectedMode, 0);
        });
    }

    // 이벤트 등록과 특별 휴무 UI 준비가 끝났으므로 처음 화면을 표시합니다.
    showSelectedMode();
})();
