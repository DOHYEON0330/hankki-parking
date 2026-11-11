function _typeof(o) { "@babel/helpers - typeof"; return _typeof = "function" == typeof Symbol && "symbol" == typeof Symbol.iterator ? function (o) { return typeof o; } : function (o) { return o && "function" == typeof Symbol && o.constructor === Symbol && o !== Symbol.prototype ? "symbol" : typeof o; }, _typeof(o); }
function ownKeys(e, r) { var t = Object.keys(e); if (Object.getOwnPropertySymbols) { var o = Object.getOwnPropertySymbols(e); r && (o = o.filter(function (r) { return Object.getOwnPropertyDescriptor(e, r).enumerable; })), t.push.apply(t, o); } return t; }
function _objectSpread(r) { for (var t = 1; t < arguments.length; t++) { var o = null != arguments[t] ? arguments[t] : {}; t % 2 ? ownKeys(Object(o), !0).forEach(function (t) { _defineProperty(r, t, o[t]); }) : Object.getOwnPropertyDescriptors ? Object.defineProperties(r, Object.getOwnPropertyDescriptors(o)) : ownKeys(Object(o)).forEach(function (e) { Object.defineProperty(r, e, Object.getOwnPropertyDescriptor(o, e)); }); } return r; }
function _defineProperty(r, t, o) { return (t = _toPropertyKey(t)) in r ? Object.defineProperty(r, t, { value: o, enumerable: !0, configurable: !0, writable: !0 }) : r[t] = o, r; }
function _toPropertyKey(r) { var o = _toPrimitive(r, "string"); return "symbol" == _typeof(o) ? o : o + ""; }
function _toPrimitive(t, e) { if ("object" != _typeof(t) || !t) return t; var r; if ("undefined" != typeof Symbol && void 0 !== (r = t[Symbol.toPrimitive])) { var i = r.call(t, e || "default"); if ("object" != _typeof(i)) return i; throw new TypeError("@@toPrimitive must return a primitive value."); } return ("string" === e ? String : Number)(t); }
function _regenerator() { /*! regenerator-runtime -- Copyright (c) 2014-present, Facebook, Inc. -- license (MIT): https://github.com/babel/babel/blob/main/packages/babel-helpers/LICENSE */ var r, e, o = "function" == typeof Symbol ? Symbol : {}, n = o.iterator || "@@iterator", a = o.toStringTag || "@@toStringTag"; function i(o, n, a, i) { var u = n && n.prototype instanceof Generator ? n : Generator, f = Object.create(u.prototype); return _regeneratorDefine2(f, "_invoke", function (t, o, n) { var a, i, u, f = 0, p = n || [], y = !1, G = { p: 0, n: 0, v: r, a: l, f: l.bind(r, 4), d: function d(t, e) { return a = t, i = 0, u = r, G.n = e, c; } }; function l(t, o) { for (i = t, u = o, e = 0; !y && f && !n && e < p.length; e++) { var n, a = p[e], l = G.p, F = a[2]; t > 3 ? (n = F === o) && (u = a[(i = a[4]) ? 5 : (i = 3, 3)], a[4] = a[5] = r) : a[0] <= l && ((n = t < 2 && l < a[1]) ? (i = 0, G.v = o, G.n = a[1]) : l < F && (n = t < 3 || a[0] > o || o > F) && (a[4] = t, a[5] = o, G.n = F, i = 0)); } if (n || t > 1) return c; throw y = !0, o; } return function (n, p, F) { if (f > 1) throw TypeError("Generator is already running"); for (y && 1 === p && l(p, F), i = p, u = F; (e = i < 2 ? r : u) || !y;) { a || (i ? i < 3 ? (i > 1 && (G.n = -1), l(i, u)) : G.n = u : G.v = u); try { if (f = 2, a) { if (i || (n = "next"), e = a[n]) { if (!(e = e.call(a, u))) throw TypeError("iterator result is not an object"); if (!e.done) return e; u = e.value, i < 2 && (i = 0); } else 1 === i && (e = a.return) && e.call(a), i < 2 && (u = TypeError("The iterator does not provide a '" + n + "' method"), i = 1); a = r; } else if ((e = (y = G.n < 0) ? u : t.call(o, G)) !== c) break; } catch (t) { a = r, i = 1, u = t; } finally { f = 1; } } return { value: e, done: y }; }; }(o, a, i), !0), f; } var c = {}; function Generator() {} function GeneratorFunction() {} function GeneratorFunctionPrototype() {} e = Object.getPrototypeOf; var u = [][n] ? e(e([][n]())) : (_regeneratorDefine2(e = {}, n, function () { return this; }), e), f = GeneratorFunctionPrototype.prototype = Generator.prototype = Object.create(u); function p(r) { return Object.setPrototypeOf ? Object.setPrototypeOf(r, GeneratorFunctionPrototype) : (r.__proto__ = GeneratorFunctionPrototype, _regeneratorDefine2(r, a, "GeneratorFunction")), r.prototype = Object.create(f), r; } return GeneratorFunction.prototype = GeneratorFunctionPrototype, _regeneratorDefine2(f, "constructor", GeneratorFunctionPrototype), _regeneratorDefine2(GeneratorFunctionPrototype, "constructor", GeneratorFunction), GeneratorFunction.displayName = "GeneratorFunction", _regeneratorDefine2(GeneratorFunctionPrototype, a, "GeneratorFunction"), _regeneratorDefine2(f), _regeneratorDefine2(f, a, "Generator"), _regeneratorDefine2(f, n, function () { return this; }), _regeneratorDefine2(f, "toString", function () { return "[object Generator]"; }), (_regenerator = function _regenerator() { return { w: i, m: p }; })(); }
function _regeneratorDefine2(e, r, n, t) { var i = Object.defineProperty; try { i({}, "", {}); } catch (e) { i = 0; } _regeneratorDefine2 = function _regeneratorDefine(e, r, n, t) { function o(r, n) { _regeneratorDefine2(e, r, function (e) { return this._invoke(r, n, e); }); } r ? i ? i(e, r, { value: n, enumerable: !t, configurable: !t, writable: !t }) : e[r] = n : (o("next", 0), o("throw", 1), o("return", 2)); }, _regeneratorDefine2(e, r, n, t); }
function _slicedToArray(e, i) { return _iterableToArrayLimit(e, i) || _unsupportedIterableToArray(e, i) || _nonIterableRest(); }
function _nonIterableRest() { throw new TypeError("Invalid attempt to destructure non-iterable instance.\nIn order to be iterable, non-array objects must have a [Symbol.iterator]() method."); }
function _iterableToArrayLimit(r, t) { var e = null == r ? null : "undefined" != typeof Symbol && r[Symbol.iterator] || r["@@iterator"]; if (Array.isArray(r) && (null == e || e === ("undefined" != typeof Symbol && [][Symbol.iterator]) || e === []["@@iterator"])) return r; if (null != e) { var l, n, i, a, u = [], o = !0, f = !1; try { if (i = (e = e.call(r)).next, 0 === t) { if (Object(e) !== e) return; o = !1; } else for (; !(o = (l = i.call(e)).done) && (u.push(l.value), u.length !== t); o = !0); } catch (r) { f = !0, n = r; } finally { try { if (!o && null != e.return && (a = e.return(), Object(a) !== a)) return; } finally { if (f) throw n; } } return u; } }
function _toConsumableArray(a) { return _arrayWithoutHoles(a) || _iterableToArray(a) || _unsupportedIterableToArray(a) || _nonIterableSpread(); }
function _nonIterableSpread() { throw new TypeError("Invalid attempt to spread non-iterable instance.\nIn order to be iterable, non-array objects must have a [Symbol.iterator]() method."); }
function _unsupportedIterableToArray(t, e) { if (t) { if ("string" == typeof t) return _arrayLikeToArray(t, e); var o = {}.toString.call(t).slice(8, -1); return "Object" === o && t.constructor && (o = t.constructor.name), "Map" === o || "Set" === o ? Array.from(t) : "Arguments" === o || /^(?:Ui|I)nt(?:8|16|32)(?:Clamped)?Array$/.test(o) ? _arrayLikeToArray(t, e) : void 0; } }
function _iterableToArray(r) { var e = "undefined" != typeof Symbol && r[Symbol.iterator] || r["@@iterator"]; if (Array.isArray(r) && (null == e || e === ("undefined" != typeof Symbol && [][Symbol.iterator]) || e === []["@@iterator"])) return r; if (null != e) { for (var t, o = [], a = e.call(r); !(t = a.next()).done;) o.push(t.value); return o; } }
function _arrayWithoutHoles(a) { if (Array.isArray(a)) return _arrayLikeToArray(a); }
function _arrayLikeToArray(r, a) { (null == a || a > r.length) && (a = r.length); for (var e = 0, n = Array(a); e < a; e++) n[e] = r[e]; return n; }
function asyncGeneratorStep(n, t, e, r, o, a, c) { try { var i = n[a](c), u = i.value; } catch (n) { return void e(n); } i.done ? t(u) : Promise.resolve(u).then(r, o); }
function _asyncToGenerator(n) { return function () { var t = this, e = arguments; return new Promise(function (r, o) { var a = n.apply(t, e); function _next(n) { asyncGeneratorStep(a, r, o, _next, _throw, "next", n); } function _throw(n) { asyncGeneratorStep(a, r, o, _next, _throw, "throw", n); } _next(void 0); }); }; }
/* ==========================================================
   한끼주차 - 사용자 메인 (시설, 그룹톡, 리뷰는 서버 값)
   순서도 기준: 맛집찾기 · 주차장찾기 · 상세 · 그룹톡(자유 채팅 · 현장 제보)
   ========================================================== */

// 맛집과 주차장은 지금 지도 영역이나 검색어에 맞는 것만 서버에서 읽어 채운다 (GET /map/facilities)
// extra 표시가 붙은 시설은 목록에 넣지 않고 상세, 그룹톡, 주변 장소를 잇기 위해 남겨 둔 것이다
var FOODS = [];
var PARKS = [];
var FOOD_FILTERS = [['open', '영업 중'], ['rate', '평점 4.5 이상'], ['group', '단체석'], ['room', '개별 룸'], ['baby', '유아용 의자'], ['stroller', '유모차'], ['pet', '반려동물']];
// now: 지금이 운영시간 안인지 (빈자리 여부와는 다름)
var PARK_FILTERS = [['free', '무료 주차'], ['large', '대형차'], ['now', '지금 운영 중']];
var state = {
  mode: 'food',
  filters: {},
  selected: null,
  secondarySelected: null,
  area: null,
  show: 'all',
  radius: 300,
  zoom: 1,
  tab: 0,
  secondaryTab: 0,
  chatFor: null,
  report: {},
  star: 0,
  more: {
    food: false,
    park: false
  }
};
var $ = function $(s) {
  return document.querySelector(s);
};
var won = function won(n) {
  return n == null ? '가격 정보 없음' : n.toLocaleString() + '원';
};
var km = function km(m) {
  return m >= 1000 ? (m / 1000).toFixed(1) + 'km' : m + 'm';
};
var esc = function esc(t) {
  return String(t).replace(/[<>&"]/g, function (c) {
    return {
      '<': '&lt;',
      '>': '&gt;',
      '&': '&amp;',
      '"': '&quot;'
    }[c];
  });
};

// 로그인 상태 (main.jsp body의 data 값). 화면 표시용이고, 실제 권한 확인은 서버에서 다시 함
var AUTH = {
  path: document.body.dataset.path || '',
  login: document.body.dataset.login === 'true',
  blocked: document.body.dataset.blocked === 'true',
  nick: document.body.dataset.nick || '',
  memberId: Number(document.body.dataset.memberId) || null
};
var canWrite = function canWrite() {
  return AUTH.login && !AUTH.blocked;
};
var placeIdPattern = /^[RP]-(\d+)$/;
function sharePlace(_x) {
  return _sharePlace.apply(this, arguments);
}
function _sharePlace() {
  _sharePlace = _asyncToGenerator(/*#__PURE__*/_regenerator().m(function _callee(id) {
    var url, _t;
    return _regenerator().w(function (_context) {
      while (1) switch (_context.p = _context.n) {
        case 0:
          if (placeIdPattern.test(id)) {
            _context.n = 1;
            break;
          }
          return _context.a(2);
        case 1:
          url = new URL(AUTH.path + '/map', location.origin);
          url.searchParams.set('place', id);
          url.searchParams.set('source', 'share');
          if (!(navigator.clipboard && typeof navigator.clipboard.writeText === 'function')) {
            _context.n = 5;
            break;
          }
          _context.p = 2;
          _context.n = 3;
          return navigator.clipboard.writeText(url.href);
        case 3:
          showNotice('시설 링크를 복사했어요.');
          return _context.a(2);
        case 4:
          _context.p = 4;
          _t = _context.v;
        case 5:
          window.prompt('시설 링크를 복사해 주세요.', url.href);
        case 6:
          return _context.a(2);
      }
    }, _callee, null, [[2, 4]]);
  }));
  return _sharePlace.apply(this, arguments);
}
var favoriteIds = new Set();
var isFavorite = function isFavorite(place) {
  return favoriteIds.has(String(place.facilityId));
};
function favoriteButton(place) {
  var compact = arguments.length > 1 && arguments[1] !== undefined ? arguments[1] : false;
  var active = isFavorite(place);
  return "<button type=\"button\" class=\"".concat(compact ? 'place-favorite' : 'btn line sm favorite-action', " ").concat(active ? 'on' : '', "\" data-favorite-toggle=\"").concat(place.facilityId, "\" aria-pressed=\"").concat(active, "\" aria-label=\"").concat(active ? '즐겨찾기 해제' : '즐겨찾기 저장', "\" title=\"").concat(active ? '즐겨찾기 해제' : '즐겨찾기 저장', "\">").concat(active ? '♥' : '♡', "</button>");
}
function loadFavoriteIds() {
  if (!AUTH.login) return;
  fetch("".concat(AUTH.path, "/member/favorites/api/ids")).then(function (res) {
    if (!res.ok) throw new Error('HTTP ' + res.status);
    return res.json();
  }).then(function (ids) {
    favoriteIds.clear();
    ids.forEach(function (id) {
      return favoriteIds.add(String(id));
    });
    renderAll();
  }).catch(function () {});
}
function toggleFavorite(facilityId, button) {
  if (!AUTH.login) {
    var place = byId(state.selected) || byId(state.secondarySelected) || all().find(function (item) {
      return String(item.facilityId) === String(facilityId);
    });
    return location.href = loginUrl(place ? "/map?place=".concat(place.id) : '/map');
  }
  if (AUTH.blocked) return showNotice('차단된 계정은 즐겨찾기를 변경할 수 없어요.');
  button.disabled = true;
  var removing = favoriteIds.has(String(facilityId));
  var request = removing ? fetch("".concat(AUTH.path, "/member/favorites/api/").concat(encodeURIComponent(facilityId)), {
    method: 'DELETE'
  }) : fetch("".concat(AUTH.path, "/member/favorites/api?facilityId=").concat(encodeURIComponent(facilityId)), {
    method: 'POST'
  });
  request.then(function (res) {
    return res.json().catch(function () {
      return {};
    }).then(function (data) {
      if (!res.ok) throw new Error(data.message || '즐겨찾기를 변경하지 못했어요.');
      return data;
    });
  }).then(function () {
    if (removing) favoriteIds.delete(String(facilityId));else favoriteIds.add(String(facilityId));
    renderAll();
    showNotice(removing ? '즐겨찾기를 해제했어요.' : '즐겨찾기에 저장했어요.');
  }).catch(function (err) {
    return showNotice(err.message);
  }).finally(function () {
    button.disabled = false;
  });
}
var loginUrl = function loginUrl(back) {
  return AUTH.path + '/auth/login?back=' + encodeURIComponent(back);
};
// 쓰기를 막을 때 보여 줄 안내 (비회원은 로그인 버튼). what은 조사까지 넣어 넘김 (예: '채팅을')
function lockHtml(what, back) {
  if (!AUTH.login) return "<span>\uB85C\uADF8\uC778\uD558\uBA74 ".concat(what, " \uC4F8 \uC218 \uC788\uC5B4\uC694.</span><a href=\"").concat(loginUrl(back), "\" class=\"btn primary sm\">\uB85C\uADF8\uC778</a>");
  return "<span>\uCC28\uB2E8\uB41C \uACC4\uC815\uC740 ".concat(what, " \uC4F8 \uC218 \uC5C6\uC5B4\uC694. \uC77D\uAE30\uB294 \uD560 \uC218 \uC788\uC5B4\uC694.</span>");
}

