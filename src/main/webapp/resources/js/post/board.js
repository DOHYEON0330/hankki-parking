(function () {
    "use strict";

    var list = document.getElementById("board-list");
    if (!list) return;

    var rows = Array.prototype.slice.call(list.querySelectorAll("[data-board-type]"));
    var filterButtons = Array.prototype.slice.call(document.querySelectorAll("[data-board-filter]"));
    var searchInput = document.querySelector("[data-board-search]");
    var emptyState = document.querySelector(".empty-board");
    var currentFilter = "all";

    function updateList() {
        var query = searchInput ? searchInput.value.trim().toLocaleLowerCase() : "";
        var visibleCount = 0;

        rows.forEach(function (row) {
            var typeMatches = currentFilter === "all"
                || row.dataset.boardType === currentFilter;
            var textMatches = !query || row.textContent.toLocaleLowerCase().indexOf(query) !== -1;
            var visible = typeMatches && textMatches;
            row.hidden = !visible;
            if (visible) visibleCount += 1;
        });

        if (emptyState) emptyState.hidden = visibleCount > 0;
    }

    filterButtons.forEach(function (button) {
        button.addEventListener("click", function () {
            currentFilter = button.dataset.boardFilter;
            filterButtons.forEach(function (item) {
                var active = item === button;
                item.classList.toggle("is-active", active);
                item.setAttribute("aria-pressed", active ? "true" : "false");
            });
            updateList();
        });
    });

    if (searchInput) searchInput.addEventListener("input", updateList);
    updateList();
}());
