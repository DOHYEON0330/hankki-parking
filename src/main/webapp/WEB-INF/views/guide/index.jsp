<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>이용안내 | 한끼주차</title>
    <link rel="icon" href="<c:url value='/resources/favicon.svg'/>">
    <link rel="stylesheet" href="<c:url value='/resources/css/common/layout.css'/>">
    <link rel="stylesheet" href="<c:url value='/resources/css/common/components.css'/>">
</head>
<body class="content-page">
    <%@ include file="/WEB-INF/views/inc/header.jsp" %>
    <main class="sub-wrap guide-wrap">
        <section class="guide-hero">
            <span class="eyebrow">HOW TO USE HANKKI</span>
            <h2>한끼주차 이용 안내</h2>
            <p>맛집을 찾고, 주변 주차 정보를 확인하고, 현장 이용자와 정보를 나눠보세요.</p>
            <a class="button button-primary" href="<c:url value='/'/>">지도에서 둘러보기 <span aria-hidden="true">→</span></a>
        </section>

        <section class="guide-section">
            <div class="section-heading"><span class="section-number">01</span><div><h3>한끼주차는 어떤 서비스인가요?</h3><p>식당과 주차장 정보를 한 곳에서 함께 탐색하는 지도 서비스입니다.</p></div></div>
            <div class="guide-grid guide-grid--three">
                <article class="guide-card"><span class="guide-icon icon-orange" aria-hidden="true">🍴</span><h4>맛집 찾기</h4><p>지역과 검색어로 식당을 찾고 주소, 평점, 리뷰 등 기본 정보를 확인할 수 있어요.</p></article>
                <article class="guide-card"><span class="guide-icon icon-blue" aria-hidden="true">P</span><h4>주차장 찾기</h4><p>주변 주차장의 위치와 운영시간, 요금, 주차 가능 정보를 살펴볼 수 있어요.</p></article>
                <article class="guide-card"><span class="guide-icon icon-green" aria-hidden="true">☏</span><h4>현장 정보 나누기</h4><p>시설별 그룹톡에서 이용자끼리 질문하고 현장 상황을 공유할 수 있어요.</p></article>
            </div>
        </section>

        <section class="guide-section">
            <div class="section-heading"><span class="section-number">02</span><div><h3>정보는 어디서 오나요?</h3><p>시설 기본 정보와 이용자 제보를 함께 확인해 주세요.</p></div></div>
            <div class="source-card">
                <div class="source-row"><span class="source-label">시설 정보</span><p>주소, 위치, 운영시간, 요금 등은 등록된 시설 정보와 연동 가능한 공개 자료를 기준으로 제공합니다.</p></div>
                <div class="source-row"><span class="source-label">시연 화면</span><p>현재 개발 화면의 일부 맛집·주차장 데이터는 기능 확인을 위한 예시 데이터입니다.</p></div>
                <div class="source-row"><span class="source-label">현장 정보</span><p>그룹톡의 메시지와 제보는 이용자가 작성한 정보이며, 실제 현장과 차이가 있을 수 있습니다.</p></div>
            </div>
        </section>

        <section class="guide-section">
            <div class="section-heading"><span class="section-number">03</span><div><h3>주차 가능 정보 확인하기</h3><p>전체 주차면 중 현재 비어 있는 면의 비율로 혼잡도를 보여줍니다.</p></div></div>
            <div class="crowd-guide">
                <div class="crowd-item"><span class="crowd-dot crowd-free"></span><div><strong>여유</strong><p>빈자리가 비교적 많은 상태</p></div></div>
                <div class="crowd-item"><span class="crowd-dot crowd-mid"></span><div><strong>보통</strong><p>빈자리와 이용 중인 자리가 함께 있는 상태</p></div></div>
                <div class="crowd-item"><span class="crowd-dot crowd-busy"></span><div><strong>혼잡</strong><p>빈자리가 적어 만차에 가까운 상태</p></div></div>
            </div>
            <p class="guide-footnote">주차 정보는 수신 시각 이후 현장 상황에 따라 달라질 수 있습니다. 도면의 자리별 정보가 제공되지 않는 주차장은 전체 가능 대수 기준으로 표시됩니다.</p>
        </section>

        <section class="guide-section">
            <div class="section-heading"><span class="section-number">04</span><div><h3>그룹톡과 현장 제보</h3><p>선택한 맛집 또는 주차장에 대한 대화를 확인하고 정보를 보탤 수 있습니다.</p></div></div>
            <div class="howto-card">
                <ol class="steps">
                    <li><span>1</span><div><strong>시설 선택</strong><p>지도나 목록에서 대화할 맛집 또는 주차장을 선택합니다.</p></div></li>
                    <li><span>2</span><div><strong>그룹톡 열기</strong><p>시설 정보에 연결된 그룹톡으로 이동해 질문과 답변을 확인합니다.</p></div></li>
                    <li><span>3</span><div><strong>현장 제보 작성</strong><p>현장 제보는 해당 시설 반경 150m 이내에서 GPS 인증 후 작성할 수 있습니다.</p></div></li>
                </ol>
                <div class="login-hint"><strong>참여 기능은 로그인 후 이용할 수 있어요.</strong><p>비회원은 게시글, 리뷰, 그룹톡을 읽을 수 있고 작성·수정은 할 수 없습니다.</p></div>
            </div>
        </section>

        <section class="guide-section">
            <div class="section-heading"><span class="section-number">05</span><div><h3>페이지별 이용 권한</h3><p>로그인 전에도 공개 정보를 확인할 수 있습니다.</p></div></div>
            <div class="table-scroll"><table class="scope-table"><thead><tr><th>기능</th><th>비회원</th><th>일반 회원</th></tr></thead><tbody>
                <tr><th>지도·시설 상세 조회</th><td><span class="scope-yes">조회 가능</span></td><td><span class="scope-yes">조회 가능</span></td></tr>
                <tr><th>커뮤니티·리뷰 열람</th><td><span class="scope-yes">공개 글 조회</span></td><td><span class="scope-yes">조회 가능</span></td></tr>
                <tr><th>게시글·리뷰 작성 및 수정</th><td><span class="scope-no">로그인 필요</span></td><td><span class="scope-yes">작성 가능</span></td></tr>
                <tr><th>그룹톡 참여·메시지 작성</th><td><span class="scope-no">로그인 필요</span></td><td><span class="scope-yes">작성 가능</span></td></tr>
                <tr><th>건의 작성·내 비공개 건의 조회</th><td><span class="scope-no">로그인 필요</span></td><td><span class="scope-yes">작성자 본인</span></td></tr>
            </tbody></table></div>
        </section>
    </main>
    <footer class="site-footer"><span>한끼주차</span><span>맛있는 식사도, 편한 주차도</span></footer>
</body>
</html>