// 두 시설 사이 직선거리(m). 좌표가 없으면 반경 계산에서 빠진다
function gap(a, b) {
  if (a.lat == null || a.lng == null || b.lat == null || b.lng == null) return Infinity;
  var rad = function rad(d) {
    return d * Math.PI / 180;
  };
  var dLat = rad(b.lat - a.lat);
  var dLng = rad(b.lng - a.lng);
  var h = Math.pow(Math.sin(dLat / 2), 2) + Math.cos(rad(a.lat)) * Math.cos(rad(b.lat)) * Math.pow(Math.sin(dLng / 2), 2);
  return Math.round(6371000 * 2 * Math.asin(Math.sqrt(h)));
}
var all = function all() {
  return [].concat(_toConsumableArray(FOODS), _toConsumableArray(PARKS));
};
var byId = function byId(id) {
  return all().find(function (p) {
    return p.id === id;
  });
};
var isFood = function isFood(p) {
  return p.id.startsWith('R-');
};

/* ---------- 서버 값을 화면 값으로 바꾸기 ---------- */
var CROWD = {
  LOW: '여유',
  MEDIUM: '보통',
  HIGH: '혼잡'
};
var textOf = function textOf(v) {
  return v == null ? null : String(v);
}; // 원문은 유지하고 HTML에 넣는 곳에서만 이스케이프한다
var flag = function flag(v) {
  return v === 'Y' ? true : v === 'N' ? false : null;
}; // 값이 없으면 확인되지 않은 것으로 둔다 (F-10-01)

// 최근 20분 회원 제보 (F-20-01). 제보가 없으면 0으로 보이지 않게 null로 둔다
function reportOf(f) {
  if (!f.reportMemberCount) return null;
  return {
    level: CROWD[f.reportCrowdLevel] || null,
    members: f.reportMemberCount,
    wait: f.reportWaitMinutes,
    yes: f.reportSeatYes || 0,
    no: f.reportSeatNo || 0,
    last: f.reportLastTime
  };
}
function toPlace(f) {
  var open = flag(f.openNow); // 서버가 운영 상태와 오늘 운영시간으로 판단한 값. 모르면 null이다 (F-10-01)
  var base = {
    facilityId: f.facilityId,
    name: textOf(f.facilityName) || '이름 정보 없음',
    addr: textOf(f.address),
    tel: textOf(f.phone),
    hours: textOf(f.operationHours) || '정보 없음',
    lat: f.latitude,
    lng: f.longitude,
    report: reportOf(f)
  };
  if (f.facilityType === 'PARKING') {
    var mode = 'none';
    var expired = f.parkingStatusExpired || f.parkingExpiresAt != null && Date.now() >= f.parkingExpiresAt;
    if (expired) mode = 'expired';else if (f.parkingFreeSpaces != null) mode = 'count';else if (f.parkingSpaceAvailable === 'Y' || f.parkingSpaceAvailable === 'N') mode = 'yesno';
    var fee = textOf(f.feeText);
    return Object.assign(base, {
      id: 'P-' + f.facilityId,
      type: '주차장',
      floor: false,
      total: null,
      apiTotal: f.parkingBaseSpaces,
      mode: mode,
      free: expired ? null : f.parkingFreeSpaces,
      has: !expired && f.parkingSpaceAvailable === 'Y',
      updated: f.parkingUpdatedMinutes,
      updatedAt: f.parkingUpdatedAt,
      expiresAt: f.parkingExpiresAt,
      fee: fee || '정보 없음',
      attr: {
        free: flag(f.freeFlag),
        large: flag(f.largeCarFlag),
        now: open
      },
      crowd: !expired && CROWD[f.parkingCrowdLevel] ? {
        level: CROWD[f.parkingCrowdLevel],
        rate: f.parkingOccupiedRate
      } : null // 업체 현황으로 산정한 값. 회원 제보와 섞지 않는다 (F-11-01)
    });
  }
  var services = (f.restaurantServices || '').split(','); // 식당이 고른 서비스 이름
  var has = function has(name) {
    return services.includes(name);
  };
  return Object.assign(base, {
    id: 'R-' + f.facilityId,
    cat: textOf(f.foodType) || '식당',
    emoji: '🍽',
    rate: f.averageRating,
    review: f.reviewCount || 0,
    intro: textOf(f.introText),
    parkingNote: textOf(f.parkingText),
    // 업체가 내 식당 화면에서 저장한 값 (F-32-02)
    attr: {
      open: open,
      group: has('단체석'),
      room: has('개별 룸'),
      baby: has('유아용 의자'),
      stroller: has('유모차'),
      pet: has('반려동물')
    },
    menu: [],
    news: []
  });
}
var openText = function openText(p) {
  return p.attr.open === true ? '영업 중' : p.attr.open === false ? '영업 전' : '영업 정보 없음';
};

/* ---------- 주차 현황 표시 (F-24) ---------- */
// 분 단위 경과 시간을 읽기 쉬운 말로 바꾼다 (59분 전, 3시간 전, 6일 전)
function agoText(minutes) {
  var m = Math.max(0, Math.floor(Number(minutes) || 0));
  if (m < 60) return m + '분 전';
  if (m < 1440) return Math.floor(m / 60) + '시간 전';
  return Math.floor(m / 1440) + '일 전';
}

// 전체 면수: 도면이 있으면 도면 면수, 없으면 공공데이터 면수
var totalOf = function totalOf(p) {
  return p.floor ? p.total : p.apiTotal;
};
function availHtml(p) {
  if (p.mode === 'seat' || p.mode === 'count') {
    if (!totalOf(p)) return "<span class=\"avail\">\uBE48\uC790\uB9AC ".concat(p.free, "</span>");
    var pct = Math.round(p.free / totalOf(p) * 100);
    return "<span class=\"avail\">\uBE48\uC790\uB9AC ".concat(p.free, "<small> / ").concat(totalOf(p), "\uBA74 \xB7 ").concat(pct, "%</small></span>");
  }
  if (p.mode === 'yesno') return "<span class=\"avail\">".concat(p.has ? '빈자리 있음' : '빈자리 없음', "</span>");
  if (p.mode === 'expired') return "<span class=\"avail none\">\uCD5C\uC2E0 \uC8FC\uCC28 \uD604\uD669 \uC5C6\uC74C \xB7 ".concat(agoText(p.updated), " \uAC31\uC2E0</span>");
  return "<span class=\"avail none\">\uC8FC\uCC28 \uD604\uD669 \uC815\uBCF4 \uC5C6\uC74C</span>";
}
function pinText(p) {
  if (p.mode === 'seat' || p.mode === 'count') return totalOf(p) ? "".concat(p.free, "/").concat(totalOf(p)) : "".concat(p.free);
  if (p.mode === 'yesno') return p.has ? '있음' : '없음';
  return '-';
}
var hasLive = function hasLive(p) {
  return ['seat', 'count', 'yesno'].includes(p.mode);
};
function crowdBadge(level) {
  var cls = {
    '여유': 'success',
    '보통': 'warning',
    '혼잡': 'danger'
  }[level];
  return "<span class=\"badge ".concat(cls, "\">").concat(level, "</span>");
}

/* ---------- 목록 ---------- */
function renderFilters() {
  var list = state.mode === 'food' ? FOOD_FILTERS : PARK_FILTERS;
  $('#filterRow').innerHTML = list.map(function (_ref) {
    var _ref2 = _slicedToArray(_ref, 2),
      k = _ref2[0],
      label = _ref2[1];
    return "<button type=\"button\" class=\"".concat(state.filters[k] ? 'on' : '', "\" data-filter=\"").concat(k, "\">").concat(label, "</button>");
  }).join('');
  $('#filterRow').scrollLeft = 0;
  updateFilterNav();
}
var keyword = function keyword() {
  return $('#searchInput').value.trim();
};
function currentList() {
  var list = (state.mode === 'food' ? FOODS : PARKS).filter(function (p) {
    return !p.extra;
  });
  Object.keys(state.filters).filter(function (k) {
    return state.filters[k];
  }).forEach(function (k) {
    list = list.filter(function (p) {
      return k === 'rate' ? p.rate != null && p.rate >= 4.5 : p.attr[k] === true;
    });
  });
  // 이용자 위치는 쓰지 않음. 거리순은 시설을 고른 뒤 '주변 장소'에서만 (F-09-01)
  return list;
}

// 선택한 식당 반경 안 주차장 (F-06-02)
function nearParkIds() {
  var sel = byId(state.selected);
  if (!sel || !isFood(sel) || !state.near || state.near.baseId !== sel.id) return [];
  return state.near.ids;
}

// 화면 움직임: 내용이 바뀔 때만 한 번 (같은 내용을 다시 그릴 때는 움직이지 않음)
var motion = {
  listKey: '',
  detailId: null,
  pinId: null
};

// 읽지 못했거나 한 번에 보여 줄 수를 넘었을 때 목록 맨 위에 알린다
function listNote() {
  if (crowdFailed) return "<li class=\"list-note\">\uCD5C\uC2E0 \uC7A5\uC18C\uB97C \uBD88\uB7EC\uC624\uC9C0 \uBABB\uD588\uC5B4\uC694. ".concat(crowdReadAt, " \uAE30\uC900\uC774\uC5D0\uC694.</li>");
  if (!state.more[state.mode]) return '';
  return "<li class=\"list-note\">".concat(keyword() ? '검색 결과가 더 있어요. 검색어를 더 자세히 입력해 보세요.' : '이 지역에 장소가 더 있어요. 지도를 확대하면 더 보여요.', "</li>");
}
function renderList() {
  var list = currentList();
  var near = nearParkIds();
  $('#listScope').textContent = keyword() ? '검색 결과' : '지도 영역 안';
  $('#listCount').textContent = list.length;
  var note = listNote();
  if (!list.length) {
    motion.listKey = '';
    $('#placeList').innerHTML = "".concat(note, "<li class=\"empty\">\uC870\uAC74\uC5D0 \uB9DE\uB294 \uC7A5\uC18C\uAC00 \uC5C6\uC5B4\uC694.<br>\uD544\uD130\uB97C \uD574\uC81C\uD558\uAC70\uB098 \uC9C0\uB3C4\uB97C \uC62E\uACA8 \uBCF4\uC138\uC694.</li>");
    return;
  }
  var key = list.map(function (p) {
    return p.id;
  }).join(',');
  var enter = key !== motion.listKey;
  motion.listKey = key;
  $('#placeList').innerHTML = note + list.map(function (p, i) {
    var on = state.selected === p.id || state.secondarySelected === p.id ? 'on' : '';
    // 목록이 바뀌었을 때만 위에서부터 차례로 나타남 (10번째 이후는 같은 때)
    var animate = enter && i < 12;
    var cls = animate ? 'in' : '';
    var sty = animate ? " style=\"--i:".concat(i, "\"") : '';
    if (isFood(p)) {
      var _chips = FOOD_FILTERS.filter(function (_ref3) {
        var _ref4 = _slicedToArray(_ref3, 1),
          k = _ref4[0];
        return k !== 'rate' && k !== 'open' && p.attr[k];
      }).map(function (_ref5) {
        var _ref6 = _slicedToArray(_ref5, 2),
          l = _ref6[1];
        return "<span class=\"chip\">".concat(l, "</span>");
      }).join('');
      return "\n\t\t\t<li class=\"place ".concat(on, " ").concat(cls, "\"").concat(sty, " data-id=\"").concat(p.id, "\">\n\t\t\t\t<div class=\"thumb food\">").concat(p.emoji, "</div>\n\t\t\t\t<div class=\"body\">\n\t\t\t\t\t<div class=\"name\"><span>").concat(esc(p.name), "</span><span class=\"badge food\">").concat(esc(p.cat), "</span></div>\n\t\t\t\t\t<div class=\"line\">").concat(p.rate != null ? "<span class=\"star\">\u2605</span> ".concat(p.rate, " (").concat(p.review.toLocaleString(), ")") : '리뷰 없음', "</div>\n\t\t\t\t\t<div class=\"line\">").concat(openText(p)).concat(p.report && p.report.level ? " \xB7 \uD63C\uC7A1\uB3C4 ".concat(p.report.level, " (\uD68C\uC6D0 \uC81C\uBCF4)") : '', "</div>\n\t\t\t\t\t").concat(_chips ? "<div class=\"chips\">".concat(_chips, "</div>") : '', "\n\t\t\t\t</div>\n\t\t\t\t").concat(favoriteButton(p, true), "\n\t\t\t</li>");
    }
    var chips = PARK_FILTERS.filter(function (_ref7) {
      var _ref8 = _slicedToArray(_ref7, 1),
        k = _ref8[0];
      return k !== 'now' && p.attr[k];
    }).map(function (_ref9) {
      var _ref0 = _slicedToArray(_ref9, 2),
        l = _ref0[1];
      return "<span class=\"chip\">".concat(l, "</span>");
    }).join('');
    return "\n\t\t<li class=\"place ".concat(on, " ").concat(cls, "\"").concat(sty, " data-id=\"").concat(p.id, "\">\n\t\t\t<div class=\"thumb park\">P</div>\n\t\t\t<div class=\"body\">\n\t\t\t\t<div class=\"name\"><span>").concat(esc(p.name), "</span><span class=\"badge park\">").concat(p.type, "</span></div>\n\t\t\t\t<div class=\"line\">").concat(availHtml(p), "</div>\n\t\t\t\t<div class=\"line\">").concat(esc(p.hours)).concat(near.includes(p.id) ? ' · <span class="near-mark">식당 반경 안</span>' : '', "</div>\n\t\t\t\t").concat(p.report && p.report.level ? "<div class=\"line\">\uD63C\uC7A1\uB3C4 ".concat(p.report.level, " (\uD68C\uC6D0 \uC81C\uBCF4)</div>") : '', "\n\t\t\t\t").concat(chips ? "<div class=\"chips\">".concat(chips, "</div>") : '', "\n\t\t\t</div>\n\t\t\t").concat(favoriteButton(p, true), "\n\t\t</li>");
  }).join('');
}

/* ---------- 지도 ---------- */
// 카카오 지도를 읽지 못해도 목록과 상세는 쓸 수 있게 둔다
var kmap = window.kakao && kakao.maps ? new kakao.maps.Map($('#kakaoMap'), {
  center: new kakao.maps.LatLng(37.544, 127.056),
  level: 5
}) : null;
if (!kmap) $('#kakaoMap').innerHTML = '<p class="map-error">지도를 불러오지 못했어요.<br>카카오 지도 키와 등록한 도메인을 확인해 주세요.</p>';
var pins = new Map(); // 시설 id → 지도 위 마커
var radiusCircle = null;
var radiusCircleKey = '';
var latLngOf = function latLngOf(p) {
  return new kakao.maps.LatLng(p.lat, p.lng);
};

// 목록은 서버가 보낸 만큼(종류별 200곳) 보여 주고, 지도에는 겹치지 않게 앞쪽 몇 곳만 찍는다.
// 서버가 리뷰 · 서비스 · 제보가 있는 곳을 먼저 보내므로 앞쪽일수록 볼 만한 곳이다
var MAP_PIN_LIMIT = 40; // 종류별로 지도에 찍는 마커 수
// 로고(images/logo/logo-mark.svg)의 포크와 P 모양을 그대로 쓴다
var FORK_ICON = '<svg viewBox="5 5.5 11 21" width="9" height="17" aria-hidden="true"><path d="M7.5 7.5v4.2a3 3 0 0 0 6 0V7.5M10.5 7.5v5.6M10.5 14.7v9.8" fill="none" stroke="#fff" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"/></svg>';
var P_ICON = '<svg viewBox="15.5 5.5 12.5 21" width="10" height="17" aria-hidden="true"><path d="M17.5 24.5v-17h4.3a4.4 4.4 0 0 1 0 8.8h-4.3" fill="none" stroke="#fff" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round"/></svg>';

