<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ko">
<head><c:set var="activeMenu" value="data"/><c:set var="pageTitle" value="데이터 수집 관리"/><%@ include file="/WEB-INF/views/admin/inc/head.jsp" %>
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin.css?v=5811686d46d7'/>">
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin-reference.css?v=99770a9133c4'/>">
<script defer src="<c:url value='/resources/js/admin/admin.js?v=ecbaee2447a3'/>"></script>
</head>
<body class="sa-app admin"><a class="sa-skip" href="#main-content">본문 바로가기</a><%@ include file="/WEB-INF/views/admin/inc/sidebar.jsp" %>
<div class="sa-workspace main"><%@ include file="/WEB-INF/views/admin/inc/header.jsp" %>
<main class="sa-main content" id="main-content" tabindex="-1"><%@ include file="/WEB-INF/views/admin/inc/messages.jsp" %>

	<section class="sa-page-head page-head">
		<div>
			<p class="sa-eyebrow">DATA</p>
			<h1>데이터 수집 관리</h1>
			<p>식당 · 주차장 기본정보의 수집 결과와 오류, 신규 시설의 중복 의심 건을 확인합니다.</p>
		</div>
	</section>

	<%-- 데이터 출처 카드 (TestMain admin/api/list.jsp) --%>
	<div class="sa-info-grid">
		<c:forEach items="${sources}" var="src">
			<section class="sa-card sa-info-card card">
				<div class="sa-card-head card-head">
					<h2>
						<c:choose>
							<c:when test="${src.sourceType eq 'RESTAURANT_API'}">식당 기본정보 API</c:when>
							<c:when test="${src.sourceType eq 'PARKING_API'}">주차장 기본정보 API</c:when>
							<c:otherwise><c:out value="${src.sourceType}" /></c:otherwise>
						</c:choose>
					</h2>
					<span class="sa-muted text-sub">추후 선정</span>
				</div>
				<table class="sa-table tbl">
					<tr>
						<th>수집 지역</th>
						<td>서울특별시 전체 (API 선정 후 확정)</td>
					</tr>
					<tr>
						<th>최근 수집</th>
						<td>- (수집 기록 저장 후 표시)</td>
					</tr>
					<tr>
						<th>원천 자료</th>
						<td>${src.rawCount}건</td>
					</tr>
					<tr>
						<th>시설로 등록</th>
						<td>${src.facilityCount}건</td>
					</tr>
					<tr>
						<th>등록되지 않은 원천</th>
						<td>${src.unregisteredCount}건 <span class="sa-muted text-sub">(정제 제외 · 아직 반영 전 포함)</span></td>
					</tr>
				</table>
			</section>
		</c:forEach>
	</div>

	<section class="sa-card card">
		<%-- 탭: 수집 이력 / 오류 · 정제 제외 / 신규 중복 의심 --%>
		<nav class="sa-tabs tabs" aria-label="데이터 수집 분류">
			<a class="${tab eq 'log' ? 'is-active' : ''}" href="<c:url value='/admin/data/list'/>">
				수집 이력
			</a>
			<a class="${tab eq 'error' ? 'is-active' : ''}" href="<c:url value='/admin/data/list?tab=error'/>">
				오류 · 정제 제외
			</a>
			<a class="${tab eq 'dup' ? 'is-active' : ''}" href="<c:url value='/admin/data/list?tab=dup'/>">
				신규 중복 의심
			</a>
		</nav>

		<div class="sa-table-scroll table-wrap">
			<c:choose>
				<c:when test="${tab eq 'error'}">
					<table class="sa-table tbl">
						<thead>
							<tr>
								<th scope="col">발생</th>
								<th scope="col">데이터</th>
								<th scope="col">유형</th>
								<th scope="col">내용</th>
							</tr>
						</thead>
						<tbody>
							<tr>
								<td colspan="4" class="sa-empty-cell">
									<div class="sa-empty empty"><strong>수집 기능과 오류 기록 방식이 정해지면 표시됩니다.</strong></div>
								</td>
							</tr>
						</tbody>
					</table>
				</c:when>
				<c:when test="${tab eq 'dup'}">
					<p class="sa-help">새로 추가된 시설 중 기존 시설과 주소 · 좌표가 같거나 가까운 건입니다. 이름이 같다는 이유만으로 중복으로 보지 않습니다.</p>
					<table class="sa-table tbl">
						<thead>
							<tr>
								<th scope="col">추가일</th>
								<th scope="col">신규 시설</th>
								<th scope="col">기존 시설</th>
								<th scope="col">거리</th>
								<th scope="col">판단 근거</th>
								<th scope="col">처리</th>
							</tr>
						</thead>
						<tbody>
							<tr>
								<td colspan="6" class="sa-empty-cell">
									<div class="sa-empty empty"><strong>중복 판단 기준(F-31-02)이 정해지면 표시됩니다.</strong></div>
								</td>
							</tr>
						</tbody>
					</table>
				</c:when>
				<c:otherwise>
					<table class="sa-table tbl">
						<thead>
							<tr>
								<th scope="col">수집 시각</th>
								<th scope="col">데이터</th>
								<th scope="col">원천 응답</th>
								<th scope="col">신규 추가</th>
								<th scope="col">건너뜀</th>
								<th scope="col">정제 제외</th>
								<th scope="col">결과</th>
							</tr>
						</thead>
						<tbody>
							<tr>
								<td colspan="7" class="sa-empty-cell">
									<div class="sa-empty empty"><strong>수집 실행 기록을 저장하기로 하면 표시됩니다.</strong></div>
								</td>
							</tr>
						</tbody>
					</table>
				</c:otherwise>
			</c:choose>
		</div>
	</section>

	</main><%@ include file="/WEB-INF/views/admin/inc/footer.jsp" %>
</div>
</body>
</html>
