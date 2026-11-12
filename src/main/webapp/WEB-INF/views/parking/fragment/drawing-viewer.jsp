<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%--
  선택한 주차장의 활성 데이터만 전달한다. drawingDtoList는 층 순서로 정렬한다.
  drawingDtoList, groupDtoList, elementDtoList, elementTypeDtoList: 편집 화면과 동일한 DTO.
  spaceStatusByElementId: Map<String, String>. 키는 elementId, 값은 AVAILABLE / OCCUPIED.
  statusValidUntilMillis: 이 업체 현황이 만료되는 시각(epoch milliseconds).
  상태 또는 유효 시각이 없으면 도면을 유지하고 주차면에 '미확인'을 표시한다.
--%>
<jsp:useBean id="parkingViewerNow" class="java.util.Date" scope="page" />
<style>
.parking-viewer {
	color: #182235;
	font: inherit;
	min-width: 0;
}

.parking-viewer h3 {
	margin: 0 0 .65rem;
	font-size: 1rem;
}

.parking-viewer details {
	margin: .5rem 0;
	border: 1px solid #d5dce4;
	border-radius: 8px;
}

.parking-viewer summary {
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: .65rem .8rem;
	cursor: pointer;
	font-weight: 600;
}

.parking-viewer .pv-zoom-button {
	padding: 4px 9px;
	border: 1px solid #d5dce4;
	border-radius: 6px;
	background: #fff;
	color: #344054;
	font: inherit;
	font-size: 12px;
	font-weight: 500;
}

.parking-viewer .pv-zoom-button:hover,
.parking-viewer .pv-zoom-button:focus-visible {
	border-color: #2f6fed;
	color: #2f6fed;
	outline: none;
}

.parking-viewer .pv-scroll {
	max-width: 100%;
	overflow: auto;
}

.parking-viewer svg {
	display: block;
    max-width: 100%;
    height: auto;  
	background: #f5f7fa;
}

.parking-viewer text {
	text-anchor: middle;
	dominant-baseline: central;
	fill: #182235;
}

.parking-viewer .pv-other {
	fill: #e4eaf2;
	stroke: #8191a2;
}

.parking-viewer .pv-unknown {
	fill: #fff;
	stroke: #8491a1;
}

.parking-viewer .pv-free {
	fill: #e7f1ff;
	stroke: #3b6ec9;
}

.parking-viewer .pv-busy {
	fill: #ffd4cc;
	stroke: #c23b2e;
}