// 목록에 보이는 곳(필터 통과)을 먼저, 그다음 나머지에서 정해진 수만 고른다. 고른 시설과 그룹톡 시설은 늘 찍는다
function pinPick(list, visible) {
  var must = function must(p) {
    return p.id === state.selected || p.id === state.secondarySelected || p.id === state.chatFor;
  };
  // 고른 시설의 주변 장소를 가까운 순으로 먼저, 그다음 목록에 보이는 곳
  var nearIds = state.near && state.near.baseId === state.selected ? state.near.ids : [];
  var nearSet = new Set(nearIds);
  var byPlaceId = new Map(list.map(function (p) {
    return [p.id, p];
  }));
  var nearby = nearIds.map(function (id) {
    return byPlaceId.get(id);
  }).filter(Boolean);
  // 가까운 40곳만 자르면 넓은 반경으로 바꿔도 안쪽 마커만 남는다. 반경 전체에서 고르게 뽑는다.
  var nearbyPins = nearby.length > MAP_PIN_LIMIT ? Array.from({
    length: MAP_PIN_LIMIT
  }, function (_, i) {
    return nearby[Math.round(i * (nearby.length - 1) / (MAP_PIN_LIMIT - 1))];
  }) : nearby;
  var rest = list.filter(function (p) {
    return !nearSet.has(p.id);
  });
  var ordered = nearbyPins.concat(rest.filter(function (p) {
    return visible.has(p.id);
  }), rest.filter(function (p) {
    return !visible.has(p.id);
  }));
  var picked = ordered.filter(function (p) {
    return !must(p);
  }).slice(0, MAP_PIN_LIMIT);
  return picked.concat(list.filter(must));
}
function renderMap() {
  if (!kmap) return;
  var visible = currentList().map(function (p) {
    return p.id;
  });
  var visibleSet = new Set(visible);
  var near = nearParkIds();
  var selectedFacility = byId(state.selected);
  var nearbyFoodIds = selectedFacility && !isFood(selectedFacility) && state.near && state.near.baseId === selectedFacility.id ? new Set(state.near.ids) : new Set();
  // 상세 선택 중에는 기준 시설과 주변 반대 종류만 지도 마커 후보로 유지한다.
  var kept = function kept(p) {
    return !p.extra || !isFood(p) || p.id === state.selected || p.id === state.secondarySelected || p.id === state.chatFor || nearbyFoodIds.has(p.id);
  };
  var usable = function usable(list) {
    return list.filter(function (p) {
      return p.lat != null && p.lng != null && kept(p);
    });
  };
  var inRadius = function inRadius(list) {
    return selectedFacility && selectedFacility.lat != null && selectedFacility.lng != null ? list.filter(function (p) {
      return p.id === selectedFacility.id || gap(p, selectedFacility) <= state.radius;
    }) : list;
  };
  var placed = [];
  var foodPlaces = selectedFacility && isFood(selectedFacility) ? usable(FOODS).filter(function (p) {
    return p.id === selectedFacility.id;
  }) : usable(FOODS);
  var parkPlaces = selectedFacility && !isFood(selectedFacility) ? usable(PARKS).filter(function (p) {
    return p.id === selectedFacility.id;
  }) : usable(PARKS);
  if (state.show !== 'park') placed.push.apply(placed, _toConsumableArray(pinPick(inRadius(foodPlaces), visibleSet)));
  if (state.show !== 'food') placed.push.apply(placed, _toConsumableArray(pinPick(inRadius(parkPlaces), visibleSet)));
  // 새로 고른 마커만 한 번 튐
  var pop = state.selected !== motion.pinId;
  motion.pinId = state.selected;
  var placedIds = new Set(placed.map(function (p) {
    return p.id;
  }));
  pins.forEach(function (pin, id) {
    if (!placedIds.has(id)) {
      pin.overlay.setMap(null);
      pins.delete(id);
    }
  });
  placed.forEach(function (p) {
    var pin = pins.get(p.id);
    if (!pin) {
      var el = document.createElement('div');
      el.addEventListener('click', function (e) {
        e.stopPropagation();
        select(p.id);
      });
      var overlay = new kakao.maps.CustomOverlay({
        position: latLngOf(p),
        content: el,
        xAnchor: 0,
        yAnchor: 0,
        clickable: true,
        map: kmap
      });
      pin = {
        el: el,
        overlay: overlay
      };
      pins.set(p.id, pin);
    }
    var kind = isFood(p) ? 'food' : 'park';
    var selected = state.selected === p.id || state.secondarySelected === p.id;
    var dim = kind === state.mode && !visibleSet.has(p.id) && !selected ? 'dim' : '';
    var on = selected ? state.selected === p.id && pop ? 'on pop' : 'on' : '';
    var zIndex = selected ? 5 : 1;
    if (pin.zIndex !== zIndex) {
      pin.overlay.setZIndex(zIndex);
      pin.zIndex = zIndex;
    }
    // 아이콘 아래에 이름을 적는다. 혼잡도와 빈자리는 이름 뒤에 작게
    var className;
    var content;
    var title = '';
    if (kind === 'food') {
      className = "mk food ".concat(on, " ").concat(dim);
      content = "<div class=\"ic\">".concat(FORK_ICON, "</div><div class=\"nm\">").concat(esc(p.name)).concat(p.report && p.report.level ? "<em>".concat(p.report.level, "</em>") : '', "</div>");
      title = p.report && p.report.level ? "\uD68C\uC6D0 \uC81C\uBCF4 \uAE30\uC900 \uD63C\uC7A1\uB3C4 ".concat(p.report.level) : '';
    } else {
      className = "mk park ".concat(hasLive(p) ? '' : 'none', " ").concat(near.includes(p.id) ? 'near' : '', " ").concat(on, " ").concat(dim);
      content = "<div class=\"ic\">".concat(P_ICON, "</div><div class=\"nm\">").concat(esc(p.name)).concat(hasLive(p) ? "<em>".concat(pinText(p), "</em>") : '', "</div>");
    }
    if (pin.className !== className) {
      pin.el.className = className;
      pin.className = className;
    }
    if (pin.content !== content) {
      pin.el.innerHTML = content;
      pin.content = content;
    }
    if (pin.title !== title) {
      pin.el.title = title;
      pin.title = title;
    }
    var positionKey = "".concat(p.lat, ",").concat(p.lng);
    if (pin.positionKey !== positionKey) {
      pin.overlay.setPosition(latLngOf(p));
      pin.positionKey = positionKey;
    }
  });
  var circleKey = selectedFacility && selectedFacility.lat != null && selectedFacility.lng != null ? "".concat(selectedFacility.id, ":").concat(selectedFacility.lat, ":").concat(selectedFacility.lng, ":").concat(state.radius) : '';
  if (circleKey !== radiusCircleKey) {
    if (radiusCircle) {
      radiusCircle.setMap(null);
      radiusCircle = null;
    }
    radiusCircleKey = circleKey;
  }
  if (circleKey && !radiusCircle) {
    radiusCircle = new kakao.maps.Circle({
      center: latLngOf(selectedFacility),
      radius: state.radius,
      map: kmap,
      strokeWeight: 1.5,
      strokeColor: '#2f6fed',
      strokeOpacity: .5,
      strokeStyle: 'dashed',
      fillColor: '#2f6fed',
      fillOpacity: .07
    });
  }
}

// 상세 패널과 그룹톡이 열리고 닫히면 지도 크기가 바뀐다
var relayoutTimer = null;
function relayoutMap() {
  if (!kmap) return;
  clearTimeout(relayoutTimer);
  kmap.relayout();
  relayoutTimer = setTimeout(function () {
    kmap.relayout();
    relayoutTimer = null;
  }, 260);
}

// 검색 결과가 모두 보이게 지도를 맞춘다
function fitMap() {
  if (!kmap) return;
  var placed = all().filter(function (p) {
    return !p.extra && p.lat != null && p.lng != null;
  });
  if (!placed.length) return;
  kmap.relayout(); // 지도 크기를 먼저 맞춰야 확대 수준이 제대로 계산된다
  var bounds = new kakao.maps.LatLngBounds();
  placed.forEach(function (p) {
    return bounds.extend(latLngOf(p));
  });
  if (placed.length > 1) kmap.setBounds(bounds, 90, 60, 60, 60); // 위쪽 버튼에 마커가 가리지 않게 위 여백을 더 둔다
  else kmap.setCenter(latLngOf(placed[0]));
}

/* ---------- 상세 ---------- */
function tabs(names) {
  var panel = arguments.length > 1 && arguments[1] !== undefined ? arguments[1] : 'primary';
  var active = panel === 'secondary' ? state.secondaryTab : state.tab;
  return "<div class=\"d-tabs\">".concat(names.map(function (n, i) {
    return "<button type=\"button\" class=\"".concat(i === active ? 'on' : '', "\" data-panel=\"").concat(panel, "\" data-tab=\"").concat(i, "\">").concat(n, "</button>");
  }).join(''), "</div>");
}

/* ---------- 제보 혼잡도 (F-11-01, F-21-01) ---------- */
var crowdFailed = false; // 마지막으로 다시 읽기에 실패했는지
var crowdReadAt = ''; // 마지막으로 읽은 시각

// 다시 읽지 못했으면 마지막 값이 지금 값처럼 보이지 않게 시각과 함께 알린다
function crowdStale() {
  return crowdFailed ? "<p class=\"notice\">\uCD5C\uC2E0 \uC815\uBCF4\uB97C \uBD88\uB7EC\uC624\uC9C0 \uBABB\uD588\uC5B4\uC694. ".concat(crowdReadAt, " \uAE30\uC900\uC774\uC5D0\uC694.</p>") : '';
}

// 업체 현황으로 서버가 산정한 혼잡도. 점유율과 갱신 시각을 함께 보여 준다 (F-11-01)
function companyCrowdBox(p) {
  if (!p.crowd) return '';
  var rate = p.crowd.rate != null ? " <span class=\"sub\">\uC810\uC720\uC728 ".concat(Math.round(p.crowd.rate), "%</span>") : '';
  return "<div class=\"box\"><div class=\"head\"><span>\uC810\uC720\uC728 \uAE30\uBC18 \uD63C\uC7A1\uB3C4 \xB7 \uC5C5\uCCB4 \uD604\uD669\uC73C\uB85C \uC0B0\uC815</span><span>".concat(agoText(p.updated), " \uAC31\uC2E0</span></div>").concat(crowdBadge(p.crowd.level)).concat(rate, "</div>");
}
function reportBox(p) {
  var r = p.report;
  if (!r) return "<div class=\"box\"><div class=\"head\"><span>\uD68C\uC6D0 \uC81C\uBCF4 \uAE30\uC900</span></div><span class=\"sub\">\uC815\uBCF4 \uC5C6\uC74C \xB7 \uCD5C\uADFC 20\uBD84 \uC81C\uBCF4\uAC00 \uC5C6\uC5B4\uC694</span></div>".concat(crowdStale());
  var lines = [];
  if (r.wait != null) lines.push("\uB300\uAE30 \uC57D ".concat(r.wait, "\uBD84"));
  if (r.yes || r.no) lines.push("\uBE48\uC790\uB9AC \uC788\uC74C ".concat(r.yes, "\uBA85 \xB7 \uC5C6\uC74C ").concat(r.no, "\uBA85"));
  return "\n\t<div class=\"box\">\n\t\t<div class=\"head\"><span>\uD68C\uC6D0 \uC81C\uBCF4 \uAE30\uC900 \xB7 \uCD5C\uADFC 20\uBD84</span><span>".concat(r.members, "\uBA85</span></div>\n\t\t").concat(r.level ? crowdBadge(r.level) : '', "\n\t\t").concat(lines.map(function (l) {
    return "<div class=\"sub\" style=\"margin-top:4px;\">".concat(l, "</div>");
  }).join(''), "\n\t\t<div class=\"sub\" style=\"margin-top:4px;\">\uB9C8\uC9C0\uB9C9 \uC81C\uBCF4 ").concat(esc(r.last.slice(5)), "</div>\n\t</div>").concat(crowdStale());
}

/* ---------- 시설 읽기 ---------- */
var SEOUL_AREA = {
  swLat: 37.42,
  swLng: 126.76,
  neLat: 37.7,
  neLng: 127.18
}; // 카카오 지도를 읽지 못했을 때 쓰는 영역
var NEAR_LIST_LIMIT = 20; // 주변 탭에 보여 줄 수
var loadSeq = 0; // 늦게 온 이전 응답을 버리기 위한 번호
var mapRequestController = null; // 지도 이동이 빠를 때 지난 영역 조회를 취소해 요청이 쌓이지 않게 한다
var nearSeq = 0; // 늦게 온 이전 주변 장소를 버리기 위한 번호
var secondaryNearSeq = 0;
var lastQuery = ''; // 마지막으로 읽은 조건. 지도 크기만 다시 맞출 때 같은 조건을 또 읽지 않는다
var ignoreIdleUntil = 0; // 시설을 골라 지도가 옮겨 가는 동안에는 목록을 바꾸지 않는다
var idleTimer = null;
var searchTimer = null;
function boundsArea(bounds) {
  var sw = bounds.getSouthWest();
  var ne = bounds.getNorthEast();
  return {
    swLat: sw.getLat(),
    swLng: sw.getLng(),
    neLat: ne.getLat(),
    neLng: ne.getLng()
  };
}

// 검색어가 있으면 서울 전체에서 찾고, '이 지역에서 검색'을 누른 뒤에는 그 영역 안에서만 찾는다
function placesQuery() {
  var q = keyword();
  var params = new URLSearchParams();
  if (q) params.set('keyword', q);
  var area = q ? state.area && boundsArea(state.area) : kmap ? boundsArea(kmap.getBounds()) : SEOUL_AREA;
  if (area) Object.keys(area).forEach(function (k) {
    return params.set(k, area[k]);
  });
  Object.keys(state.filters).filter(function (k) {
    return state.filters[k];
  }).sort().forEach(function (k) {
    return params.append('filter', k);
  }); // 서버가 지역 안의 모든 시설에서 찾는다
  return params.toString();
}
function fetchPage(query, signal) {
  return fetch(AUTH.path + '/map/facilities?' + query, {
    signal: signal
  }).then(function (res) {
    if (!res.ok) throw new Error('HTTP ' + res.status);
    return res.json();
  });
}
function fetchPlace(facilityId) {
  // 없는 시설이면 null을 돌려준다
  return fetch("".concat(AUTH.path, "/map/facilities/").concat(facilityId)).then(function (res) {
    if (res.status === 404) return null;
    if (!res.ok) throw new Error('HTTP ' + res.status);
    return res.json();
  });
}
function recordFacilityView(p, viewPath) {
  if (!p || !p.facilityId) return;
  fetch("".concat(AUTH.path, "/map/facilities/").concat(p.facilityId, "/view?viewPath=").concat(encodeURIComponent(viewPath || 'MAP')), {
    method: 'POST'
  }).catch(function () {});
}
function setPlaces(places) {
  FOODS = places.filter(isFood);
  PARKS = places.filter(function (p) {
    return !isFood(p);
  });
}

// 새로 읽은 시설로 바꾸되, 열어 둔 상세와 그룹톡, 고른 시설의 주변 장소는 남긴다
function applyPlaces(page) {
  var fresh = page.facilities.map(toPlace);
  var ids = new Set(fresh.map(function (p) {
    return p.id;
  }));
  var sel = byId(state.selected);
  var nearIds = new Set([].concat(_toConsumableArray(state.near ? state.near.ids : []), _toConsumableArray(state.secondaryNear ? state.secondaryNear.ids : [])));
  var kept = all().filter(function (p) {
    return !ids.has(p.id) && (p.id === state.selected || p.id === state.secondarySelected || p.id === state.chatFor || nearIds.has(p.id));
  });
  kept.forEach(function (p) {
    p.extra = true;
  });
  setPlaces(fresh.concat(kept));
  state.more = {
    food: page.moreFoods,
    park: page.moreParks
  };
}
function loadPlaces() {
  // 읽은 값을 썼으면 true, 더 새 요청이 있어 버렸으면 false
  var seq = ++loadSeq;
  var query = placesQuery();
  lastQuery = query;
  if (mapRequestController) mapRequestController.abort();
  mapRequestController = new AbortController();
  return fetchPage(query, mapRequestController.signal).then(function (page) {
    if (seq !== loadSeq) return false;
    applyPlaces(page);
    return true;
  }).catch(function (err) {
    if (err.name === 'AbortError') return false;
    lastQuery = ''; // 실패한 조건은 다음에 다시 읽는다
    throw err;
  });
}

