// 내 식당 > 메뉴 관리: 입력 바이트 안내와 삭제 확인 (확인창은 common/notice.js의 화면 안 창)
(function () {
	function bytes(text) {	// DB 칸은 바이트로 센다. 한글은 3바이트
		return new TextEncoder().encode(text).length;
	}

	document.querySelectorAll('[data-bytes]').forEach(function (field) {
		const limit = Number(field.dataset.bytes);
		const out = document.querySelector('[data-count-for="' + field.id + '"]');
		if (!out) return;
		const show = function () {
			const used = bytes(field.value.trim());
			out.textContent = used + ' / ' + limit + '바이트';
			out.classList.toggle('over', used > limit);
		};
		field.addEventListener('input', show);
		show();
	});

	const form = document.querySelector('.rm-form');
	if (form) {
		form.addEventListener('submit', function (e) {
			const over = form.querySelector('.help.over');
			const price = form.querySelector('#price');
			const priceText = price ? price.value.replace(/,/g, '').trim() : '';
			let message = '';
			if (over) message = '글자 수를 줄여 주세요. 한글은 글자당 3바이트예요.';
			else if (priceText && !/^\d{1,12}$/.test(priceText)) message = '가격은 0 이상의 숫자로 입력하거나 비워 두세요.';
			if (message) {
				e.preventDefault();
				form.querySelector('.rm-err').textContent = message;
				return;
			}
			const button = form.querySelector('button[type="submit"]');
			if (button) button.disabled = true;	// 연타로 같은 메뉴가 두 번 들어가지 않게
		});
	}

	document.querySelectorAll('form.rm-delete').forEach(function (del) {
		del.addEventListener('submit', function (e) {
			if (del.dataset.ok === 'Y') return;
			e.preventDefault();
			const ask = window.askConfirm || function (msg, ok) { if (window.confirm(msg)) ok(); };
			ask('\'' + del.dataset.name + '\' 메뉴를 삭제할까요? 식당 상세에서도 사라져요.', function () {
				del.dataset.ok = 'Y';
				del.submit();
			});
		});
	});
})();