.parking-viewer .pv-kind-dis { fill: #2f6fed; }
.parking-viewer .pv-kind-ev { fill: #e08a12; }

.parking-viewer .pv-kind-key {
	display: flex;
	flex-wrap: wrap;
	gap: 12px;
	margin: 0 0 .65rem;
	font-size: 12px;
	color: #526076;
}

.parking-viewer .pv-kind-key i {
	display: inline-block;
	width: 14px;
	height: 4px;
	margin-right: 4px;
	vertical-align: 2px;
}

.parking-viewer .pv-kind-key .dis i { background: #2f6fed; }
.parking-viewer .pv-kind-key .ev i { background: #e08a12; }

.parking-viewer .pv-blocked {
	fill: #dfe3e9;
	stroke: #758092;
}

@keyframes pv-status-expired {
	to { visibility: hidden; }
}
.parking-viewer .pv-current {
	animation: pv-status-expired 0s step-end forwards;
}
</style>
<section class="parking-viewer" aria-label="주차장 도면과 주차면 현황">
	<h3>층별 도면 · 주차면 현황</h3>
	<p class="pv-kind-key"><span class="dis"><i></i>장애인 위 파란 줄</span><span class="ev"><i></i>전기차 위 주황 줄</span></p>
	<c:if test="${empty drawingDtoList}">
		<p>등록된 도면이 없습니다.</p>
	</c:if>
	<c:forEach var="pvFloor" items="${drawingDtoList}" varStatus="pvIndex">
		<details ${pvIndex.first ? 'open' : ''}>
			<summary>
				<span><c:out value="${pvFloor.floorName}" /></span>
				<button type="button" class="pv-zoom-button" data-drawing-zoom="${pvFloor.floorName}" aria-label="${pvFloor.floorName} 도면 크게 보기">🔎</button>
			</summary>
			<div class="pv-scroll" tabindex="0" aria-label="층 도면 스크롤 영역">
				<svg xmlns="http://www.w3.org/2000/svg" role="img"
					width="${pvFloor.width}" height="${pvFloor.height}"
					viewBox="0 0 ${pvFloor.width} ${pvFloor.height}">
                    <title><c:out value="${pvFloor.floorName}" /> 주차장 도면</title>
                    <c:forEach var="pvItem" items="${elementDtoList}">
                        <c:if
							test="${pvItem.drawingId eq pvFloor.drawingId}">
                            <c:set var="pvGroup" value="${null}" />
                            <c:if
								test="${not empty pvItem.drawingGroupId}">
                                <c:forEach var="pvCandidate"
									items="${groupDtoList}">
                                    <c:if
										test="${pvCandidate.drawingGroupId eq pvItem.drawingGroupId and pvCandidate.drawingId eq pvFloor.drawingId}">
                                        <c:set var="pvGroup"
											value="${pvCandidate}" />
                                    </c:if>
                                </c:forEach>
                            </c:if>
                            <c:set var="pvType" value="${null}" />
                            <c:forEach var="pvCandidateType"
								items="${elementTypeDtoList}">
                                <c:if
									test="${pvCandidateType.elementTypeId eq pvItem.elementTypeId}">
                                    <c:set var="pvType"
										value="${pvCandidateType}" />
                                </c:if>
                            </c:forEach>
                            <c:if
								test="${empty pvItem.drawingGroupId or not empty pvGroup}">
                                <%-- 그룹 내부 좌표의 원점은 편집기 그룹 테두리(1px)의 안쪽이다. --%>
                                <g
									<c:if test="${not empty pvGroup}">transform="translate(${pvGroup.posX} ${pvGroup.posY}) rotate(${pvGroup.angle} ${pvGroup.width / 2} ${pvGroup.height / 2}) translate(1 1)"</c:if>>
                                    <g
									transform="translate(${pvItem.posX} ${pvItem.posY}) rotate(${pvItem.angle} ${pvItem.width / 2} ${pvItem.height / 2})">
                                        <c:choose>
                                            <c:when
										test="${pvType.elementCode eq 'space' or not empty pvItem.spaceType}">
                                                <rect class="pv-unknown"
											width="${pvItem.width}" height="${pvItem.height}" rx="4" />
                                                <text
											x="${pvItem.width / 2}" y="${pvItem.height * 0.67}"
											font-size="10">미확인</text>
                                                <c:set var="pvStatus"
											value="${spaceStatusByElementId[pvItem.elementId]}" />
                                                <c:set var="pvLabel" value="" />
                                                <c:set var="pvClass" value="" />
                                                <c:if test="${statusValidUntilMillis gt parkingViewerNow.time and pvStatus eq 'AVAILABLE'}">
                                                    <c:set var="pvLabel" value="빈자리" />
                                                    <c:set var="pvClass" value="pv-free" />
                                                </c:if>
                                                <c:if test="${statusValidUntilMillis gt parkingViewerNow.time and pvStatus eq 'OCCUPIED'}">
                                                    <c:set var="pvLabel" value="사용 중" />
                                                    <c:set var="pvClass" value="pv-busy" />
                                                </c:if>
                                                <c:if test="${statusValidUntilMillis gt parkingViewerNow.time and pvStatus eq 'UNAVAILABLE'}">
                                                    <c:set var="pvLabel" value="이용 불가" />
                                                    <c:set var="pvClass" value="pv-blocked" />
                                                </c:if>
                                                <c:if test="${not empty pvLabel}">
                                                    <g
												class="pv-current"
												style="animation-delay: ${statusValidUntilMillis - parkingViewerNow.time}ms">
                                                        <rect
												class="${pvClass}"
												width="${pvItem.width}" height="${pvItem.height}" rx="4" />
                                                        <text
												x="${pvItem.width / 2}" y="${pvItem.height * 0.67}"
												font-size="10">${pvLabel}</text>
                                                    </g>
                                                </c:if>
                                                <c:if test="${pvItem.spaceType eq 'DIS' or pvItem.spaceType eq 'EV'}">
                                                    <rect class="pv-kind ${pvItem.spaceType eq 'DIS' ? 'pv-kind-dis' : 'pv-kind-ev'}"
												x="3" y="3" width="${pvItem.width - 6}" height="4" rx="1" />
                                                </c:if>
                                                <text
											x="${pvItem.width / 2}" y="${pvItem.height * 0.34}"
											font-size="11">
                                                    <c:if test="${pvItem.spaceType eq 'DIS'}">♿ </c:if>
                                                    <c:if test="${pvItem.spaceType eq 'EV'}">⚡ </c:if>
                                                    <c:choose>
                                                        <c:when
												test="${not empty pvGroup}">
												<c:out value="${pvGroup.groupName}" />-<c:out
													value="${pvItem.spaceNumber}" />
											</c:when>
                                                        <c:otherwise>
												<c:out value="${pvItem.displayName}" default="주차면" />
											</c:otherwise>
                                                    </c:choose>
                                                </text>
                                            </c:when>
                                            <c:otherwise>
                                                <rect class="pv-other"
											width="${pvItem.width}" height="${pvItem.height}" rx="3" />
                                                <text
											x="${pvItem.width / 2}" y="${pvItem.height / 2}"
											font-size="11">
                                                    <c:choose>
                                                        <c:when
												test="${pvType.elementCode eq 'arrow'}">→</c:when>
                                                        <c:when
												test="${not empty pvItem.displayName}">
												<c:out value="${pvItem.displayName}" />
											</c:when>
                                                        <c:otherwise>
												<c:out value="${pvType.elementName}" />
											</c:otherwise>
                                                    </c:choose>
                                                </text>
                                            </c:otherwise>
                                        </c:choose>
                                    </g>
                                </g>
                            </c:if>
                        </c:if>
                    </c:forEach>
                </svg>
			</div>
		</details>
	</c:forEach>
</section>