// 서버 갱신을 기다리는 동안에도 오래된 주차 현황은 숨긴다.
function expireParkingPlaces() {
  var changed = false;
  PARKS.forEach(function (p) {
    if (p.mode !== 'expired' && p.expiresAt != null && Date.now() >= p.expiresAt) {
      p.mode = 'expired';
      p.free = null;
      p.has = false;
      p.crowd = null;
      p.updated = Math.max(0, Math.floor((Date.now() - new Date(p.updatedAt).getTime()) / 60000));
      changed = true;
    }
  });
  if (changed) {
    renderList();
    renderMap();
    var selected = byId(state.selected);
    if (selected && !isFood(selected)) renderDetail();
  }
}

// 지금 영역 밖에 남겨 둔 시설의 제보 값도 다시 읽는다
function refreshKept() {
  var list = all().filter(function (p) {
    return p.extra && (p.id === state.selected || p.id === state.secondarySelected || p.id === state.chatFor);
  });
  return Promise.all(list.map(function (p) {
    return fetchPlace(p.facilityId).then(function (f) {
      if (!f) return;
      var fresh = toPlace(f);
      p.report = fresh.report;
      p.crowd = fresh.crowd;
      if (!isFood(p)) ['mode', 'free', 'has', 'updated', 'updatedAt', 'expiresAt'].forEach(function (key) {
        p[key] = fresh[key];
      });
    });
  }));
}

// 고른 시설의 주변 장소는 지도 영역과 상관없이 서버에서 가까운 순으로 읽는다 (F-06-02)
function loadNear(p) {
  var panel = arguments.length > 1 && arguments[1] !== undefined ? arguments[1] : 'primary';
  var secondary = panel === 'secondary';
  if (secondary) state.secondaryNear = null;else state.near = null;
  if (p.lat == null) return;
  var query = new URLSearchParams({
    lat: p.lat,
    lng: p.lng,
    radius: state.radius,
    kind: isFood(p) ? 'park' : 'food'
  });
  var seq = secondary ? ++secondaryNearSeq : ++nearSeq;
  var current = function current() {
    return secondary ? state.secondarySelected === p.id : state.selected === p.id;
  };
  fetch("".concat(AUTH.path, "/map/facilities/near?").concat(query)).then(function (res) {
    if (!res.ok) throw new Error('HTTP ' + res.status);
    return res.json();
  }).then(function (page) {
    if (seq !== (secondary ? secondaryNearSeq : nearSeq) || !current()) return;
    var places = page.facilities.map(toPlace);
    var ids = new Set(all().map(function (x) {
      return x.id;
    }));
    var added = places.filter(function (x) {
      return !ids.has(x.id);
    });
    added.forEach(function (x) {
      x.extra = true;
    });
    setPlaces(all().concat(added));
    var summary = {
      baseId: p.id,
      ids: places.map(function (x) {
        return x.id;
      }),
      total: page.total
    };
    if (secondary) state.secondaryNear = summary;else state.near = summary;
    renderPlaces();
    var btn = secondary ? $('#secondaryNearBtn') : $('#nearBtn');
    if (btn) btn.textContent = "\uC8FC\uBCC0 ".concat(isFood(p) ? '주차장' : '식당', " ").concat(page.total.toLocaleString(), "\uACF3");
  }).catch(function () {
    if (seq === (secondary ? secondaryNearSeq : nearSeq) && current()) secondary ? renderSecondaryDetail() : renderDetail();
  });
}

// 새 제보가 없어도 다시 읽어 20분이 지난 제보가 빠지게 한다
function reloadPlaces() {
  return loadPlaces().then(function (applied) {
    return refreshKept().then(function () {
      return applied;
    });
  }).then(function (applied) {
    crowdFailed = false;
    crowdReadAt = nowTime();
    return applied;
  }).catch(function () {
    crowdFailed = true;
    return false;
  }).then(function (applied) {
    renderPlaces();
    return applied;
  });
}
function renderPlaces() {
  renderList();
  renderMap();
  var p = byId(state.selected);
  if (p && (isFood(p) ? [0, 5] : [2, 3]).includes(state.tab)) renderDetail(); // 새 값이 보이는 탭만 다시 그린다
  if (state.secondarySelected) renderSecondaryDetail();
}
function renderDetail() {
  closeRouteMenus();
  closeParkingDrawingZoom();
  var p = byId(state.selected);
  var close = "<button type=\"button\" class=\"d-close\" id=\"detailClose\" title=\"\uB2EB\uAE30\">\xD7</button>";
  // 다른 시설을 골랐을 때만 패널 전체가 들어옴. 탭을 바꿀 때는 내용만 바뀜
  var enter = !!p && p.id !== motion.detailId;
  motion.detailId = p ? p.id : null;
  $('#detail').classList.toggle('enter', enter);
  if (!p) return $('#detail').innerHTML = '';
  $('#detail').innerHTML = close + (isFood(p) ? foodDetail(p) : parkDetail(p));
  if (isFood(p) && state.tab === 1) fetchReviews(p);
  if (isFood(p) && (state.tab === 2 || state.tab === 3 || state.tab === 4) && !p.extrasLoaded) fetchRestaurantExtras(p);
  if (!isFood(p) && state.tab === 1) loadParkingDrawing(p, 'primary');
}
function renderSecondaryDetail() {
  closeRouteMenus();
  closeParkingDrawingZoom();
  var p = byId(state.secondarySelected);
  var pane = $('#detailSecondary');
  var primary = byId(state.selected);
  if (!p || !primary || isFood(p) === isFood(primary)) {
    pane.innerHTML = '';
    return;
  }
  pane.innerHTML = "<button type=\"button\" class=\"d-close\" id=\"secondaryDetailClose\" title=\"\uB2EB\uAE30\">\xD7</button>" + (isFood(p) ? foodDetail(p, 'secondary') : parkDetail(p, 'secondary'));
  if (isFood(p) && state.secondaryTab === 1) fetchReviews(p, 'secondary');
  if (isFood(p) && (state.secondaryTab === 2 || state.secondaryTab === 3 || state.secondaryTab === 4) && !p.extrasLoaded) fetchRestaurantExtras(p);
  if (!isFood(p) && state.secondaryTab === 1) loadParkingDrawing(p, 'secondary');
}

/* ---------- 업체가 등록한 메뉴와 소식 (F-26-01, F-26-02) ---------- */
function fetchRestaurantExtras(f) {
  if (f.extrasLoading) return;
  f.extrasLoading = true;
  fetch("".concat(AUTH.path, "/map/facilities/").concat(f.facilityId, "/restaurant")).then(function (res) {
    if (!res.ok) throw new Error('HTTP ' + res.status);
    return res.json();
  }).then(function (data) {
    f.menu = (data.menus || []).map(function (m) {
      return [m.name, m.price, m.description, m.photo];
    });
    f.news = (data.news || []).map(function (n) {
      return [n.title, n.date, n.content];
    });
    f.photos = (data.photos || []).map(function (p) {
      return [p.url, p.caption];
    }); // 대표 사진 · 메뉴 사진 (F-26-03)
    f.extrasFailed = false;
  }).catch(function () {
    f.menu = [];
    f.news = [];
    f.photos = [];
    f.extrasFailed = true;
  }) // 등록된 내용이 없는 것과 구분해 안내한다
  .finally(function () {
    f.extrasLoading = false;
    f.extrasLoaded = true;
    if (state.selected === f.id && (state.tab === 2 || state.tab === 3 || state.tab === 4)) renderDetail(); // 그사이 다른 식당이나 탭으로 옮겼으면 그리지 않는다
    if (state.secondarySelected === f.id && (state.secondaryTab === 2 || state.secondaryTab === 3 || state.secondaryTab === 4)) renderSecondaryDetail();
  });
}

/* ---------- 리뷰 (F-25-01) ---------- */
function reviewHtml(r) {
  var allowActions = arguments.length > 1 && arguments[1] !== undefined ? arguments[1] : true;
  var date = r.updatedAt ? "".concat(r.createdAt, " \uC791\uC131 \xB7 ").concat(r.updatedAt, " \uC218\uC815") : r.createdAt;
  return "\n\t<div class=\"review\">\n\t\t<div class=\"who\"><b>".concat(esc(r.nickname), "</b>").concat(r.authorBlockedFlag === 'Y' ? ' <span class="badge danger author-blocked">차단된 회원</span>' : '', "<span>").concat(date, "</span></div>\n\t\t<div class=\"star\">").concat('★'.repeat(r.score)).concat('☆'.repeat(5 - r.score), "</div>\n\t\t<p>").concat(esc(r.content), "</p>\n\t\t").concat(r.photoPath ? "<img class=\"review-photo\" src=\"".concat(AUTH.path).concat(esc(r.photoPath), "\" alt=\"\uB9AC\uBDF0 \uC0AC\uC9C4\">") : '', "\n\t\t").concat(allowActions && r.mine && canWrite() ? "<div class=\"review-actions\"><button type=\"button\" class=\"btn line sm\" data-review-edit=\"".concat(r.reviewId, "\">\uC218\uC815</button><button type=\"button\" class=\"btn line sm\" data-review-del=\"").concat(r.reviewId, "\">\uC0AD\uC81C</button></div>") : '', "\n\t</div>");
}

// 카카오 지도 길찾기 링크. 시설을 두 개 선택한 경우 반대편 시설을 출발지로 쓰고,
// 하나만 선택한 경우 브라우저 위치를 출발지로 사용한다.
var routeOrigins = new Map();
function closeRouteMenus() {
  document.querySelectorAll('.route-menu').forEach(function (menu) {
    menu.hidden = true;
    menu.removeAttribute('style');
    if (menu._routePlaceholder && menu._routePlaceholder.parentNode) {
      menu._routePlaceholder.parentNode.insertBefore(menu, menu._routePlaceholder);
      menu._routePlaceholder.remove();
      menu._routePlaceholder = null;
    }
  });
  document.querySelectorAll('[data-route-open]').forEach(function (button) {
    return button.setAttribute('aria-expanded', 'false');
  });
}
function showRouteMenu(button, menu) {
  var placeholder = document.createComment('route-menu');
  menu.parentNode.insertBefore(placeholder, menu);
  menu._routePlaceholder = placeholder;
  document.body.appendChild(menu); // 상세 패널의 overflow에 잘리지 않도록 body 레이어로 띄운다.
  menu.hidden = false;
  var rect = button.getBoundingClientRect();
  var width = Math.min(280, window.innerWidth - 24);
  var left = Math.max(12, Math.min(rect.left, window.innerWidth - width - 12));
  var menuHeight = menu.offsetHeight;
  var below = rect.bottom + 6;
  var top = below + menuHeight <= window.innerHeight - 12 ? below : Math.max(12, rect.top - menuHeight - 6);
  menu.style.left = "".concat(left, "px");
  menu.style.top = "".concat(top, "px");
  menu.style.width = "".concat(width, "px");
}
function routeAction(p) {
  if (p.lat == null || p.lng == null) return '';
  var otherId = state.selected === p.id ? state.secondarySelected : state.selected;
  var otherPlace = otherId && otherId !== p.id ? byId(otherId) : null;
  var modes = [['car', '자동차'], ['traffic', '대중교통'], ['walk', '도보'], ['bicycle', '자전거']];
  return "<div class=\"route-action\">\n\t\t<button type=\"button\" class=\"btn line sm\" data-route-open=\"".concat(p.id, "\" aria-expanded=\"false\">\uAE38\uCC3E\uAE30</button>\n\t\t<div class=\"route-menu\" data-route-menu=\"").concat(p.id, "\" hidden role=\"group\" aria-label=\"\uC774\uB3D9\uC218\uB2E8 \uC120\uD0DD\">\n\t\t\t<div class=\"route-endpoints\">\n\t\t\t\t<div><small>\uCD9C\uBC1C</small><b data-route-origin-label=\"").concat(p.id, "\">").concat(otherPlace ? esc(otherPlace.name) : '내 현재 위치 확인 전', "</b><span>").concat(otherPlace ? esc(otherPlace.addr || '주소 정보 없음') : '메뉴를 열면 위치를 확인해요', "</span></div>\n\t\t\t\t<i aria-hidden=\"true\">\u2192</i>\n\t\t\t\t<div><small>\uB3C4\uCC29</small><b>").concat(esc(p.name), "</b><span>").concat(esc(p.addr || '주소 정보 없음'), "</span></div>\n\t\t\t</div>\n\t\t\t").concat(modes.map(function (_ref1) {
    var _ref10 = _slicedToArray(_ref1, 2),
      mode = _ref10[0],
      label = _ref10[1];
    return "<button type=\"button\" data-route-mode=\"".concat(mode, "\" data-route-target=\"").concat(p.id, "\">").concat(label, "</button>");
  }).join(''), "\n\t\t</div>\n\t</div>");
}
function prepareRouteOrigin(destinationId, menu) {
  var label = menu && menu.querySelector("[data-route-origin-label=\"".concat(destinationId, "\"]"));
  var otherId = state.selected === destinationId ? state.secondarySelected : state.selected;
  var otherPlace = otherId && otherId !== destinationId ? byId(otherId) : null;
  if (otherPlace && otherPlace.lat != null && otherPlace.lng != null) {
    routeOrigins.set(destinationId, {
      name: otherPlace.name,
      lat: otherPlace.lat,
      lng: otherPlace.lng
    });
    return;
  }
  routeOrigins.delete(destinationId);
  if (label) label.textContent = '현재 위치 확인 중…';
  var detail = label && label.nextElementSibling;
  if (detail) detail.textContent = '브라우저 위치 권한을 확인해 주세요';
  if (!navigator.geolocation) {
    if (label) label.textContent = '현재 위치를 확인할 수 없음';
    return;
  }
  navigator.geolocation.getCurrentPosition(function (position) {
    var origin = {
      name: '내 현재 위치',
      lat: position.coords.latitude,
      lng: position.coords.longitude
    };
    routeOrigins.set(destinationId, origin);
    if (label && label.isConnected) label.textContent = "\uB0B4 \uC704\uCE58 (".concat(origin.lat.toFixed(5), ", ").concat(origin.lng.toFixed(5), ")");
    if (detail && detail.isConnected) detail.textContent = '현재 위치 좌표';
  }, function () {
    routeOrigins.delete(destinationId);
    if (label && label.isConnected) label.textContent = '현재 위치 확인 실패';
    if (detail && detail.isConnected) detail.textContent = '위치 권한을 허용하거나 다른 시설을 선택해 주세요';
  }, {
    enableHighAccuracy: true,
    timeout: 10000,
    maximumAge: 60000
  });
}
function kakaoRouteUrl(origin, destination, mode) {
  var plain = function plain(value) {
    var node = document.createElement('textarea');
    node.innerHTML = String(value || '');
    return node.value;
  };
  var point = function point(place) {
    return "".concat(encodeURIComponent(plain(place.name)), ",").concat(place.lat, ",").concat(place.lng);
  };
  return "https://map.kakao.com/link/by/".concat(mode, "/").concat(point(origin), "/").concat(point(destination));
}
function openDirections(destinationId, mode) {
  closeRouteMenus();
  var destination = byId(destinationId);
  if (!destination || destination.lat == null || destination.lng == null) return showNotice('시설 위치 정보가 없어 길찾기를 할 수 없어요.');
  var otherId = state.selected === destinationId ? state.secondarySelected : state.selected;
  var originPlace = otherId && otherId !== destinationId ? byId(otherId) : null;
  if (originPlace && originPlace.lat != null && originPlace.lng != null) {
    var _tab = window.open(kakaoRouteUrl(originPlace, destination, mode), '_blank');
    if (!_tab) showNotice('새 탭이 차단됐어요. 주소창의 팝업 차단을 해제해 주세요.');else _tab.opener = null;
    return;
  }
  var origin = routeOrigins.get(destinationId);
  if (!origin) return showNotice('현재 위치를 확인하지 못했어요. 브라우저 위치 권한을 허용하거나 다른 시설을 출발지로 선택해 주세요.');
  var tab = window.open(kakaoRouteUrl(origin, destination, mode), '_blank');
  if (!tab) showNotice('새 탭이 차단됐어요. 주소창의 팝업 차단을 해제해 주세요.');else tab.opener = null;
}
function fetchReviews(f) {
  var panel = arguments.length > 1 && arguments[1] !== undefined ? arguments[1] : 'primary';
  var secondary = panel === 'secondary';
  var target = secondary ? '#secondaryReviewList' : '#reviewList';
  var same = function same() {
    return (secondary ? state.secondarySelected === f.id && state.secondaryTab === 1 : state.selected === f.id && state.tab === 1) && $(target);
  }; // 그사이 다른 식당이나 탭으로 옮겼으면 그리지 않는다
  fetch("".concat(AUTH.path, "/review/api/facilities/").concat(f.facilityId)).then(function (res) {
    if (!res.ok) throw new Error('HTTP ' + res.status);
    return res.json();
  }).then(function (list) {
    if (!same()) return;
    if (!secondary) state.reviews = list; // 기본 상세의 수정 창만 현재 값을 참조한다
    $(target).innerHTML = list.length ? list.map(function (r) {
      return reviewHtml(r, !secondary);
    }).join('') : '<div class="empty">리뷰 없음</div>';
  }).catch(function () {
    if (same()) $(target).innerHTML = '<div class="empty">리뷰를 불러오지 못했어요. 잠시 후 다시 시도해 주세요.</div>';
  });
}

