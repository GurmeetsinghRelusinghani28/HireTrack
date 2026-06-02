const API = window.location.origin;

async function api(path, options = {}) {
  const res = await fetch(`${API}${path}`, {
    headers: { "Content-Type": "application/json", ...options.headers },
    ...options,
  });
  const json = await res.json();
  if (!json.success) {
    throw new Error(json.message || "Request failed");
  }
  return json.data;
}

function toast(msg, type = "success") {
  const el = document.getElementById("toast");
  el.textContent = msg;
  el.className = `toast ${type}`;
  setTimeout(() => el.classList.add("hidden"), 4000);
}

function setApiStatus(ok, text) {
  const el = document.getElementById("apiStatus");
  el.textContent = text;
  el.className = `status-badge ${ok ? "ok" : "err"}`;
}

document.querySelectorAll(".tab").forEach((btn) => {
  btn.addEventListener("click", () => {
    document.querySelectorAll(".tab").forEach((t) => t.classList.remove("active"));
    document.querySelectorAll(".panel").forEach((p) => p.classList.remove("active"));
    btn.classList.add("active");
    document.getElementById(`panel-${btn.dataset.tab}`).classList.add("active");
  });
});

async function loadJobs() {
  const jobs = await api("/api/jobs");
  const el = document.getElementById("jobsList");
  if (!jobs.length) {
    el.innerHTML = "<p class='muted'>No jobs yet. Add one above.</p>";
    return;
  }
  el.innerHTML = jobs
    .map(
      (j) => `
    <div class="list-item">
      <strong>#${j.id}</strong> ${escapeHtml(j.title)} @ ${escapeHtml(j.company)}
      <br><span class="muted">${escapeHtml(j.location || "—")} · ${escapeHtml(j.statusType)}</span>
    </div>`
    )
    .join("");
  return jobs;
}

async function loadApplications() {
  const status = document.getElementById("filterStatus").value;
  const path = status ? `/api/applications?status=${encodeURIComponent(status)}` : "/api/applications";
  const apps = await api(path);
  const el = document.getElementById("appsList");
  if (!apps.length) {
    el.innerHTML = "<p class='muted'>No applications found.</p>";
    return;
  }
  el.innerHTML = apps
    .map(
      (a) => `
    <div class="list-item">
      <strong>#${a.id}</strong> ${escapeHtml(a.applicantName)} → ${escapeHtml(a.jobTitle)} (${escapeHtml(a.company)})
      <br><span class="muted">${escapeHtml(a.currentStatus)} · applied ${escapeHtml(a.appliedDate)}</span>
    </div>`
    )
    .join("");
}

async function fillSelects() {
  const [jobs, applicants] = await Promise.all([api("/api/jobs"), api("/api/applicants")]);
  const jobSel = document.getElementById("selectJob");
  const appSel = document.getElementById("selectApplicant");
  jobSel.innerHTML = jobs.map((j) => `<option value="${j.id}">#${j.id} ${escapeHtml(j.title)}</option>`).join("");
  appSel.innerHTML = applicants
    .map((a) => `<option value="${a.id}">#${a.id} ${escapeHtml(a.name)}</option>`)
    .join("");
}

function escapeHtml(s) {
  if (s == null) return "";
  return String(s)
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;");
}

document.getElementById("formJob").addEventListener("submit", async (e) => {
  e.preventDefault();
  const fd = new FormData(e.target);
  try {
    await api("/api/jobs", {
      method: "POST",
      body: JSON.stringify({
        title: fd.get("title"),
        company: fd.get("company"),
        location: fd.get("location"),
        statusType: fd.get("statusType"),
      }),
    });
    toast("Job saved");
    e.target.reset();
    await loadJobs();
    await fillSelects();
  } catch (err) {
    toast(err.message, "error");
  }
});

document.getElementById("formApplicant").addEventListener("submit", async (e) => {
  e.preventDefault();
  const fd = new FormData(e.target);
  try {
    await api("/api/applicants", {
      method: "POST",
      body: JSON.stringify({
        name: fd.get("name"),
        email: fd.get("email"),
        phone: fd.get("phone"),
      }),
    });
    toast("Applicant saved");
    e.target.reset();
    await fillSelects();
  } catch (err) {
    toast(err.message, "error");
  }
});

document.getElementById("formApply").addEventListener("submit", async (e) => {
  e.preventDefault();
  const fd = new FormData(e.target);
  const body = {
    applicantId: Number(fd.get("applicantId")),
    jobId: Number(fd.get("jobId")),
  };
  if (fd.get("appliedDate")) body.appliedDate = fd.get("appliedDate");
  try {
    await api("/api/applications", { method: "POST", body: JSON.stringify(body) });
    toast("Application submitted");
    await loadApplications();
  } catch (err) {
    toast(err.message, "error");
  }
});

document.getElementById("formStatus").addEventListener("submit", async (e) => {
  e.preventDefault();
  const fd = new FormData(e.target);
  const id = fd.get("applicationId");
  try {
    await api(`/api/applications/${id}/status`, {
      method: "PUT",
      body: JSON.stringify({ status: fd.get("status"), notes: fd.get("notes") }),
    });
    toast("Status updated");
    await loadApplications();
  } catch (err) {
    toast(err.message, "error");
  }
});

document.getElementById("formHistory").addEventListener("submit", async (e) => {
  e.preventDefault();
  const id = new FormData(e.target).get("applicationId");
  try {
    const logs = await api(`/api/applications/${id}/history`);
    const el = document.getElementById("historyList");
    if (!logs.length) {
      el.innerHTML = "<p class='muted'>No history.</p>";
      return;
    }
    el.innerHTML = logs
      .map(
        (l) => `
      <div class="list-item">
        <strong>${escapeHtml(l.status)}</strong> · ${escapeHtml(l.changedAt)}
        ${l.notes ? `<br><span class="muted">${escapeHtml(l.notes)}</span>` : ""}
      </div>`
      )
      .join("");
  } catch (err) {
    toast(err.message, "error");
  }
});

document.getElementById("filterStatus").addEventListener("change", loadApplications);
document.getElementById("btnRefreshApps").addEventListener("click", loadApplications);

async function init() {
  try {
    await api("/api/jobs");
    setApiStatus(true, "API connected");
    await loadJobs();
    await loadApplications();
    await fillSelects();
    document.getElementById("toast").classList.add("hidden");
  } catch (err) {
    setApiStatus(false, "API offline");
    document.getElementById("jobsList").innerHTML =
      `<p class="muted">Start backend: mvn exec:java -Dexec.mainClass=com.hiretrack.api.ApiServer</p>`;
    document.getElementById("appsList").innerHTML = `<p class="muted">${escapeHtml(err.message)}</p>`;
  }
}

init();
