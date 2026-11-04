(function () {
    const container = document.getElementById("map");
    const detailPane = document.getElementById("facility-detail");
    const appLayout = document.querySelector(".app-layout");

    if (!container || !detailPane || !appLayout || !window.kakao || !kakao.maps) {
        console.error("지도·상세 영역 또는 Kakao Maps SDK를 찾을 수 없습니다.");
        return;
    }

    const facilities = Array.from(
        document.querySelectorAll("li[data-facility-id]")
    );

    const map = new kakao.maps.Map(container, {
        center: new kakao.maps.LatLng(37.544, 127.056),
        level: 4
    });

    const popupElement = document.createElement("section");
    popupElement.className = "facility-detail-card";
    popupElement.setAttribute("role", "region");
    popupElement.setAttribute("aria-label", "선택한 시설 정보");

    const popupHeader = document.createElement("div");
    popupHeader.className = "facility-info-popup__header";

    const popupHero = document.createElement("div");
    popupHero.className = "facility-info-popup__hero";

    const popupType = document.createElement("span");
    popupType.className = "facility-info-popup__type";

    const popupCloseButton = document.createElement("button");
    popupCloseButton.type = "button";
    popupCloseButton.className = "facility-info-popup__close";
    popupCloseButton.setAttribute("aria-label", "시설 정보 팝업 닫기");
    popupCloseButton.textContent = "×";

    const popupName = document.createElement("h3");
    popupName.className = "facility-info-popup__name";

    const popupAddress = document.createElement("p");
    popupAddress.className = "facility-info-popup__address";

    const popupSummary = document.createElement("div");
    popupSummary.className = "facility-info-popup__summary";

    const popupActions = document.createElement("div");
    popupActions.className = "facility-info-popup__actions";

    const nearbyButton = document.createElement("button");
    nearbyButton.type = "button";
    nearbyButton.className = "facility-detail-action facility-detail-action--nearby";

    const chatButton = document.createElement("button");
    chatButton.type = "button";
    chatButton.className = "facility-detail-action facility-detail-action--chat";
    chatButton.textContent = "그룹톡";

    const tabList = document.createElement("div");
    tabList.className = "facility-detail-tabs";
    tabList.setAttribute("role", "tablist");

    const tabPanel = document.createElement("section");
    tabPanel.className = "facility-detail-tab-panel";
    tabPanel.setAttribute("role", "tabpanel");

    function createDetailRow(labelText) {
        const row = document.createElement("div");
        row.className = "facility-info-popup__detail";

        const label = document.createElement("span");
        label.className = "facility-info-popup__detail-label";
        label.textContent = labelText;

        const value = document.createElement("span");
        value.className = "facility-info-popup__detail-value";
        row.append(label, value);
        return { row: row, value: value };
    }

    const ratingDetail = createDetailRow("평점");
    const hoursDetail = createDetailRow("운영시간");
    const feeDetail = createDetailRow("요금");
    const restaurantCrowdDetail = createDetailRow("혼잡도");
    const parkingCrowdDetail = createDetailRow("혼잡도");
    const parkingFreeDetail = createDetailRow("빈자리");
    const addressDetail = createDetailRow("주소");

    const basicInfoPanel = document.createElement("div");
    basicInfoPanel.className = "facility-detail-info-list";
    basicInfoPanel.append(
        ratingDetail.row,
        addressDetail.row,
        hoursDetail.row,
        feeDetail.row,
        restaurantCrowdDetail.row,
        parkingCrowdDetail.row,
        parkingFreeDetail.row
    );

    popupHeader.append(popupType, popupCloseButton);
    popupElement.append(
        popupHeader,
        popupHero,
        popupName,
        popupAddress,
        popupSummary,
        popupActions,
        tabList,
        tabPanel
    );
    popupActions.append(nearbyButton, chatButton);

    const positions = new Map();
    let selectedItem = null;

    popupCloseButton.addEventListener("click", clearSelectedFacility);
    chatButton.addEventListener("click", function () {
        if (!selectedItem || !window.HankkiChat) return;
        window.HankkiChat.open({
            facilityId: selectedItem.dataset.facilityId,
            name: selectedItem.querySelector("strong").textContent,
            type: selectedItem.dataset.type
        });
    });
    nearbyButton.addEventListener("click", function () {
        const target = nearbyButton.dataset.targetTab;
        const tab = Array.from(tabList.querySelectorAll('[role="tab"]')).find(function (button) {
            return button.dataset.tabName === target;
        });
        if (tab) tab.click();
    });

    function addDetailText(parent, tagName, className, text) {
        const element = document.createElement(tagName);
        element.className = className;
        element.textContent = text;
        parent.appendChild(element);
        return element;
    }

    function createEmptyTab(message, note) {
        const empty = document.createElement("div");
        empty.className = "facility-detail-empty";
        addDetailText(empty, "strong", "", message);
        if (note) addDetailText(empty, "p", "", note);
        return empty;
    }

    function distanceInMeters(fromItem, toItem) {
        const lat1 = Number(fromItem.dataset.lat) * Math.PI / 180;
        const lat2 = Number(toItem.dataset.lat) * Math.PI / 180;
        const dLat = lat2 - lat1;
        const dLng = (Number(toItem.dataset.lng) - Number(fromItem.dataset.lng)) * Math.PI / 180;
        const a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
            + Math.cos(lat1) * Math.cos(lat2) * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return Math.round(6371000 * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a)));
    }

    function renderNearbyFacilities(item, type) {
        const list = document.createElement("div");
        list.className = "facility-nearby-list";
        const nearby = facilities
            .filter(function (candidate) {
                return candidate !== item && candidate.dataset.type === type
                    && Number.isFinite(Number(candidate.dataset.lat))
                    && Number.isFinite(Number(candidate.dataset.lng));
            })
            .map(function (candidate) {
                return { item: candidate, distance: distanceInMeters(item, candidate) };
            })
            .sort(function (a, b) { return a.distance - b.distance; })
            .slice(0, 5);

        if (!nearby.length) return createEmptyTab("주변 시설 정보가 없습니다.", "다른 시설을 선택해 확인해 주세요.");

        nearby.forEach(function (entry) {
            const row = document.createElement("button");
            row.type = "button";
            row.className = "facility-nearby-item";
            const isParking = entry.item.dataset.type === "PARKING";
            const title = entry.item.querySelector("strong").textContent;
            const address = entry.item.querySelector(".facility-address");
            addDetailText(row, "span", "facility-nearby-icon " + (isParking ? "parking" : "restaurant"), isParking ? "P" : "🍴");
            const copy = document.createElement("span");
            copy.className = "facility-nearby-copy";
            addDetailText(copy, "strong", "", title);
            addDetailText(copy, "small", "", (address ? address.textContent : "주소 정보 없음") + " · 약 " + entry.distance + "m");
            row.appendChild(copy);
            row.addEventListener("click", function () { selectFacility(entry.item, true); });
            list.appendChild(row);
        });
        return list;
    }

    function createTabContent(tabName, item, isParking) {
        if (tabName === "기본정보") return basicInfoPanel;

        if (tabName === "주변 주차장") return renderNearbyFacilities(item, "PARKING");
        if (tabName === "주변 맛집") return renderNearbyFacilities(item, "RESTAURANT");

        if (tabName === "실시간 현황") {
            const section = document.createElement("div");
            section.className = "facility-live-status";
            const hasStatus = item.dataset.parkingFreeSpaces !== "" && item.dataset.parkingBaseSpaces !== "";
            const free = hasStatus ? Number(item.dataset.parkingFreeSpaces) : NaN;
            const total = hasStatus ? Number(item.dataset.parkingBaseSpaces) : NaN;
            const ratio = Number.isFinite(free) && Number.isFinite(total) && total > 0
                ? Math.round(free / total * 100) : null;
            const level = { LOW: "여유", MEDIUM: "보통", HIGH: "혼잡" }[item.dataset.parkingCrowd] || "정보 없음";
            addDetailText(section, "span", "facility-live-status__label", "현재 주차 현황");
            addDetailText(section, "strong", "facility-live-status__count", Number.isFinite(free) && Number.isFinite(total) && total > 0 ? free + " / " + total + "면 가능" : "빈자리 정보 없음");
            addDetailText(section, "span", "facility-live-status__badge", level);
            const track = document.createElement("div");
            track.className = "facility-live-status__track";
            const bar = document.createElement("span");
            bar.style.width = ratio === null ? "0%" : ratio + "%";
            track.appendChild(bar);
            section.appendChild(track);
            addDetailText(section, "p", "facility-detail-footnote", ratio === null ? "실시간 주차 정보가 제공되지 않습니다." : "빈자리 비율 " + ratio + "% · 수신 정보에 따라 현장과 차이가 날 수 있습니다.");
            return section;
        }

        if (tabName === "도면") {
            const section = document.createElement("div");
            section.className = "parking-drawing-preview";
            addDetailText(section, "div", "parking-drawing-level", "지상 1층 · 도면 예시");
            const grid = document.createElement("div");
            grid.className = "parking-drawing-grid";
            ["A-01", "A-02", "A-03", "A-04", "A-05", "A-06", "B-01", "B-02", "B-03", "B-04", "B-05", "B-06"].forEach(function (slot, index) {
                const space = document.createElement("span");
                space.className = "parking-space " + ([2, 7, 9].includes(index) ? "occupied" : "available");
                space.textContent = slot;
                grid.appendChild(space);
            });
            section.appendChild(grid);
            const legend = document.createElement("div");
            legend.className = "parking-drawing-legend";
            addDetailText(legend, "span", "", "🟢 빈자리");
            addDetailText(legend, "span", "", "🔴 사용 중");
            section.appendChild(legend);
            addDetailText(section, "p", "facility-detail-footnote", "실제 주차면별 정보가 아닌 화면 시연용 도면입니다.");
            return section;
        }

        if (tabName === "이용안내") {
            const list = document.createElement("div");
            list.className = "facility-detail-info-list";
            const rows = [
                ["주소", item.querySelector(".facility-address").textContent],
                ["운영시간", item.dataset.operationHours || "운영시간 정보 없음"],
                ["요금", item.dataset.feeText || "요금 정보 없음"],
                ["주차면", item.dataset.parkingBaseSpaces ? item.dataset.parkingBaseSpaces + "면" : "정보 없음"]
            ];
            rows.forEach(function (entry) {
                const row = document.createElement("div");
                row.className = "facility-info-popup__detail";
                addDetailText(row, "span", "facility-info-popup__detail-label", entry[0]);
                addDetailText(row, "span", "facility-info-popup__detail-value", entry[1]);
                list.appendChild(row);
            });
            return list;
        }

        if (tabName === "리뷰") {
            const section = document.createElement("div");
            section.className = "facility-review-preview";
            const count = Number(item.dataset.reviewCount || 0);
            const average = Number(item.dataset.averageRating || 0);
            addDetailText(section, "strong", "facility-review-score", count ? "★ " + average.toFixed(1) : "아직 리뷰가 없습니다.");
            if (count) {
                addDetailText(section, "p", "facility-detail-footnote", "리뷰 " + count + "개 · 리뷰 목록은 다음 단계에서 DB와 연결합니다.");
            } else {
                addDetailText(section, "p", "facility-detail-footnote", "첫 번째 리뷰를 남겨주세요.");
            }
            return section;
        }

        if (tabName === "메뉴") return createEmptyTab("메뉴 정보", "메뉴 데이터가 연결되면 이곳에서 확인할 수 있습니다.");
        if (tabName === "사진") return createEmptyTab("등록된 사진이 없습니다.", "사진 정보가 준비되면 여기에 표시됩니다.");
        if (tabName === "소식") return createEmptyTab("등록된 소식이 없습니다.", "시설 관련 새 소식이 있으면 이곳에 표시됩니다.");
        return createEmptyTab(isParking ? "주차장 정보" : "맛집 정보", "정보를 준비하고 있습니다.");
    }

    function renderDetailTabs(item, isParking) {
        const tabNames = isParking
            ? ["기본정보", "실시간 현황", "도면", "이용안내", "리뷰", "주변 맛집"]
            : ["기본정보", "리뷰", "메뉴", "사진", "소식", "주변 주차장"];
        tabList.replaceChildren();
        tabPanel.replaceChildren();

        tabNames.forEach(function (tabName, index) {
            const button = document.createElement("button");
            button.type = "button";
            button.className = "facility-detail-tab";
            button.textContent = tabName === "리뷰" && Number(item.dataset.reviewCount || 0) > 0
                ? "리뷰 " + Number(item.dataset.reviewCount).toLocaleString()
                : tabName;
            button.setAttribute("role", "tab");
            button.setAttribute("aria-selected", index === 0 ? "true" : "false");
            button.dataset.tabName = tabName;
            button.addEventListener("click", function () {
                Array.from(tabList.children).forEach(function (tab) {
                    const selected = tab === button;
                    tab.classList.toggle("is-active", selected);
                    tab.setAttribute("aria-selected", selected ? "true" : "false");
                });
                tabPanel.replaceChildren(createTabContent(tabName, item, isParking));
            });
            if (index === 0) button.classList.add("is-active");
            tabList.appendChild(button);
        });
        tabPanel.replaceChildren(createTabContent(tabNames[0], item, isParking));
    }

    function updateDetailVisibility(isVisible) {
        detailPane.hidden = !isVisible;
        detailPane.setAttribute("aria-hidden", isVisible ? "false" : "true");
        appLayout.classList.toggle("has-selected-facility", isVisible);
        window.requestAnimationFrame(function () {
            map.relayout();
        });
    }

    function clearSelectedFacility() {
        if (selectedItem) {
            selectedItem.classList.remove("is-selected");
            selectedItem.setAttribute("aria-pressed", "false");
            const selectedPosition = positions.get(selectedItem);
            if (selectedPosition) {
                selectedPosition.markerElement.classList.remove("is-selected");
            }
            selectedItem = null;
        }
        detailPane.replaceChildren();
        updateDetailVisibility(false);
    }

    function appendStatusBadge(parent, text, tone) {
        const badge = document.createElement("span");
        badge.className = "facility-list-status__badge facility-list-status__badge--" + tone;
        badge.textContent = text;
        parent.appendChild(badge);
    }

    function renderFacilityListStatus(item, isParking) {
        const statusRow = document.createElement("div");
        statusRow.className = "facility-list-status";

        if (isParking) {
            const crowdLabels = { LOW: "여유", MEDIUM: "보통", HIGH: "혼잡" };
            const crowdCode = item.dataset.parkingCrowd;
            appendStatusBadge(
                statusRow,
                crowdLabels[crowdCode] || "혼잡도 정보 없음",
                crowdLabels[crowdCode] ? crowdCode.toLowerCase() : "unknown"
            );

            const freeSpaces = item.dataset.parkingFreeSpaces;
            const baseSpaces = item.dataset.parkingBaseSpaces;
            if (freeSpaces !== "" && baseSpaces !== "") {
                const freeCount = Number(freeSpaces);
                const totalCount = Number(baseSpaces);
                const freeRatio = totalCount > 0
                    ? Math.round((freeCount / totalCount) * 100)
                    : null;
                const availability = item.dataset.parkingAvailable === "Y"
                    ? "주차 가능"
                    : "만차";
                const spaceText = document.createElement("span");
                spaceText.className = "facility-list-status__spaces";
                spaceText.textContent = freeRatio === null
                    ? availability + " · " + freeCount + "/" + totalCount + "면"
                    : availability + " · 빈자리 " + freeCount + "/" + totalCount + "면 (" + freeRatio + "%)";
                statusRow.appendChild(spaceText);
            } else {
                appendStatusBadge(statusRow, "빈자리 정보 없음", "unknown");
            }
        } else {
            const crowdLabels = { LOW: "여유", MEDIUM: "보통", HIGH: "혼잡" };
            const crowdCode = item.dataset.restaurantCrowd;
            appendStatusBadge(
                statusRow,
                crowdLabels[crowdCode] || "혼잡도 정보 없음",
                crowdLabels[crowdCode] ? crowdCode.toLowerCase() : "unknown"
            );
        }

        const addressElement = item.querySelector(".facility-address");
        if (addressElement) {
            addressElement.insertAdjacentElement("afterend", statusRow);
        }
    }

    function selectFacility(item, scrollToItem) {
        const position = positions.get(item);
        if (!position) {
            return;
        }

        if (selectedItem) {
            selectedItem.classList.remove("is-selected");
            selectedItem.setAttribute("aria-pressed", "false");
            const previousMarker = positions.get(selectedItem).markerElement;
            previousMarker.classList.remove("is-selected");
        }

        selectedItem = item;
        updateDetailVisibility(true);
        item.classList.add("is-selected");
        item.setAttribute("aria-pressed", "true");
        position.markerElement.classList.add("is-selected");

        const isParking = item.dataset.type === "PARKING";
        const addressElement = item.querySelector(".facility-address");
        popupType.className = isParking
            ? "facility-info-popup__type parking"
            : "facility-info-popup__type restaurant";
        popupType.textContent = isParking ? "주차장" : "맛집";
        popupHero.textContent = isParking ? "P" : "🍽️";
        popupHero.classList.toggle("parking", isParking);
        popupName.textContent = item.querySelector("strong").textContent;
        popupAddress.textContent = addressElement ? addressElement.textContent : "주소 정보 없음";
        addressDetail.value.textContent = addressElement ? addressElement.textContent : "주소 정보 없음";

        const averageRating = item.dataset.averageRating;
        const reviewCount = Number(item.dataset.reviewCount || 0);
        ratingDetail.row.hidden = isParking;
        ratingDetail.value.textContent = averageRating && reviewCount > 0
            ? "★ " + Number(averageRating).toFixed(1) + " · 리뷰 " + reviewCount + "개"
            : "등록된 리뷰 없음";

        hoursDetail.value.textContent = item.dataset.operationHours || "운영시간 정보 없음";
        feeDetail.row.hidden = !isParking;
        feeDetail.value.textContent = item.dataset.feeText || "요금 정보 없음";

        const restaurantCrowdLabels = {
            LOW: "여유",
            MEDIUM: "보통",
            HIGH: "혼잡"
        };
        const parkingCrowdLabels = {
            LOW: "여유",
            MEDIUM: "보통",
            HIGH: "혼잡"
        };
        restaurantCrowdDetail.row.hidden = isParking;
        restaurantCrowdDetail.value.textContent =
            restaurantCrowdLabels[item.dataset.restaurantCrowd] || "혼잡도 정보 없음";

        parkingCrowdDetail.row.hidden = !isParking;
        parkingCrowdDetail.value.textContent =
            parkingCrowdLabels[item.dataset.parkingCrowd] || "혼잡도 정보 없음";

        parkingFreeDetail.row.hidden = !isParking;
        const freeSpaces = item.dataset.parkingFreeSpaces;
        const baseSpaces = item.dataset.parkingBaseSpaces;
        if (freeSpaces !== "" && baseSpaces !== "") {
            const freeCount = Number(freeSpaces);
            const totalCount = Number(baseSpaces);
            const freeRatio = totalCount > 0
                ? Math.round((freeCount / totalCount) * 100)
                : null;
            const availability = item.dataset.parkingAvailable === "Y"
                ? "주차 가능"
                : "만차";
            parkingFreeDetail.value.textContent = freeRatio === null
                ? availability + " · " + freeCount + "/" + totalCount + "면"
                : availability + " · " + freeCount + "/" + totalCount + "면 (빈자리 " + freeRatio + "%)";
        } else {
            parkingFreeDetail.value.textContent = "빈자리 정보 없음";
        }

        nearbyButton.textContent = isParking ? "주변 맛집" : "주변 주차장";
        nearbyButton.dataset.targetTab = isParking ? "주변 맛집" : "주변 주차장";
        if (isParking) {
            popupSummary.textContent = parkingFreeDetail.value.textContent;
        } else {
            const ratingText = averageRating && reviewCount > 0
                ? "★ " + Number(averageRating).toFixed(1) + " · 리뷰 " + reviewCount.toLocaleString()
                : "리뷰 정보 없음";
            popupSummary.textContent = ratingText + " · "
                + (restaurantCrowdLabels[item.dataset.restaurantCrowd] || "혼잡도 정보 없음");
        }
        renderDetailTabs(item, isParking);

        map.setCenter(position.latLng);
        if (map.getLevel() > 4) {
            map.setLevel(4);
        }
        detailPane.replaceChildren(popupElement);

        if (scrollToItem) {
            item.scrollIntoView({ block: "nearest", behavior: "smooth" });
        }
    }

    const bounds = new kakao.maps.LatLngBounds();
    let validFacilityCount = 0;

    facilities.forEach(function (item) {
        const lat = Number(item.dataset.lat);
        const lng = Number(item.dataset.lng);

        if (!Number.isFinite(lat) || !Number.isFinite(lng)) {
            return;
        }

        const latLng = new kakao.maps.LatLng(lat, lng);
        bounds.extend(latLng);
        validFacilityCount += 1;

        const isParking = item.dataset.type === "PARKING";
        renderFacilityListStatus(item, isParking);
        const markerContent = document.createElement("div");
        markerContent.className = isParking
            ? "hankki-map-marker hankki-map-marker--parking"
            : "hankki-map-marker hankki-map-marker--restaurant";
        markerContent.textContent = isParking ? "P" : "🍴";
        markerContent.title = item.querySelector("strong").textContent;

        const overlay = new kakao.maps.CustomOverlay({
            map: map,
            position: latLng,
            content: markerContent,
            xAnchor: 0.5,
            yAnchor: 0.5,
            clickable: true
        });
        
        positions.set(item, {
		    latLng: latLng,
		    markerElement: markerContent,
		    overlay: overlay
		});

        markerContent.addEventListener("click", function (event) {
            event.stopPropagation();
            selectFacility(item, true);
        });

        item.addEventListener("click", function () {
            selectFacility(item, false);
        });

        item.addEventListener("keydown", function (event) {
            if (event.key === "Enter" || event.key === " ") {
                event.preventDefault();
                selectFacility(item, false);
            }
        });
    });

    if (validFacilityCount > 1) {
        map.setBounds(bounds, 60, 60, 60, 60);
    } else if (validFacilityCount === 1) {
        map.setCenter(bounds.getSouthWest());
        map.setLevel(4);
    }
    
    const filterButtons = Array.from(
        document.querySelectorAll(".facility-filter")
    );
    const searchInput = document.getElementById("facility-search");
    const resultCount = document.getElementById("search-result-count");
    const noResultsMessage = document.getElementById("no-search-results");
    let activeFilter = "ALL";

    function normalizeSearchText(value) {
        return value.toLowerCase().replace(/\s+/g, "");
    }

    function applyFilters() {
        const query = normalizeSearchText(searchInput ? searchInput.value.trim() : "");
        const visibleBounds = new kakao.maps.LatLngBounds();
        let visibleCount = 0;

        filterButtons.forEach(function (button) {
            const isActive = button.dataset.filter === activeFilter;
            button.classList.toggle("is-active", isActive);
            button.setAttribute("aria-pressed", String(isActive));
        });

        facilities.forEach(function (item) {
            const facility = positions.get(item);
            if (!facility) {
                item.hidden = true;
                return;
            }

            const name = item.querySelector("strong").textContent;
            const addressElement = item.querySelector(".facility-address");
            const address = addressElement ? addressElement.textContent : "";
            const searchableText = normalizeSearchText(name + address);
            const typeMatches = activeFilter === "ALL" || item.dataset.type === activeFilter;
            const textMatches = query === "" || searchableText.includes(query);
            const isVisible = typeMatches && textMatches;

            item.hidden = !isVisible;
            facility.overlay.setMap(isVisible ? map : null);

            if (isVisible) {
                visibleBounds.extend(facility.latLng);
                visibleCount += 1;
            }
        });

        if (selectedItem && selectedItem.hidden) {
            clearSelectedFacility();
        }

        if (resultCount) {
            resultCount.textContent = visibleCount + "개";
        }
        if (noResultsMessage) {
            noResultsMessage.hidden = visibleCount !== 0;
        }

        if (visibleCount > 1) {
            map.setBounds(visibleBounds, 60, 60, 60, 60);
        } else if (visibleCount === 1) {
            const onlyVisible = facilities.find(function (item) {
                return !item.hidden;
            });
            const facility = positions.get(onlyVisible);
            map.setCenter(facility.latLng);
            map.setLevel(4);
        }
    }

    filterButtons.forEach(function (button) {
        button.addEventListener("click", function () {
            activeFilter = button.dataset.filter;
            applyFilters();
        });
    });

    if (searchInput) {
        searchInput.addEventListener("input", applyFilters);
    }

    applyFilters();

})();