// 화면 안 안내와 확인창(common/notice.js)이 있으면 그것을 쓰고, 없으면 브라우저 기본 창을 쓴다
var reviewNotice = function reviewNotice(message) {
  return (window.showNotice || alert)(message);
};
var reviewConfirm = function reviewConfirm(message, onOk) {
  return window.askConfirm ? window.askConfirm(message, onOk) : confirm(message) && onOk();
};
function openReviewEdit(id) {
  // 본인 리뷰 수정 창을 지금 값으로 연다 (F-25-03)
  var r = (state.reviews || []).find(function (x) {
    return String(x.reviewId) === id;
  });
  if (!r) return;
  state.editReview = r.reviewId;
  state.star = r.score;
  renderStars();
  $('#reviewEditForm').reset();
  $('#editContent').value = r.content;
  $('#editPhotoRemoveRow').classList.toggle('hide', !r.photoPath); // 사진이 있는 리뷰만 지울 수 있다
  $('#reviewEditModal').classList.add('open');
}
function sendReviewChange(url, data) {
  // 수정과 삭제의 공통 전송. 별점과 리뷰 수, 목록을 저장된 값으로 다시 그린다
  var f = byId(state.selected);
  return fetch(AUTH.path + url, {
    method: 'POST',
    body: data
  }).then(function (res) {
    return res.json().catch(function () {
      return {};
    }).then(function (d) {
      if (!res.ok) throw new Error(d.message || '');
      return d;
    });
  }).then(function (summary) {
    if (f) {
      f.rate = summary.averageRating;
      f.review = summary.reviewCount;
    }
    $('#reviewEditModal').classList.remove('open');
    renderAll();
  }).catch(function (err) {
    return reviewNotice(err.message || '리뷰를 저장하지 못했어요. 잠시 후 다시 시도해 주세요.');
  });
}
function deleteMyReview(id) {
  // 본인 리뷰 삭제 (F-25-04)
  reviewConfirm('리뷰를 삭제할까요? 삭제해도 같은 식당에는 마지막 리뷰로부터 30일이 지나야 새 리뷰를 쓸 수 있어요.', function () {
    return sendReviewChange("/review/api/reviews/".concat(id, "/delete"));
  });
}
$('#reviewEditForm').addEventListener('submit', function (e) {
  e.preventDefault();
  var content = $('#editContent').value.trim();
  var photo = $('#editPhoto').files[0];
  if (!content) return reviewNotice('리뷰 내용을 입력해 주세요.');
  if (photo && photo.type !== 'image/jpeg' && photo.type !== 'image/png') return reviewNotice('리뷰 사진은 JPG 또는 PNG 파일만 등록할 수 있어요.');
  if (photo && photo.size > 2 * 1024 * 1024) return reviewNotice('리뷰 사진은 2MB 이하로 선택해 주세요.');
  var data = new FormData();
  data.append('score', state.star);
  data.append('content', content);
  if (photo) data.append('photo', photo);
  if ($('#editPhotoRemove').checked) data.append('removePhoto', 'true');
  var submit = $('#reviewEditForm button[type=submit]');
  submit.disabled = true; // 두 번 눌러도 한 번만 보낸다
  sendReviewChange("/review/api/reviews/".concat(state.editReview), data).finally(function () {
    submit.disabled = false;
  });
});
function foodDetail(f) {
  var panel = arguments.length > 1 && arguments[1] !== undefined ? arguments[1] : 'primary';
  var secondary = panel === 'secondary';
  var tab = secondary ? state.secondaryTab : state.tab;
  var names = ['기본정보', "\uB9AC\uBDF0 ".concat(f.review ? f.review.toLocaleString() : '').trim(), '메뉴', '사진', '소식', '주변 주차장'];
  var body = '';
  if (tab === 0) {
    body = "\n\t\t<div class=\"sec-title\">\uD63C\uC7A1\uB3C4 <span class=\"sub\">\uCD5C\uADFC 20\uBD84 \uD68C\uC6D0 \uC81C\uBCF4</span></div>\n\t\t".concat(reportBox(f), "\n\t\t<div class=\"sec-title\">\uAE30\uBCF8\uC815\uBCF4</div>\n\t\t<table class=\"info-tbl\">\n\t\t\t<tr><th>\uC8FC\uC18C</th><td>").concat(esc(f.addr || '정보 없음'), "</td></tr>\n\t\t\t<tr><th>\uC601\uC5C5\uC2DC\uAC04</th><td>").concat(esc(f.hours), "</td></tr>\n\t\t\t<tr><th>\uC804\uD654</th><td>").concat(esc(f.tel || '정보 없음'), "</td></tr>\n\t\t\t<tr><th>\uBD84\uB958</th><td>").concat(esc(f.cat), "</td></tr>\n\t\t\t").concat(f.intro ? "<tr><th>\uC18C\uAC1C</th><td style=\"white-space:pre-line;\">".concat(esc(f.intro), "</td></tr>") : '', "\n\t\t\t").concat(f.parkingNote ? "<tr><th>\uC8FC\uCC28 \uC548\uB0B4</th><td style=\"white-space:pre-line;\">".concat(esc(f.parkingNote), "</td></tr>") : '', "\n\t\t</table>");
  }
  if (tab === 1) {
    // 리뷰 작성은 회원만. 본인 리뷰 수정 · 삭제는 마이페이지 > 내 활동에서 함
    body = secondary ? '<div id="secondaryReviewList"><div class="empty">리뷰를 불러오는 중이에요.</div></div>' : (canWrite() ? "<div class=\"sec-title\">\uB9AC\uBDF0 <button type=\"button\" class=\"btn primary sm\" data-open=\"reviewModal\">\uB9AC\uBDF0 \uC791\uC131</button></div>" : "<div class=\"sec-title\">\uB9AC\uBDF0</div><div class=\"write-lock\">".concat(lockHtml('리뷰를', '/map?place=' + f.id), "</div>")) + '<div id="reviewList"><div class="empty">리뷰를 불러오는 중이에요.</div></div>';
  }
  if (tab === 2) {
    // 업체가 쓴 글이라 esc로 감싼다
    body = !f.extrasLoaded ? '<div class="empty">메뉴를 불러오는 중이에요.</div>' : f.extrasFailed ? '<div class="empty">메뉴를 불러오지 못했어요. 잠시 후 다시 시도해 주세요.</div>' : f.menu.length ? f.menu.map(function (m) {
      return "<div class=\"menu-item\">".concat(m[3] ? "<img class=\"menu-photo\" src=\"".concat(AUTH.path).concat(esc(m[3]), "\" alt=\"\" loading=\"lazy\">") : '', "<div class=\"menu-text\"><b>").concat(esc(m[0]), "</b><span>").concat(m[2] ? esc(m[2]) : '', "</span></div><b>").concat(won(m[1]), "</b></div>");
    }).join('') : '<div class="empty">등록된 메뉴가 없어요</div>';
  }
  if (tab === 3) {
    // 업체가 올린 대표 사진 · 메뉴 사진. 주소와 설명 모두 esc로 감싼다
    body = !f.extrasLoaded ? '<div class="empty">사진을 불러오는 중이에요.</div>' : f.extrasFailed ? '<div class="empty">사진을 불러오지 못했어요. 잠시 후 다시 시도해 주세요.</div>' : f.photos.length ? "<div class=\"photo-grid\">".concat(f.photos.map(function (p) {
      return "<figure class=\"photo-cell\"><img src=\"".concat(AUTH.path).concat(esc(p[0]), "\" alt=\"").concat(esc(p[1] || ''), "\" loading=\"lazy\"><figcaption>").concat(esc(p[1] || ''), "</figcaption></figure>");
    }).join(''), "</div>") : '<div class="empty">등록된 사진이 없어요</div>';
  }
  if (tab === 4) {
    body = !f.extrasLoaded ? '<div class="empty">소식을 불러오는 중이에요.</div>' : f.extrasFailed ? '<div class="empty">소식을 불러오지 못했어요. 잠시 후 다시 시도해 주세요.</div>' : f.news.length ? f.news.map(function (n) {
      return "<div class=\"news\"><b>".concat(esc(n[0]), "</b>").concat(n[2] ? "<p>".concat(esc(n[2]), "</p>") : '', "<span>").concat(esc(n[1] || ''), " \xB7 \uC5C5\uCCB4 \uB4F1\uB85D</span></div>");
    }).join('') : '<div class="empty">등록된 소식이 없어요</div>';
  }
  if (tab === 5) body = nearList(f, '주차장', panel);
  return "\n\t<div class=\"d-photo thumb food\">".concat(f.emoji, "</div>\n\t<div class=\"d-head\">\n\t\t<div class=\"d-title-row\"><h2>").concat(esc(f.name), " <span class=\"badge food\">").concat(esc(f.cat), "</span></h2>").concat(favoriteButton(f), "<button type=\"button\" class=\"btn line sm\" data-share-place=\"").concat(esc(f.id), "\" aria-label=\"\uC2DC\uC124 \uB9C1\uD06C \uBCF5\uC0AC\">\uACF5\uC720</button></div>\n\t\t<div class=\"line\">").concat(f.rate != null ? "<span class=\"star\">\u2605</span> ".concat(f.rate, " (").concat(f.review.toLocaleString(), ")") : '리뷰 없음', " \xB7 ").concat(openText(f), "</div>\n\t\t").concat(noPinNote(f), "\n\t</div>\n\t<div class=\"d-actions\">\n\t\t<button type=\"button\" class=\"btn line sm\" data-panel=\"").concat(panel, "\" data-tab=\"5\" id=\"").concat(secondary ? 'secondaryNearBtn' : 'nearBtn', "\">\uC8FC\uBCC0 \uC8FC\uCC28\uC7A5").concat((secondary ? state.secondaryNear : state.near) && (secondary ? state.secondaryNear : state.near).baseId === f.id ? " ".concat((secondary ? state.secondaryNear : state.near).total.toLocaleString(), "\uACF3") : '', "</button>\n\t\t").concat(routeAction(f), "\n\t\t<button type=\"button\" class=\"btn primary sm\" data-chat=\"").concat(f.id, "\">\uADF8\uB8F9\uD1A1</button>\n\t</div>\n\t").concat(tabs(names, panel), "\n\t<div class=\"d-body\">").concat(body, "</div>");
}

// 좌표가 없는 시설은 마커와 주변 장소를 보여 줄 수 없어 상세에서 알린다
var noPinNote = function noPinNote(p) {
  return p.lat == null ? '<p class="notice no-pin">지도 위치 정보가 없어 지도에 표시되지 않아요. 주소를 참고해 주세요.</p>' : '';
};
function nearList(base, label) {
  var panel = arguments.length > 2 && arguments[2] !== undefined ? arguments[2] : 'primary';
  var near = panel === 'secondary' ? state.secondaryNear : state.near;
  if (base.lat == null) return '<div class="empty">지도 위치 정보가 없어 주변 장소를 찾을 수 없어요</div>';
  if (!near || near.baseId !== base.id) return '<div class="empty">주변 장소를 찾는 중이에요.</div>';
  var list = near.ids.map(byId).filter(Boolean).slice(0, NEAR_LIST_LIMIT).map(function (p) {
    return {
      p: p,
      d: gap(p, base)
    };
  });
  if (!list.length) return "<div class=\"empty\">\uBC18\uACBD ".concat(km(state.radius), " \uC548\uC5D0 ").concat(label, "\uC774 \uC5C6\uC5B4\uC694</div>");
  var shown = near.total > list.length ? " \xB7 \uC804\uCCB4 ".concat(near.total.toLocaleString(), "\uACF3 \uC911 \uAC00\uAE4C\uC6B4 ").concat(list.length, "\uACF3") : '';
  return "<div class=\"sec-title\">\uC8FC\uBCC0 ".concat(label, " <span class=\"sub\">\uBC18\uACBD ").concat(km(state.radius), " \xB7 \uC9C1\uC120\uAC70\uB9AC \uC21C").concat(shown, "</span></div>") + list.map(function (_ref11) {
    var p = _ref11.p,
      d = _ref11.d;
    return "\n\t\t<div class=\"near-item\" data-go=\"".concat(p.id, "\">\n\t\t\t<div class=\"thumb ").concat(isFood(p) ? 'food' : 'park', "\">").concat(isFood(p) ? p.emoji : 'P', "</div>\n\t\t\t<div class=\"body\">\n\t\t\t\t<b>").concat(esc(p.name), "</b>\n\t\t\t\t<div class=\"line\">\uC9C1\uC120 ").concat(km(d), " \xB7 ").concat(isFood(p) ? esc(p.cat) : availHtml(p), "</div>\n\t\t\t</div>\n\t\t\t<span class=\"go\">\uBCF4\uAE30 \u203A</span>\n\t\t</div>");
  }).join('');
}
function parkDetail(p) {
  var panel = arguments.length > 1 && arguments[1] !== undefined ? arguments[1] : 'primary';
  var secondary = panel === 'secondary';
  var tab = secondary ? state.secondaryTab : state.tab;
  var names = ['기본정보', '주차 현황', '혼잡도', '주변 식당'];
  var body = '';
  if (tab === 0) {
    body = "\n\t\t<table class=\"info-tbl\">\n\t\t\t<tr><th>\uAD6C\uBD84</th><td>".concat(p.type, "</td></tr>\n\t\t\t<tr><th>\uC6B4\uC601\uC2DC\uAC04</th><td>").concat(esc(p.hours), "</td></tr>\n\t\t\t<tr><th>\uC694\uAE08</th><td>").concat(esc(p.fee), "</td></tr>\n\t\t\t<tr><th>\uC8FC\uCC28\uBA74</th><td>").concat(p.apiTotal ? p.apiTotal + '면' : '정보 없음', "</td></tr>\n\t\t\t<tr><th>\uC804\uD654</th><td>").concat(esc(p.tel || '정보 없음'), "</td></tr>\n\t\t</table>");
  }
  if (tab === 1) body = liveBlock(p);
  if (tab === 2) {
    // 업체 현황과 회원 제보는 서로 채우지 않는다. 둘 다 없을 때만 정보 없음 하나를 보여 준다 (F-11-01)
    var company = companyCrowdBox(p);
    body = "\n\t\t".concat(company, "\n\t\t").concat(company && !p.report ? crowdStale() : reportBox(p), "\n\t\t<p class=\"notice\">\uC810\uC720\uC728 40% \uBBF8\uB9CC \uC5EC\uC720 \xB7 80% \uBBF8\uB9CC \uBCF4\uD1B5 \xB7 80% \uC774\uC0C1 \uD63C\uC7A1\uC774\uC5D0\uC694. \uCCB4\uAC10 \uD63C\uC7A1\uB3C4\uB294 \uD68C\uC6D0\uC774 \uB290\uB080 \uC815\uB3C4\uB77C \uB530\uB85C \uBCF4\uC5EC \uC918\uC694.</p>");
  }
  if (tab === 3) body = nearList(p, '식당', panel);
  return "\n\t<div class=\"d-photo thumb park\">P</div>\n\t<div class=\"d-head\">\n\t\t<div class=\"d-title-row\"><h2>".concat(esc(p.name), " <span class=\"badge park\">").concat(p.type, "</span></h2>").concat(favoriteButton(p), "<button type=\"button\" class=\"btn line sm\" data-share-place=\"").concat(esc(p.id), "\" aria-label=\"\uC2DC\uC124 \uB9C1\uD06C \uBCF5\uC0AC\">\uACF5\uC720</button></div>\n\t\t<div class=\"line\">").concat(availHtml(p), "</div>\n\t\t").concat(noPinNote(p), "\n\t</div>\n\t<div class=\"d-actions\">\n\t\t<button type=\"button\" class=\"btn line sm\" data-panel=\"").concat(panel, "\" data-tab=\"1\">\uC8FC\uCC28 \uD604\uD669</button>\n\t\t").concat(routeAction(p), "\n\t\t<button type=\"button\" class=\"btn primary sm\" data-chat=\"").concat(p.id, "\">\uADF8\uB8F9\uD1A1</button>\n\t</div>\n\t").concat(tabs(names, panel), "\n\t<div class=\"d-body\">").concat(body, "</div>");
}

