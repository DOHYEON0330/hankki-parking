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
    var reportOptions = document.getElementById("chat-report-options");
    var reportCategory = document.getElementById("chat-report-category");
    var activeMode = "CHAT";
    var activeFilter = "ALL";
    var activeRoom = null;
    var socket = null;
    var pollTimer = null;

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
        if (message.gpsStatus === "VERIFIED") {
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
        return fetch(apiBase + "/rooms/" + activeRoom.roomId + "/messages", {
            method: "GET",
            credentials: "same-origin",
            headers: { "Accept": "application/json" }
        }).then(function (response) {
            if (!response.ok) throw new Error("메시지를 불러오지 못했습니다.");
            return response.json();
        }).then(renderMessages).catch(function () {
            setConnection("서버 연결 오류", false);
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
                appendMessage(JSON.parse(event.data));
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
        }).then(function (response) {
            if (!response.ok) throw new Error("이 시설의 그룹톡 방이 없습니다.");
            return response.json();
        }).then(function (room) {
            activeRoom = room;
            roomName.textContent = room.roomName || facility.name + " 그룹톡";
            roomSubtitle.textContent = "장소 정보를 나누는 공간이에요";
            connectLive();
        }).catch(function () {
            setConnection("채팅방 없음", false);
            renderMessages([]);
            showStatus("이 시설에 연결된 그룹톡 방을 찾지 못했습니다.", true);
        });
    }

    function setMode(mode) {
        activeMode = mode;
        Array.prototype.slice.call(panel.querySelectorAll("[data-chat-mode]")).forEach(function (button) {
            var selected = button.dataset.chatMode === mode;
            button.classList.toggle("is-active", selected);
            button.setAttribute("aria-selected", selected ? "true" : "false");
        });
        reportOptions.hidden = mode !== "REPORT";
        messageInput.placeholder = mode === "REPORT" ? "현장에서 확인한 내용을 입력하세요" : "메시지를 입력하세요";
        if (messageInput) messageInput.focus();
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

    if (authenticated) {
        composeForm.hidden = false;
    } else {
        guestPrompt.hidden = false;
    }

    composeForm.addEventListener("submit", function (event) {
        event.preventDefault();
        if (!authenticated || !activeRoom) return;
        var text = messageInput.value.trim();
        if (!text) return;

        function submitMessage(latitude, longitude) {
            var content = activeMode === "REPORT"
                ? reportCategory.value + ": " + text
                : text;
            var visibleContent = activeMode === "REPORT"
                ? reportCategory.options[reportCategory.selectedIndex].textContent + ": " + text
                : content;
            if (visibleContent.length > 300) {
                showStatus("제보 항목을 포함해 메시지를 300자 이하로 입력해 주세요.", true);
                return;
            }
            var body = {
                messageType: activeMode,
                content: visibleContent,
                requestKey: window.crypto && window.crypto.randomUUID
                    ? window.crypto.randomUUID()
                    : String(Date.now()) + "-" + Math.random().toString(36).slice(2)
            };
            if (activeMode === "REPORT") {
                body.reportCode = reportCategory.value;
                body.latitude = latitude;
                body.longitude = longitude;
            }
            fetch(apiBase + "/rooms/" + activeRoom.roomId + "/messages", {
                method: "POST",
                credentials: "same-origin",
                headers: { "Content-Type": "application/json", "Accept": "application/json" },
                body: JSON.stringify(body)
            }).then(function (response) {
                if (!response.ok) return response.json().then(function (error) {
                    throw new Error(error.message || "메시지를 전송하지 못했습니다.");
                });
                return response.json();
            }).then(function (message) {
                appendMessage(message);
                messageInput.value = "";
            }).catch(function (error) {
                showStatus(error.message || "메시지 전송에 실패했습니다.", true);
            });
        }

        if (activeMode === "REPORT") {
            if (!navigator.geolocation) {
                showStatus("이 브라우저에서는 GPS 위치 확인을 지원하지 않습니다.", true);
                return;
            }
            navigator.geolocation.getCurrentPosition(
                function (position) {
                    submitMessage(position.coords.latitude, position.coords.longitude);
                },
                function () {
                    showStatus("현장 제보를 위해 위치 권한을 허용해 주세요.", true);
                },
                { enableHighAccuracy: true, timeout: 10000, maximumAge: 0 }
            );
        } else {
            submitMessage(null, null);
        }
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
