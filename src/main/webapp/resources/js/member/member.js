/* ==========================================================
   한끼주차 - 로그인 · 회원가입 (화면에서 먼저 하는 입력 확인)
   서버도 같은 내용을 다시 확인해야 함 (기능명세서 2.2 입력 검증)
   ========================================================== */

const $ = (s) => document.querySelector(s);
const EMAIL = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const TEL = /^[0-9-]{9,13}$/;

/* ---------- 로그인 (F-02-02) ---------- */
if ($('#loginForm')) {
	$('#loginForm').addEventListener('submit', (e) => {
		if (!$('#id').value.trim() || !$('#pw').value) {
			e.preventDefault();
			$('#loginError').textContent = '아이디와 비밀번호를 입력해 주세요.';
		}
	});
}

/* ---------- 회원가입 (F-02-01) ---------- */
if ($('#joinForm')) {
	// 시연: 이미 쓰는 아이디. 실제 구현 시 Ajax로 서버에 물어봄
	const TAKEN = ['hong01', 'admin', 'left', 'block'];
	let checkedId = '';

	const setIdMsg = (text, cls) => {
		$('#idMsg').textContent = text;
		$('#idMsg').className = 'help ' + (cls || '');
	};

	$('#idCheck').addEventListener('click', () => {
		const id = $('#id').value.trim();
		if (!id) return setIdMsg('아이디를 입력해 주세요.', 'bad');
		if (TAKEN.indexOf(id) > -1) {
			checkedId = '';
			return setIdMsg('이미 쓰는 아이디예요.', 'bad');
		}
		checkedId = id;
		setIdMsg('쓸 수 있는 아이디예요.', 'ok');
	});

	// 확인한 뒤 아이디를 바꾸면 다시 확인
	$('#id').addEventListener('input', () => {
		if (checkedId && $('#id').value.trim() !== checkedId) {
			checkedId = '';
			setIdMsg('아이디가 바뀌었어요. 중복 확인을 다시 해 주세요.', '');
		}
	});

	// 프로필 사진 미리보기
	$('#photo').addEventListener('change', (e) => {
		const file = e.target.files[0];
		const box = $('#photoPreview');
		if (!file) {
			box.style.backgroundImage = '';
			box.textContent = '+';
			return;
		}
		const reader = new FileReader();
		reader.onload = () => {
			box.style.backgroundImage = 'url(' + reader.result + ')';
			box.textContent = '';
		};
		reader.readAsDataURL(file);
	});

	$('#joinForm').addEventListener('submit', (e) => {
		const need = [['id', '아이디'], ['pw', '비밀번호'], ['pw2', '비밀번호 확인'], ['nickname', '닉네임'], ['name', '이름'], ['email', '이메일'], ['tel', '전화번호']];
		let err = '';
		document.querySelectorAll('#joinForm input').forEach(i => i.classList.remove('bad'));

		const empty = need.filter(n => !$('#' + n[0]).value.trim());
		if (empty.length) {
			empty.forEach(n => $('#' + n[0]).classList.add('bad'));
			err = '입력하지 않은 항목이 있어요: ' + empty.map(n => n[1]).join(', ');
		} else if (checkedId !== $('#id').value.trim()) {
			err = '아이디 중복 확인을 해 주세요.';
		} else if ($('#pw').value !== $('#pw2').value) {
			$('#pw2').classList.add('bad');
			err = '비밀번호가 서로 달라요.';
		} else if (!EMAIL.test($('#email').value.trim())) {
			$('#email').classList.add('bad');
			err = '이메일 형식을 확인해 주세요.';
		} else if (!TEL.test($('#tel').value.trim())) {
			$('#tel').classList.add('bad');
			err = '전화번호 형식을 확인해 주세요.';
		}

		$('#joinError').textContent = err;
		if (err) e.preventDefault();
	});
}
