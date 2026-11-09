/* ==========================================================
   한끼주차 - 커뮤니티 · 건의게시판 (화면 동작만)
   저장과 권한 확인은 서버에서 함
   ========================================================== */

// 답글 · 댓글 수정 입력창 열고 닫기
document.addEventListener('click', (e) => {
	const cancel = e.target.closest('[data-cancel]');
	if (cancel) return closeForm(cancel.closest('form'), true);

	const el = e.target.closest('[data-toggle]');
	if (!el) return;
	const form = document.getElementById(el.dataset.toggle);
	if (!form) return;
	const open = form.classList.contains('hide');
	document.querySelectorAll('.cmt-inline:not(.hide)').forEach(f => closeForm(f, false));	// 답글과 수정 입력창은 한 번에 하나만 연다
	if (!open) return;
	form.classList.remove('hide');
	el.setAttribute('aria-expanded', 'true');
	const ta = form.querySelector('textarea');
	if (ta) ta.focus();
});

// 닫을 때는 쓰던 내용을 비우고, 수정 입력창은 원래 글로 되돌린다
function closeForm(form, returnFocus) {
	form.reset();
	form.classList.add('hide');
	const btn = document.querySelector(`[data-toggle="${form.id}"]`);
	if (!btn) return;
	btn.setAttribute('aria-expanded', 'false');
	if (returnFocus) btn.focus();
}

document.addEventListener('keydown', (e) => {
	if (e.key !== 'Escape') return;
	const form = e.target.closest && e.target.closest('.cmt-inline');
	if (form) closeForm(form, true);
});

// 삭제처럼 되돌리기 어려운 요청은 한 번 더 묻기
document.addEventListener('submit', (e) => {
	const form = e.target;
	if (form.dataset.submitting === 'true') { e.preventDefault(); return; }
	if (!form.dataset.confirm || form.dataset.confirmed === 'true') {
		if (!e.defaultPrevented) form.dataset.submitting = 'true';
		return;
	}
	e.preventDefault();
	const submitter = e.submitter;
	askConfirm(form.dataset.confirm, () => {
		form.dataset.confirmed = 'true';
		form.requestSubmit(submitter || undefined);
	});
});

// 본문 글자 수 (게시글 본문 5,000자 이내, F-27-02)
const content = document.getElementById('content');
const counter = document.getElementById('contentCount');
if (content && counter) {
	const max = +content.getAttribute('maxlength') || 0;
	const update = () => {
		counter.textContent = content.value.length.toLocaleString() + (max ? ' / ' + max.toLocaleString() + '자' : '자');
	};
	content.addEventListener('input', update);
	update();
}

// 뒤로 가기로 입력 화면에 돌아오면 다시 저장할 수 있게 한다.
window.addEventListener('pageshow', () => {
	document.querySelectorAll('form').forEach(form => {
		delete form.dataset.submitting;
		delete form.dataset.confirmed;
	});
});
