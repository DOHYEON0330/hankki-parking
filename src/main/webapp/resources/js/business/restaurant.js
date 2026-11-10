// 내 식당 (음식점 업체) 화면 공통: 입력 바이트 안내, 저장 전 확인, 삭제 확인, 운영시간 편의 기능
// 확인창은 common/notice.js의 화면 안 창(askConfirm)을 쓴다
(function () {
	const ask = window.askConfirm || function (msg, ok) { if (window.confirm(msg)) ok(); };

	function bytes(text) {	// DB 칸은 바이트로 센다. 한글은 3바이트
		return new TextEncoder().encode(text).length;
	}

	// 바이트 안내: data-bytes가 있는 칸 아래 data-count-for 칸에 "12 / 100바이트"
	document.querySelectorAll('[data-bytes]').forEach(function (field) {
		const limit = Number(field.dataset.bytes);
		const out = document.querySelector('[data-count-for="' + field.id + '"]');
		const show = function () {
			const used = bytes(field.value.trim());
			field.classList.toggle('over', used > limit);
			if (!out) return;
			out.textContent = used + ' / ' + limit + '바이트';
			out.classList.toggle('over', used > limit);
		};
		field.addEventListener('input', show);
		show();
	});

	// 저장 폼 공통: 칸이 넘치면 막고, 보내는 중에는 버튼을 잠근다 (연타로 두 번 저장되지 않게)
	document.querySelectorAll('form.rm-form, form.rs-form').forEach(function (form) {
		form.addEventListener('submit', function (e) {
			const err = form.querySelector('.rm-err');
			let message = '';
			if (form.querySelector('[data-bytes].over')) message = '글자 수를 줄여 주세요. 한글은 글자당 3바이트예요.';
			const price = form.querySelector('#price');
			const priceText = price ? price.value.replace(/,/g, '').trim() : '';
			if (!message && priceText && !/^\d{1,12}$/.test(priceText)) message = '가격은 0 이상의 숫자로 입력하거나 비워 두세요.';
			if (!message) {
				form.querySelectorAll('.rs-hour').forEach(function (row) {
					const mode = row.querySelector('select').value;
					const t = row.querySelectorAll('input[type="time"]');
					if (!message && mode === 'OPEN' && (!t[0].value || !t[1].value)) message = row.querySelector('b').textContent + ' 영업 시작 · 종료 시간을 모두 입력해 주세요.';
				});
			}
			if (message) {
				e.preventDefault();
				if (err) err.textContent = message;
				else if (window.showNotice) window.showNotice(message);
				return;
			}
			// 휴업 · 폐업으로 바꾸면 지도에서 사라지므로 한 번 더 묻는다
			const status = form.querySelector('#operationStatus');
			if (status && status.value === 'CLOSED' && status.dataset.saved !== 'CLOSED' && form.dataset.ok !== 'Y') {
				e.preventDefault();
				ask('휴업 · 폐업으로 저장하면 이용자 지도에서 내 식당이 보이지 않아요. 저장할까요?', function () {
					form.dataset.ok = 'Y';
					if (form.requestSubmit) form.requestSubmit(); else form.submit();
				});
				return;
			}
			form.dataset.dirty = '';
			const button = form.querySelector('button[type="submit"]');
			if (button) button.disabled = true;
		});
	});

	// 식당 정보처럼 칸이 많은 화면: 저장하지 않고 떠나면 브라우저가 한 번 묻는다
	document.querySelectorAll('form[data-warn-unsaved]').forEach(function (form) {
		form.addEventListener('input', function () { form.dataset.dirty = 'Y'; });
		form.addEventListener('change', function () { form.dataset.dirty = 'Y'; });
		window.addEventListener('beforeunload', function (e) {
			if (form.dataset.dirty !== 'Y') return;
			e.preventDefault();
			e.returnValue = '';
		});
	});

	// 삭제 · 내리기 확인 (data-confirm 문구)
	document.querySelectorAll('form[data-confirm]').forEach(function (form) {
		form.addEventListener('submit', function (e) {
			if (form.dataset.ok === 'Y') return;
			e.preventDefault();
			ask(form.dataset.confirm, function () {
				form.dataset.ok = 'Y';
				form.submit();
			});
		});
	});

	// 운영시간: 영업이 아닐 때는 시간 칸을 흐리게, 월요일 시간을 다른 요일에 복사
	const rows = Array.from(document.querySelectorAll('.rs-hour'));
	function sync(row) {
		row.classList.toggle('off', row.querySelector('select').value !== 'OPEN');
	}
	rows.forEach(function (row, index) {
		row.querySelector('select').addEventListener('change', function () {
			// '영업'으로 바꿨는데 시간이 비어 있으면 위 요일 시간(없으면 11:00 ~ 21:00)을 미리 채워 준다
			const t = row.querySelectorAll('input[type="time"]');
			if (this.value === 'OPEN' && !t[0].value && !t[1].value) {
				const prev = rows.slice(0, index).reverse().find(function (r) {
					return r.querySelector('select').value === 'OPEN' && r.querySelector('input[type="time"]').value;
				});
				const src = prev ? prev.querySelectorAll('input[type="time"]') : null;
				t[0].value = src ? src[0].value : '11:00';
				t[1].value = src ? src[1].value : '21:00';
			}
			sync(row);
		});
	});
	document.querySelectorAll('[data-copy]').forEach(function (button) {
		button.addEventListener('click', function () {
			const from = rows.find(function (row) { return row.dataset.day === 'MON'; });
			if (!from) return;
			const weekday = ['TUE', 'WED', 'THU', 'FRI'];
			const targets = rows.filter(function (row) {
				return button.dataset.copy === 'all' ? row !== from && row.dataset.day !== 'HOLIDAY' : weekday.indexOf(row.dataset.day) >= 0;
			});
			const src = from.querySelectorAll('select, input[type="time"]');
			targets.forEach(function (row) {
				row.querySelectorAll('select, input[type="time"]').forEach(function (el, i) { el.value = src[i].value; });
				sync(row);
			});
			const owner = button.closest('form');
			if (owner) owner.dataset.dirty = 'Y';	// 값을 코드로 바꿔 input 이벤트가 없으므로 직접 표시
			if (window.showNotice) window.showNotice(button.dataset.copy === 'all' ? '월요일 시간을 일요일까지 적용했어요. 저장해야 반영돼요.' : '월요일 시간을 금요일까지 적용했어요. 저장해야 반영돼요.');
		});
	});

	// 사진 고르기: 서버와 같은 기준(JPG · PNG, 2MB)으로 먼저 알려 주고, 고른 사진을 미리 보여 준다
	document.querySelectorAll('input[type="file"][data-photo]').forEach(function (input) {
		const preview = document.querySelector('[data-preview-for="' + input.id + '"]');
		const original = preview ? preview.innerHTML : '';
		let url = null;
		input.addEventListener('change', function () {
			const file = input.files && input.files[0];
			if (url) { URL.revokeObjectURL(url); url = null; }
			if (!file) { if (preview) preview.innerHTML = original; return; }
			let message = '';
			if (file.type !== 'image/jpeg' && file.type !== 'image/png') message = 'JPG 또는 PNG 사진만 올릴 수 있어요.';
			else if (file.size > 2 * 1024 * 1024) message = '사진은 2MB 이하로 골라 주세요.';
			if (message) {
				input.value = '';
				if (preview) preview.innerHTML = original;
				if (window.showNotice) window.showNotice(message); else alert(message);
				return;
			}
			if (preview) {
				url = URL.createObjectURL(file);
				const img = document.createElement('img');
				img.src = url;
				img.alt = '고른 사진 미리 보기';
				preview.replaceChildren(img);
			}
			const remove = input.form && input.form.querySelector('input[name="removePhoto"]');
			if (remove) remove.checked = false;	// 새 사진을 고르면 '빼기'는 의미가 없다
		});
	});

	// 리뷰 요청: 실패해서 돌아오면 쓰던 칸을 열어 둔다
	const open = document.querySelector('details[data-open="Y"]');
	if (open) { open.open = true; open.scrollIntoView({ block: 'center' }); }
})();
