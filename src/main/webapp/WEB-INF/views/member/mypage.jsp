<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="마이페이지" />
<c:set var="menu" value="mypage" />
<!DOCTYPE html>
<html lang="ko">
<head>
<%@ include file="/WEB-INF/views/inc/user-head.jsp" %>
	<link rel="stylesheet" href="${path}/resources/css/member/mypage.css?v=${ver}">
</head>
<body class="mypage" data-main="${path}/map" data-path="${path}" data-point="${member.pointBalance}" data-role="${sessionScope.auth.role}" data-blocked="${sessionScope.auth.blocked}">

<%@ include file="/WEB-INF/views/inc/header.jsp" %>

<main class="mp-wrap">

	<!-- 왼쪽 메뉴 -->
	<aside class="mp-side">
		<div class="mp-profile">
			<c:choose>
				<c:when test="${not empty member.profilePath}"><span class="avatar lg" style="background-image:url('${path}${fn:escapeXml(member.profilePath)}');background-size:cover;background-position:center;"></span></c:when>
				<c:otherwise><span class="avatar lg"><c:out value="${fn:substring(sessionScope.auth.nickname, 0, 1)}" /></span></c:otherwise>
			</c:choose>
			<div>
				<b><c:out value="${sessionScope.auth.nickname}" /></b>
				<span>
					<c:out value="${sessionScope.auth.id}" /> ·
					<c:choose>
						<c:when test="${sessionScope.auth.role eq 'admin'}">서비스 관리자</c:when>
						<c:when test="${sessionScope.auth.role eq 'food'}">음식점 업체</c:when>
						<c:when test="${sessionScope.auth.role eq 'park'}">주차장 업체</c:when>
						<c:otherwise>회원</c:otherwise>
					</c:choose>
					<c:if test="${sessionScope.auth.blocked}"> · 차단됨</c:if>
				</span>
			</div>
		</div>
		<div class="mp-point">
			<span>내 포인트</span>
			<b id="sidePoint">0P</b>
		</div>
		<nav class="mp-menu" id="mpMenu">
			<button type="button" data-tab="info">내 정보</button>
			<button type="button" data-tab="activity">내 활동</button>
			<button type="button" data-tab="favorites">즐겨찾기</button>
			<button type="button" data-tab="point">내 포인트</button>
			<button type="button" data-tab="apply">업체 신청</button>
			<button type="button" data-tab="withdraw">회원탈퇴</button>
		</nav>
		<!-- 로그아웃 (F-02-03) -->
		<a href="${path}/auth/logout" class="mp-logout">로그아웃</a>
	</aside>

	<section class="mp-main">

		<!-- 내 정보 (F-02-04) -->
		<div class="mp-panel" id="tab-info">
			<div class="mp-head">
				<h2>내 정보</h2>
				<p>아이디를 뺀 정보를 바꿀 수 있어요.</p>
			</div>
			<form class="card" id="infoForm" method="post" action="${path}/member/mypage/info" enctype="multipart/form-data" novalidate>
				<input type="hidden" id="infoPhotoDelFlag" name="deletePhoto" value="false">
				<div class="card-title">프로필 사진 <span class="sub">선택</span></div>
				<div class="photo-row">
					<%-- data-photo, data-initial: 되돌리기와 사진 삭제가 화면을 다시 그릴 때 쓰는 값 --%>
					<c:choose>
						<c:when test="${not empty member.profilePath}"><span class="avatar xl" id="infoAvatar" data-photo="${path}${fn:escapeXml(member.profilePath)}" data-initial="${fn:escapeXml(fn:substring(member.nickname, 0, 1))}" style="background-image:url('${path}${fn:escapeXml(member.profilePath)}');background-size:cover;background-position:center;"></span></c:when>
						<c:otherwise><span class="avatar xl" id="infoAvatar" data-photo="" data-initial="${fn:escapeXml(fn:substring(member.nickname, 0, 1))}"><c:out value="${fn:substring(member.nickname, 0, 1)}" /></span></c:otherwise>
					</c:choose>
					<div>
						<div class="photo-btns">
							<label class="btn line sm">사진 변경<input type="file" accept="image/jpeg,image/png" id="infoPhoto" name="photo" hidden></label>
							<button type="button" class="btn line sm" id="infoPhotoDel">사진 삭제</button>
						</div>
						<p class="help">사진이 없으면 이름 첫 글자로 보여요.</p>
					</div>
				</div>

				<div class="card-title">기본 정보</div>
				<div class="field-grid">
					<div class="field">
						<label for="infoId">아이디</label>
						<input type="text" id="infoId" value="${fn:escapeXml(member.loginId)}" readonly>
						<p class="help">아이디는 바꿀 수 없어요.</p>
					</div>
					<div class="field">
						<label for="infoNick">닉네임</label>
						<input type="text" id="infoNick" name="nickname" value="${fn:escapeXml(member.nickname)}" maxlength="20">
					</div>
					<div class="field">
						<label for="infoEmail">이메일</label>
						<input type="email" id="infoEmail" name="email" value="${fn:escapeXml(member.email)}">
					</div>
					<div class="field">
						<label for="infoName">이름</label>
						<input type="text" id="infoName" name="memberName" value="${fn:escapeXml(member.memberName)}" maxlength="20">
					</div>
					<div class="field">
						<label for="infoTel">전화번호</label>
						<input type="tel" id="infoTel" name="phone" value="${fn:escapeXml(member.phone)}">
					</div>
				</div>

				<div class="card-title">비밀번호 변경</div>
				<div class="field-grid">
					<div class="field">
						<label for="infoPw">새 비밀번호</label>
						<input type="password" id="infoPw" name="password" placeholder="바꾸지 않으려면 비워 두세요" autocomplete="new-password">
					</div>
					<div class="field">
						<label for="infoPw2">새 비밀번호 확인</label>
						<input type="password" id="infoPw2" autocomplete="new-password">
					</div>
				</div>
				<p class="form-error" id="infoError"><c:out value="${infoError}" /></p>

				<div class="card-foot">
					<span class="help">가입일 <c:out value="${member.createdAt}" /><c:if test="${not empty member.updatedAt}"> · 최근 수정 <c:out value="${member.updatedAt}" /></c:if></span>
					<div class="btns">
						<button type="reset" class="btn line">되돌리기</button>
						<button type="submit" class="btn primary">변경사항 저장</button>
					</div>
				</div>
			</form>
		</div>

		<!-- 내 활동 (F-25-01, F-25-03, F-25-04, F-27, F-29-02) -->
		<div class="mp-panel" id="tab-activity">
			<div class="mp-head">
				<h2>내 활동</h2>
				<p>내가 쓴 리뷰, 게시글, 댓글, 건의를 모아 보고 고칠 수 있어요.</p>
			</div>
			<div class="card">
				<div class="sub-tabs" id="actTabs">
					<button type="button" data-act="review">리뷰 <em id="cnt-review">0</em></button>
					<button type="button" data-act="post">게시글 <em id="cnt-post">0</em></button>
					<button type="button" data-act="comment">댓글 <em id="cnt-comment">0</em></button>
					<button type="button" data-act="suggest">건의 <em id="cnt-suggest">0</em></button>
				</div>
				<ul class="act-list" id="actList"></ul>
				<p class="notice" id="actHelp"></p>
			</div>
		</div>

		<!-- 시설 즐겨찾기 -->
		<div class="mp-panel" id="tab-favorites">
			<div class="mp-head">
				<h2>즐겨찾기</h2>
				<p>지도에서 저장한 식당과 주차장을 모아 볼 수 있어요.</p>
			</div>
			<div class="card">
				<div class="sub-tabs favorite-tabs" id="favoriteTabs" role="tablist" aria-label="즐겨찾기 시설 종류">
					<button type="button" class="on" data-favorite-kind="food" role="tab" aria-selected="true">식당 <em id="cnt-favorite-food">0</em></button>
					<button type="button" data-favorite-kind="park" role="tab" aria-selected="false">주차장 <em id="cnt-favorite-park">0</em></button>
				</div>
				<ul class="favorite-list" id="favoriteList"><li class="empty">즐겨찾기를 불러오는 중이에요.</li></ul>
			</div>
		</div>

		<!-- 내 포인트 (F-30-04) -->
		<div class="mp-panel" id="tab-point">
			<div class="mp-head">
				<h2>내 포인트</h2>
				<p>리뷰를 쓰거나 현장 제보가 인정되면 포인트가 지급돼요.</p>
			</div>
			<div class="stat-row">
				<div class="card stat"><span>현재 잔액</span><b id="pointNow">0P</b></div>
				<div class="card stat"><span>이번 달 지급</span><b class="plus" id="pointIn">0P</b></div>
				<div class="card stat"><span>이번 달 지급 취소</span><b class="minus" id="pointCancel">0P</b></div>
			</div>
			<div class="card">
				<div class="card-title">
					거래 내역
					<div class="period" id="period">
						<button type="button" data-period="1">1개월</button>
						<button type="button" data-period="3">3개월</button>
						<button type="button" data-period="0">전체</button>
					</div>
				</div>
				<div class="tbl-wrap">
					<table class="tbl">
						<thead>
							<tr><th>일시</th><th>내용</th><th>종류</th><th class="num">금액</th><th class="num">잔액</th></tr>
						</thead>
						<tbody id="pointRows"></tbody>
					</table>
				</div>
				<div class="card-foot"><span class="help" id="pointStatus" role="status"></span><button type="button" class="btn line sm hide" id="pointMore">더 보기</button></div>
				<p class="notice">관리자가 지급을 취소하면 잔액이 0보다 작아질 수 있어요. 이후 지급되는 포인트로 다시 채워져요.</p>
			</div>
		</div>

		<!-- 업체 신청 (F-03-01) -->
		<div class="mp-panel" id="tab-apply">
			<div class="mp-head">
				<h2>업체 신청</h2>
				<p>운영하는 식당이나 주차장을 신청하면 관리자가 확인한 뒤 업체 권한을 드려요.</p>
			</div>
			<div class="card">
				<div class="card-title">신청 상태 <span class="badge" id="applyBadge"></span></div>
				<ol class="steps" id="applySteps">
					<li>신청</li>
					<li>관리자 검토</li>
					<li>승인 또는 반려</li>
				</ol>
				<p class="apply-msg" id="applyMsg"></p>
			</div>
			<form class="card" id="applyForm" method="post" action="${path}/member/mypage/apply" novalidate>
				<input type="hidden" id="applyFacilityId" name="facilityId">
				<div class="card-title">새 신청</div>
				<div class="field">
					<label>업체 종류</label>
					<div class="seg-select" id="applyKind">
						<button type="button" data-kind="food">식당</button>
						<button type="button" data-kind="park">주차장</button>
					</div>
				</div>
				<div class="field">
					<label for="applySearch">대상 시설</label>
					<input type="text" id="applySearch" placeholder="시설 이름이나 주소로 찾기">
					<ul class="pick-list" id="applyPick"></ul>
				</div>
				<div class="field">
					<label for="applyProof">증빙 내용</label>
					<textarea id="applyProof" name="proofNote" rows="3" placeholder="사업자등록번호처럼 관리자가 확인할 내용을 적어 주세요."></textarea>
				</div>
				<ul class="rule-list">
					<li>한 계정은 한 업체에만 연결돼요.</li>
					<li>이미 다른 계정과 연결된 시설은 신청할 수 없어요.</li>
					<li>검토 중인 신청이 있으면 새로 신청할 수 없어요.</li>
				</ul>
				<div class="card-foot">
					<span class="help" id="applyPicked">선택한 시설이 없어요.</span>
					<button type="submit" class="btn primary" id="applySubmit">신청하기</button>
				</div>
			</form>
			<div class="card">
				<div class="card-title">신청 내역</div>
				<ul class="act-list" id="applyHistory"></ul>
			</div>
		</div>

		<!-- 회원탈퇴 (F-02-05) -->
		<div class="mp-panel" id="tab-withdraw">
			<div class="mp-head">
				<h2>회원탈퇴</h2>
				<p>탈퇴하기 전에 아래 내용을 확인해 주세요.</p>
			</div>
			<div class="card">
				<ul class="warn-list">
					<li><b>로그인</b>탈퇴하면 같은 아이디로 다시 로그인할 수 없어요.</li>
					<li><b>내가 쓴 글</b>리뷰, 게시글, 댓글은 지워지지 않고 작성자가 '탈퇴 회원'으로 보여요.</li>
					<li><b>포인트</b>잔액과 거래 내역은 그대로 보관돼요.</li>
					<li><b>업체 연결</b>업체 계정이었다면 연결 자료는 보관되지만 더 이상 관리할 수 없어요.</li>
					<li><b>비공개 건의</b>비공개로 쓴 건의는 탈퇴해도 비공개로 남아요.</li>
				</ul>
				<label class="check"><input type="checkbox" id="wdAgree"> 위 내용을 모두 확인했어요.</label>
				<div class="card-foot">
					<span></span>
					<button type="button" class="btn danger" id="wdBtn" disabled>회원탈퇴</button>
				</div>
				<form id="wdForm" method="post" action="${path}/member/withdraw"></form>
			</div>
		</div>

	</section>
