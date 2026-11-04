(function () {
    "use strict";

    var panel = document.getElementById("group-chat-panel");
    if (!panel) return;

    var apiBase = panel.dataset.apiBase;
    var socketPath = panel.dataset.websocketPath;
    var authenticated = panel.dataset.authenticated === "true";
    var messageList = document.getElementById("chat-message-list");
    var roomName = document.getElementById("chat-room-name");
    var roomSubtitle = document.getElementById("chat-room-subtitle");
    var facilityIcon = document.getElementById("chat-facility-icon");
    var connectionState = document.getElementById("chat-connection-state");
    var composeForm = document.getElementById("chat-compose");
    var guestPrompt = document.getElementById("chat-guest-prompt");
    var messageInput = document.getElementById("chat-message-input");
    var chatFeedView = document.getElementById("chat-feed-view");
    var reportView = document.getElementById("chat-report-view");
    var reportComposeForm = document.getElementById("chat-report-compose");
    var reportSubmit = document.getElementById("chat-report-submit");
    var reportFeedback = document.getElementById("chat-report-feedback");
    var waitMinutesInput = document.getElementById("chat-wait-minutes");
    var reportMemberCount = document.getElementById("chat-report-member-count");
    var reportCrowdLevel = document.getElementById("chat-report-crowd-level");
    var reportSummaryTime = document.getElementById("chat-report-summary-time");
    var activeMode = "CHAT";
    var activeFilter = "ALL";
    var activeRoom = null;
    var socket = null;
    var pollTimer = null;
    var reportSummaryTimer = null;
    var reportFeedbackTimer = null;

    function showStatus(message, isError) {
        var notice = document.createElement("p");
        notice.className = "chat-inline-notice" + (isError ? " is-error" : "");
        notice.textContent = message;
        panel.querySelector(".group-chat-footer").prepend(notice);
        window.setTimeout(function () { notice.remove(); }, 3500);
    }

    function setConnection(text, connected) {
        connectionState.textContent = text;
        connectionState.classList.toggle("is-connected", !!connected);
        connectionState.classList.toggle("is-disconnected", !connected);
    }

    function showReportFeedback(message, state) {
        if (reportFeedbackTimer) window.clearTimeout(reportFeedbackTimer);
        reportFeedback.textContent = message;
        reportFeedback.className = "chat-report-feedback" + (state ? " is-" + state : "");
        reportFeedback.hidden = false;
        reportFeedbackTimer = window.setTimeout(function () {
            reportFeedback.hidden = true;
            reportFeedback.textContent = "";
        }, 3000);
    }

    function readApiResponse(response) {
        return response.text().then(function (text) {
            var data = null;
            if (text) {
                try {
                    data = JSON.parse(text);
                } catch (error) {
                    data = null;
                }
            }
            if (!response.ok) {
                var message = data && (data.message || data.error);
                throw new Error(message || "서버 요청 실패 (HTTP " + response.status + ")");
            }
            if (data === null) throw new Error("서버 응답을 JSON으로 읽을 수 없습니다.");
            return data;
        });
    }

    function visibleMessages() {
        return Array.prototype.slice.call(messageList.querySelectorAll("[data-message-type]"));
    }

    function applyMessageFilter() {
        visibleMessages().forEach(function (message) {
            message.hidden = activeFilter !== "ALL" && message.dataset.messageType !== activeFilter;
        });
        var anyVisible = visibleMessages().some(function (message) { return !message.hidden; });
        var empty = messageList.querySelector(".chat-empty");
        if (empty && !empty.dataset.loading) {
            empty.hidden = anyVisible;
            if (!anyVisible) empty.textContent = "아직 메시지가 없습니다. 첫 대화를 시작해 보세요.";
        }
    }

    function makeMessage(message) {
        var article = document.createElement("article");
        article.className = "chat-message" + (message.messageType === "REPORT" ? " is-report" : "");
        article.dataset.messageType = message.messageType || "CHAT";
        article.dataset.messageId = message.messageId || "";

        var meta = document.createElement("div");
        meta.className = "chat-message-meta";
        var sender = document.createElement("strong");
        sender.textContent = message.nickname || "회원";
        var time = document.createElement("time");
        var sentTime = message.sentTime || "";
        time.textContent = sentTime.length >= 16 ? sentTime.substring(11, 16) : sentTime;
        meta.append(sender, document.createTextNode(" · "), time);

        if (message.messageType === "REPORT") {
            var reportBadge = document.createElement("span");
            reportBadge.className = "chat-message-badge";
            reportBadge.textContent = "현장 제보";
            meta.appendChild(reportBadge);
        }
        if (message.messageType === "REPORT") {
            var gpsBadge = document.createElement("span");
            gpsBadge.className = "chat-gps-badge" + (message.gpsStatus === "VERIFIED" ? "" : " is-unverified");
            gpsBadge.textContent = message.gpsStatus === "VERIFIED" ? "GPS 인증" : "GPS 인증x";
            meta.appendChild(gpsBadge);
        } else if (message.gpsStatus === "VERIFIED") {
            var gpsBadge = document.createElement("span");
            gpsBadge.className = "chat-gps-badge";
            gpsBadge.textContent = "GPS 인증";
            meta.appendChild(gpsBadge);
        }

        var bubble = document.createElement("p");
        bubble.className = "chat-message-bubble";
        bubble.textContent = message.content || "";
        article.append(meta, bubble);
        return article;
    }

    function renderMessages(messages) {
        messageList.replaceChildren();
        if (!messages || messages.length === 0) {
            var empty = document.createElement("p");
            empty.className = "chat-empty";
            empty.textContent = "아직 메시지가 없습니다. 첫 대화를 시작해 보세요.";
            messageList.appendChild(empty);
            return;
        }
        messages.forEach(function (message) {
            messageList.appendChild(makeMessage(message));
        });
        applyMessageFilter();
        messageList.scrollTop = messageList.scrollHeight;
    }

    function appendMessage(message) {
        var existing = message.messageId && messageList.querySelector('[data-message-id="' + message.messageId + '"]');
        if (existing) return;
        var empty = messageList.querySelector(".chat-empty");
        if (empty) empty.remove();
        var element = makeMessage(message);
        element.hidden = activeFilter !== "ALL" && element.dataset.messageType !== activeFilter;
        messageList.appendChild(element);
        messageList.scrollTop = messageList.scrollHeight;
    }

    function fetchMessages() {
        if (!activeRoom) return Promise.resolve();
        if (activeMode === "REPORT") fetchReportSummary();
        return fetch(apiBase + "/rooms/" + activeRoom.roomId + "/messages", {
            method: "GET",
            credentials: "same-origin",
            headers: { "Accept": "application/json" }
        }).then(readApiResponse).then(renderMessages).catch(function (error) {
            setConnection("메시지 조회 실패", false);
            showStatus(error.message || "메시지를 불러오지 못했습니다.", true);
        });
    }

    function fetchReportSummary() {
        if (!activeRoom) return Promise.resolve();
        return fetch(apiBase + "/rooms/" + activeRoom.roomId + "/report-summary", {
            method: "GET",
            credentials: "same-origin",
            headers: { "Accept": "application/json" }
        }).then(readApiResponse).then(function (summary) {
            var count = Number(summary.memberCount || 0);
            var labels = { LOW: "여유", MEDIUM: "보통", HIGH: "혼잡" };
            reportMemberCount.textContent = count + "명";
            reportCrowdLevel.textContent = labels[summary.crowdLevel] || "최근 제보 없음";
            reportCrowdLevel.classList.toggle("is-empty", !labels[summary.crowdLevel]);
            reportCrowdLevel.classList.toggle("is-low", summary.crowdLevel === "LOW");
            reportCrowdLevel.classList.toggle("is-medium", summary.crowdLevel === "MEDIUM");
            reportCrowdLevel.classList.toggle("is-high", summary.crowdLevel === "HIGH");
            reportSummaryTime.textContent = summary.lastReportTime
                ? "마지막 업데이트 " + summary.lastReportTime.substring(5, 16)
                : "";
        }).catch(function (error) {
            reportMemberCount.textContent = "-";
            reportCrowdLevel.textContent = "집계 불러오기 실패";
            reportCrowdLevel.classList.add("is-empty");
            reportSummaryTime.textContent = "";
            showStatus(error.message || "현장 제보 집계를 불러오지 못했습니다.", true);
        });
    }

    function closeLiveConnection() {
        if (socket) {
            socket.onclose = null;
            socket.close();
            socket = null;
        }
        if (pollTimer) {
            window.clearInterval(pollTimer);
            pollTimer = null;
        }
        if (reportSummaryTimer) {
            window.clearInterval(reportSummaryTimer);
            reportSummaryTimer = null;
        }
    }

    function connectLive() {
        closeLiveConnection();
        var wsProtocol = window.location.protocol === "https:" ? "wss:" : "ws:";
        var socketUrl = wsProtocol + "//" + window.location.host + socketPath
            + "?roomId=" + encodeURIComponent(activeRoom.roomId);
        socket = new WebSocket(socketUrl);
        socket.onopen = function () {
            setConnection("실시간 연결", true);
            fetchMessages();
        };
        socket.onmessage = function (event) {
            try {
                var message = JSON.parse(event.data);
                appendMessage(message);
                if (message.messageType === "REPORT") fetchReportSummary();
            } catch (error) {
                setConnection("메시지 처리 오류", false);
            }
        };
        socket.onerror = function () {
            setConnection("실시간 재연결 중", false);
        };
        socket.onclose = function () {
            if (panel.hidden || !activeRoom) return;
            setConnection("새로고침 연결", false);
            fetchMessages();
            if (!pollTimer) pollTimer = window.setInterval(fetchMessages, 4000);
        };
    }

    function loadRoom(facility) {
        closeLiveConnection();
        activeRoom = null;
        messageList.replaceChildren();
        var loading = document.createElement("p");
        loading.className = "chat-empty";
        loading.dataset.loading = "true";
        loading.textContent = "채팅방을 불러오는 중입니다.";
        messageList.appendChild(loading);
        setConnection("연결 중", false);

        fetch(apiBase + "/rooms?facilityId=" + encodeURIComponent(facility.facilityId), {
            method: "GET",
            credentials: "same-origin",
            headers: { "Accept": "application/json" }
        }).then(readApiResponse).then(function (room) {
            activeRoom = room;
            roomName.textContent = room.roomName || facility.name + " 그룹톡";
            roomSubtitle.textContent = "장소 정보를 나누는 공간이에요";
            fetchReportSummary();
            connectLive();
        }).catch(function (error) {
            setConnection("채팅방 없음", false);
            renderMessages([]);
            showStatus(error.message || "이 시설에 연결된 그룹톡 방을 찾지 못했습니다.", true);
        });
    }

    function setMode(mode) {
        activeMode = mode;
        Array.prototype.slice.call(panel.querySelectorAll("[data-chat-mode]")).forEach(function (button) {
            var selected = button.dataset.chatMode === mode;
            button.classList.toggle("is-active", selected);
            button.setAttribute("aria-selected", selected ? "true" : "false");
        });
        chatFeedView.hidden = mode !== "CHAT";
        reportView.hidden = mode !== "REPORT";
        composeForm.hidden = !authenticated || mode !== "CHAT";
        reportComposeForm.hidden = !authenticated || mode !== "REPORT";
        if (reportSummaryTimer) {
            window.clearInterval(reportSummaryTimer);
            reportSummaryTimer = null;
        }
        if (mode === "REPORT") {
            fetchReportSummary();
            reportSummaryTimer = window.setInterval(function () {
                if (!panel.hidden && activeRoom && activeMode === "REPORT") fetchReportSummary();
            }, 30000);
        }
    }

    Array.prototype.slice.call(panel.querySelectorAll("[data-chat-mode]")).forEach(function (button) {
        button.addEventListener("click", function () { setMode(button.dataset.chatMode); });
    });

    Array.prototype.slice.call(panel.querySelectorAll("[data-chat-filter]")).forEach(function (button) {
        button.addEventListener("click", function () {
            activeFilter = button.dataset.chatFilter;
            Array.prototype.slice.call(panel.querySelectorAll("[data-chat-filter]")).forEach(function (item) {
                item.classList.toggle("is-active", item === button);
            });
            applyMessageFilter();
        });
    });

    document.getElementById("chat-close").addEventListener("click", function () {
        panel.hidden = true;
        closeLiveConnection();
    });

    guestPrompt.hidden = authenticated;
    composeForm.hidden = true;
    reportComposeForm.hidden = true;

    composeForm.addEventListener("submit", function (event) {
        event.preventDefault();
        if (activeMode === "REPORT") return;
        sendActiveMessage(null, null);
    });

    function sendActiveMessage(latitude, longitude) {
        if (!authenticated || !activeRoom) return;
        var text = messageInput.value.trim();
        if (!text) return;

        postMessage({ messageType: "CHAT", content: text }, latitude, longitude)
            .then(function () { messageInput.value = ""; });
    }

    function postMessage(fields, latitude, longitude) {
        var body = Object.assign({}, fields, {
            requestKey: window.crypto && window.crypto.randomUUID
                ? window.crypto.randomUUID()
                : String(Date.now()) + "-" + Math.random().toString(36).slice(2)
        });
        if (fields.messageType === "REPORT") {
            body.latitude = latitude;
            body.longitude = longitude;
        }
        return fetch(apiBase + "/rooms/" + activeRoom.roomId + "/messages", {
            method: "POST",
            credentials: "same-origin",
            headers: { "Content-Type": "application/json", "Accept": "application/json" },
            body: JSON.stringify(body)
        }).then(readApiResponse).then(function (message) {
            appendMessage(message);
            return message;
        }).catch(function (error) {
            showStatus(error.message || "메시지 전송에 실패했습니다.", true);
            return null;
        });
    }

    function submitFieldReport() {
        if (!authenticated) {
            showReportFeedback("로그인 후 현장 제보를 할 수 있어요.", "error");
            return;
        }
        if (!activeRoom) {
            showReportFeedback("채팅방 연결이 끝난 뒤 다시 제보해 주세요.", "error");
            return;
        }
        var selectedCrowd = panel.querySelector('input[name="chat-crowd-level"]:checked');
        var crowdLevel = selectedCrowd ? selectedCrowd.value : "";
        var waitMinutes = waitMinutesInput.value.trim();
        if (!crowdLevel) {
            showReportFeedback("혼잡도를 선택해 주세요.", "error");
            return;
        }
        if (waitMinutes && (!/^\d+$/.test(waitMinutes) || Number(waitMinutes) < 1 || Number(waitMinutes) > 240)) {
            showReportFeedback("대기 시간은 1~240분으로 입력해 주세요.", "error");
            return;
        }
        reportSubmit.disabled = true;
        reportSubmit.textContent = "제보 중...";
        showReportFeedback("제보 내용을 전송하고 있어요.", "pending");
        function sendReport(latitude, longitude) {
            postMessage({
                messageType: "REPORT",
                crowdLevel: crowdLevel,
                waitMinutes: waitMinutes ? Number(waitMinutes) : null
            }, latitude, longitude).then(function (message) {
                if (!message) {
                    showReportFeedback("제보하지 못했어요. 오류 내용을 확인해 주세요.", "error");
                    return;
                }
                waitMinutesInput.value = "";
                fetchReportSummary();
                showReportFeedback("제보가 완료되었습니다.", "success");
            }).finally(function () {
                reportSubmit.disabled = false;
                reportSubmit.textContent = "제보하기";
            });
        }
        function sendWithoutGps() {
            showReportFeedback("위치를 확인하지 못해 GPS 인증 없이 제보합니다.", "pending");
            sendReport(null, null);
        }
        if (!navigator.geolocation) {
            sendWithoutGps();
            return;
        }
        navigator.geolocation.getCurrentPosition(function (position) {
            sendReport(position.coords.latitude, position.coords.longitude);
        }, sendWithoutGps, { enableHighAccuracy: true, timeout: 10000, maximumAge: 0 });
    }

    reportComposeForm.addEventListener("submit", function (event) {
        event.preventDefault();
        submitFieldReport();
    });

    window.HankkiChat = {
        open: function (facility) {
            if (!facility || !facility.facilityId) return;
            panel.hidden = false;
            roomName.textContent = (facility.name || "시설") + " 그룹톡";
            facilityIcon.textContent = facility.type === "PARKING" ? "P" : "🍴";
            facilityIcon.classList.toggle("parking", facility.type === "PARKING");
            activeFilter = "ALL";
            Array.prototype.slice.call(panel.querySelectorAll("[data-chat-filter]")).forEach(function (button) {
                button.classList.toggle("is-active", button.dataset.chatFilter === "ALL");
            });
            setMode("CHAT");
            loadRoom(facility);
        },
        close: function () {
            panel.hidden = true;
            closeLiveConnection();
        }
    };
}());
