const API_BASE = "/api";

const NOTIF_STORAGE_KEYS = {
  enabled: "dsa_notif_enabled",
  time: "dsa_notif_time",
  lastFiredDate: "dsa_notif_last_fired_date"
};

const STEP_FOLDERS = {
  1: "step1-dp",
  2: "step2-trees",
  3: "step3-graphs",
  4: "step4-dp-repair",
  5: "step5-arrays-bs-sw",
  6: "step6-weekend"
};

const DsaTracker = {
  _notifTimerId: null,
  _modalState: null,

  async getJson(path) {
    const res = await fetch(`${API_BASE}${path}`);
    if (!res.ok) {
      throw new Error(`Request failed (${res.status}) for ${path}`);
    }
    return res.json();
  },

  async sendJson(path, method, body) {
    const res = await fetch(`${API_BASE}${path}`, {
      method,
      headers: { "Content-Type": "application/json" },
      body: body !== undefined ? JSON.stringify(body) : undefined
    });
    if (!res.ok) {
      const errText = await res.text().catch(() => "");
      throw new Error(errText || `Request failed (${res.status}) for ${path}`);
    }
    return res.json();
  },

  diffBadgeClass(difficulty) {
    if (difficulty === "Easy") return "badge-mint";
    if (difficulty === "Hard") return "badge-coral";
    return "badge-gold";
  },

  resolveActivePage(explicitPage) {
    if (explicitPage) return explicitPage;
    const file = (window.location.pathname.split("/").pop() || "index.html").toLowerCase();
    if (file === "" || file === "index.html") return "index";
    return file.replace(/\.html$/, "");
  },

  renderSidebar(activePage) {
    const current = this.resolveActivePage(activePage);
    const links = [
      { id: "index", href: "index.html", label: "Main Track (1, 2, 3, 5)", badge: "83" },
      { id: "step6", href: "step6.html", label: "Weekend Track (Step 6)", badge: "21" },
      { id: "step4", href: "step4.html", label: "Optional Repair (Step 4)", badge: "19" },
      { id: "calendar", href: "calendar.html", label: "Review Calendar", badge: "ON" },
      { id: "all", href: "all.html", label: "All Questions", badge: "123" },
      { id: "playlists", href: "playlists.html", label: "Playlists", badge: "15" }
    ];

    const navHtml = links
      .map(
        (item) => `
        <a class="nav-item ${current === item.id ? "active" : ""}" href="${item.href}">
          <span>${item.label}</span>
          <span class="nav-badge">${item.badge}</span>
        </a>`
      )
      .join("");

    const notifEnabled = this.isNotifEnabled();
    const notifTime = this.getNotifTime();

    return `
      <div>
        <div class="brand-title">DSA Reverse Tracker</div>
        <div class="brand-subtitle">Steps 1-6 · Step 0 Excluded</div>
      </div>
      <nav class="nav-list">
        ${navHtml}
        <div class="nav-divider"></div>
        <a class="nav-item" href="/api/export" download="dsa-reverse-tracker-backup.json">
          <span>Export JSON Backup</span>
          <span class="nav-badge">API</span>
        </a>
      </nav>
      <div class="sidebar-notif">
        <div class="sidebar-notif-row">
          <span style="font-weight:600; color:var(--text-primary);">Daily Reminder</span>
          <button id="notif-toggle-btn" class="pill ${notifEnabled ? "active" : ""}" type="button" style="padding:3px 9px;">
            ${notifEnabled ? "ON" : "OFF"}
          </button>
        </div>
        <input id="notif-time-input" class="notif-time-input" type="time" value="${notifTime}" aria-label="Daily reminder time" />
        <div id="notif-status-text" style="font-size:11px; color:var(--text-secondary);">
          ${this.getNotifStatusLabel(notifEnabled)}
        </div>
      </div>
    `;
  },

  initSidebar(activePage) {
    const sidebar = document.getElementById("app-sidebar");
    if (sidebar) {
      sidebar.innerHTML = this.renderSidebar(activePage);
      this.bindNotificationControls();
    }
    this.ensureStatusPillText();
    this.ensureModalRoot();
    this.startNotificationScheduler();
  },

  ensureStatusPillText() {
    const pill = document.querySelector(".status-pill");
    if (pill && !pill.textContent.includes("Spring Boot + TiDB Cloud")) {
      pill.innerHTML = `<span class="status-dot"></span>Spring Boot + TiDB Cloud`;
    }
  },

  /* ---------------- Blank-Editor Path Helpers ---------------- */

  cleanTitle(title) {
    return (title || "Problem")
      .replace(/[^a-zA-Z0-9]+/g, "_")
      .replace(/^_+|_+$/g, "") || "Problem";
  },

  buildPracticeFolder(question) {
    const stepNo = question.stepNo ?? question.stepNumber ?? 1;
    const lcNo = question.leetcodeNo ?? question.leetcodeNumber ?? 0;
    const stepFolder = STEP_FOLDERS[stepNo] || `step${stepNo}`;
    const paddedLc = String(lcNo).padStart(4, "0");
    return `C:\\DSA-Practice\\${stepFolder}\\LC${paddedLc}_${this.cleanTitle(question.title)}`;
  },

  buildPreviewPaths(question, stage, langChoice) {
    const baseFolder = this.buildPracticeFolder(question);
    const dayPrefix = stage === "DAY2" ? "Day2" : stage === "DAY14" ? "Day14" : "Day0";
    const paths = [];
    if (langChoice === "JAVA" || langChoice === "BOTH") {
      paths.push(`${baseFolder}\\java\\${dayPrefix}.java`);
    }
    if (langChoice === "CPP" || langChoice === "BOTH") {
      paths.push(`${baseFolder}\\cpp\\${dayPrefix}.cpp`);
    }
    return paths;
  },

  selectedLanguages(langChoice) {
    if (langChoice === "BOTH") return ["JAVA", "CPP"];
    if (langChoice === "CPP") return ["CPP"];
    return ["JAVA"];
  },

  /* ---------------- Reusable Day 0 & Take Reminder Modal ---------------- */

  ensureModalRoot() {
    if (document.getElementById("dsa-action-modal")) return;
    const backdrop = document.createElement("div");
    backdrop.id = "dsa-action-modal";
    backdrop.className = "modal-backdrop";
    backdrop.innerHTML = `
      <div class="modal-dialog" role="dialog" aria-modal="true" aria-labelledby="dsa-modal-title">
        <div class="modal-header">
          <div>
            <div id="dsa-modal-title" class="modal-title"></div>
            <div id="dsa-modal-subtitle" class="modal-subtitle"></div>
          </div>
          <button id="dsa-modal-close" class="btn" type="button">✕</button>
        </div>

        <div id="dsa-modal-reminder-row" style="display:none; flex-direction:column; gap:6px;">
          <div style="font-size:12px; color:var(--text-secondary);">Reminder Stage</div>
          <div class="pill-group" id="dsa-modal-stage-group">
            <button type="button" class="pill" data-stage="DAY2">+2d Review (Gold)</button>
            <button type="button" class="pill" data-stage="DAY14">+2w Review (Periwinkle)</button>
          </div>
        </div>

        <div style="display:flex; flex-direction:column; gap:6px;">
          <div style="font-size:12px; color:var(--text-secondary);">Blank-Editor Language</div>
          <div class="pill-group" id="dsa-modal-lang-group">
            <button type="button" class="pill active" data-lang="JAVA">Java</button>
            <button type="button" class="pill" data-lang="CPP">C++</button>
            <button type="button" class="pill" data-lang="BOTH">Both</button>
          </div>
          <label style="display:flex; align-items:center; gap:8px; font-size:12.5px; color:var(--text-primary); margin-top:4px; cursor:pointer;">
            <input id="dsa-modal-upload-pdf" type="checkbox" style="accent-color:var(--accent-mint); width:15px; height:15px;" />
            <span>Convert Notepad to PDF &amp; Upload to Drive</span>
          </label>
        </div>

        <div style="display:flex; flex-direction:column; gap:6px;">
          <div style="font-size:12px; color:var(--text-secondary);">Blank Notepad File Path(s)</div>
          <div id="dsa-modal-paths" class="path-preview"></div>
        </div>

        <div id="dsa-modal-upload-result" style="display:none; font-size:12.5px;"></div>
        <div id="dsa-modal-error" style="display:none; font-size:12px; color:var(--accent-coral);"></div>

        <div class="modal-actions">
          <button id="dsa-modal-cancel" class="btn" type="button">Cancel</button>
          <button id="dsa-modal-upload-now" class="btn" type="button" style="display:none;">Upload Saved PDF to Drive</button>
          <button id="dsa-modal-confirm" class="btn btn-primary" type="button">Confirm</button>
        </div>
      </div>
    `;
    document.body.appendChild(backdrop);

    backdrop.addEventListener("click", (e) => {
      if (e.target === backdrop) this.closeModal();
    });
    document.getElementById("dsa-modal-close").addEventListener("click", () => this.closeModal());
    document.getElementById("dsa-modal-cancel").addEventListener("click", () => this.closeModal());

    document.getElementById("dsa-modal-lang-group").addEventListener("click", (e) => {
      const btn = e.target.closest("[data-lang]");
      if (!btn || !this._modalState) return;
      this._modalState.langChoice = btn.dataset.lang;
      this.refreshModalView();
    });

    document.getElementById("dsa-modal-stage-group").addEventListener("click", (e) => {
      const btn = e.target.closest("[data-stage]");
      if (!btn || !this._modalState) return;
      this._modalState.stage = btn.dataset.stage;
      this.refreshModalView();
    });

    document.getElementById("dsa-modal-confirm").addEventListener("click", () => this.submitModal());
    document.getElementById("dsa-modal-upload-now").addEventListener("click", () => this.uploadSavedPdfFromModal());
  },

  openDay0Modal(question, onSuccess) {
    this.ensureModalRoot();
    this._modalState = {
      mode: "DAY0",
      stage: "DAY0",
      langChoice: "JAVA",
      question,
      onSuccess
    };
    this.refreshModalView();
    document.getElementById("dsa-action-modal").classList.add("open");
  },

  openReminderModal(question, defaultType, onSuccess) {
    this.ensureModalRoot();
    let stage = defaultType;
    if (!stage) {
      stage = question.day2Due && !question.day2Done ? "DAY2" : "DAY14";
    }
    this._modalState = {
      mode: "REMINDER",
      stage,
      langChoice: "JAVA",
      question,
      onSuccess
    };
    this.refreshModalView();
    document.getElementById("dsa-action-modal").classList.add("open");
  },

  closeModal() {
    const modal = document.getElementById("dsa-action-modal");
    if (modal) modal.classList.remove("open");
    this._modalState = null;
  },

  refreshModalView() {
    const state = this._modalState;
    if (!state) return;

    const q = state.question;
    const lcNo = q.leetcodeNo ?? q.leetcodeNumber;
    const titleEl = document.getElementById("dsa-modal-title");
    const subEl = document.getElementById("dsa-modal-subtitle");
    const stageRow = document.getElementById("dsa-modal-reminder-row");
    const confirmBtn = document.getElementById("dsa-modal-confirm");
    const uploadNowBtn = document.getElementById("dsa-modal-upload-now");
    const cancelBtn = document.getElementById("dsa-modal-cancel");
    const errEl = document.getElementById("dsa-modal-error");
    const uploadResultEl = document.getElementById("dsa-modal-upload-result");
    const uploadCheckbox = document.getElementById("dsa-modal-upload-pdf");

    errEl.style.display = "none";
    errEl.textContent = "";
    uploadResultEl.style.display = "none";
    uploadResultEl.innerHTML = "";
    confirmBtn.style.display = "inline-flex";
    uploadNowBtn.style.display = "none";
    uploadNowBtn.disabled = false;
    uploadNowBtn.textContent = "Upload Saved PDF to Drive";
    cancelBtn.textContent = "Cancel";
    if (uploadCheckbox) uploadCheckbox.checked = false;

    if (state.mode === "DAY0") {
      titleEl.textContent = `Mark Day 0 — LC ${lcNo}. ${q.title}`;
      subEl.textContent = "Logs Day 0 solve and auto-schedules +2d and +2w spaced-repetition reminders.";
      stageRow.style.display = "none";
      confirmBtn.textContent = "Confirm Day 0";
    } else {
      titleEl.textContent = `Take Reminder — LC ${lcNo}. ${q.title}`;
      subEl.textContent = "Complete blank-editor recall and record your Java/C++ attempt.";
      stageRow.style.display = "flex";
      confirmBtn.textContent = state.stage === "DAY2" ? "Confirm +2d Review" : "Confirm +2w Review";
    }

    document.querySelectorAll("#dsa-modal-lang-group [data-lang]").forEach((btn) => {
      btn.classList.toggle("active", btn.dataset.lang === state.langChoice);
    });
    document.querySelectorAll("#dsa-modal-stage-group [data-stage]").forEach((btn) => {
      btn.classList.toggle("active", btn.dataset.stage === state.stage);
    });

    const paths = this.buildPreviewPaths(q, state.stage, state.langChoice);
    document.getElementById("dsa-modal-paths").innerHTML = paths
      .map((p) => `<div>${p}</div>`)
      .join("");
  },

  async submitModal() {
    const state = this._modalState;
    if (!state) return;

    const confirmBtn = document.getElementById("dsa-modal-confirm");
    const uploadNowBtn = document.getElementById("dsa-modal-upload-now");
    const cancelBtn = document.getElementById("dsa-modal-cancel");
    const errEl = document.getElementById("dsa-modal-error");
    const uploadResultEl = document.getElementById("dsa-modal-upload-result");
    const shouldUpload = Boolean(document.getElementById("dsa-modal-upload-pdf")?.checked);
    confirmBtn.disabled = true;
    errEl.style.display = "none";
    uploadResultEl.style.display = "none";

    try {
      const languages = this.selectedLanguages(state.langChoice);
      let updated;
      if (state.mode === "DAY0") {
        updated = await this.sendJson(`/questions/${state.question.id}/day0`, "POST", { languages });
      } else {
        updated = await this.sendJson(`/questions/${state.question.id}/take-reminder`, "POST", {
          type: state.stage,
          languages
        });
      }

      const callback = state.onSuccess;
      window.dispatchEvent(new CustomEvent("dsa:question-updated", { detail: updated }));
      if (typeof callback === "function") {
        await callback(updated);
      } else if (typeof window.refreshActiveView === "function") {
        await window.refreshActiveView(updated);
      }

      if (shouldUpload) {
        confirmBtn.textContent = "Uploading PDF...";
        await this.performModalPdfUpload(state, languages);
      } else {
        uploadResultEl.innerHTML = `
          <div style="padding:10px 12px; border-radius:var(--radius-sm); background:var(--accent-gold-soft); border:1px solid rgba(234,179,8,0.35); color:var(--accent-gold);">
            Attempt saved &amp; Notepad opened. Write your solution, press <strong>Ctrl+S</strong> in Notepad, then click <strong>Upload Saved PDF to Drive</strong>.
          </div>
        `;
        uploadResultEl.style.display = "block";
        confirmBtn.style.display = "none";
        uploadNowBtn.style.display = "inline-flex";
        cancelBtn.textContent = "Done";
      }
    } catch (err) {
      let msg = err.message || "Failed to save attempt.";
      try {
        const parsed = JSON.parse(msg);
        if (parsed.error) msg = parsed.error;
      } catch {
        // plain text error
      }
      errEl.textContent = msg;
      errEl.style.display = "block";
    } finally {
      confirmBtn.disabled = false;
      if (confirmBtn.style.display !== "none" && this._modalState) {
        confirmBtn.textContent = this._modalState.mode === "DAY0"
          ? "Confirm Day 0"
          : (this._modalState.stage === "DAY2" ? "Confirm +2d Review" : "Confirm +2w Review");
      }
    }
  },

  async uploadSavedPdfFromModal() {
    const state = this._modalState;
    if (!state) return;
    const uploadNowBtn = document.getElementById("dsa-modal-upload-now");
    const errEl = document.getElementById("dsa-modal-error");
    errEl.style.display = "none";
    uploadNowBtn.disabled = true;
    uploadNowBtn.textContent = "Uploading PDF...";
    try {
      const languages = this.selectedLanguages(state.langChoice);
      await this.performModalPdfUpload(state, languages);
    } catch (err) {
      let msg = err.message || "Failed to upload PDF.";
      try {
        const parsed = JSON.parse(msg);
        if (parsed.error) msg = parsed.error;
      } catch {
        // plain text error
      }
      errEl.textContent = msg;
      errEl.style.display = "block";
      uploadNowBtn.disabled = false;
      uploadNowBtn.textContent = "Upload Saved PDF to Drive";
    }
  },

  async performModalPdfUpload(state, languages) {
    const confirmBtn = document.getElementById("dsa-modal-confirm");
    const uploadNowBtn = document.getElementById("dsa-modal-upload-now");
    const cancelBtn = document.getElementById("dsa-modal-cancel");
    const uploadResultEl = document.getElementById("dsa-modal-upload-result");

    const uploadRes = await this.sendJson(`/questions/${state.question.id}/upload-pdf`, "POST", {
      stage: state.stage,
      languages
    });
    uploadResultEl.innerHTML = `
      <div style="display:flex; align-items:center; justify-content:space-between; gap:10px; padding:10px 12px; border-radius:var(--radius-sm); background:var(--accent-mint-soft); border:1px solid rgba(45,212,191,0.35);">
        <span style="color:var(--accent-mint); font-weight:500;">Uploaded ${uploadRes.pdfName}</span>
        <a class="btn btn-primary" href="${uploadRes.webViewLink}" target="_blank" rel="noopener">Open PDF in Drive ↗</a>
      </div>
    `;
    uploadResultEl.style.display = "block";
    confirmBtn.style.display = "none";
    uploadNowBtn.style.display = "none";
    cancelBtn.textContent = "Done";
  },

  /* ---------------- Reusable Inline Recall Note Modal ---------------- */

  hasSavedNote(q) {
    if (!q) return false;
    return Boolean(
      (q.noteChoice && q.noteChoice.trim()) ||
      (q.noteChanges && q.noteChanges.trim()) ||
      (q.noteStop && q.noteStop.trim()) ||
      (q.noteGotcha && q.noteGotcha.trim())
    );
  },

  noteBadgeHtml(q) {
    return this.hasSavedNote(q)
      ? `<span class="badge-mint" style="margin-left:6px;">Note saved</span>`
      : "";
  },

  ensureNoteModalRoot() {
    if (document.getElementById("dsa-note-modal")) return;
    const backdrop = document.createElement("div");
    backdrop.id = "dsa-note-modal";
    backdrop.className = "modal-backdrop";
    backdrop.innerHTML = `
      <div class="modal-dialog" role="dialog" aria-modal="true" aria-labelledby="dsa-note-modal-title">
        <div class="modal-header">
          <div>
            <div id="dsa-note-modal-title" class="modal-title">Inline Recall Note</div>
            <div id="dsa-note-modal-subtitle" class="modal-subtitle"></div>
          </div>
          <button id="dsa-note-modal-close" class="btn" type="button">✕</button>
        </div>

        <div style="display:flex; flex-direction:column; gap:4px;">
          <label style="font-size:12px; color:var(--text-secondary);" for="dsa-note-choice">The choice</label>
          <textarea id="dsa-note-choice" class="textarea" placeholder="Why this pattern/state choice?"></textarea>
        </div>

        <div style="display:flex; flex-direction:column; gap:4px;">
          <label style="font-size:12px; color:var(--text-secondary);" for="dsa-note-changes">What changes</label>
          <textarea id="dsa-note-changes" class="textarea" placeholder="State transition / pointer movement..."></textarea>
        </div>

        <div style="display:flex; flex-direction:column; gap:4px;">
          <label style="font-size:12px; color:var(--text-secondary);" for="dsa-note-stop">When it stops</label>
          <textarea id="dsa-note-stop" class="textarea" placeholder="Base case / termination invariant..."></textarea>
        </div>

        <div style="display:flex; flex-direction:column; gap:4px;">
          <label style="font-size:12px; color:var(--text-secondary);" for="dsa-note-gotcha">Language gotcha (Java / C++)</label>
          <textarea id="dsa-note-gotcha" class="textarea" placeholder="Overflow, comparator, 0-index trap..."></textarea>
        </div>

        <div style="display:flex; flex-direction:column; gap:6px;">
          <a id="dsa-note-open-drive" class="btn" href="#" target="_blank" rel="noopener" style="display:none; align-self:flex-start; border-color:rgba(96,165,250,0.45); color:var(--accent-periwinkle);">
            Open Saved PDF / Drive Link ↗
          </a>
          <label style="font-size:12px; color:var(--text-secondary);" for="dsa-note-drive">Manual Drive Link (auto-filled after PDF upload)</label>
          <input id="dsa-note-drive" class="input" type="url" placeholder="https://drive.google.com/..." />
        </div>

        <div id="dsa-note-error" style="display:none; font-size:12px; color:var(--accent-coral);"></div>

        <div class="modal-actions" style="align-items:center; justify-content:space-between;">
          <span id="dsa-note-saved-badge" class="badge-mint" style="display:none;">Saved to TiDB Cloud</span>
          <div style="display:flex; gap:10px; margin-left:auto;">
            <button id="dsa-note-modal-cancel" class="btn" type="button">Close</button>
            <button id="dsa-note-save-btn" class="btn btn-primary" type="button">Save Note</button>
          </div>
        </div>
      </div>
    `;
    document.body.appendChild(backdrop);

    backdrop.addEventListener("click", (e) => {
      if (e.target === backdrop) this.closeNoteModal();
    });
    document.getElementById("dsa-note-modal-close").addEventListener("click", () => this.closeNoteModal());
    document.getElementById("dsa-note-modal-cancel").addEventListener("click", () => this.closeNoteModal());
    document.getElementById("dsa-note-save-btn").addEventListener("click", () => this.saveNoteFromModal());
  },

  async openNoteModal(question, onSuccess) {
    this.ensureNoteModalRoot();
    this._noteModalState = { question, onSuccess };
    this.populateNoteModal(question, false);
    document.getElementById("dsa-note-modal").classList.add("open");

    try {
      const stepParam = question.stepNo ? `?step=${question.stepNo}` : "";
      const latestList = await this.getJson(`/questions${stepParam}`);
      const latest = latestList.find((item) => item.id === question.id);
      if (latest && this._noteModalState && this._noteModalState.question.id === question.id) {
        this._noteModalState.question = latest;
        this.populateNoteModal(latest, false);
      }
    } catch {
      // Keep already-loaded QuestionDto if refresh fails
    }
  },

  populateNoteModal(q, showSavedBadge) {
    const lcNo = q.leetcodeNo ?? q.leetcodeNumber;
    document.getElementById("dsa-note-modal-title").textContent = `Inline Recall Note · #${lcNo} ${q.title}`;
    document.getElementById("dsa-note-modal-subtitle").textContent = `Step ${q.stepNo} · ${q.patternGroup}`;
    document.getElementById("dsa-note-choice").value = q.noteChoice || "";
    document.getElementById("dsa-note-changes").value = q.noteChanges || "";
    document.getElementById("dsa-note-stop").value = q.noteStop || "";
    document.getElementById("dsa-note-gotcha").value = q.noteGotcha || "";
    document.getElementById("dsa-note-drive").value = q.driveFolderUrl || "";

    const driveBtn = document.getElementById("dsa-note-open-drive");
    if (q.driveFolderUrl) {
      driveBtn.href = q.driveFolderUrl;
      driveBtn.style.display = "inline-flex";
    } else {
      driveBtn.style.display = "none";
    }

    document.getElementById("dsa-note-error").style.display = "none";
    document.getElementById("dsa-note-saved-badge").style.display = showSavedBadge ? "inline-flex" : "none";
  },

  closeNoteModal() {
    const modal = document.getElementById("dsa-note-modal");
    if (modal) modal.classList.remove("open");
    this._noteModalState = null;
  },

  async saveNoteFromModal() {
    const state = this._noteModalState;
    if (!state) return;

    const saveBtn = document.getElementById("dsa-note-save-btn");
    const errEl = document.getElementById("dsa-note-error");
    saveBtn.disabled = true;
    errEl.style.display = "none";

    try {
      const updated = await this.sendJson(`/questions/${state.question.id}/note`, "PATCH", {
        noteChoice: document.getElementById("dsa-note-choice").value,
        noteChanges: document.getElementById("dsa-note-changes").value,
        noteStop: document.getElementById("dsa-note-stop").value,
        noteGotcha: document.getElementById("dsa-note-gotcha").value,
        driveFolderUrl: document.getElementById("dsa-note-drive").value
      });
      state.question = updated;
      this.populateNoteModal(updated, true);

      window.dispatchEvent(new CustomEvent("dsa:question-updated", { detail: updated }));
      if (typeof state.onSuccess === "function") {
        await state.onSuccess(updated);
      } else if (typeof window.refreshActiveView === "function") {
        await window.refreshActiveView(updated);
      }
    } catch (err) {
      errEl.textContent = err.message || "Failed to save note.";
      errEl.style.display = "block";
    } finally {
      saveBtn.disabled = false;
    }
  },

  /* ---------------- Browser Notification Scheduler ---------------- */

  isNotifEnabled() {
    return localStorage.getItem(NOTIF_STORAGE_KEYS.enabled) === "true";
  },

  getNotifTime() {
    return localStorage.getItem(NOTIF_STORAGE_KEYS.time) || "19:00";
  },

  getNotifStatusLabel(enabled) {
    if (!("Notification" in window)) return "Browser notifications unsupported";
    if (!enabled) return "Alerts paused (default 19:00)";
    if (Notification.permission === "granted") return `Scheduled daily at ${this.getNotifTime()}`;
    if (Notification.permission === "denied") return "Permission blocked in browser";
    return "Click ON to grant permission";
  },

  bindNotificationControls() {
    const toggleBtn = document.getElementById("notif-toggle-btn");
    const timeInput = document.getElementById("notif-time-input");
    const statusText = document.getElementById("notif-status-text");
    if (!toggleBtn || !timeInput || !statusText) return;

    toggleBtn.addEventListener("click", async () => {
      const nextEnabled = !this.isNotifEnabled();
      if (nextEnabled && "Notification" in window && Notification.permission === "default") {
        await Notification.requestPermission();
      }
      localStorage.setItem(NOTIF_STORAGE_KEYS.enabled, String(nextEnabled));
      toggleBtn.classList.toggle("active", nextEnabled);
      toggleBtn.textContent = nextEnabled ? "ON" : "OFF";
      statusText.textContent = this.getNotifStatusLabel(nextEnabled);
    });

    timeInput.addEventListener("change", () => {
      const val = timeInput.value || "19:00";
      localStorage.setItem(NOTIF_STORAGE_KEYS.time, val);
      statusText.textContent = this.getNotifStatusLabel(this.isNotifEnabled());
    });
  },

  startNotificationScheduler() {
    if (this._notifTimerId !== null) return;
    this.checkDailyReminderNotification();
    this._notifTimerId = window.setInterval(() => {
      this.checkDailyReminderNotification();
    }, 60 * 1000);
  },

  async checkDailyReminderNotification() {
    if (!this.isNotifEnabled()) return;
    if (!("Notification" in window) || Notification.permission !== "granted") return;

    const now = new Date();
    const hh = String(now.getHours()).padStart(2, "0");
    const mm = String(now.getMinutes()).padStart(2, "0");
    const currentHm = `${hh}:${mm}`;
    const configuredHm = this.getNotifTime();

    const todayKey = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, "0")}-${String(now.getDate()).padStart(2, "0")}`;
    if (currentHm !== configuredHm) return;
    if (localStorage.getItem(NOTIF_STORAGE_KEYS.lastFiredDate) === todayKey) return;

    localStorage.setItem(NOTIF_STORAGE_KEYS.lastFiredDate, todayKey);
    try {
      const [due2, due14] = await Promise.all([
        this.getJson("/questions?status=DUE_DAY2"),
        this.getJson("/questions?status=DUE_DAY14")
      ]);
      const count2 = Array.isArray(due2) ? due2.length : 0;
      const count14 = Array.isArray(due14) ? due14.length : 0;
      const total = count2 + count14;
      const body = total > 0
        ? `Due today: ${count2} (+2d) and ${count14} (+2w) blank-editor reviews.`
        : "All +2d and +2w spaced-repetition reviews are caught up for today!";

      new Notification("DSA Reverse Tracker — Daily Review", { body });
    } catch {
      // Ignore transient network errors during background poll
    }
  }
};

window.DsaTracker = DsaTracker;
