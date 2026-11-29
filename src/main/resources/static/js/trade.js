/* Shared page for sales, purchases, invoices, bills and payments.
   All of them are stored in the "transactions" table, told apart by "type". */
(function () {
  const G = window.GS;
  const sum = (rows, f) => rows.filter(f || (() => true)).reduce((a, r) => a + (Number(r.amount) || 0), 0);

  G.tradePage = function (o) {
    const root = G.page(o.key, o.title, o.subtitle);
    const multi = o.types.length > 1;

    G.crud({
      root,
      endpoint: "/api/business/transactions",
      singular: o.singular,
      addLabel: o.addLabel,
      fixed: multi ? {} : { type: o.types[0] },
      describe: (r) => o.singular.toLowerCase() + " #" + r.id + " (" + r.partyName + ")",
      sort: (a, b) => (G.parseDate(b.date) || 0) - (G.parseDate(a.date) || 0) || b.id - a.id,
      filterBy: { key: "status", label: "All statuses", options: o.statuses },
      load: async () => {
        const [all, parties] = await Promise.all([
          G.api("/api/business/transactions"),
          o.partyApi ? G.api("/api/business/" + o.partyApi) : Promise.resolve([])
        ]);
        return { rows: all.filter((t) => o.types.includes(t.type)), ctx: { parties: parties.map((p) => p.name) } };
      },
      fields: (ctx) => [].concat(
        multi ? [{ name: "type", label: "Payment type", type: "select", full: true, options: o.types.map((t) => ({ value: t, label: G.TYPE_LABELS[t] })) }] : [],
        [
          { name: "partyName", label: o.partyLabel, required: true, list: (ctx && ctx.parties) || [], full: true, placeholder: "Select or type a name" },
          { name: "description", label: "Description", full: true },
          { name: "amount", label: "Amount (₹)", type: "number", required: true, step: "0.01", min: 0.01 },
          { name: "status", label: "Status", type: "select", options: o.statuses, default: o.statuses[0] },
          { name: "date", label: "Date", type: "date" }
        ]),
      columns: [
        { label: "ID", render: (r) => "#" + r.id },
        { label: "Date", render: (r) => G.fmtDate(r.date) },
        { label: o.partyLabel, render: (r) => "<b>" + G.esc(r.partyName) + "</b>" + (multi ? '<span class="sub">' + G.esc(G.TYPE_LABELS[r.type] || r.type) + "</span>" : "") },
        { label: "Description", render: (r) => G.esc(r.description || "-") },
        { label: "Amount", num: true, render: (r) => "<b>" + G.money(r.amount) + "</b>" },
        { label: "Status", render: (r) => G.badge(r.status) }
      ],
      extraActions: o.markPaid ? [{
        label: "Mark paid",
        show: (r) => String(r.status).toUpperCase() !== "PAID",
        run: async (r) => {
          await G.api("/api/business/transactions/" + r.id, { method: "PUT", body: Object.assign({}, r, { status: "PAID" }) });
          G.toast(o.singular + " marked as paid.");
        }
      }] : [],
      stats: (rows) => o.stats(rows, sum, G)
    });
  };
})();
