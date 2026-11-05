// 사용자 화면 공통 안내와 확인창. 브라우저 기본 창을 막은 환경에서도 보이도록 화면 안에 그린다
(function () {
	let box = null;

	window.showNotice = function (message) {
		const old = document.querySelector('.flash.live');
		if (old) old.remove();
		const el = document.createElement('div');
		el.className = 'flash live';
		el.setAttribute('role', 'status');
		el.textContent = message;
		document.body.appendChild(el);
	};

	window.askConfirm = function (message, onOk) {
		const opener = document.activeElement;
		if (!box) {
			box = document.createElement('div');
			box.className = 'modal';
			box.setAttribute('role', 'alertdialog');
			box.setAttribute('aria-modal', 'true');
			box.innerHTML = '<div class="dialog"><div class="dialog-head"><h3>확인</h3></div>'
				+ '<div class="dialog-body"><p data-confirm-message></p></div>'
				+ '<div class="dialog-foot"><button type="button" class="btn line" data-confirm-no>취소</button>'
				+ '<button type="button" class="btn primary" data-confirm-yes>확인</button></div></div>';
			document.body.appendChild(box);
		}
		box.querySelector('[data-confirm-message]').textContent = message;
		const yes = box.querySelector('[data-confirm-yes]');
		const no = box.querySelector('[data-confirm-no]');
		const finish = (ok) => {
			box.classList.remove('open');
			yes.onclick = no.onclick = box.onclick = box.onkeydown = null;
			if (ok) onOk();
			else if (opener && opener.focus) opener.focus();
		};
		yes.onclick = () => finish(true);
		no.onclick = () => finish(false);
		box.onclick = (e) => { if (e.target === box) finish(false); };
		box.onkeydown = (e) => {
			if (e.key === 'Escape') { e.preventDefault(); finish(false); }
			if (e.key === 'Tab') { e.preventDefault(); (document.activeElement === yes ? no : yes).focus(); }
		};
		box.classList.add('open');
		yes.focus();
	};
})();
