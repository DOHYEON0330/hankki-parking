<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
				<section class="business-card">
					<div class="card-head">
						<c:if test="${fdto.facilityType eq 'PARKING'}">
							<h2>내 주차장 정보</h2>
							<c:if test="${not empty pdto.updatedAt}"><span class="help">최종 수정 <c:out value="${pdto.updatedAt}"/></span></c:if>
						</c:if>
						<c:if test="${fdto.facilityType eq 'RESTAURANT'}">
							<h2>내 식당 정보</h2>						
						</c:if>
						<%-- <span class="help">최종 수정 ${fdto.updatedAt}</span> --%>
					</div>
					<div class="info-field-grid">
						<div class="info-field">
							<label for="facilityName">이름</label><input id="facilityName"
								name="facilityName" type="text" value="<c:out value='${fdto.facilityName}'/>" required>
						</div>
						<div class="info-field">
							<label for="phone">연락처</label><input id="phone" name="phone"
								type="text" value="<c:out value='${fdto.phone}'/>">
						</div>
						<div class="info-field info-wide">
							<label for="address">주소</label><input id="address"
								type="text" value="<c:out value='${fdto.address}'/>" readonly>
						</div>
						<c:if test="${fdto.facilityType eq 'PARKING'}">
							<div class="info-field">
								<label for="feeDescription">기본 요금 안내</label><input
									id="feeDescription" name="feeDescription" type="text"
									value="<c:out value='${pdto.feeText}'/>">
							</div>
							<div class="info-field info-wide">
								<label for="description">이용 안내</label>
								<textarea id="description" name="description" rows="3"><c:out value="${pdto.guideText}"/></textarea>
							</div>
						</c:if>
						<c:if test="${facilityType eq 'restaurant'}">
							<div class="info-field">
								<label for="">업종</label><input id="" name="" type="text" value="">
							</div>
							<div class="info-field">
								<select>
									<option></option>
									<option></option>
								</select>
							</div>
							<div class="info-field info-wide">
								<label for="description">식당 소개</label>
								<textarea id="description" name="description" rows="3"></textarea>
							</div>
						</c:if>
						
					</div>
				</section>