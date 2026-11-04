/* ==========================================================
   한끼주차 - 커뮤니티 · 건의게시판 (화면 동작만)
   저장과 권한 확인은 서버에서 함
   ========================================================== */

// 답글 · 댓글 수정 입력창 열고 닫기
document.addEventListener('click', (e) => {
	const el = e.target.closest('[data-toggle]');
	if (!el) return;
	const form = document.getElementById(el.dataset.toggle);
	if (!form) return;
	form.classList.toggle('hide');
	const ta = form.querySelector('textarea');
	if (ta && !form.classList.contains('hide')) ta.focus();
});

// 삭제처럼 되돌리기 어려운 요청은 한 번 더 묻기
document.addEventListener('submit', (e) => {
	const form = e.target;
	if (form.dataset.confirm && !window.confirm(form.dataset.confirm)) {
		e.preventDefault();
	}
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