// 업체 현황 요약은 기존처럼 보여 주고, 등록된 도면과 자리별 상태는 서버 JSP 조각으로 읽는다.
function liveBlock(p) {
  var status = hasLive(p) ? "<div class=\"box\"><div class=\"head\"><span>\uC5C5\uCCB4 \uD604\uD669 \xB7 ".concat(p.mode === 'count' ? '빈자리 수' : p.mode === 'seat' ? '자리별 상태' : '있음 · 없음', "</span><span>").concat(agoText(p.updated), " \uAC31\uC2E0</span></div>").concat(availHtml(p), "</div>") : "<div class=\"box\"><div class=\"head\"><span>\uC5C5\uCCB4 \uD604\uD669</span><span>".concat(p.mode === 'expired' ? "\uB9C8\uC9C0\uB9C9 \uAC31\uC2E0 ".concat(agoText(p.updated)) : '', "</span></div><span class=\"sub\">").concat(p.mode === 'expired' ? '최신 주차 현황 없음 · 20분이 지나 숨겼어요' : '주차 현황 정보 없음', "</span></div>");
  return "".concat(status, "<div class=\"parking-drawing-content\" data-parking-drawing=\"").concat(p.facilityId, "\"><div class=\"empty\">\uB3C4\uBA74\uC744 \uBD88\uB7EC\uC624\uB294 \uC911\uC774\uC5D0\uC694.</div></div>");
}
var parkingDrawingSequence = {
  primary: 0,
  secondary: 0
};
var parkingDrawingCache = new Map();
function loadParkingDrawing(place) {
  var panel = arguments.length > 1 && arguments[1] !== undefined ? arguments[1] : 'primary';
  var container = document.querySelector("#".concat(panel === 'secondary' ? 'detailSecondary' : 'detail', " [data-parking-drawing]"));
  if (!container) return;
  var seq = ++parkingDrawingSequence[panel];
  var selected = function selected() {
    return panel === 'secondary' ? state.secondarySelected === place.id && state.secondaryTab === 1 : state.selected === place.id && state.tab === 1;
  };
  var cached = parkingDrawingCache.get(String(place.facilityId));
  if (cached && Date.now() - cached.savedAt < 15000) {
    container.innerHTML = cached.html;
    return;
  }
  fetch("".concat(AUTH.path, "/parking/facilities/").concat(encodeURIComponent(place.facilityId), "/drawing")).then(function (response) {
    if (!response.ok) throw new Error("HTTP ".concat(response.status));
    return response.text();
  }).then(function (html) {
    parkingDrawingCache.set(String(place.facilityId), {
      html: html,
      savedAt: Date.now()
    });
    if (seq === parkingDrawingSequence[panel] && selected() && container.isConnected) container.innerHTML = html;
  }).catch(function () {
    if (seq === parkingDrawingSequence[panel] && selected() && container.isConnected) {
      container.innerHTML = '<div class="empty">도면을 불러오지 못했어요. 잠시 후 다시 열어 주세요.</div>';
    }
  });
}
var parkingDrawingZoomFocus = null;
function closeParkingDrawingZoom() {
  var overlay = document.querySelector('.pv-zoom-overlay');
  if (!overlay) return;
  overlay.remove();
  document.body.classList.remove('pv-zoom-open');
  if (parkingDrawingZoomFocus && parkingDrawingZoomFocus.isConnected) parkingDrawingZoomFocus.focus();
  parkingDrawingZoomFocus = null;
}
function parkingZoomBounds(map) {
  // 지도가 화면 안에 다 보일 때만 지도 위에 띄운다. 지도가 아래로 내려간 화면에서는 화면 전체를 쓴다
  var width = document.documentElement.clientWidth;
  var height = window.innerHeight;
  var visible = map.width > 0 && map.height > 0 && map.left >= 0 && map.top >= 0 && map.right <= width && map.bottom <= height;
  return visible ? map : {
    left: 0,
    top: 0,
    width: width,
    height: height
  };
}
function openParkingDrawingZoom(button) {
  var details = button.closest('details');
  var sourceSvg = details && details.querySelector('.pv-scroll svg');
  var mapPane = $('#map');
  if (!sourceSvg || !mapPane) return;
  closeParkingDrawingZoom();
  var bounds = parkingZoomBounds(mapPane.getBoundingClientRect());
  var overlay = document.createElement('div');
  overlay.className = 'pv-zoom-overlay';
  overlay.setAttribute('role', 'presentation');
  overlay.style.left = "".concat(bounds.left, "px");
  overlay.style.top = "".concat(bounds.top, "px");
  overlay.style.width = "".concat(bounds.width, "px");
  overlay.style.height = "".concat(bounds.height, "px");
  var dialog = document.createElement('section');
  dialog.className = 'pv-zoom-dialog';
  dialog.setAttribute('role', 'dialog');
  dialog.setAttribute('aria-modal', 'true');
  dialog.setAttribute('aria-label', "".concat(button.dataset.drawingZoom, " \uC8FC\uCC28\uC7A5 \uB3C4\uBA74 \uD655\uB300 \uBCF4\uAE30"));
  var header = document.createElement('header');
  header.className = 'pv-zoom-header';
  var title = document.createElement('strong');
  title.textContent = "".concat(button.dataset.drawingZoom, " \uC8FC\uCC28\uC7A5 \uB3C4\uBA74");
  var close = document.createElement('button');
  close.type = 'button';
  close.className = 'pv-zoom-close';
  close.setAttribute('aria-label', '도면 확대 창 닫기');
  close.textContent = '×';
  close.addEventListener('click', closeParkingDrawingZoom);
  header.append(title, close);
  var content = document.createElement('div');
  content.className = 'pv-zoom-content parking-viewer';
  var svg = sourceSvg.cloneNode(true);
  svg.removeAttribute('height');
  svg.style.width = '100%';
  svg.style.height = 'auto';
  svg.style.maxWidth = '100%';
  content.appendChild(svg);
  dialog.append(header, content);
  overlay.appendChild(dialog);
  overlay.addEventListener('click', function (event) {
    if (event.target === overlay) closeParkingDrawingZoom();
  });
  document.body.appendChild(overlay);
  document.body.classList.add('pv-zoom-open');
  parkingDrawingZoomFocus = button;
  close.focus();
}
document.addEventListener('keydown', function (event) {
  if (event.key === 'Escape' && document.querySelector('.pv-zoom-overlay')) closeParkingDrawingZoom();
});

/* ---------- 그룹톡 ---------- */
// 보낸 사람 표시는 서버가 DB로 정한 senderRole만 따른다. 닉네임으로는 구분하지 않는다
function msgHtml(m) {
  var cls = m.mine ? 'mine' : m.admin ? 'admin' : m.owner ? 'owner' : '';
  var tags = (m.admin ? '<span class="tag admin">운영자</span>' : '') + (m.owner ? '<span class="tag owner">사장님</span>' : '') + (m.report ? '<span class="tag report">현장 제보</span>' : '') + (m.gps ? '<span class="tag gps">GPS 통과</span>' : '');
  var st = !m.mine ? '' : m.state === 'fail' ? "<div class=\"state fail\">\uC804\uC1A1 \uC2E4\uD328 \xB7 <button type=\"button\" data-resend=\"".concat(esc(m.requestKey || ''), "\">\uB2E4\uC2DC \uBCF4\uB0B4\uAE30</button></div>") : "<div class=\"state\">".concat(m.state === 'sending' ? '전송 중…' : '전송됨', "</div>");
  return "<div class=\"msg ".concat(cls, "\"><div class=\"who\">").concat(esc(m.who), " \xB7 ").concat(m.time, " ").concat(tags, "</div><div class=\"bubble\">").concat(esc(m.text), "</div>").concat(st, "</div>");
}
var chatRoom = null; // 지금 열린 그룹톡 방
var chatSocket = null; // 새 메시지를 받는 연결
var chatVersion = 0; // 방을 다시 열 때 이전 응답을 구분한다
var chatLoading = false;
var chatBefore = null,
  chatHasMore = false,
  chatOlderLoading = false,
  chatOlderFailed = false;
var reportSending = false;
var outgoingMessages = new Map(); // 실패한 요청도 같은 키와 내용으로 다시 보낸다
var shownMessages = new Set(); // 이미 화면에 있는 메시지 번호
var pendingMessages = new Map(); // 요청 키 → 전송 중인 말풍선
var CHAT_POLL_MS = 4000; // 그룹톡을 열어 둔 동안 새 메시지를 읽는 간격
var chatPollTimer = null; // 다른 PC 서버로 들어온 메시지와 연결이 끊긴 동안의 메시지를 읽는 타이머
var reportSummary = null; // 최근 20분 제보 집계
var reportSummaryFailed = false; // 집계를 다시 읽지 못했는지
var reportSummaryTimer = null; // 현장 제보 탭을 보는 동안 집계를 다시 읽는 타이머

function closeChatSocket() {
  chatVersion++;
  chatLoading = false;
  chatBefore = null;
  chatHasMore = false;
  chatOlderLoading = false;
  chatOlderFailed = false;
  $('#chatHistory').classList.add('hide');
  reportSending = false;
  state.chatFor = null;
  if (chatSocket) {
    chatSocket.onmessage = null;
    chatSocket.onclose = null;
    chatSocket.close();
  }
  chatSocket = null;
  chatRoom = null;
  clearInterval(chatPollTimer);
  chatPollTimer = null;
  clearInterval(reportSummaryTimer);
  reportSummaryTimer = null;
  reportSummary = null;
  reportSummaryFailed = false;
  shownMessages.clear();
  pendingMessages.clear();
  outgoingMessages.clear();
}
function renderChatHistory() {
  var visible = chatRoom && chatHasMore && $('#chatTabs button.on').dataset.ctab === 'talk';
  $('#chatHistory').classList.toggle('hide', !visible);
  $('#chatOlder').disabled = chatOlderLoading;
  $('#chatOlder').textContent = chatOlderLoading ? '불러오는 중…' : chatOlderFailed ? '이전 대화 다시 불러오기' : '이전 대화 더 보기 · 최근 30일';
}
function loadEarlierMessages() {
  if (!chatRoom || !chatHasMore || chatOlderLoading || chatBefore == null) return;
  var roomId = chatRoom.roomId,
    version = chatVersion,
    before = chatBefore;
  chatOlderLoading = true;
  chatOlderFailed = false;
  renderChatHistory();
  return fetch("".concat(AUTH.path, "/chat/api/rooms/").concat(roomId, "/messages?before=").concat(before)).then(function (res) {
    if (!res.ok) throw new Error('HTTP ' + res.status);
    return res.json();
  }).then(function (list) {
    if (!isChatCurrent(version, roomId)) return;
    var talk = $('#chatTalk'),
      height = talk.scrollHeight,
      top = talk.scrollTop,
      first = talk.firstChild;
    list.forEach(function (d) {
      if (d.roomId !== roomId || shownMessages.has(d.messageId)) return;
      shownMessages.add(d.messageId);
      var box = document.createElement('div');
      box.innerHTML = msgHtml(toMsg(d));
      talk.insertBefore(box.firstChild, first);
    });
    talk.scrollTop = top + talk.scrollHeight - height;
    chatHasMore = list.length === 100;
    if (list.length) chatBefore = list[0].messageId;
  }).catch(function () {
    if (isChatCurrent(version, roomId)) chatOlderFailed = true;
  }).finally(function () {
    if (!isChatCurrent(version, roomId)) return;
    chatOlderLoading = false;
    renderChatHistory();
  });
}
function fetchChatMessages() {
  if (!chatRoom) return;
  var roomId = chatRoom.roomId;
  var version = chatVersion;
  fetch("".concat(AUTH.path, "/chat/api/rooms/").concat(roomId, "/messages")).then(function (res) {
    if (!res.ok) throw new Error('HTTP ' + res.status);
    return res.json();
  }).then(function (list) {
    if (version === chatVersion && chatRoom && chatRoom.roomId === roomId) list.forEach(receiveMessage);
  }).catch(function () {/* 다음 차례에 다시 읽는다 */});
}
function fetchReportSummary() {
  if (!chatRoom) return;
  var roomId = chatRoom.roomId;
  var version = chatVersion;
  fetch("".concat(AUTH.path, "/chat/api/rooms/").concat(roomId, "/report-summary")).then(function (res) {
    if (!res.ok) throw new Error('HTTP ' + res.status);
    return res.json();
  }).then(function (summary) {
    if (version !== chatVersion || !chatRoom || chatRoom.roomId !== roomId) return;
    reportSummary = summary;
    reportSummaryFailed = false;
    renderReportSummary();
  }).catch(function () {
    if (version !== chatVersion || !chatRoom || chatRoom.roomId !== roomId) return;
    reportSummaryFailed = true;
    renderReportSummary();
  });
}

// 집계 칸만 다시 그린다. 입력 중인 제보 값은 그대로 둔다 (F-20-01, F-21-01)
function renderReportSummary() {
  var box = $('#rpSummary');
  if (!box) return;
  var s = reportSummary;
  var level = s && CROWD[s.crowdLevel];
  var time = s && s.lastReportTime ? "<div class=\"sub\" style=\"margin-top:4px;\">\uB9C8\uC9C0\uB9C9 \uC81C\uBCF4 ".concat(esc(s.lastReportTime.slice(5, 16)), "</div>") : '';
  box.innerHTML = "\n\t\t<div class=\"head\"><span>\uCD5C\uADFC 20\uBD84 \uC9D1\uACC4 \xB7 \uD68C\uC6D0\uBCC4 \uCD5C\uC2E0 \uC81C\uBCF4</span>".concat(level ? "<span>".concat(s.memberCount, "\uBA85</span>") : '', "</div>\n\t\t").concat(level ? crowdBadge(level) : '<span class="sub">정보 없음</span>', "\n\t\t").concat(time, "\n\t\t").concat(reportSummaryFailed ? '<div class="sub" style="margin-top:4px;">최신 집계를 불러오지 못했어요. 위 내용은 이전 값일 수 있어요.</div>' : '');
}
function toMsg(d) {
  return {
    who: d.nickname,
    time: (d.sentTime || '').slice(11, 16),
    text: d.content,
    mine: AUTH.memberId != null && d.memberId === AUTH.memberId,
    owner: d.senderRole === 'OWNER',
    admin: d.senderRole === 'ADMIN',
    report: d.messageType === 'REPORT',
    gps: d.gpsStatus === 'VERIFIED',
    state: 'sent'
  };
}

