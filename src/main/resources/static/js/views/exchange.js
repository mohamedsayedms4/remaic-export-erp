/** exchange.js — Currency exchange (صرافة) */
window.ExchangeView = {
  async render() {
    return `
    <div class="page-title mb-4"><i class="fa-solid fa-arrows-rotate text-primary ml-2"></i>الصرافة — تحويل بين العملات</div>
    <div style="display:grid; grid-template-columns: repeat(auto-fit, minmax(300px, 1fr)); gap:20px;">
      <div class="card">
        <div class="card-header"><h3 class="card-title">عملية صرافة</h3></div>
        <div class="card-body">
          <div class="form-group"><label class="form-label">خزينة المصدر</label>
            <select id="exFromTr" class="form-control"></select></div>
          <div class="form-group"><label class="form-label">خزينة الوجهة</label>
            <select id="exToTr" class="form-control"></select></div>
          <div class="form-row">
            <div class="form-group"><label class="form-label">مبلغ الصرف</label>
              <input id="exAmount" class="form-control" type="number" step="0.01" placeholder="0.00"></div>
            <div class="form-group"><label class="form-label">سعر الصرف المستخدم</label>
              <input id="exRate" class="form-control" type="number" step="0.0001" placeholder="1.0000"></div>
          </div>
          <div class="form-group"><label class="form-label">ملاحظات</label>
            <input id="exNote" class="form-control"></div>
          <button class="btn btn-primary w-full mt-2" id="exBtn" onclick="ExchangeView.doExchange()">
            <i class="fa-solid fa-arrows-rotate"></i> تنفيذ عملية الصرافة
          </button>
        </div>
      </div>
      <div class="card">
        <div class="card-header"><h3 class="card-title"><i class="fa-solid fa-coins"></i> آخر أسعار الصرف</h3></div>
        <div class="card-body" id="exRatesDisplay">
          <div class="empty-state"><div class="spinner spinner-dark"></div></div>
        </div>
      </div>
    </div>`;
  },

  treasuries: [],

  async init() {
    await AppConfig.load();
    await Promise.all([this.loadTreasuries(), this.loadRates()]);
  },

  async loadTreasuries() {
    try {
      const [i, w, r] = await Promise.all([
        API.get('/importers').then(ents => ents.length ? API.get(`/treasury/owner?ownerType=IMPORTER&ownerId=${ents[0].id}`) : []).catch(() => []),
        API.get('/warehouses').then(ents => ents.length ? API.get(`/treasury/owner?ownerType=WAREHOUSE&ownerId=${ents[0].id}`) : []).catch(() => []),
        API.get('/retail-stores').then(ents => ents.length ? API.get(`/treasury/owner?ownerType=RETAIL&ownerId=${ents[0].id}`) : []).catch(() => []),
      ]);
      this.treasuries = [...i, ...w, ...r];
      const opts = this.treasuries.map(t => `<option value="${t.id}">${t.ownerType} - ${t.currency} (${UI.money(t.balance)})</option>`).join('');
      ['exFromTr','exToTr'].forEach(id => { document.getElementById(id).innerHTML = opts; });
    } catch(e) {}
  },

  async loadRates() {
    const el = document.getElementById('exRatesDisplay');
    try {
      const r = await API.get('/exchange-rates/current');
      el.innerHTML = `
        <div style="display:flex; flex-direction:column; gap:12px;">
          <div style="padding:14px; background:var(--primary-10); border-radius:var(--radius-sm);">
            <div class="flex justify-between items-center">
              <span class="font-bold">1 USD</span>
              <span style="font-size:1.4rem; font-weight:900; color:var(--primary);">= ${parseFloat(r.usdToEgp||0).toFixed(2)} EGP</span>
            </div>
            <div class="text-sm text-muted mt-1">${r.usdRateDate || '-'}</div>
          </div>
          <div style="padding:14px; background:rgba(239,68,68,.08); border-radius:var(--radius-sm);">
            <div class="flex justify-between items-center">
              <span class="font-bold">1 RMB</span>
              <span style="font-size:1.4rem; font-weight:900; color:var(--danger);">= ${parseFloat(r.rmbToEgp||0).toFixed(4)} EGP</span>
            </div>
            <div class="text-sm text-muted mt-1">${r.rmbRateDate || '-'}</div>
          </div>
        </div>
        <div class="mt-3">
          <a href="#/import-accounting" class="btn btn-outline btn-sm w-full">تحديث الأسعار</a>
        </div>`;
    } catch(e) { el.innerHTML = '<p class="text-muted text-sm">لا توجد أسعار مسجلة. <a href="#/import-accounting" class="text-primary">سجل الآن</a></p>'; }
  },

  async doExchange() {
    const body = {
      fromTreasuryId: parseInt(document.getElementById('exFromTr').value),
      toTreasuryId: parseInt(document.getElementById('exToTr').value),
      amount: parseFloat(document.getElementById('exAmount').value),
      exchangeRate: parseFloat(document.getElementById('exRate').value) || 1,
      notes: document.getElementById('exNote').value,
    };
    if (!body.amount) { UI.warning('أدخل مبلغ الصرافة'); return; }
    if (body.fromTreasuryId === body.toTreasuryId) { UI.warning('لا يمكن الصرف من وإلى نفس الخزينة'); return; }
    try {
      UI.setLoading('exBtn', true);
      await API.post('/treasury/exchange', body);
      UI.success('تمت عملية الصرافة بنجاح ✅');
      await this.loadTreasuries();
    } catch(e) { UI.error(e.message); }
    finally { UI.setLoading('exBtn', false); }
  }
};
