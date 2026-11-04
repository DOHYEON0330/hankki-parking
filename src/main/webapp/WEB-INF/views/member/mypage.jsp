<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
    <title>마이페이지 | 한끼주차</title>
    <link rel="icon" href="<c:url value='/resources/favicon.svg'/>">
    <link rel="stylesheet" href="<c:url value='/resources/css/common/layout.css'/>">
    <link rel="stylesheet" href="<c:url value='/resources/css/common/components.css'/>">
    <link rel="stylesheet" href="<c:url value='/resources/css/member/mypage.css'/>">
</head>
<body class="content-page">
    <%@ include file="/WEB-INF/views/inc/header.jsp" %>
    <main class="sub-wrap mypage-wrap">
        <aside class="mypage-side">
            <div class="mypage-user">
                <span class="mypage-avatar"><c:choose><c:when test="${not empty myPage.member.profilePath}"><img src="<c:url value='${myPage.member.profilePath}'/>" alt="프로필 사진"></c:when><c:otherwise><c:out value="${fn:substring(myPage.member.nickname, 0, 1)}"/></c:otherwise></c:choose></span>
                <div><strong><c:out value="${myPage.member.nickname}"/></strong><span><c:out value="${myPage.member.loginId}"/> · 일반 회원</span></div>
            </div>
            <a class="mypage-point-shortcut ${activeTab eq 'point' ? 'active' : ''}" href="<c:url value='/mypage?tab=point'/>"><span>내 포인트</span><b><c:out value="${myPage.member.pointBalance}"/>P</b></a>
            <nav class="mypage-tabs" aria-label="마이페이지 메뉴">
                <a class="${activeTab eq 'info' ? 'active' : ''}" href="<c:url value='/mypage?tab=info'/>">내 정보</a>
                <a class="${activeTab eq 'activity' ? 'active' : ''}" href="<c:url value='/mypage?tab=activity'/>">내 활동</a>
                <a class="${activeTab eq 'point' ? 'active' : ''}" href="<c:url value='/mypage?tab=point'/>">내 포인트</a>
                <a class="${activeTab eq 'apply' ? 'active' : ''}" href="<c:url value='/mypage?tab=apply'/>">업체 신청</a>
                <a class="${activeTab eq 'withdraw' ? 'active' : ''}" href="<c:url value='/mypage?tab=withdraw'/>">회원탈퇴</a>
            </nav>
            <form class="mypage-logout" action="<c:url value='/logout'/>" method="post"><button type="submit">로그아웃</button></form>
        </aside>
        <section class="mypage-content">
            <c:choose>
                <c:when test="${activeTab eq 'info'}">
                    <header class="mypage-heading"><h2>내 정보</h2><p>계정과 연락처 정보를 확인할 수 있어요.</p></header>
                    <section class="mypage-card profile-card">
                        <div class="profile-card-heading"><span class="mypage-avatar large"><c:choose><c:when test="${not empty myPage.member.profilePath}"><img src="<c:url value='${myPage.member.profilePath}'/>" alt="프로필 사진"></c:when><c:otherwise><c:out value="${fn:substring(myPage.member.nickname, 0, 1)}"/></c:otherwise></c:choose></span><div><h3><c:out value="${myPage.member.nickname}"/></h3><p>프로필 사진이 없으면 이름 첫 글자로 표시돼요.</p></div></div>
                        <h3 class="mypage-section-title">기본 정보</h3>
                        <dl class="member-info-grid">
                            <div><dt>아이디</dt><dd><c:out value="${myPage.member.loginId}"/><small>아이디는 변경할 수 없어요.</small></dd></div>
                            <div><dt>닉네임</dt><dd><c:out value="${myPage.member.nickname}"/></dd></div>
                            <div><dt>이메일</dt><dd><c:out value="${myPage.member.email}"/></dd></div>
                            <div><dt>이름</dt><dd><c:out value="${myPage.member.memberName}"/></dd></div>
                            <div><dt>전화번호</dt><dd><c:out value="${myPage.member.phone}"/></dd></div>
                            <div><dt>가입일</dt><dd><c:out value="${myPage.member.createdAt}"/></dd></div>
                        </dl>
                        <p class="mypage-helper">가입일: <c:out value="${myPage.member.createdAt}"/> · 최근 수정: <c:out value="${myPage.member.updatedAt}"/></p>
                    </section>
                </c:when>
                <c:when test="${activeTab eq 'activity'}">
                    <header class="mypage-heading"><h2>내 활동</h2><p>내가 작성한 리뷰, 게시글, 댓글, 건의 현황이에요.</p></header>
                    <div class="activity-count-grid">
                        <article class="mypage-card activity-count"><span>리뷰</span><b><c:out value="${myPage.activity.reviewCount}"/></b><small>작성한 리뷰</small></article>
                        <article class="mypage-card activity-count"><span>게시글</span><b><c:out value="${myPage.activity.postCount}"/></b><small>작성한 게시글</small></article>
                        <article class="mypage-card activity-count"><span>댓글</span><b><c:out value="${myPage.activity.commentCount}"/></b><small>작성한 댓글</small></article>
                        <a class="mypage-card activity-count" href="<c:url value='/suggestion'/>"><span>건의</span><b><c:out value="${myPage.activity.inquiryCount}"/></b><small>작성한 건의</small></a>
                    </div>
                    
                </c:when>
                <c:when test="${activeTab eq 'point'}">
                    <header class="mypage-heading"><h2>내 포인트</h2><p>리뷰를 쓰거나 현장 제보가 인정되면 포인트가 지급돼요.</p></header>
                    <div class="point-summary-grid">
                        <article class="mypage-card"><span>현재 잔액</span><strong><c:out value="${myPage.member.pointBalance}"/>P</strong></article>
                        <article class="mypage-card"><span>이번 달 지급</span><strong class="positive">+<c:out value="${myPage.pointSummary.monthEarned}"/>P</strong></article>
                        <article class="mypage-card"><span>이번 달 사용</span><strong><c:out value="${myPage.pointSummary.monthUsed}"/>P</strong></article>
                        <article class="mypage-card"><span>이번 달 지급 취소</span><strong class="negative">-<c:out value="${myPage.pointSummary.monthCanceled}"/>P</strong></article>
                    </div>
                    <section class="mypage-card point-history">
                        <div class="mypage-card-heading"><h3>거래 내역</h3><span>최근 30건</span></div>
                        <div class="table-scroll"><table class="mypage-table"><thead><tr><th>일시</th><th>내용</th><th>종류</th><th>금액</th><th>잔액</th></tr></thead><tbody>
                            <c:forEach var="transaction" items="${myPage.pointTransactions}"><tr><td><c:out value="${transaction.processedAt}"/></td><td><c:out value="${transaction.sourceType}"/><c:if test="${not empty transaction.cancelReason}"><small><c:out value="${transaction.cancelReason}"/></small></c:if></td><td><c:choose><c:when test="${not empty transaction.originalTransactionId}">지급 취소</c:when><c:when test="${transaction.pointAmount gt 0}">지급</c:when><c:otherwise>사용</c:otherwise></c:choose></td><td class="${transaction.pointAmount gt 0 ? 'positive' : 'negative'}"><c:if test="${transaction.pointAmount gt 0}">+</c:if><c:out value="${transaction.pointAmount}"/>P</td><td><c:out value="${transaction.balanceAfter}"/>P</td></tr></c:forEach>
                        </tbody></table></div>
                        <c:if test="${empty myPage.pointTransactions}"><p class="mypage-empty">아직 포인트 거래 내역이 없어요.</p></c:if>
                        <p class="mypage-helper">지급량과 한도는 운영 정책에 따라 달라질 수 있어요.</p>
                    </section>
                </c:when>
                <c:when test="${activeTab eq 'apply'}">
                    <header class="mypage-heading"><h2>업체 신청</h2><p>운영하는 식당이나 주차장을 신청하고 심사 상태를 확인할 수 있어요.</p></header>
                    <section class="mypage-card">
                        <div class="mypage-card-heading"><h3>신청 내역</h3><span>내 계정으로 신청한 시설</span></div>
                        <c:choose><c:when test="${not empty myPage.applications}"><div class="application-list"><c:forEach var="application" items="${myPage.applications}"><article class="application-item"><div><strong><c:out value="${application.facilityName}"/></strong><span><c:out value="${application.placeType}"/> · <c:out value="${application.createdAt}"/></span></div><span class="application-status"><c:choose><c:when test="${application.approvalStatus eq 'PENDING'}">검토 대기</c:when><c:when test="${application.approvalStatus eq 'APPROVED'}">승인</c:when><c:when test="${application.approvalStatus eq 'REJECTED'}">반려</c:when><c:otherwise><c:out value="${application.approvalStatus}"/></c:otherwise></c:choose></span><c:if test="${not empty application.reviewNote}"><p><c:out value="${application.reviewNote}"/></p></c:if></article></c:forEach></div></c:when><c:otherwise><p class="mypage-empty">아직 업체 신청 내역이 없어요.</p></c:otherwise></c:choose>
                        
                    </section>
                </c:when>
                <c:otherwise>
                    <header class="mypage-heading"><h2>회원탈퇴</h2><p>탈퇴 전에 계정과 활동 정보 보관 내용을 확인해 주세요.</p></header>
                    <section class="mypage-card withdraw-card"><h3>탈퇴하면 이렇게 처리돼요</h3><ul><li>탈퇴 후에는 같은 아이디로 다시 로그인할 수 없어요.</li><li>작성한 리뷰·게시글·댓글은 유지되고 작성자는 ‘탈퇴 회원’으로 표시돼요.</li><li>포인트 거래 기록과 비공개 건의는 서비스 기록으로 보관돼요.</li><li>업체 계정은 담당 시설을 더 이상 관리할 수 없어요.</li></ul><div class="withdraw-confirm-note">회원탈퇴를 진행하면 다시 로그인할 수 없으니 내용을 확인해 주세요.</div></section>
                </c:otherwise>
            </c:choose>
        </section>
    </main>
</body>
</html>