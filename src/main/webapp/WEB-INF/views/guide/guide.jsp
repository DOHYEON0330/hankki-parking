<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="이용 안내" />
<c:set var="menu" value="guide" />
<!DOCTYPE html>
<html lang="ko">
<head>
<%@ include file="/WEB-INF/views/inc/user-head.jsp" %>
	<link rel="stylesheet" href="${path}/resources/css/post/post.css?v=${ver}">
</head>
<body class="sub">

<%@ include file="/WEB-INF/views/inc/header.jsp" %>

<%-- 이용 안내: 요구분석서와 기능명세서의 규칙을 이용자에게 알기 쉽게 보여 줌 --%>
<main class="sub-wrap">

	<div class="page-head">
		<div>
			<h1>이용 안내</h1>
			<p>식당을 고르면서 주변 주차장도 함께 찾을 수 있어요. 화면에 보이는 정보가 어디서 왔는지 알려 드려요.</p>
		</div>
		<a href="${path}/map" class="btn primary">지도에서 찾기</a>
	</div>

	<div class="guide-grid">

		<section class="card guide-card wide">
			<h2>정보는 세 곳에서 와요</h2>
			<div class="source-row">
				<div><span class="src api">공식</span><b>공식 기본정보</b><p>공공데이터에서 받은 주소, 운영시간, 주차면 수 같은 기본 정보예요.</p></div>
				<div><span class="src owner">업체</span><b>업체 입력</b><p>승인된 업체가 직접 입력한 메뉴, 소식, 주차 현황이에요.</p></div>
				<div><span class="src">회원</span><b>회원 제보</b><p>그룹톡에서 회원이 알려 준 혼잡도, 대기시간, 자리 여부예요.</p></div>
			</div>
			<p class="help">세 정보는 서로 덮어쓰지 않고 따로 보여 줘요. 정보가 없으면 '정보 없음'으로 보여 주고, 0으로 바꾸지 않아요.</p>
		</section>

		<section class="card guide-card">
			<h2>혼잡도</h2>
			<ul>
				<li>식당은 여유, 보통, 혼잡으로 알려 줘요.</li>
				<li>주차장 혼잡도는 자리가 차 있는 정도예요. 업체 현황의 점유율로 서버가 정해요. (40% 미만 여유, 80% 미만 보통, 80% 이상 혼잡)</li>
				<li>회원 제보는 최근 20분 안의 것만, 한 회원당 가장 최근 제보 하나만 세요.</li>
				<li>회원이 고른 체감 혼잡도는 점유율 혼잡도와 섞지 않고 따로 보여 줘요.</li>
			</ul>
		</section>

		<section class="card guide-card">
			<h2>주차 현황</h2>
			<ul>
				<li>업체가 자리별 상태, 빈자리 수, 빈자리 있음·없음 중 한 가지 방식으로 알려 줘요.</li>
				<li>마지막 갱신 후 20분이 지나면 현황을 숨기고, 마지막 갱신 시각만 보여 줘요.</li>
				<li>도면이 없는 주차장도 빈자리 수나 있음·없음은 볼 수 있어요.</li>
			</ul>
		</section>

		<section class="card guide-card">
			<h2>그룹톡과 현장 제보</h2>
			<ul>
				<li>식당과 주차장마다 채팅방이 있어요. 장소 정보를 나누는 곳이에요.</li>
				<li>글은 300자까지 쓸 수 있고, 최근 30일 내역을 볼 수 있어요.</li>
				<li>같은 항목은 10분에 한 번 제보로 인정돼요.</li>
				<li>'GPS 통과'는 제보할 때 시설 150m 안에 있었다는 참고 표시예요. 실제 방문을 보증하지는 않아요.</li>
				<li>위치는 제보할 때 한 번만 확인하고, 계속 추적하지 않아요.</li>
			</ul>
		</section>

		<section class="card guide-card">
			<h2>포인트</h2>
			<ul>
				<li>리뷰를 쓰거나 현장 제보가 인정되면 포인트가 지급돼요.</li>
				<li>지급량과 한도는 관리자가 정해요.</li>
				<li>관리자가 지급을 취소하면 잔액이 0보다 작아질 수 있어요. 이후 지급되는 포인트로 다시 채워져요.</li>
			</ul>
		</section>

		<section class="card guide-card wide">
			<h2>누가 무엇을 할 수 있나요</h2>
			<div class="tbl-wrap">
				<table class="scope-tbl">
					<thead>
						<tr><th></th><th>비회원</th><th>회원</th><th>차단된 회원</th></tr>
					</thead>
					<tbody>
						<tr><th>지도, 검색, 상세 보기</th><td>가능</td><td>가능</td><td>가능</td></tr>
						<tr><th>리뷰, 게시글, 댓글, 그룹톡 읽기</th><td>가능</td><td>가능</td><td>가능</td></tr>
						<tr><th>리뷰, 게시글, 댓글 쓰기</th><td>-</td><td>가능</td><td>-</td></tr>
						<tr><th>그룹톡 채팅, 현장 제보</th><td>-</td><td>가능</td><td>-</td></tr>
						<tr><th>건의 쓰기</th><td>-</td><td>가능</td><td>가능</td></tr>
						<tr><th>비공개 건의 보기</th><td>-</td><td>내가 쓴 것만</td><td>내가 쓴 것만</td></tr>
					</tbody>
				</table>
			</div>
		</section>

		<section class="card guide-card wide">
			<h2>식당이나 주차장을 운영하시나요?</h2>
			<p>회원가입 후 마이페이지의 업체 신청에서 담당 시설을 고르면, 관리자가 확인한 뒤 업체 권한을 드려요. 한 계정은 한 업체에만 연결돼요.</p>
			<div class="btns"><a href="${path}/member/mypage?tab=apply" class="btn line">업체 신청하기</a></div>
		</section>

	</div>

</main>

</body>
</html>
