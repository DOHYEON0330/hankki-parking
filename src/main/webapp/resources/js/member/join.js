(function () {
    "use strict";

    var form = document.getElementById("signup-form");
    if (!form) return;

    var loginId = document.getElementById("loginId");
    var checkButton = document.getElementById("check-login-id");
    var help = document.getElementById("login-id-help");
    var checkedLoginId = "";
    var profileInput = document.getElementById("profileImage");
    var profileName = document.getElementById("profile-file-name");
    var profilePreview = document.getElementById("profile-preview");
    var previewUrl = null;

    function showIdMessage(message, type) {
        help.textContent = message;
        help.classList.remove("is-success", "is-error");
        if (type) help.classList.add(type);
    }

    loginId.addEventListener("input", function () {
        checkedLoginId = "";
        showIdMessage("가입한 뒤에는 아이디를 바꿀 수 없어요.", "");
    });

    checkButton.addEventListener("click", function () {
        var value = loginId.value.trim();
        if (!/^[A-Za-z0-9_]{4,20}$/.test(value)) {
            checkedLoginId = "";
            showIdMessage("영문, 숫자, 밑줄을 사용해 4~20자로 입력해 주세요.", "is-error");
            loginId.focus();
            return;
        }

        checkButton.disabled = true;
        showIdMessage("사용할 수 있는 아이디인지 확인하고 있어요.", "");
        fetch(form.dataset.checkUrl + "?loginId=" + encodeURIComponent(value), {
            headers: { "Accept": "application/json" },
            credentials: "same-origin"
        }).then(function (response) {
            if (!response.ok) throw new Error("중복 확인을 완료하지 못했습니다.");
            return response.json();
        }).then(function (result) {
            if (!result.valid) {
                checkedLoginId = "";
                showIdMessage("아이디 형식이 올바르지 않습니다.", "is-error");
            } else if (!result.available) {
                checkedLoginId = "";
                showIdMessage("이미 사용 중인 아이디입니다.", "is-error");
            } else {
                checkedLoginId = value;
                showIdMessage("사용할 수 있는 아이디입니다.", "is-success");
            }
        }).catch(function () {
            checkedLoginId = "";
            showIdMessage("중복 확인에 실패했습니다. 다시 시도해 주세요.", "is-error");
        }).finally(function () {
            checkButton.disabled = false;
        });
    });

    form.addEventListener("submit", function (event) {
        if (checkedLoginId !== loginId.value.trim()) {
            event.preventDefault();
            showIdMessage("가입 전에 아이디 중복 확인을 해주세요.", "is-error");
            checkButton.focus();
        }
    });

    profileInput.addEventListener("change", function () {
        var file = profileInput.files && profileInput.files[0];
        if (previewUrl) {
            URL.revokeObjectURL(previewUrl);
            previewUrl = null;
        }
        profilePreview.replaceChildren();
        if (!file) {
            profileName.textContent = "선택된 파일 없음";
            profilePreview.textContent = "+";
            return;
        }
        profileName.textContent = file.name;
        if (file.size > 2 * 1024 * 1024) {
            profileInput.value = "";
            profileName.textContent = "선택된 파일 없음";
            profilePreview.textContent = "+";
            window.alert("프로필 사진은 2MB 이하로 선택해 주세요.");
            return;
        }
        if (!["image/jpeg", "image/png"].includes(file.type)) {
            profileInput.value = "";
            profileName.textContent = "선택된 파일 없음";
            profilePreview.textContent = "+";
            window.alert("JPG 또는 PNG 파일만 선택할 수 있어요.");
            return;
        }
        var preview = document.createElement("img");
        preview.alt = "선택한 프로필 사진 미리보기";
        previewUrl = URL.createObjectURL(file);
        preview.src = previewUrl;
        profilePreview.appendChild(preview);
    });
}());
