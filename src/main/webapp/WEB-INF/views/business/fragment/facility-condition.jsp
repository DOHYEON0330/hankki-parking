<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<section class="business-card">
	<div class="card-head">
		<h2>시설 조건</h2>
	</div>
	<div class="condition-list">
		<c:if test="${fdto.facilityType eq 'PARKING'}">
			<label class="condition-item"><input type="checkbox" name="freeFlag" value="Y" <c:if test="${pdto.freeFlag eq 'Y'}">checked</c:if>>
				 무료 주차
			</label>
			<label class="condition-item"><input type="checkbox" name="largeCarFlag" value="Y" <c:if test="${pdto.largeCarFlag eq 'Y'}">checked</c:if>>
				 대형차 가능
			</label>
		</c:if>
	</div>
	<p class="help">무료 주차와 대형차 가능은 이 주차장에 저장된 값입니다. 전기차·장애인 전용면은 도면 편집에서 주차면마다 지정합니다.</p>
</section>