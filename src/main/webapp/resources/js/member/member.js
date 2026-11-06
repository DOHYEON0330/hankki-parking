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
	const LOGIN_ID = /^[a-z0-9_]{1,20}$/;
	// 중복 확인 주소는 폼의 가입 주소(/member/join)에서 만든다
	const CHECK_URL = $('#joinForm').getAttribute('action').replace(/\/join$/, '/check-id');
	// 서버와 같은 아이디 기준: 앞뒤 공백 제거, 소문자 변환
	const normalizeId = () => $('#id').value.trim().toLowerCase();
	let checkedId = '';

	const setIdMsg = (text, cls) => {
		$('#idMsg').textContent = text;
		$('#idMsg').className = 'help ' + (cls || '');
	};

	$('#idCheck').addEventListener('click', () => {
		const id = normalizeId();
		checkedId = '';
		if (!id) return setIdMsg('아이디를 입력해 주세요.', 'bad');
		if (!LOGIN_ID.test(id)) return setIdMsg('아이디는 영문 소문자, 숫자, 밑줄(_)로 20자까지 쓸 수 있어요.', 'bad');
		fetch(CHECK_URL + '?loginId=' + encodeURIComponent(id))
			.then(res => {
				if (!res.ok) throw new Error('HTTP ' + res.status);
				return res.json();
			})
			.then(data => {
				$('#id').value = data.loginId;
				if (data.available) checkedId = data.loginId;
				setIdMsg(data.message, data.available ? 'ok' : 'bad');
			})
			.catch(() => setIdMsg('중복 확인에 실패했어요. 잠시 후 다시 해 주세요.', 'bad'));
	});

	// 확인한 뒤 아이디를 바꾸면 다시 확인
	$('#id').addEventListener('input', () => {
		if (checkedId && normalizeId() !== checkedId) {
			checkedId = '';
			setIdMsg('아이디가 바뀌었어요. 중복 확인을 다시 해 주세요.', '');
		}
	});

	// 닉네임 칸에서 벗어나면 다른 회원이 쓰는지 알려 준다. 최종 확인은 저장할 때 서버가 한다
	$('#nickname').addEventListener('change', () => {
		const nickname = $('#nickname').value.trim();
		const msg = $('#nickMsg');
		msg.textContent = '';
		msg.className = 'help';
		if (!nickname) return;
		fetch($('#joinForm').getAttribute('action').replace(/\/join$/, '/check-nickname') + '?nickname=' + encodeURIComponent(nickname))
			.then(res => {
				if (!res.ok) throw new Error('HTTP ' + res.status);
				return res.json();
			})
			.then(data => {
				if ($('#nickname').value.trim() !== nickname) return;	// 그사이 또 고쳤으면 그리지 않는다
				msg.textContent = data.message;
				msg.className = 'help ' + (data.available ? 'ok' : 'bad');
			})
			.catch(() => {});	// 확인하지 못해도 저장할 때 서버가 다시 본다
	});

	// 프로필 사진 미리보기
	$('#photo').addEventListener('change', (e) => {
		const file = e.target.files[0];
		const box = $('#photoPreview');
		// 서버까지 보내지 않고 화면에서 먼저 막는다
		let err = '';
		if (file && file.type !== 'image/jpeg' && file.type !== 'image/png') err = '프로필 사진은 JPG 또는 PNG 파일만 등록할 수 있어요.';
		else if (file && file.size > 2 * 1024 * 1024) err = '프로필 사진은 2MB 이하로 선택해 주세요.';
		$('#joinError').textContent = err;
		if (err) e.target.value = '';
		if (!file || err) {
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
		} else if (checkedId !== normalizeId()) {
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
