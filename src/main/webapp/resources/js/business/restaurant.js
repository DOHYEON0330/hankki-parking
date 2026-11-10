// 내 식당 (음식점 업체) 화면 공통: 입력 바이트 안내, 저장 전 확인, 삭제 확인, 사진 미리 보기. 운영시간은 restaurant-hours.js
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

	// 사진 고르기: 서버와 같은 기준(JPG · PNG, 2MB)으로 먼저 알려 주고, 고른 사진을 미리 보여 준다
	document.querySelectorAll('input[type="file"][data-photo]').forEach(function (input) {
		const preview = document.querySelector('[data-preview-for="' + input.id + '"]');
		const original = preview ? preview.innerHTML : '';
		const wasEmpty = preview ? preview.classList.contains('empty') : false;	// '사진 없음' 칸 모양
		const restore = function () { if (preview) { preview.innerHTML = original; preview.classList.toggle('empty', wasEmpty); } };
		let url = null;
		input.addEventListener('change', function () {
			const file = input.files && input.files[0];
			if (url) { URL.revokeObjectURL(url); url = null; }
			if (!file) { restore(); return; }
			let message = '';
			if (file.type !== 'image/jpeg' && file.type !== 'image/png') message = 'JPG 또는 PNG 사진만 올릴 수 있어요.';
			else if (file.size > 2 * 1024 * 1024) message = '사진은 2MB 이하로 골라 주세요.';
			if (message) {
				input.value = '';
				restore();
				if (window.showNotice) window.showNotice(message); else alert(message);
				return;
			}
			if (preview) {
				url = URL.createObjectURL(file);
				const img = document.createElement('img');
				img.src = url;
				img.alt = '고른 사진 미리 보기';
				preview.replaceChildren(img);
				preview.classList.remove('empty');
			}
			const remove = input.form && input.form.querySelector('input[name="removePhoto"]');
			if (remove) remove.checked = false;	// 새 사진을 고르면 '빼기'는 의미가 없다
		});
	});

	// 리뷰 요청: 실패해서 돌아오면 쓰던 칸을 열어 둔다
	const open = document.querySelector('details[data-open="Y"]');
	if (open) { open.open = true; open.scrollIntoView({ block: 'center' }); }
})();