// 목록, 내 전송 응답, 실시간 연결 어디에서 받아도 한 번만 보여 준다
function receiveMessage(d) {
  if (!chatRoom || d.roomId != null && d.roomId !== chatRoom.roomId) return;
  var operation = outgoingMessages.get(d.requestKey);
  if (shownMessages.has(d.messageId)) {
    if (operation) {
      operation.delivered = true;
      operation.el.remove();
      pendingMessages.delete(d.requestKey);
      outgoingMessages.delete(d.requestKey);
    }
    return;
  }
  shownMessages.add(d.messageId);
  var el = pendingMessages.get(d.requestKey) || operation && operation.el;
  pendingMessages.delete(d.requestKey);
  outgoingMessages.delete(d.requestKey);
  if (operation) operation.delivered = true;
  if (el) replaceMsg(el, toMsg(d));else appendMsg(toMsg(d));
}
function openChat(id) {
  var p = byId(id);
  if (!p) return;
  if (state.chatFor === id && (chatLoading || chatRoom)) return;
  closeChatSocket();
  state.chatFor = id;
  state.report = {};
  chatLoading = true;
  var version = chatVersion;
  var current = function current() {
    return version === chatVersion && state.chatFor === id;
  };
  var food = isFood(p);
  $('#chatThumb').className = 'chat-thumb thumb ' + (food ? 'food' : 'park');
  $('#chatThumb').textContent = food ? p.emoji : 'P';
  $('#chatTitle').textContent = p.name + ' 그룹톡';
  $('#chatTalk').innerHTML = '<div class="empty">그룹톡을 불러오는 중이에요.</div>';
  renderReport();
  setChatTab('talk');
  $('#chat').classList.add('open');
  $('#layout').classList.add('chat-open');
  relayoutMap();
  var fail = function fail(msg) {
    if (!current()) return;
    chatLoading = false;
    $('#chatTalk').innerHTML = "<div class=\"empty\">".concat(esc(msg), "</div>");
    $('#chatForm').classList.add('hide');
  };
  return fetch("".concat(AUTH.path, "/chat/api/rooms?facilityId=").concat(p.facilityId)).then(function (roomRes) {
    if (!current()) return null;
    if (roomRes.status === 404) {
      fail('이 시설의 그룹톡 방이 아직 없어요.');
      return null;
    }
    if (!roomRes.ok) throw new Error('HTTP ' + roomRes.status);
    return roomRes.json();
  }).then(function (room) {
    if (!room || !current()) return null;
    return fetch("".concat(AUTH.path, "/chat/api/rooms/").concat(room.roomId, "/messages")).then(function (listRes) {
      if (!listRes.ok) throw new Error('HTTP ' + listRes.status);
      return listRes.json();
    }).then(function (list) {
      if (!current()) return;
      chatLoading = false;
      chatRoom = room;
      chatBefore = list.length ? list[0].messageId : null;
      chatHasMore = list.length === 100;
      setChatTab($('#chatTabs button.on').dataset.ctab);
      $('#chatTalk').innerHTML = list.length ? '' : '<div class="empty">첫 메시지를 남겨 보세요.</div>';
      list.forEach(receiveMessage);
      $('#chatTalk').scrollTop = 99999;
      clearInterval(chatPollTimer);
      chatPollTimer = setInterval(fetchChatMessages, CHAT_POLL_MS); // 실시간 연결은 같은 서버의 접속자에게만 닿아서, 연결되어 있어도 계속 읽는다
      var scheme = location.protocol === 'https:' ? 'wss' : 'ws';
      var socket = new WebSocket("".concat(scheme, "://").concat(location.host).concat(AUTH.path, "/chat/ws?roomId=").concat(room.roomId));
      chatSocket = socket;
      socket.onmessage = function (e) {
        if (!current() || chatSocket !== socket) return;
        var d;
        try {
          d = JSON.parse(e.data);
        } catch (ignored) {
          return;
        }
        receiveMessage(d);
        if (d.messageType === 'REPORT') fetchReportSummary();
      };
      socket.onclose = function () {
        if (!current() || chatSocket !== socket || !chatRoom) return;
        chatSocket = null;
        fetchChatMessages(); // 끊기는 동안 놓친 메시지를 바로 읽는다. 이후에는 위의 타이머가 이어서 읽는다
      };
    });
  }).catch(function () {
    return fail('그룹톡을 불러오지 못했어요. 잠시 후 다시 시도해 주세요.');
  });
}
function renderReport() {
  var p = byId(state.chatFor);
  if (!p) return;
  var food = isFood(p);
  var opt = function opt(key, vals) {
    return vals.map(function (v) {
      return "<button type=\"button\" class=\"".concat(state.report[key] === v ? 'on' : '', "\" data-rp=\"").concat(key, "\" data-val=\"").concat(v, "\">").concat(v, "</button>");
    }).join('');
  };
  $('#chatReport').innerHTML = "\n\t\t<div class=\"box\" id=\"rpSummary\" style=\"margin-bottom:14px;\"></div>\n\t\t<div class=\"rp-group\"><label>\uD63C\uC7A1\uB3C4</label><div class=\"rp-opts\">".concat(opt('crowd', ['여유', '보통', '혼잡']), "</div></div>\n\t\t").concat(food ? "<div class=\"rp-group\"><label>\uB300\uAE30\uC2DC\uAC04 (\uC120\uD0DD)</label><div class=\"rp-opts\"><input type=\"number\" min=\"0\" max=\"240\" id=\"rpWait\" value=\"".concat(esc(state.report.wait || ''), "\" placeholder=\"\uBD84\"> <span class=\"help\">\uBAA8\uB974\uBA74 \uBE44\uC6CC \uB450\uC138\uC694</span></div></div>") : "<div class=\"rp-group\"><label>\uC790\uB9AC \uC5EC\uBD80</label><div class=\"rp-opts\">".concat(opt('seat', ['있음', '없음', '모름']), "</div></div>"), "\n\t\t").concat(canWrite() ? "<button type=\"button\" class=\"btn primary\" style=\"width:100%;\" id=\"rpSubmit\" ".concat(reportSending ? 'disabled' : '', ">").concat(reportSending ? '전송 중…' : '제보하기', "</button>") : "<div class=\"write-lock\">".concat(lockHtml('제보를', '/map?place=' + p.id), "</div>"), "\n\t\t<p class=\"help\" style=\"margin-top:10px;\">\uC2DC\uC124 150m \uC548\uC5D0\uC11C \uC81C\uBCF4\uD558\uBA74 GPS \uD1B5\uACFC \uD45C\uC2DC\uAC00 \uBD99\uC5B4\uC694. \uC704\uCE58\uB97C \uD655\uC778\uD558\uC9C0 \uBABB\uD574\uB3C4 \uC81C\uBCF4\uB294 \uC800\uC7A5\uB3FC\uC694.</p>");
  renderReportSummary();
}

// 비회원 · 차단 회원은 그룹톡을 읽기만 함 (F-12-01, F-04-01)
function setChatTab(t) {
  document.querySelectorAll('#chatTabs button').forEach(function (b) {
    return b.classList.toggle('on', b.dataset.ctab === t);
  });
  $('#chatTalk').classList.toggle('hide', t !== 'talk');
  renderChatHistory();
  $('#chatReport').classList.toggle('hide', t !== 'report');
  $('#chatForm').classList.toggle('hide', t !== 'talk' || !canWrite() || !chatRoom); // 방이 없으면 입력창을 보여 주지 않는다
  $('#chatLock').classList.toggle('hide', t !== 'talk' || canWrite());
  if (!canWrite()) $('#chatLock').innerHTML = lockHtml('채팅을', '/map?place=' + state.chatFor);
  clearInterval(reportSummaryTimer); // 현장 제보 탭을 보는 동안만 집계를 다시 읽는다 (F-21-01)
  reportSummaryTimer = null;
  if (t === 'report') {
    fetchReportSummary();
    reportSummaryTimer = setInterval(fetchReportSummary, 30000);
  }
}
function nowTime() {
  var d = new Date();
  return String(d.getHours()).padStart(2, '0') + ':' + String(d.getMinutes()).padStart(2, '0');
}
function appendMsg(m) {
  var div = document.createElement('div');
  div.innerHTML = msgHtml(m);
  var el = div.firstChild;
  el.classList.add('new');
  var empty = $('#chatTalk .empty');
  if (empty) empty.remove();
  $('#chatTalk').appendChild(el);
  $('#chatTalk').scrollTop = 99999;
  return el;
}

// 메시지 저장은 서버가 하고, 저장된 값이 돌아오면 말풍선을 바꾼다. report에는 제보 항목과 위치가 들어온다
function replaceMsg(el, message) {
  var box = document.createElement('div');
  box.innerHTML = msgHtml(message);
  var replacement = box.firstChild;
  el.replaceWith(replacement);
  return replacement;
}
function isChatCurrent(version, roomId) {
  return version === chatVersion && chatRoom && chatRoom.roomId === roomId;
}
// 다시 보내기도 최초 요청의 방, 내용, 요청 키를 유지한다 (F-17-02).
function sendMine(text, report, operation) {
  if (!canWrite() || !chatRoom) return Promise.resolve(false);
  if (!operation) {
    operation = {
      requestKey: window.crypto && crypto.randomUUID ? crypto.randomUUID() : Date.now() + '-' + Math.random().toString(36).slice(2),
      roomId: chatRoom.roomId,
      version: chatVersion,
      text: text,
      report: report ? Object.assign({}, report) : null,
      busy: false,
      delivered: false,
      el: null
    };
    outgoingMessages.set(operation.requestKey, operation);
  }
  if (operation.busy || operation.delivered || !isChatCurrent(operation.version, operation.roomId)) return Promise.resolve(false);
  operation.busy = true;
  if (operation.el) operation.el.remove();
  var requestKey = operation.requestKey;
  operation.el = appendMsg({
    who: AUTH.nick,
    time: nowTime(),
    text: operation.text,
    mine: true,
    report: !!operation.report,
    state: 'sending'
  });
  pendingMessages.set(requestKey, operation.el);
  return fetch("".concat(AUTH.path, "/chat/api/rooms/").concat(operation.roomId, "/messages"), {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify(Object.assign({
      messageType: operation.report ? 'REPORT' : 'CHAT',
      content: operation.text,
      requestKey: requestKey
    }, operation.report || {}))
  }).then(function (res) {
    return res.json().catch(function () {
      return {};
    }).then(function (data) {
      if (!res.ok) throw new Error(data.message || '메시지를 보내지 못했어요. 다시 시도해 주세요.');
      if (!data.messageId) throw new Error('전송 결과를 확인하지 못했어요. 다시 보내기를 눌러 주세요.');
      return data;
    });
  }).then(function (data) {
    operation.busy = false;
    if (!isChatCurrent(operation.version, operation.roomId)) return false;
    receiveMessage(data);
    if (operation.report) {
      fetchReportSummary();
      reloadPlaces();
      if (data.reportNotice) showNotice(data.reportNotice);
    }
    return true;
  }).catch(function (err) {
    operation.busy = false;
    if (operation.delivered) return true;
    if (!isChatCurrent(operation.version, operation.roomId)) return false;
    pendingMessages.delete(requestKey);
    operation.el = replaceMsg(operation.el, {
      who: AUTH.nick,
      time: nowTime(),
      text: operation.text,
      mine: true,
      report: !!operation.report,
      state: 'fail',
      requestKey: requestKey
    });
    showNotice(err.message || '메시지를 보내지 못했어요. 다시 시도해 주세요.');
    return false;
  });
}
function submitReport() {
  if (reportSending) return;
  if (!canWrite()) return showNotice('로그인 후 이용해 주세요.');
  if (!chatRoom) return showNotice('이 시설의 그룹톡 방이 아직 없어서 제보할 수 없어요.');
  var crowd = state.report.crowd;
  var waitInput = $('#rpWait');
  var wait = waitInput ? waitInput.value.trim() : '';
  var seat = state.report.seat === '모름' ? null : state.report.seat;
  if (wait && (!/^\d+$/.test(wait) || Number(wait) > 240)) return showNotice('대기시간은 0~240분의 정수로 입력해 주세요.');
  if (!crowd && !wait && !seat) return showNotice('아는 항목을 하나 이상 골라 주세요.');
  state.report.wait = wait;
  var parts = [];
  if (crowd) parts.push('혼잡도 ' + crowd);
  if (wait) parts.push('대기 ' + wait + '분');
  if (seat) parts.push('자리 ' + seat);
  var report = {
    crowdLevel: {
      '여유': 'LOW',
      '보통': 'MEDIUM',
      '혼잡': 'HIGH'
    }[crowd] || null,
    waitMinutes: wait ? Number(wait) : null,
    seat: seat ? seat === '있음' ? 'YES' : 'NO' : null
  };
  var version = chatVersion;
  var roomId = chatRoom.roomId;
  reportSending = true;
  renderReport();
  var located = false;
  var send = function send(pos) {
    if (located) return;
    located = true;
    if (!isChatCurrent(version, roomId)) return;
    if (pos) Object.assign(report, {
      latitude: pos.coords.latitude,
      longitude: pos.coords.longitude,
      gpsTimestamp: pos.timestamp
    });
    setChatTab('talk');
    return sendMine(parts.join(' · '), report).then(function (sent) {
      if (sent && isChatCurrent(version, roomId)) state.report = {};
    }).finally(function () {
      if (!isChatCurrent(version, roomId)) return;
      reportSending = false;
      renderReport();
    });
  };
  if (!navigator.geolocation) return send(null);
  navigator.geolocation.getCurrentPosition(send, function () {
    return send(null);
  }, {
    timeout: 8000
  });
}

