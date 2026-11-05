// 로그인 계정 드롭다운 (inc/header.jsp)
(function () {
	var menu = document.getElementById('user-menu');
	var toggle = document.getElementById('user-menu-toggle');
	var panel = document.getElementById('user-menu-panel');
	if (!menu || !toggle || !panel) return;

	function setOpen(open, returnFocus) {
		panel.hidden = !open;
		menu.classList.toggle('open', open);
		toggle.setAttribute('aria-expanded', String(open));
		if (!open && returnFocus) toggle.focus();
	}

	toggle.addEventListener('click', function () { setOpen(panel.hidden, false); });
	document.addEventListener('click', function (event) {
		if (!menu.contains(event.target)) setOpen(false, false);
	});
	document.addEventListener('keydown', function (event) {
		if (event.key === 'Escape' && !panel.hidden) setOpen(false, true);
	});
	menu.addEventListener('focusout', function (event) {
		if (event.relatedTarget && !menu.contains(event.relatedTarget)) setOpen(false, false);
	});
	window.addEventListener('pageshow', function () { setOpen(false, false); });
})();
