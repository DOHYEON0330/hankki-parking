(() => {
    const form = document.getElementById('hours-edit-form');
    const regularRows = Array.from(form.querySelectorAll('[data-day]'));
    const exceptionContainer = document.getElementById('hours-exceptions');
    const saved = document.getElementById('saved-hours').content;
    const feedback = document.getElementById('hours-feedback');
    let mode = 'each';
    let saving = false;

    function fill(row, data) {
        row.querySelectorAll('[data-field]').forEach(input => {
            const value = data[input.dataset.field];
            if (input.type === 'checkbox') input.checked = value === 'Y';
            else input.value = value || (input.tagName === 'SELECT' ? '0' : '');
        });
        updateEnabled(row);
    }
    function read(row) {
        const result = {};
        row.querySelectorAll('[data-field]').forEach(input => {
            const name = input.dataset.field;
            result[name] = input.type === 'checkbox' ? (input.checked ? 'Y' : 'N') :
                name === 'endDayOffset' ? Number(input.value) : input.value || null;
        });
        if (result.closedFlag === 'Y') {
            result.allDayFlag = 'N';
            result.breakStartTime = null; result.breakEndTime = null;
        }
        if (result.closedFlag === 'Y' || result.allDayFlag === 'Y') {
            result.startTime = null; result.endTime = null; result.endDayOffset = 0;
        }
        if (row.dataset.day) result.dayType = row.dataset.day;
        return result;
    }
    function updateEnabled(row) {
        const closed = row.querySelector('[data-field=closedFlag]').checked;
        const allDay = row.querySelector('[data-field=allDayFlag]');
        allDay.disabled = closed;
        row.querySelectorAll('input[type=time], select').forEach(input => {
            const isBreak = input.dataset.field.startsWith('break');
            input.disabled = closed || (!isBreak && allDay.checked);
            input.required = !input.disabled && !isBreak;
        });
    }
    function addException(data) {
        const row = document.getElementById('exception-hours-template').content.firstElementChild.cloneNode(true);
        exceptionContainer.appendChild(row);
        if (data) fill(row, data); else updateEnabled(row);
    }
    regularRows.forEach(row => {
        const existing = Array.from(saved.querySelectorAll('[data-day]')).find(item => item.dataset.day === row.dataset.day);
        fill(row, existing ? existing.dataset : {closedFlag:'Y', allDayFlag:'N'});
    });
    saved.querySelectorAll('[data-date]').forEach(item => addException({...item.dataset, applyDate:item.dataset.date}));

    function expandCurrentMode() {
        if (mode === 'each') return;
        for (let index = 1; index < 7; index++) {
            const source = mode === 'same' || index < 5 ? regularRows[0] : regularRows[5];
            if (source !== regularRows[index]) fill(regularRows[index], read(source));
        }
    }
    function setMode(next) {
        expandCurrentMode();
        mode = next;
        regularRows.forEach((row, index) => {
            row.hidden = mode === 'same' ? index > 0 && index < 7 :
                mode === 'week' ? index > 0 && index < 5 || index === 6 : false;
            row.disabled = row.hidden;
            const names = ['월요일','화요일','수요일','목요일','금요일','토요일','일요일','공휴일'];
            row.querySelector('legend').textContent = index === 0 && mode !== 'each' ?
                (mode === 'same' ? '매일 (월~일)' : '평일') : index === 5 && mode === 'week' ? '주말' : names[index];
        });
        form.querySelectorAll('[data-mode]').forEach(button => button.setAttribute('aria-pressed', button.dataset.mode === mode));
    }
    const comparable = row => JSON.stringify({...read(row),dayType:null});
    const same = regularRows.slice(0,7).every(row => comparable(row) === comparable(regularRows[0]));
    const week = regularRows.slice(0,5).every(row => comparable(row) === comparable(regularRows[0])) &&
        comparable(regularRows[5]) === comparable(regularRows[6]);
    setMode(same ? 'same' : week ? 'week' : 'each');
    form.querySelectorAll('[data-mode]').forEach(button => button.addEventListener('click', () => setMode(button.dataset.mode)));
    form.addEventListener('change', event => {
        const row = event.target.closest('.hours-row');
        if (row) updateEnabled(row);
    });
    document.getElementById('add-hours-exception').addEventListener('click', () => addException());
    exceptionContainer.addEventListener('click', event => {
        if (event.target.closest('[data-remove]')) event.target.closest('.hours-row').remove();
    });
    form.addEventListener('submit', async event => {
        event.preventDefault();
        if (saving) return;
        expandCurrentMode();
        const payload = {facilityId:form.dataset.id, revision:form.dataset.revision,
            days:regularRows.map(read), exceptions:Array.from(exceptionContainer.children, read)};
        saving = true;
        form.inert = true;
        feedback.textContent = '저장 중입니다.';
        try {
            const response = await fetch(form.action, {method:'POST',
                headers:{'Content-Type':'application/json'}, body:JSON.stringify(payload)});
            if (!response.ok) {
                const problem = await response.json().catch(() => ({}));
                throw new Error(problem.message || (response.status === 409 ? '다른 변경이 있습니다. 새로고침해주세요.' : '입력값과 서버 연결을 확인해주세요.'));
            }
            if ((await response.text()).trim() !== '1') throw new Error('저장 결과를 확인할 수 없습니다.');
            location.reload();
        } catch (error) { feedback.textContent = error.message; }
        finally { saving = false; form.inert = false; }
    });
})();
