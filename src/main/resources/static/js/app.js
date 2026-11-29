/* ===========================================================
   GridSilo shared toolkit: layout, API calls, forms, tables
   =========================================================== */
(function () {
  "use strict";

  // ---------- icons ----------
  const ICONS = {
    dashboard: '<rect x="3" y="3" width="7" height="7"/><rect x="14" y="3" width="7" height="7"/><rect x="14" y="14" width="7" height="7"/><rect x="3" y="14" width="7" height="7"/>',
    silo: '<path d="M5 6c0-1.7 3.1-3 7-3s7 1.3 7 3-3.1 3-7 3-7-1.3-7-3z"/><path d="M5 6v12c0 1.7 3.1 3 7 3s7-1.3 7-3V6"/><path d="M5 12c0 1.7 3.1 3 7 3s7-1.3 7-3"/>',
    telemetry: '<polyline points="22 12 18 12 15 21 9 3 6 12 2 12"/>',
    aeration: '<path d="M9.59 4.59A2 2 0 1 1 11 8H2m10.59 11.41A2 2 0 1 0 14 16H2m15.73-8.27A2.5 2.5 0 1 1 19.5 12H2"/>',
    users: '<path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/>',
    truck: '<rect x="1" y="3" width="15" height="13"/><polygon points="16 8 20 8 23 11 23 16 16 16 16 8"/><circle cx="5.5" cy="18.5" r="2.5"/><circle cx="18.5" cy="18.5" r="2.5"/>',
    cart: '<circle cx="9" cy="21" r="1"/><circle cx="20" cy="21" r="1"/><path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6"/>',
    package: '<path d="M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z"/><polyline points="3.27 6.96 12 12.01 20.73 6.96"/><line x1="12" y1="22.08" x2="12" y2="12"/>',
    invoice: '<path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="16" y1="13" x2="8" y2="13"/><line x1="16" y1="17" x2="8" y2="17"/>',
    receipt: '<path d="M4 2v20l2-1 2 1 2-1 2 1 2-1 2 1 2-1V2l-2 1-2-1-2 1-2-1-2 1-2-1z"/><line x1="8" y1="8" x2="16" y2="8"/><line x1="8" y1="12" x2="16" y2="12"/>',
    card: '<rect x="1" y="4" width="22" height="16" rx="2"/><line x1="1" y1="10" x2="23" y2="10"/>',
    book: '<path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"/><path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"/>',
    pie: '<path d="M21.21 15.89A10 10 0 1 1 8 2.83"/><path d="M22 12A10 10 0 0 0 12 2v10z"/>',
    chart: '<line x1="12" y1="20" x2="12" y2="10"/><line x1="18" y1="20" x2="18" y2="4"/><line x1="6" y1="20" x2="6" y2="16"/>',
    menu: '<line x1="3" y1="12" x2="21" y2="12"/><line x1="3" y1="6" x2="21" y2="6"/><line x1="3" y1="18" x2="21" y2="18"/>',
    plus: '<line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/>',
    edit: '<path d="M12 20h9"/><path d="M16.5 3.5a2.12 2.12 0 0 1 3 3L7 19l-4 1 1-4z"/>',
    trash: '<polyline points="3 6 5 6 21 6"/><path d="M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6"/><path d="M10 11v6M14 11v6"/><path d="M9 6V4a1 1 0 0 1 1-1h4a1 1 0 0 1 1 1v2"/>',
    search: '<circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/>',
    alert: '<path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"/><line x1="12" y1="9" x2="12" y2="13"/><line x1="12" y1="17" x2="12.01" y2="17"/>',
    check: '<polyline points="20 6 9 17 4 12"/>',
    wallet: '<path d="M20 12V8H6a2 2 0 0 1 0-4h12v4"/><path d="M4 6v12a2 2 0 0 0 2 2h14v-4"/><path d="M18 12a2 2 0 0 0 0 4h4v-4z"/>',
    trend: '<polyline points="23 6 13.5 15.5 8.5 10.5 1 18"/><polyline points="17 6 23 6 23 12"/>',
    download: '<path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="7 10 12 15 17 10"/><line x1="12" y1="15" x2="12" y2="3"/>',
    print: '<polyline points="6 9 6 2 18 2 18 9"/><path d="M6 18H4a2 2 0 0 1-2-2v-5a2 2 0 0 1 2-2h16a2 2 0 0 1 2 2v5a2 2 0 0 1-2 2h-2"/><rect x="6" y="14" width="12" height="8"/>',
    thermo: '<path d="M14 14.76V3.5a2.5 2.5 0 0 0-5 0v11.26a4.5 4.5 0 1 0 5 0z"/>'
  };
  function icon(name) {
    return '<svg class="icon" viewBox="0 0 24 24" aria-hidden="true">' + (ICONS[name] || "") + "</svg>";
  }

  // ---------- navigation ----------
  const NAV = [
    { group: "Overview", items: [["dashboard", "Dashboard", "dashboard.html", "dashboard"]] },
    { group: "Silo Operations", items: [
      ["silos", "Silo Management", "silos.html", "silo"],
      ["telemetry", "Telemetry", "telemetry.html", "telemetry"],
      ["aeration", "Aeration", "aeration.html", "aeration"]] },
    { group: "Trade", items: [
      ["customers", "Customers", "customers.html", "users"],
      ["vendors", "Vendors", "vendors.html", "truck"],
      ["sales-orders", "Sales Orders", "sales-orders.html", "cart"],
      ["purchase-orders", "Purchase Orders", "purchase-orders.html", "package"]] },
    { group: "Finance", items: [
      ["customer-invoices", "Invoices", "customer-invoices.html", "invoice"],
      ["vendor-bills", "Bills", "vendor-bills.html", "receipt"],
      ["payments", "Payments", "payments.html", "card"],
      ["accounting", "Accounting", "accounting.html", "book"],
      ["budget", "Budget", "budget.html", "pie"],
      ["reports", "Reports", "reports.html", "chart"]] }
  ];

  // ---------- helpers ----------
  const esc = (v) => String(v ?? "").replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
  const moneyFmt = new Intl.NumberFormat("en-IN", { maximumFractionDigits: 0 });
  const money = (n) => "₹" + moneyFmt.format(Math.round(Number(n) || 0));
  const num = (n, d = 0) => (Number(n) || 0).toLocaleString("en-IN", { maximumFractionDigits: d });
  const parseDate = (v) => { if (!v) return null; const d = new Date(String(v).replace(/(\.\d{3})\d+/, "$1")); return isNaN(d) ? null : d; };
  const fmtDate = (v) => { const d = parseDate(v); return d ? d.toLocaleDateString("en-GB", { day: "2-digit", month: "short", year: "numeric" }) : "-"; };
  const fmtDateTime = (v) => { const d = parseDate(v); return d ? fmtDate(v) + ", " + d.toLocaleTimeString("en-GB", { hour: "2-digit", minute: "2-digit" }) : "-"; };
  const todayISO = () => { const d = new Date(); return d.getFullYear() + "-" + String(d.getMonth() + 1).padStart(2, "0") + "-" + String(d.getDate()).padStart(2, "0"); };

  const GOOD = ["ACTIVE", "COMPLETED", "PAID", "NORMAL", "CONFIRMED", "CREDIT"];
  const WARN = ["PENDING", "MAINTENANCE", "AERATION REQUIRED", "OVERDUE"];
  const BAD = ["INACTIVE", "CANCELLED"];
  const INFO = ["DEBIT"];
  function badge(status) {
    const s = String(status ?? "").toUpperCase();
    if (!s) return '<span class="badge mute">-</span>';
    const cls = GOOD.includes(s) ? "" : WARN.includes(s) ? "warn" : BAD.includes(s) ? "bad" : INFO.includes(s) ? "info" : "mute";
    const bad = s === "AERATION REQUIRED" ? "bad" : cls;
    const label = s.charAt(0) + s.slice(1).toLowerCase().replace(/_/g, " ");
    return '<span class="badge ' + bad + '">' + esc(label) + "</span>";
  }

  // ---------- API ----------
  async function api(url, options) {
    options = options || {};
    const init = { method: options.method || "GET", headers: {} };
    if (options.body !== undefined) {
      init.headers["Content-Type"] = "application/json";
      init.body = JSON.stringify(options.body);
    }
    let res;
    try {
      res = await fetch(url, init);
    } catch (e) {
      throw new Error("Cannot reach the server. Make sure the application is running.");
    }
    const text = await res.text();
    let data = text;
    try { data = text ? JSON.parse(text) : null; } catch (e) { /* plain text answer */ }
    if (!res.ok) {
      throw new Error((data && data.error) || "Request failed (" + res.status + ").");
    }
    return data;
  }

  // ---------- toast ----------
  function toast(message, type) {
    let box = document.querySelector(".toasts");
    if (!box) { box = document.createElement("div"); box.className = "toasts"; document.body.appendChild(box); }
    const t = document.createElement("div");
    t.className = "toast" + (type === "error" ? " error" : "");
    t.textContent = message;
    box.appendChild(t);
    setTimeout(() => t.remove(), type === "error" ? 6000 : 3200);
  }

  // ---------- modals ----------
  function openModal(html) {
    const back = document.createElement("div");
    back.className = "modal-back";
    back.innerHTML = '<div class="modal" role="dialog" aria-modal="true">' + html + "</div>";
    document.body.appendChild(back);
    return back;
  }

  function confirmBox(message, okLabel) {
    return new Promise((resolve) => {
      const back = openModal(
        '<div class="modal-head"><h2>Please confirm</h2></div>' +
        '<div class="modal-body"><p>' + esc(message) + "</p></div>" +
        '<div class="modal-foot"><button class="btn secondary" data-no>Cancel</button>' +
        '<button class="btn danger" data-yes>' + esc(okLabel || "Delete") + "</button></div>");
      const done = (v) => { back.remove(); resolve(v); };
      back.querySelector("[data-no]").onclick = () => done(false);
      back.querySelector("[data-yes]").onclick = () => done(true);
      back.addEventListener("mousedown", (e) => { if (e.target === back) done(false); });
    });
  }

  // fields: [{name,label,type,options,required,step,min,placeholder,full,list}]
  function formModal(opts) {
    return new Promise((resolve) => {
      const values = opts.values || {};
      const listId = (f) => "dl-" + f.name;
      const fieldHtml = (f) => {
        const v = values[f.name] ?? "";
        const id = "f-" + f.name;
        let input;
        if (f.type === "select") {
          input = '<select id="' + id + '" name="' + f.name + '">' +
            (f.options || []).map((o) => {
              const val = typeof o === "object" ? o.value : o;
              const lab = typeof o === "object" ? o.label : o;
              return '<option value="' + esc(val) + '"' + (String(val) === String(v) ? " selected" : "") + ">" + esc(lab) + "</option>";
            }).join("") + "</select>";
        } else if (f.type === "textarea") {
          input = '<textarea id="' + id + '" name="' + f.name + '" rows="3">' + esc(v) + "</textarea>";
        } else {
          input = '<input id="' + id + '" name="' + f.name + '" type="' + (f.type || "text") + '" value="' + esc(v) + '"' +
            (f.step ? ' step="' + f.step + '"' : "") + (f.min !== undefined ? ' min="' + f.min + '"' : "") +
            (f.placeholder ? ' placeholder="' + esc(f.placeholder) + '"' : "") +
            (f.list ? ' list="' + listId(f) + '" autocomplete="off"' : "") + ">" +
            (f.list ? '<datalist id="' + listId(f) + '">' + f.list.map((o) => '<option value="' + esc(o) + '">').join("") + "</datalist>" : "");
        }
        return '<div class="field' + (f.full ? " full" : "") + '"><label for="' + id + '">' + esc(f.label) +
          (f.required ? ' <span class="req">*</span>' : "") + "</label>" + input + "</div>";
      };
      const back = openModal(
        '<form novalidate><div class="modal-head"><h2>' + esc(opts.title) + "</h2></div>" +
        '<div class="modal-body"><div class="form-error" hidden></div><div class="form-grid">' +
        opts.fields.map(fieldHtml).join("") + "</div></div>" +
        '<div class="modal-foot"><button type="button" class="btn secondary" data-cancel>Cancel</button>' +
        '<button type="submit" class="btn">' + esc(opts.submitLabel || "Save") + "</button></div></form>");
      const form = back.querySelector("form");
      const errBox = back.querySelector(".form-error");
      const close = (v) => { back.remove(); resolve(v); };
      back.querySelector("[data-cancel]").onclick = () => close(null);
      back.addEventListener("mousedown", (e) => { if (e.target === back) close(null); });
      const first = form.querySelector("input, select, textarea");
      if (first) first.focus();

      form.addEventListener("submit", async (e) => {
        e.preventDefault();
        const out = {};
        for (const f of opts.fields) {
          const raw = form.elements[f.name].value.trim();
          if (f.required && raw === "") { return showErr(f.label + " is required."); }
          if (f.type === "number") {
            if (raw === "") { out[f.name] = null; continue; }
            const n = Number(raw);
            if (isNaN(n)) return showErr(f.label + " must be a number.");
            if (f.min !== undefined && n < f.min) return showErr(f.label + " must be at least " + f.min + ".");
            if (f.max !== undefined && n > f.max) return showErr(f.label + " must be at most " + f.max + ".");
            out[f.name] = n;
          } else {
            out[f.name] = raw;
          }
        }
        const btn = form.querySelector('[type="submit"]');
        btn.disabled = true;
        try {
          if (opts.submit) await opts.submit(out);
          close(out);
        } catch (err) {
          btn.disabled = false;
          showErr(err.message);
        }
      });
      function showErr(msg) { errBox.textContent = msg; errBox.hidden = false; }
    });
  }

  // ---------- layout ----------
  function buildShell(pageKey, title, subtitle) {
    const nav = NAV.map((g) =>
      '<div class="nav-group"><span>' + g.group + "</span>" +
      g.items.map((i) => '<a href="' + i[2] + '"' + (i[0] === pageKey ? ' class="active" aria-current="page"' : "") + ">" + icon(i[3]) + i[1] + "</a>").join("") +
      "</div>").join("");

    document.title = title + " · GridSilo";
    const app = document.getElementById("app");
    app.className = "app";
    app.innerHTML =
      '<aside class="sidebar" id="sidebar">' +
      '<a class="brand" href="dashboard.html"><span class="brand-logo">' + icon("silo") + "</span><span><b>GridSilo</b><small>Grain Silo Management</small></span></a>" +
      '<nav class="nav">' + nav + "</nav>" +
      '<div class="sidebar-foot">GridSilo &middot; Silo operations &amp; finance</div></aside>' +
      '<div class="scrim" id="scrim"></div>' +
      '<div class="main"><header class="topbar">' +
      '<button class="menu-btn" id="menuBtn" aria-label="Open menu">' + icon("menu") + "</button>" +
      "<div><h1>" + esc(title) + "</h1><p>" + esc(subtitle || "") + "</p></div><div class=\"spacer\"></div>" +
      '<div class="today">' + new Date().toLocaleDateString("en-GB", { weekday: "long", day: "numeric", month: "long", year: "numeric" }) + "</div></header>" +
      '<main class="content" id="content"></main></div>';

    const close = () => document.body.classList.remove("nav-open");
    document.getElementById("menuBtn").onclick = () => document.body.classList.toggle("nav-open");
    document.getElementById("scrim").onclick = close;
    document.querySelectorAll(".nav a").forEach((a) => a.addEventListener("click", close));
    document.addEventListener("keydown", (e) => { if (e.key === "Escape") close(); });
    return document.getElementById("content");
  }

  function statCard(s) {
    return '<div class="card stat"><div class="ico ' + (s.tone || "") + '">' + icon(s.icon || "chart") + "</div><div>" +
      '<div class="label">' + esc(s.label) + '</div><div class="value' + (s.negative ? " neg" : "") + '">' + s.value + "</div>" +
      (s.sub ? '<div class="sub">' + esc(s.sub) + "</div>" : "") + "</div></div>";
  }

  // ---------- generic CRUD page ----------
  /*
    config: {
      root, endpoint, singular,
      columns: [{label, key, num, render(row, ctx)}],
      fields: [...], fixed: {…}, filter(row), load() -> rows (optional),
      stats(rows, ctx) -> [stat], filterBy: {key, label, options},
      extraActions: [{label, icon, show(row), run(row)}],
      canEdit (default true), sort(a,b), onLoad(rows, ctx), toBody(values,row), emptyText
    }
  */
  function crud(config) {
    const root = config.root;
    const canEdit = config.canEdit !== false;
    let rows = [];
    let ctx = {};
    let query = "";
    let filterValue = "";

    root.innerHTML =
      '<div class="grid stats" id="crud-stats" hidden></div>' +
      (config.top ? '<div id="crud-top"></div>' : "") +
      '<div class="card"><div class="toolbar">' +
      '<div class="search">' + icon("search") + '<input type="search" id="crud-search" placeholder="Search ' + esc(config.singular.toLowerCase()) + 's..." aria-label="Search"></div>' +
      (config.filterBy ? '<select id="crud-filter" aria-label="Filter"><option value="">' + esc(config.filterBy.label) + "</option>" +
        config.filterBy.options.map((o) => "<option>" + esc(o) + "</option>").join("") + "</select>" : "") +
      '<div class="grow"></div><button class="btn" id="crud-add">' + icon("plus") + " " + esc(config.addLabel || "Add " + config.singular) + "</button></div>" +
      '<div class="table-wrap" id="crud-table"><div class="loading">Loading...</div></div>' +
      '<div class="table-foot" id="crud-foot"></div></div>';

    const $ = (id) => root.querySelector("#" + id);

    async function reload() {
      try {
        if (config.load) {
          const r = await config.load();
          rows = r.rows; ctx = r.ctx || {};
        } else {
          let data = await api(config.endpoint);
          if (config.filter) data = data.filter(config.filter);
          rows = data;
        }
        if (config.onLoad) config.onLoad(rows, ctx);
        render();
      } catch (e) {
        $("crud-table").innerHTML = '<div class="empty"><b>Could not load data</b>' + esc(e.message) + "</div>";
      }
    }

    function visibleRows() {
      const q = query.toLowerCase();
      let list = rows.filter((r) => {
        if (filterValue && String(r[config.filterBy.key] ?? "").toUpperCase() !== filterValue.toUpperCase()) return false;
        if (!q) return true;
        return Object.values(r).some((v) => typeof v !== "object" && String(v ?? "").toLowerCase().includes(q));
      });
      const sorter = config.sort || ((a, b) => b.id - a.id);
      return list.sort(sorter);
    }

    function render() {
      if (config.stats) {
        const box = $("crud-stats");
        box.hidden = false;
        box.innerHTML = config.stats(rows, ctx).map(statCard).join("");
      }
      const list = visibleRows();
      const cols = config.columns;
      if (!list.length) {
        $("crud-table").innerHTML = '<div class="empty"><b>' + (rows.length ? "No matching records" : "Nothing here yet") + "</b>" +
          esc(rows.length ? "Try a different search." : (config.emptyText || "Use the Add button to create the first record.")) + "</div>";
      } else {
        const hasActions = canEdit || config.canDelete !== false || (config.extraActions || []).length;
        $("crud-table").innerHTML = "<table><thead><tr>" +
          cols.map((c) => "<th" + (c.num ? ' class="num"' : "") + ">" + esc(c.label) + "</th>").join("") +
          (hasActions ? '<th class="num">Actions</th>' : "") + "</tr></thead><tbody>" +
          list.map((r) => "<tr>" + cols.map((c) => {
            const v = c.render ? c.render(r, ctx) : esc(r[c.key] ?? "-");
            return "<td" + (c.num ? ' class="num"' : "") + ">" + v + "</td>";
          }).join("") + (hasActions ? '<td><div class="row-actions">' +
            (config.extraActions || []).map((a, i) => (!a.show || a.show(r)) ?
              '<button class="btn small secondary" data-x="' + i + '" data-id="' + r.id + '">' + esc(a.label) + "</button>" : "").join("") +
            (canEdit ? '<button class="icon-btn" title="Edit" aria-label="Edit" data-edit="' + r.id + '">' + icon("edit") + "</button>" : "") +
            (config.canDelete !== false ? '<button class="icon-btn del" title="Delete" aria-label="Delete" data-del="' + r.id + '">' + icon("trash") + "</button>" : "") +
            "</div></td>" : "") + "</tr>").join("") + "</tbody></table>";
      }
      $("crud-foot").textContent = "Showing " + list.length + " of " + rows.length + " record" + (rows.length === 1 ? "" : "s");
    }

    function dateToDateField(v) { return v ? String(v).slice(0, 10) : ""; }

    const fieldList = () => (typeof config.fields === "function" ? config.fields(ctx) : config.fields);

    function openForm(row) {
      const editing = !!row;
      const values = {};
      const fields = fieldList();
      for (const f of fields) {
        if (editing) values[f.name] = f.type === "date" ? dateToDateField(row[f.name]) : (row[f.name] ?? "");
        else values[f.name] = typeof f.default === "function" ? f.default() : (f.default ?? (f.type === "date" ? todayISO() : ""));
      }
      return formModal({
        title: (editing ? "Edit " : "Add ") + config.singular,
        submitLabel: editing ? "Save changes" : "Add " + config.singular.toLowerCase(),
        fields, values,
        submit: async (v) => {
          const body = Object.assign({}, v, config.fixed || {});
          for (const f of fields) {
            if (f.type === "date") {
              if (!v[f.name]) delete body[f.name];
              else if (editing && dateToDateField(row[f.name]) === v[f.name]) body[f.name] = row[f.name];
              else body[f.name] = v[f.name] + "T00:00:00";
            }
          }
          if (config.toBody) config.toBody(body, row);
          if (editing) await api(config.endpoint + "/" + row.id, { method: "PUT", body });
          else await api(config.endpoint, { method: "POST", body });
        }
      }).then((res) => { if (res) { toast(config.singular + (editing ? " updated." : " added.")); reload(); } });
    }

    $("crud-add").onclick = () => openForm(null);
    $("crud-search").oninput = (e) => { query = e.target.value; render(); };
    if (config.filterBy) $("crud-filter").onchange = (e) => { filterValue = e.target.value; render(); };

    root.addEventListener("click", async (e) => {
      const btn = e.target.closest("button[data-edit], button[data-del], button[data-x]");
      if (!btn) return;
      if (btn.dataset.edit) {
        openForm(rows.find((r) => String(r.id) === btn.dataset.edit));
      } else if (btn.dataset.del) {
        const row = rows.find((r) => String(r.id) === btn.dataset.del);
        const label = config.describe ? config.describe(row) : config.singular + " #" + row.id;
        if (await confirmBox("Delete " + label + "? This cannot be undone.")) {
          try { await api(config.endpoint + "/" + row.id, { method: "DELETE" }); toast(config.singular + " deleted."); reload(); }
          catch (err) { toast(err.message, "error"); }
        }
      } else {
        const action = config.extraActions[Number(btn.dataset.x)];
        const row = rows.find((r) => String(r.id) === btn.dataset.id);
        try { await action.run(row); reload(); } catch (err) { toast(err.message, "error"); }
      }
    });

    reload();
    return { reload, getRows: () => rows, openForm, topEl: () => root.querySelector("#crud-top") };
  }

  // ---------- CSV ----------
  function downloadCSV(filename, header, records) {
    const q = (v) => '"' + String(v ?? "").replace(/"/g, '""') + '"';
    const csv = [header.map(q).join(",")].concat(records.map((r) => r.map(q).join(","))).join("\r\n");
    const url = URL.createObjectURL(new Blob(["﻿" + csv], { type: "text/csv;charset=utf-8" }));
    const a = document.createElement("a");
    a.href = url; a.download = filename; document.body.appendChild(a); a.click();
    setTimeout(() => { URL.revokeObjectURL(url); a.remove(); }, 500);
  }

  // The 6 record kinds stored in the "transactions" table
  const TYPE_LABELS = {
    SALE: "Sales order", PURCHASE: "Purchase order", CUSTOMER_INVOICE: "Customer invoice",
    VENDOR_BILL: "Vendor bill", CUSTOMER_PAYMENT: "Customer payment", VENDOR_PAYMENT: "Vendor payment"
  };

  window.GS = {
    icon, esc, money, num, fmtDate, fmtDateTime, parseDate, badge, api, toast, formModal, confirmBox,
    buildShell, statCard, crud, downloadCSV, todayISO, TYPE_LABELS,
    // call once per page: sets up the shell and returns the content element
    page(key, title, subtitle) { return buildShell(key, title, subtitle); }
  };
})();
