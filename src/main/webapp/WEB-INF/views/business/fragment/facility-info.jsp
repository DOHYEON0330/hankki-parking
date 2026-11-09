<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
				<section class="business-card">
					<div class="card-head">
						<c:if test="${fdto.facilityType eq 'PARKING'}">
							<h2>내 주차장 정보</h2>						
						</c:if>
						<c:if test="${fdto.facilityType eq 'RESTAURANT'}">
							<h2>내 식당 정보</h2>						
						</c:if>
						<span class="help">최종 수정 ${fdto.updatedAt}</span>
					</div>
					<div class="info-field-grid">
						<div class="info-field">
							<label for="facilityName">이름</label><input id="facilityName"
								name="facilityName" type="text" value="${fdto.facilityName}" required>
						</div>
						<div class="info-field">
							<label for="phone">연락처</label><input id="phone" name="phone"
								type="text" value="${fdto.phone }">
						</div>
						<div class="info-field info-wide">
							<label for="address">주소</label><input id="address" name="address"
								type="text" value="${fdto.address}">
						</div>
						<c:if test="${facilityType eq 'parking'}">
							<div class="info-field">
								<label for="feeDescription">기본 요금 안내</label><input
									id="feeDescription" name="feeDescription" type="text"
									value="10분 300원 · 1일 최대 15,000원">
							</div>
							<div class="info-field info-wide">
								<label for="description">이용 안내</label>
								<textarea id="description" name="description" rows="3">입구는 건물 동쪽에 있어요. 주말 오후에는 입차 대기가 있을 수 있어요.</textarea>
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