</main>

<!-- 리뷰 수정 -->
<div class="modal" id="reviewModal">
	<form class="dialog" id="reviewForm">
		<div class="dialog-head">
			<h3>리뷰 수정 <span class="sub" id="reviewPlace"></span></h3>
			<button type="button" class="x" data-close>×</button>
		</div>
		<div class="dialog-body">
			<div class="form-row">
				<label>별점</label>
				<div class="star-input" id="starInput">
					<button type="button" data-star="1">★</button><button type="button" data-star="2">★</button><button type="button" data-star="3">★</button><button type="button" data-star="4">★</button><button type="button" data-star="5">★</button>
				</div>
			</div>
			<div class="form-row">
				<label for="reviewText">내용</label>
				<textarea rows="4" id="reviewText" maxlength="1000"></textarea>
			</div>
		</div>
		<div class="dialog-foot">
			<button type="button" class="btn line" data-close>취소</button>
			<button type="submit" class="btn primary">저장</button>
		</div>
	</form>
</div>

<!-- 댓글 수정 -->
<div class="modal" id="commentModal">
	<form class="dialog" id="commentForm">
		<div class="dialog-head">
			<h3>댓글 수정</h3>
			<button type="button" class="x" data-close>×</button>
		</div>
		<div class="dialog-body">
			<div class="form-row">
				<label for="commentText">내용</label>
				<textarea rows="3" id="commentText" maxlength="1000"></textarea>
			</div>
		</div>
		<div class="dialog-foot">
			<button type="button" class="btn line" data-close>취소</button>
			<button type="submit" class="btn primary">저장</button>
		</div>
	</form>
</div>

<!-- 확인 -->
<div class="modal" id="confirmModal">
	<div class="dialog">
		<div class="dialog-head">
			<h3 id="confirmTitle"></h3>
			<button type="button" class="x" data-close>×</button>
		</div>
		<div class="dialog-body"><p id="confirmMsg"></p></div>
		<div class="dialog-foot">
			<button type="button" class="btn line" data-close>취소</button>
			<button type="button" class="btn danger" id="confirmOk"></button>
		</div>
	</div>
</div>

<div class="toast" id="toast"></div>

<script src="${path}/resources/js/member/mypage.js?v=${ver}"></script>
</body>
</html>
