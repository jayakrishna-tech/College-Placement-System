document.addEventListener("DOMContentLoaded", function () {
  // Mobile sidebar toggle
  const sidebarToggle = document.getElementById("sidebarToggle");
  const sidebar = document.getElementById("appSidebar");
  const backdrop = document.getElementById("sidebarBackdrop");

  if (sidebarToggle && sidebar && backdrop) {
    sidebarToggle.addEventListener("click", function () {
      sidebar.classList.toggle("open");
      backdrop.classList.toggle("show");
    });
    backdrop.addEventListener("click", function () {
      sidebar.classList.remove("open");
      backdrop.classList.remove("show");
    });
  }

  // Reusable delete / confirmation modal wired to data-confirm-* attributes
  const confirmModalEl = document.getElementById("confirmActionModal");
  if (confirmModalEl && typeof bootstrap !== "undefined") {
    const confirmModal = new bootstrap.Modal(confirmModalEl);
    const confirmForm = document.getElementById("confirmActionForm");
    const confirmTitle = document.getElementById("confirmActionTitle");
    const confirmMessage = document.getElementById("confirmActionMessage");
    const confirmSubmitBtn = document.getElementById("confirmActionSubmitBtn");

    document.querySelectorAll("[data-confirm-action]").forEach(function (trigger) {
      trigger.addEventListener("click", function (event) {
        event.preventDefault();
        confirmForm.setAttribute("action", trigger.getAttribute("data-confirm-action"));
        confirmTitle.textContent = trigger.getAttribute("data-confirm-title") || "Confirm Action";
        confirmMessage.textContent = trigger.getAttribute("data-confirm-message") || "Are you sure you want to continue?";
        confirmSubmitBtn.textContent = trigger.getAttribute("data-confirm-btn") || "Confirm";
        const btnClass = trigger.getAttribute("data-confirm-btn-class") || "btn-danger";
        confirmSubmitBtn.className = "btn " + btnClass;
        confirmModal.show();
      });
    });
  }

  // Loading overlay for long-running forms (e.g., full eligibility recalculation)
  const loadingOverlay = document.getElementById("loadingOverlay");
  const loadingText = document.getElementById("loadingOverlayText");
  document.querySelectorAll("form[data-loading]").forEach(function (form) {
    form.addEventListener("submit", function () {
      if (loadingOverlay) {
        if (loadingText) {
          loadingText.textContent = form.getAttribute("data-loading") || "Processing, please wait...";
        }
        loadingOverlay.classList.add("show");
      }
    });
  });

  // Auto-dismiss success alerts after 5 seconds
  document.querySelectorAll(".alert-dismissible[data-auto-dismiss]").forEach(function (alertEl) {
    setTimeout(function () {
      if (typeof bootstrap !== "undefined") {
        bootstrap.Alert.getOrCreateInstance(alertEl).close();
      }
    }, 5000);
  });

  // Select-all departments helper on company form
  const selectAllBtn = document.getElementById("selectAllDeptsBtn");
  const clearAllBtn = document.getElementById("clearAllDeptsBtn");
  if (selectAllBtn) {
    selectAllBtn.addEventListener("click", function () {
      document.querySelectorAll(".dept-checkbox").forEach(function (cb) { cb.checked = true; });
    });
  }
  if (clearAllBtn) {
    clearAllBtn.addEventListener("click", function () {
      document.querySelectorAll(".dept-checkbox").forEach(function (cb) { cb.checked = false; });
    });
  }
});