/* ---------- 동작 ---------- */
var placeNavigation = 0;
function updatePlaceUrl() {
  var url = new URL(location.href);
  var id = state.secondarySelected || state.selected;
  url.searchParams.delete('source');
  if (id) url.searchParams.set('place', id);else url.searchParams.delete('place');
  if (!id && state.mode === 'park') url.searchParams.set('mode', 'park');else url.searchParams.delete('mode');
  if (url.href !== location.href) history.pushState(null, '', url);
}
function clearPlaceSelection() {
  var secondaryOnly = arguments.length > 0 && arguments[0] !== undefined ? arguments[0] : false;
  if (!secondaryOnly) {
    state.selected = null;
    state.near = null;
    state.tab = 0;
    nearSeq++;
  }
  state.secondarySelected = null;
  state.secondaryNear = null;
  state.secondaryTab = 0;
  secondaryNearSeq++;
}
function closePlaceDetail() {
  var secondaryOnly = arguments.length > 0 && arguments[0] !== undefined ? arguments[0] : false;
  placeNavigation++;
  clearPlaceSelection(secondaryOnly);
  updatePlaceUrl();
  renderAll();
}
function fetchLinkedPlace(_x2) {
  return _fetchLinkedPlace.apply(this, arguments);
}
function _fetchLinkedPlace() {
  _fetchLinkedPlace = _asyncToGenerator(/*#__PURE__*/_regenerator().m(function _callee2(id) {
    var match, data, place;
    return _regenerator().w(function (_context2) {
      while (1) switch (_context2.n) {
        case 0:
          match = placeIdPattern.exec(id || '');
          if (match) {
            _context2.n = 1;
            break;
          }
          return _context2.a(2, null);
        case 1:
          _context2.n = 2;
          return fetchPlace(match[1]);
        case 2:
          data = _context2.v;
          place = data && toPlace(data);
          return _context2.a(2, place && place.id === id ? place : null);
      }
    }, _callee2);
  }));
  return _fetchLinkedPlace.apply(this, arguments);
}
function restorePlaceFromUrl() {
  return _restorePlaceFromUrl.apply(this, arguments);
}
function _restorePlaceFromUrl() {
  _restorePlaceFromUrl = _asyncToGenerator(/*#__PURE__*/_regenerator().m(function _callee3() {
    var navigation, params, id, place, message, mode;
    return _regenerator().w(function (_context3) {
      while (1) switch (_context3.n) {
        case 0:
          navigation = ++placeNavigation;
          params = new URLSearchParams(location.search);
          id = params.get('place');
          place = byId(id);
          message = '찾을 수 없는 시설이에요. 지도에서 다시 골라 주세요.';
          if (!(!place && id)) {
            _context3.n = 3;
            break;
          }
          _context3.n = 1;
          return fetchLinkedPlace(id).catch(function () {
            message = '시설 정보를 불러오지 못했어요. 잠시 후 다시 시도해 주세요.';
            return null;
          });
        case 1:
          place = _context3.v;
          if (!(navigation !== placeNavigation)) {
            _context3.n = 2;
            break;
          }
          return _context3.a(2);
        case 2:
          if (place && !byId(id)) setPlaces(all().concat(_objectSpread(_objectSpread({}, place), {}, {
            extra: true
          })));
        case 3:
          if (!place) {
            _context3.n = 4;
            break;
          }
          if (kmap && place.lat != null && place.lng != null) {
            ignoreIdleUntil = Date.now() + 800;
            kmap.setCenter(latLngOf(place));
          }
          select(id, true);
          if (placesQuery() !== lastQuery) reloadPlaces();
          return _context3.a(2);
        case 4:
          clearPlaceSelection();
          mode = params.get('mode') === 'park' ? 'park' : 'food';
          if (mode !== state.mode) setMode(mode, true);else renderAll();
          if (id) showNotice(message);
        case 5:
          return _context3.a(2);
      }
    }, _callee3);
  }));
  return _restorePlaceFromUrl.apply(this, arguments);
}
function select(id) {
  var fromUrl = arguments.length > 1 && arguments[1] !== undefined ? arguments[1] : false;
  var viewPath = arguments.length > 2 && arguments[2] !== undefined ? arguments[2] : 'MAP';
  var picked = byId(id);
  if (!picked) return;
  if (!fromUrl) placeNavigation++;
  var primary = byId(state.selected);
  // 상세가 열린 상태에서 반경 안의 반대 종류 시설을 고르면 기존 상세를 유지하고 옆 패널로 연다.
  if (!fromUrl && primary && isFood(picked) !== isFood(primary) && primary.lat != null && picked.lat != null && gap(picked, primary) <= state.radius) {
    if (state.secondarySelected !== id) recordFacilityView(picked, viewPath);
    state.secondarySelected = id;
    state.secondaryTab = 0;
    updatePlaceUrl();
    renderAll();
    if (kmap && picked.lat != null) {
      ignoreIdleUntil = Date.now() + 800;
      kmap.panTo(latLngOf(picked));
    }
    loadNear(picked, 'secondary');
    $('#detailSecondary').scrollTop = 0;
    return;
  }
  var food = isFood(picked);
  if ((food ? 'food' : 'park') !== state.mode) setMode(food ? 'food' : 'park', true);
  if (state.selected !== id) recordFacilityView(picked, viewPath);
  state.selected = id;
  state.secondarySelected = null;
  state.secondaryNear = null;
  secondaryNearSeq++;
  state.tab = 0;
  if (!fromUrl) updatePlaceUrl();
  renderAll();
  if (kmap && picked.lat != null) {
    ignoreIdleUntil = Date.now() + 800;
    kmap.panTo(latLngOf(picked));
  }
  loadNear(picked);
  var el = document.querySelector(".place[data-id=\"".concat(id, "\"]"));
  if (el) el.scrollIntoView({
    block: 'nearest',
    behavior: 'smooth'
  });
  $('#detail').scrollTop = 0;
}
function setMode(mode, keep) {
  state.mode = mode;
  state.filters = {};
  document.querySelectorAll('[data-mode]').forEach(function (b) {
    return b.classList.toggle('on', b.dataset.mode === mode);
  });
  $('.mode-tabs').classList.toggle('is-park', mode === 'park');
  if (!keep) {
    placeNavigation++;
    clearPlaceSelection();
    updatePlaceUrl();
  }
  renderFilters();
  renderAll();
  if (placesQuery() !== lastQuery) reloadPlaces(); // 지운 필터를 조회에도 반영한다
}
function renderAll() {
  renderList();
  renderMap();
  renderDetail();
  renderSecondaryDetail();
  var layoutKey = "".concat(state.selected != null, "|").concat(state.secondarySelected != null, "|").concat($('#chat').classList.contains('open'));
  if (motion.layoutKey !== layoutKey) {
    motion.layoutKey = layoutKey;
    relayoutMap();
  }
}
function updateFilterNav() {
  var row = $('#filterRow');
  $('.filter-nav.prev').hidden = row.scrollLeft <= 2;
  $('.filter-nav.next').hidden = row.scrollLeft + row.clientWidth >= row.scrollWidth - 2;
}
function changeRadius(button) {
  var radius = Number(button.dataset.r);
  if (![300, 500, 1000].includes(radius)) return;
  state.radius = radius;
  $('#radiusLabel').textContent = "\uBC18\uACBD ".concat(km(radius));
  $('#radiusBar').querySelectorAll('[data-r]').forEach(function (b) {
    return b.classList.toggle('on', b === button);
  });
  // 원과 이미 읽어 둔 마커는 즉시 새 범위로 다시 그리고, 서버 주변 목록은 이어서 갱신한다.
  renderAll();
  var picked = byId(state.selected);
  if (picked) loadNear(picked);
  var secondary = byId(state.secondarySelected);
  if (secondary) loadNear(secondary, 'secondary');
}

// 지도 위 반경 버튼은 지도의 다른 클릭 동작과 분리해 직접 처리한다.
$('#radiusBar').addEventListener('click', function (e) {
  var button = e.target.closest('[data-r]');
  if (!button) return;
  e.preventDefault();
  e.stopPropagation();
  changeRadius(button);
});
document.addEventListener('click', function (e) {
  var t = e.target;
  var el;
  if (el = t.closest('[data-drawing-zoom]')) {
    e.preventDefault();
    e.stopPropagation();
    openParkingDrawingZoom(el);
    return;
  }
  if (!t.closest('.route-menu, [data-route-open]')) closeRouteMenus();
  if (el = t.closest('[data-route-open]')) {
    var id = el.dataset.routeOpen;
    var menu = document.querySelector("[data-route-menu=\"".concat(id, "\"]"));
    var opening = menu && menu.hidden;
    closeRouteMenus();
    if (menu && opening) {
      showRouteMenu(el, menu);
      el.setAttribute('aria-expanded', 'true');
      prepareRouteOrigin(id, menu);
    }
    return;
  }
  if (el = t.closest('[data-route-mode]')) return openDirections(el.dataset.routeTarget, el.dataset.routeMode);
  if (el = t.closest('[data-favorite-toggle]')) {
    e.preventDefault();
    e.stopPropagation();
    return toggleFavorite(el.dataset.favoriteToggle, el);
  }
  if (el = t.closest('[data-share-place]')) return sharePlace(el.dataset.sharePlace);
  if (el = t.closest('[data-mode]')) {
    e.preventDefault();
    return setMode(el.dataset.mode);
  }
  if (el = t.closest('[data-filter]')) {
    state.filters[el.dataset.filter] = !state.filters[el.dataset.filter];
    renderFilters();
    renderAll();
    return reloadPlaces();
  }
  if (el = t.closest('[data-fnav]')) {
    $('#filterRow').scrollBy({
      left: +el.dataset.fnav * 160
    });
    return;
  }
  if (t.closest('#filterReset')) {
    state.filters = {};
    state.area = null;
    renderFilters();
    renderAll();
    return reloadPlaces();
  }
  if (el = t.closest('.place, .mk')) return select(el.dataset.id, false, el.classList.contains('mk') ? 'MAP' : keyword() ? 'SEARCH' : 'MAP');
  if (el = t.closest('.near-item')) return select(el.dataset.go, false, 'NEARBY');
  if (el = t.closest('[data-go]')) return select(el.dataset.go, false, keyword() ? 'SEARCH' : 'MAP');
  if (el = t.closest('[data-tab]')) {
    if (el.dataset.panel === 'secondary') {
      state.secondaryTab = +el.dataset.tab;
      var secondary = byId(state.secondarySelected);
      renderSecondaryDetail();
      if (secondary && state.secondaryTab === (isFood(secondary) ? 5 : 3)) loadNear(secondary, 'secondary');
      return;
    }
    state.tab = +el.dataset.tab;
    if (state.tab === 5 && byId(state.selected) && isFood(byId(state.selected))) loadNear(byId(state.selected));
    return renderDetail();
  }
  if (el = t.closest('[data-chat]')) return openChat(el.dataset.chat);
  if (el = t.closest('[data-ctab]')) return setChatTab(el.dataset.ctab);
  if (el = t.closest('[data-rp]')) {
    var wait = $('#rpWait');
    if (wait) state.report.wait = wait.value;
    state.report[el.dataset.rp] = el.dataset.val;
    return renderReport();
  }
  if (t.closest('#rpSubmit')) return submitReport();
  if (t.closest('#chatOlder')) return loadEarlierMessages();
  if (el = t.closest('[data-resend]')) {
    var operation = outgoingMessages.get(el.dataset.resend);
    if (operation) return sendMine(operation.text, operation.report, operation);
    return;
  }
  if (el = t.closest('[data-show]')) {
    state.show = el.dataset.show;
    document.querySelectorAll('[data-show]').forEach(function (b) {
      return b.classList.toggle('on', b === el);
    });
    return renderMap();
  }
  if (el = t.closest('[data-zoom]')) {
    if (kmap) kmap.setLevel(kmap.getLevel() - +el.dataset.zoom, {
      animate: true
    });
    return;
  }
  if (t.closest('#areaSearch')) {
    state.area = kmap && keyword() ? kmap.getBounds() : null;
    return reloadPlaces();
  }
  if (t.closest('#secondaryDetailClose')) return closePlaceDetail(true);
  if (t.closest('#detailClose')) return closePlaceDetail();
  if (t.closest('#chatClose')) {
    closeChatSocket();
    $('#chat').classList.remove('open');
    $('#layout').classList.remove('chat-open');
    return relayoutMap();
  }
  if (el = t.closest('[data-open]')) {
    state.star = 0;
    renderStars();
    $('#reviewForm').reset();
    return $('#' + el.dataset.open).classList.add('open');
  }
  if (el = t.closest('[data-star]')) {
    state.star = +el.dataset.star;
    return renderStars();
  }
  if (el = t.closest('[data-review-edit]')) return openReviewEdit(el.dataset.reviewEdit);
  if (el = t.closest('[data-review-del]')) return deleteMyReview(el.dataset.reviewDel);
  if (t.closest('[data-close]') || t.classList.contains('modal')) document.querySelectorAll('.modal.open').forEach(function (m) {
    return m.classList.remove('open');
  });
});
function renderStars() {
  document.querySelectorAll('#starInput button, #editStarInput button').forEach(function (b) {
    return b.classList.toggle('on', +b.dataset.star <= state.star);
  });
}
$('#reviewForm').addEventListener('submit', function (e) {
  e.preventDefault();
  var f = byId(state.selected);
  var content = $('#reviewContent').value.trim();
  var photo = $('#reviewPhoto').files[0];
  if (!f || !isFood(f)) return;
  if (!state.star) return showNotice('별점을 1~5점 중에서 골라 주세요.');
  if (!content) return showNotice('리뷰 내용을 입력해 주세요.');
  if (photo && photo.type !== 'image/jpeg' && photo.type !== 'image/png') return showNotice('리뷰 사진은 JPG 또는 PNG 파일만 등록할 수 있어요.');
  if (photo && photo.size > 2 * 1024 * 1024) return showNotice('리뷰 사진은 2MB 이하로 선택해 주세요.');
  var data = new FormData();
  data.append('score', state.star);
  data.append('content', content);
  if (photo) data.append('photo', photo);
  var submit = $('#reviewForm button[type=submit]');
  submit.disabled = true; // 두 번 눌러도 한 번만 보낸다
  fetch("".concat(AUTH.path, "/review/api/facilities/").concat(f.facilityId), {
    method: 'POST',
    body: data
  }).then(function (res) {
    return res.json().catch(function () {
      return {};
    }).then(function (d) {
      if (!res.ok) throw new Error(d.message || '');
      return d;
    });
  }).then(function (summary) {
    f.rate = summary.averageRating;
    f.review = summary.reviewCount;
    $('#reviewModal').classList.remove('open');
    renderAll(); // 별점과 리뷰 수, 목록을 저장된 값으로 다시 그린다
    if (summary.earnedPoint > 0) showNotice("\uB9AC\uBDF0\uB97C \uB4F1\uB85D\uD588\uC5B4\uC694. ".concat(summary.earnedPoint.toLocaleString(), "P\uB97C \uBC1B\uC558\uC5B4\uC694."));
  }).catch(function (err) {
    return showNotice(err.message || '리뷰를 저장하지 못했어요. 잠시 후 다시 시도해 주세요.');
  }).finally(function () {
    submit.disabled = false;
  });
});
$('#chatForm').addEventListener('submit', function (e) {
  e.preventDefault();
  var text = $('#chatText').value.trim();
  if (!text) return;
  sendMine(text, null);
  $('#chatText').value = '';
});
$('#filterRow').addEventListener('scroll', updateFilterNav);
window.addEventListener('resize', function () {
  updateFilterNav();
  relayoutMap();
});
$('#searchInput').addEventListener('input', function () {
  $('#areaSearch').hidden = !keyword(); // 검색어가 있을 때만 '이 지역에서 검색'을 보인다
  clearTimeout(searchTimer);
  searchTimer = setTimeout(function () {
    if (!keyword()) state.area = null;
    var searching = !!keyword();
    reloadPlaces().then(function (applied) {
      if (applied && searching) fitMap();
    });
  }, 300);
});

// 지도를 옮기거나 확대하면 그 영역의 시설을 다시 읽는다. 검색 중에는 조건이 같아 읽지 않는다
if (kmap) kakao.maps.event.addListener(kmap, 'idle', function () {
  if (Date.now() < ignoreIdleUntil) return;
  clearTimeout(idleTimer);
  idleTimer = setTimeout(function () {
    if (placesQuery() !== lastQuery) reloadPlaces();
  }, 400);
});

// 주소 값으로 첫 화면 정하기
// /map?mode=park 는 주차장찾기, /map?place=R-1 은 그 시설 상세 (음식점 업체의 '매장 페이지 보기'가 이 주소로 옴)
var startPlace = document.body.dataset.startPlace;
var startViewPath = new URLSearchParams(location.search).get('source') === 'share' ? 'ETC' : null;
var startMode = document.body.dataset.startMode === 'park' ? 'park' : 'food';
renderFilters();
renderAll();
loadFavoriteIds();
var initialNavigation = placeNavigation;
window.addEventListener('popstate', restorePlaceFromUrl);
fetchLinkedPlace(startPlace).catch(function () {
  return null;
}).then(function (place) {
  if (initialNavigation === placeNavigation) {
    if (place) {
      // 주소로 연 시설이 지금 영역에 들도록 지도를 먼저 옮긴다
      setPlaces([place]);
      state.selected = place.id;
      if (startViewPath === 'ETC') recordFacilityView(place, startViewPath); // 공유 링크로 처음 연 조회는 기타 경로로 집계한다
      if (kmap && place.lat != null && place.lng != null) kmap.setCenter(latLngOf(place));
    } else if (startPlace) {
      showNotice('찾을 수 없는 시설이에요. 지도에서 다시 골라 주세요.');
    }
  }
  return loadPlaces();
}).then(function () {
  crowdReadAt = nowTime();
  setInterval(reloadPlaces, 60000);
  setInterval(expireParkingPlaces, 1000);
  if (initialNavigation !== placeNavigation) {
    renderAll();
  } else if (state.selected) {
    select(state.selected, true);
  } else if (startMode === 'park') {
    setMode('park', true);
  } else {
    renderAll();
  }
}).catch(function () {
  $('#placeList').innerHTML = '<li class="empty">시설 정보를 불러오지 못했어요.<br>잠시 후 다시 시도해 주세요.</li>';
});
