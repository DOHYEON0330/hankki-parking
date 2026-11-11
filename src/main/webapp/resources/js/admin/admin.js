/* Progressive enhancement only. Data and authorization are handled by the server. */
(function () {
  'use strict';
  var account = document.getElementById('admin-account');
  var accountToggle = document.getElementById('admin-account-toggle');
  var accountPanel = document.getElementById('admin-account-panel');
  function setAccount(open, returnFocus) {
    if (!account || !accountToggle || !accountPanel) return;
    accountPanel.hidden = !open;
    accountToggle.setAttribute('aria-expanded', String(open));
    if (!open && returnFocus) accountToggle.focus();
  }
  if (account && accountToggle && accountPanel) {
    accountToggle.addEventListener('click', function () { setAccount(accountPanel.hidden, false); });
    document.addEventListener('click', function (event) {
      if (!account.contains(event.target)) setAccount(false, false);
    });
    document.addEventListener('keydown', function (event) {
      if (event.key === 'Escape' && !accountPanel.hidden) { event.preventDefault(); setAccount(false, true); }
    });
    account.addEventListener('focusout', function (event) {
      if (!account.contains(event.relatedTarget)) setAccount(false, false);
    });
    window.addEventListener('pageshow', function () { setAccount(false, false); });
    setAccount(false, false);
  }
  var sidebar = document.getElementById('service-admin-sidebar');
  var toggle = document.querySelector('[data-menu-toggle]');
  var backdrop = document.querySelector('[data-menu-close]');
  function setMenu(open, returnFocus) {
    if (!sidebar || !toggle || !backdrop) return;
    var isMobile = window.matchMedia('(max-width: 860px)').matches;
    open = Boolean(open && isMobile);
    sidebar.classList.toggle('is-open', open);
    toggle.setAttribute('aria-expanded', String(open));
    toggle.setAttribute('aria-label', open ? '관리자 메뉴 닫기' : '관리자 메뉴 열기');
    backdrop.hidden = !open;
    if (isMobile) sidebar.inert = !open;
    else sidebar.inert = false;
    document.body.classList.toggle('sa-menu-open', open);
    if (open) { var firstLink = sidebar.querySelector('a'); if (firstLink) firstLink.focus(); }
    else if (returnFocus) toggle.focus();
  }
  if (toggle) toggle.addEventListener('click', function () { setMenu(toggle.getAttribute('aria-expanded') !== 'true', false); });
  if (backdrop) backdrop.addEventListener('click', function () { setMenu(false, true); });
  document.addEventListener('keydown', function (event) {
    if (!sidebar || !sidebar.classList.contains('is-open')) return;
    if (event.key === 'Escape') { setMenu(false, true); return; }
    if (event.key !== 'Tab') return;
    var links = sidebar.querySelectorAll('a[href], button:not([disabled])');
    if (!links.length) return;
    var first = links[0], last = links[links.length - 1];
    if (event.shiftKey && document.activeElement === first) { event.preventDefault(); last.focus(); }
    else if (!event.shiftKey && document.activeElement === last) { event.preventDefault(); first.focus(); }
  });
  window.addEventListener('resize', function () { setMenu(false, false); });
  setMenu(false, false);

  // 확인이 필요한 저장: 브라우저 기본 확인창이 막힌 환경에서도 동작하도록 화면 안에 띄운다
  var confirmBox = null;
  function askConfirm(message, onOk) {
    var opener = document.activeElement;
    if (!confirmBox) {
      confirmBox = document.createElement('div');
      confirmBox.className = 'modal';
      confirmBox.setAttribute('role', 'alertdialog');
      confirmBox.setAttribute('aria-modal', 'true');
      confirmBox.innerHTML = '<div class="dialog"><div class="dialog-head"><h3>확인</h3></div>'
        + '<div class="dialog-body"><p data-confirm-message></p></div>'
        + '<div class="dialog-foot"><button type="button" class="btn" data-confirm-no>취소</button>'
        + '<button type="button" class="btn primary" data-confirm-yes>확인</button></div></div>';
      document.body.appendChild(confirmBox);
    }
    confirmBox.querySelector('[data-confirm-message]').textContent = message;
    var yes = confirmBox.querySelector('[data-confirm-yes]');
    var no = confirmBox.querySelector('[data-confirm-no]');
    function finish(ok) {
      confirmBox.classList.remove('open');
      yes.onclick = null; no.onclick = null; confirmBox.onclick = null; confirmBox.onkeydown = null;
      if (ok) { onOk(); } else if (opener && opener.focus) { opener.focus(); }
    }
    yes.onclick = function () { finish(true); };
    no.onclick = function () { finish(false); };
    confirmBox.onclick = function (event) { if (event.target === confirmBox) finish(false); };
    confirmBox.onkeydown = function (event) {
      if (event.key === 'Escape') { event.preventDefault(); finish(false); }
      if (event.key === 'Tab') { event.preventDefault(); (document.activeElement === yes ? no : yes).focus(); }
    };
    confirmBox.classList.add('open');
    yes.focus();
  }
  document.addEventListener('submit', function (event) {
    var form = event.target;
    var submitter = event.submitter;
    var message = (submitter && submitter.dataset.confirm) || form.dataset.confirm;
    if (!message || form.dataset.confirmed === 'true') return;
    event.preventDefault();
    event.stopImmediatePropagation();
    askConfirm(message, function () {
      form.dataset.confirmed = 'true';
      if (form.requestSubmit) { form.requestSubmit(submitter || undefined); } else { form.submit(); }
    });
  }, true);
  window.addEventListener('pageshow', function () {
    document.querySelectorAll('form[data-confirmed]').forEach(function (form) { delete form.dataset.confirmed; });
  });

  document.querySelectorAll('form[data-submit-lock]').forEach(function (form) {
    form.addEventListener('submit', function (event) {
      if (form.dataset.submitting === 'true') { event.preventDefault(); return; }
      form.dataset.submitting = 'true';
      form.setAttribute('aria-busy', 'true');
      form.querySelectorAll('button[type="submit"]').forEach(function (button) {
        if (!button.disabled) { button.dataset.submitLocked = 'true'; button.disabled = true; }
      });
    });
  });
  var modalOpener = null;
  function closeModal(modal) {
    modal.classList.remove('open'); modal.setAttribute('aria-hidden', 'true');
    if (modalOpener) modalOpener.focus();
  }
  document.querySelectorAll('[data-modal]').forEach(function (button) {
    button.addEventListener('click', function () {
      var modal = document.getElementById(button.dataset.modal);
      if (!modal) return;
      modalOpener = button; modal.classList.add('open'); modal.setAttribute('aria-hidden', 'false');
      var focus = modal.querySelector('textarea,button,input:not([type="hidden"])'); if (focus) focus.focus();
    });
  });
  document.querySelectorAll('.modal').forEach(function (modal) {
    modal.addEventListener('click', function (event) {
      if (event.target === modal || event.target.closest('[data-close]')) closeModal(modal);
    });
    modal.addEventListener('keydown', function (event) {
      if (event.key === 'Escape') { closeModal(modal); return; }
      if (event.key !== 'Tab') return;
      var fields = Array.from(modal.querySelectorAll('button:not(:disabled),textarea,input:not([type="hidden"]),a[href]'));
      var first = fields[0], last = fields[fields.length - 1];
      if (event.shiftKey && document.activeElement === first) { event.preventDefault(); last.focus(); }
      else if (!event.shiftKey && document.activeElement === last) { event.preventDefault(); first.focus(); }
    });
  });
  // 목록의 체크박스 일괄 처리: 선택이 있어야 버튼이 켜진다
  document.querySelectorAll('[data-batch-all]').forEach(function (all) {
    var form = document.getElementById(all.dataset.batchAll);
    if (!form) return;
    var items = Array.from(document.querySelectorAll('input[type="checkbox"][form="' + form.id + '"]:not(:disabled)'));
    var actions = form.querySelectorAll('[data-batch-action]');
    function sync() {
      var picked = items.filter(function (item) { return item.checked; }).length;
      all.checked = items.length > 0 && picked === items.length;
      all.indeterminate = picked > 0 && picked < items.length;
      actions.forEach(function (button) { button.disabled = picked === 0; });
    }
    all.addEventListener('change', function () {
      items.forEach(function (item) { item.checked = all.checked; });
      sync();
    });
    items.forEach(function (item) { item.addEventListener('change', sync); });
    window.addEventListener('pageshow', sync);
    sync();
  });

  // 목록 행을 고르면 아래에 열린 상세로 이동한다
  var selectedDetail = document.querySelector('[data-selected-detail]');
  if (selectedDetail && /[?&]selectedId=/.test(location.search)) selectedDetail.scrollIntoView({ block: 'start' });

  document.querySelectorAll('tr[data-row-url]').forEach(function (row) {
    row.addEventListener('click', function (event) {
      if (event.target.closest('a,button,input,select,textarea')) return;
      var destination = new URL(row.dataset.rowUrl, window.location.href);
      if (destination.origin === window.location.origin) window.location.assign(destination.href);
    });
  });
  window.addEventListener('pageshow', function () {
    document.querySelectorAll('form[data-submit-lock]').forEach(function (form) {
      delete form.dataset.submitting;
      form.removeAttribute('aria-busy');
      form.querySelectorAll('[data-submit-locked]').forEach(function (button) { button.disabled = false; delete button.dataset.submitLocked; });
    });
  });
}());
