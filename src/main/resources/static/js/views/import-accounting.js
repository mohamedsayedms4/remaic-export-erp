/** import-accounting.js — Exchange rate management + import invoice accounting */
window.ImportAccountingView = {
  async render() {
    return `
    <div class="page-title mb-4"><i class="fa-solid fa-coins text-primary ml-2"></i>محاسبة الاستيراد</div>

    <!-- Rate Update -->
    <div class="card mb-4">
      <div class="card-header"><h3 class="card-title">تسجيل أسعار الصرف اليوم</h3></div>
      <div class="card-body">
        <div class="form-row">
          <div class="form-group">
            <label class="form-label"><i class="fa-solid fa-dollar-sign ml-1 text-primary"></i> سعر الدولار (USD → EGP)</label>
            <input id="usdRate" class="form-control" type="number" step="0.0001" placeholder="مثال: 50.25">
            <div class="form-hint">كم جنيه يساوي الدولار الواحد</div>
          </div>
          <div class="form-group">
            <label class="form-label" style="color:#e11d48;"><i class="fa-solid fa-yen-sign ml-1"></i> سعر الريمبي (RMB → EGP)</label>
            <input id="rmbRate" class="form-control" type="number" step="0.0001" placeholder="مثال: 6.87">
            <div class="form-hint">كم جنيه يساوي الريمبي الواحد</div>
          </div>
          <div class="form-group"><label class="form-label">ملاحظات</label>
            <input id="rateNote" class="form-control" placeholder="مثال: سعر افتتاح البنك المركزي">
          </div>
        </div>
        <button class="btn btn-primary" id="saveRateBtn" onclick="ImportAccountingView.saveRates()">
          <i class="fa-solid fa-floppy-disk"></i> حفظ أسعار اليوم
        </button>
      </div>
    </div>

    <!-- Current Rates -->
    <div class="card mb-4">
      <div class="card-header">
        <h3 class="card-title"><i class="fa-solid fa-chart-line"></i> آخر أسعار مسجلة</h3>
        <button class="btn btn-outline btn-sm" onclick="ImportAccountingView.loadRates()"><i class="fa-solid fa-rotate"></i></button>
      </div>
      <div class="card-body" id="currentRatesDisplay">
        <div class="empty-state"><div class="spinner spinner-dark"></div></div>
      </div>
    </div>

    <!-- Rate History -->
    <div class="card">
      <div class="card-header"><h3 class="card-title"><i class="fa-solid fa-clock-rotate-left"></i> سجل الأسعار</h3></div>
      <div class="table-wrap">
        <table>
          <thead><tr><th>التاريخ</th><th>العملة</th><th>سعر التحويل → EGP</th></tr></thead>
          <tbody id="ratesHistBody"><tr><td colspan="3" class="text-center"><div class="spinner spinner-dark" style="margin:12px auto;"></div></td></tr></tbody>
        </table>
      </div>
    </div>`;
  },

  async init() {
    await Promise.all([this.loadRates(), this.loadHistory()]);
  },

  async loadRates() {
    const el = document.getElementById('currentRatesDisplay');
    try {
      const r = await API.get('/exchange-rates/current');
      const fmt = v => v ? parseFloat(v).toFixed(4) : '—';
      el.innerHTML = `
        <div style="display:flex; gap:16px; flex-wrap:wrap;">
          <div style="flex:1; min-width:160px; border-radius:var(--radius); background:var(--primary-10); padding:20px; text-align:center;">
            <div class="text-muted text-sm font-bold">USD → EGP</div>
            <div style="font-size:2rem; font-weight:900; color:var(--primary);">${fmt(r.usdToEgp)}</div>
            <div class="text-sm text-muted">${r.usdRateDate || '—'}</div>
          </div>
          <div style="flex:1; min-width:160px; border-radius:var(--radius); background:rgba(239,68,68,.08); padding:20px; text-align:center;">
            <div class="text-muted text-sm font-bold">RMB → EGP</div>
            <div style="font-size:2rem; font-weight:900; color:var(--danger);">${fmt(r.rmbToEgp)}</div>
            <div class="text-sm text-muted">${r.rmbRateDate || '—'}</div>
          </div>
          <div style="flex:1; min-width:160px; border-radius:var(--radius); background:rgba(16,185,129,.08); padding:20px; text-align:center;">
            <div class="text-muted text-sm font-bold">EGP (أساس)</div>
            <div style="font-size:2rem; font-weight:900; color:var(--success);">1.0000</div>
            <div class="text-sm text-muted">العملة الرئيسية</div>
          </div>
        </div>`;
    } catch(e) {
      el.innerHTML = '<p class="text-muted">لا توجد أسعار مسجلة بعد.</p>';
    }
  },

  async loadHistory() {
    const tbody = document.getElementById('ratesHistBody');
    try {
      const data = await API.get('/exchange-rates');
      if (!data.length) { tbody.innerHTML = '<tr><td colspan="3" class="text-center text-muted py-3">لا يوجد سجل</td></tr>'; return; }
      tbody.innerHTML = data.slice().reverse().slice(0, 30).map(r => `
        <tr>
          <td class="text-muted">${r.rateDate}</td>
          <td><span class="badge ${r.fromCurrency === 'USD' ? 'badge-primary' : 'badge-danger'}">${r.fromCurrency} → ${r.toCurrency}</span></td>
          <td class="font-bold">${parseFloat(r.rate).toFixed(4)}</td>
        </tr>`).join('');
    } catch(e) { tbody.innerHTML = '<tr><td colspan="3" class="text-center text-danger">فشل التحميل</td></tr>'; }
  },

  async saveRates() {
    const usd = parseFloat(document.getElementById('usdRate').value);
    const rmb = parseFloat(document.getElementById('rmbRate').value);
    if (!usd || !rmb) { UI.warning('أدخل سعر الدولار والريمبي'); return; }
    try {
      UI.setLoading('saveRateBtn', true);
      await API.post('/exchange-rates/set-today', {
        usdToEgp: usd,
        rmbToEgp: rmb,
        notes: document.getElementById('rateNote').value,
      });
      UI.success('تم حفظ أسعار الصرف ليوم ' + new Date().toLocaleDateString('ar-EG'));
      document.getElementById('usdRate').value = '';
      document.getElementById('rmbRate').value = '';
      await this.loadRates();
      await this.loadHistory();
    } catch(e) { UI.error(e.message); }
    finally { UI.setLoading('saveRateBtn', false); }
  }
};
