/* Tiny dependency-free SVG charts: bar, line, donut */
(function () {
  "use strict";
  const NS = "http://www.w3.org/2000/svg";
  const COLORS = ["#166534", "#c2761b", "#1d6fa5", "#7aa874", "#8c5a9e", "#b42318"];
  const registry = [];
  let tip;

  function tooltip(text, x, y) {
    if (!tip) { tip = document.createElement("div"); tip.className = "chart-tip"; document.body.appendChild(tip); }
    if (text === null) { tip.style.opacity = 0; return; }
    tip.textContent = text;
    tip.style.left = Math.min(x + 14, window.innerWidth - tip.offsetWidth - 8) + "px";
    tip.style.top = (y + 14) + "px";
    tip.style.opacity = 1;
  }
  function el(name, attrs, parent) {
    const e = document.createElementNS(NS, name);
    for (const k in attrs) e.setAttribute(k, attrs[k]);
    if (parent) parent.appendChild(e);
    return e;
  }
  function hover(node, text) {
    node.addEventListener("mousemove", (e) => tooltip(text, e.clientX, e.clientY));
    node.addEventListener("mouseleave", () => tooltip(null));
  }
  function niceMax(v) {
    if (v <= 0) return 1;
    const p = Math.pow(10, Math.floor(Math.log10(v)));
    const n = v / p;
    return (n <= 1 ? 1 : n <= 2 ? 2 : n <= 5 ? 5 : 10) * p;
  }
  function short(v) {
    const a = Math.abs(v);
    if (a >= 1e7) return (v / 1e7).toFixed(a % 1e7 ? 1 : 0) + "Cr";
    if (a >= 1e5) return (v / 1e5).toFixed(a % 1e5 ? 1 : 0) + "L";
    if (a >= 1e3) return (v / 1e3).toFixed(a % 1e3 ? 1 : 0) + "k";
    return String(Math.round(v * 10) / 10);
  }
  function legend(series) {
    return '<div class="legend">' + series.map((s, i) => '<span><i style="background:' + (s.color || COLORS[i % COLORS.length]) + '"></i>' + s.name + "</span>").join("") + "</div>";
  }

  // opts: {labels:[], series:[{name,values,color}], format(v)}
  function cartesian(host, opts, kind) {
    const W = Math.max(host.clientWidth, 280), H = 260;
    const m = { l: 48, r: 12, t: 12, b: 28 };
    const svg = el("svg", { viewBox: "0 0 " + W + " " + H, role: "img" });
    const fmt = opts.format || short;
    const all = opts.series.flatMap((s) => s.values);
    const max = niceMax(Math.max.apply(null, all.concat([0])));
    const min = Math.min.apply(null, all.concat([0]));
    const lo = min < 0 ? -niceMax(-min) : 0;
    const pw = W - m.l - m.r, ph = H - m.t - m.b;
    const y = (v) => m.t + ph - ((v - lo) / (max - lo)) * ph;
    for (let i = 0; i <= 4; i++) {
      const v = lo + ((max - lo) * i) / 4;
      el("line", { x1: m.l, x2: W - m.r, y1: y(v), y2: y(v), stroke: "#e3ebe6" }, svg);
      const t = el("text", { x: m.l - 8, y: y(v) + 4, "text-anchor": "end" }, svg);
      t.textContent = short(v);
    }
    const n = opts.labels.length;
    const step = pw / Math.max(n, 1);
    opts.labels.forEach((lab, i) => {
      const t = el("text", { x: m.l + step * i + step / 2, y: H - 8, "text-anchor": "middle" }, svg);
      t.textContent = lab;
    });
    if (kind === "bar") {
      const k = opts.series.length;
      const gw = Math.min(step * 0.72, 64 * k);
      const bw = gw / k;
      opts.series.forEach((s, si) => {
        s.values.forEach((v, i) => {
          const x = m.l + step * i + (step - gw) / 2 + bw * si;
          const top = Math.min(y(v), y(0)), h = Math.abs(y(v) - y(0));
          const r = el("rect", { x: x + 1, y: top, width: Math.max(bw - 2, 1), height: Math.max(h, v ? 1 : 0), rx: 3, fill: s.color || COLORS[si % COLORS.length] }, svg);
          hover(r, opts.labels[i] + " · " + s.name + ": " + (opts.format ? opts.format(v) : v));
        });
      });
    } else {
      opts.series.forEach((s, si) => {
        const color = s.color || COLORS[si % COLORS.length];
        const pts = s.values.map((v, i) => [m.l + step * i + step / 2, y(v)]);
        if (pts.length > 1) el("polyline", { points: pts.map((p) => p.join(",")).join(" "), fill: "none", stroke: color, "stroke-width": 2.5, "stroke-linejoin": "round" }, svg);
        pts.forEach((p, i) => {
          const c = el("circle", { cx: p[0], cy: p[1], r: 4, fill: "#fff", stroke: color, "stroke-width": 2 }, svg);
          hover(c, opts.labels[i] + " · " + s.name + ": " + (opts.format ? opts.format(s.values[i]) : s.values[i]));
        });
      });
    }
    host.innerHTML = "";
    host.appendChild(svg);
    if (opts.series.length > 1 || opts.legend) host.insertAdjacentHTML("beforeend", legend(opts.series));
  }

  // opts: {items:[{label,value,color}], center, format}
  function donut(host, opts) {
    const total = opts.items.reduce((a, b) => a + b.value, 0);
    host.innerHTML = "";
    if (!total) { host.innerHTML = '<div class="empty">No data yet</div>'; return; }
    const S = 200, R = 80, r = 52, c = S / 2;
    const svg = el("svg", { viewBox: "0 0 " + S + " " + S, role: "img", style: "max-width:220px;margin:0 auto" });
    let a0 = -Math.PI / 2;
    opts.items.forEach((it, i) => {
      if (!it.value) return;
      const a1 = a0 + (it.value / total) * Math.PI * 2 - (opts.items.length > 1 ? 0.02 : 0);
      const large = a1 - a0 > Math.PI ? 1 : 0;
      const p = (rad, a) => [c + rad * Math.cos(a), c + rad * Math.sin(a)];
      const full = it.value === total;
      const A = p(R, a0), B = p(R, full ? a0 + 6.28 : a1), C = p(r, full ? a0 + 6.28 : a1), D = p(r, a0);
      const d = "M" + A + " A" + R + "," + R + " 0 " + large + " 1 " + B + " L" + C + " A" + r + "," + r + " 0 " + large + " 0 " + D + " Z";
      const path = el("path", { d: d, fill: it.color || COLORS[i % COLORS.length] }, svg);
      hover(path, it.label + ": " + (opts.format ? opts.format(it.value) : it.value));
      a0 = a1 + 0.02;
    });
    if (opts.center) {
      const t1 = el("text", { x: c, y: c + 2, "text-anchor": "middle", style: "font-size:24px;font-weight:700;fill:#0f3d27" }, svg);
      t1.textContent = opts.center;
      if (opts.centerLabel) { const t2 = el("text", { x: c, y: c + 20, "text-anchor": "middle" }, svg); t2.textContent = opts.centerLabel; }
    }
    host.appendChild(svg);
    host.insertAdjacentHTML("beforeend", '<div class="legend" style="justify-content:center">' + opts.items.map((it, i) =>
      '<span><i style="background:' + (it.color || COLORS[i % COLORS.length]) + '"></i>' + it.label + " (" + (opts.format ? opts.format(it.value) : it.value) + ")</span>").join("") + "</div>");
  }

  function draw(entry) { entry.fn(entry.host, entry.opts); }
  function add(host, opts, fn) {
    const entry = { host, opts, fn };
    for (let i = registry.length - 1; i >= 0; i--) if (registry[i].host === host) registry.splice(i, 1);
    registry.push(entry);
    draw(entry);
  }
  let timer;
  window.addEventListener("resize", () => { clearTimeout(timer); timer = setTimeout(() => registry.forEach((e) => { if (document.body.contains(e.host)) draw(e); }), 150); });

  window.Charts = {
    COLORS,
    bar: (host, opts) => add(host, opts, (h, o) => cartesian(h, o, "bar")),
    line: (host, opts) => add(host, opts, (h, o) => cartesian(h, o, "line")),
    donut: (host, opts) => add(host, opts, donut)
  };
})();
