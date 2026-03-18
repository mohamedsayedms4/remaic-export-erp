/** treasury.js — Treasury: master overview, sub-treasury, transactions, deposits/withdrawals */
window.TreasuryView = {
  async render() {
    return `
    <div class="page-title mb-4"><i class="fa-solid fa-vault text-primary ml-2"></i>الخزينة</div>

    <!-- Master treasury -->
    <div class="card mb-4">
      <div class="card-header"><h3 class="card-title"><i class="fa-solid fa-building-columns"></i> الخزينة الأم — الإجمالي</h3>
        <button class="btn btn-outline btn-sm" onclick="TreasuryView.loadMaster()"><i class="fa-solid fa-rotate"></i> تحديث</button>
      </div>
      <div class="card-body" id="masterTrCard"><div class="empty-state"><div class="spinner spinner-dark"></div></div></div>
    </div>

    <!-- Sub treasury -->
    <div class="card mb-4">
      <div class="card-header">
        <h3 class="card-title"><i class="fa-solid fa-wallet"></i> خزينة الكيانات</h3>
        <div class="flex gap-2">
          <select id="trOwnerType" class="form-control btn-sm" style="max-width:140px;" onchange="TreasuryView.loadSub()">
            <option value="IMPORTER">مستورد</option>
            <option value="WAREHOUSE">مخزن</option>
            <option value="RETAIL">محل قطاعي</option>
          </select>
        </div>
      </div>
      <div class="card-body" id="subTrCard"><div class="empty-state"><div class="spinner spinner-dark"></div></div></div>
    </div>

    <!-- كشف حساب الخزينة -->
    <div class="card mb-4">
      <div class="card-header">
        <h3 class="card-title"><i class="fa-solid fa-list"></i> كشف حساب خزينة</h3>
        <div class="flex gap-2">
          <select id="stmTrId" class="form-control btn-sm" style="max-width:200px;"></select>
          <button class="btn btn-outline btn-sm" onclick="TreasuryView.loadStatement()">عرض</button>
        </div>
      </div>
      <div class="table-wrap">
        <table><thead><tr><th>التاريخ</th><th>الجهة</th><th>النوع</th><th>المبلغ</th><th>الرصيد بعد</th><th>البيان</th></tr></thead>
        <tbody id="stmBody"><tr><td colspan="6" class="text-center text-muted py-3">اختر خزينة ثم اضغط عرض</td></tr></tbody></table>
      </div>
      <div id="stmPagination"></div>
    </div>

    <!-- Deposit / Withdraw -->
    <div style="display:grid; grid-template-columns: repeat(auto-fit, minmax(300px, 1fr)); gap:20px;">
      <div class="card">
        <div class="card-header"><h3 class="card-title text-success"><i class="fa-solid fa-arrow-trend-up"></i> إيداع</h3></div>
        <div class="card-body">
          <div class="form-group"><label class="form-label">الخزينة</label>
            <select id="depTrId" class="form-control"></select></div>
          <div class="form-row">
            <div class="form-group"><label class="form-label">المبلغ</label>
              <input id="depAmount" class="form-control" type="number" step="0.01" placeholder="0.00"></div>
            <div class="form-group"><label class="form-label">العملة</label>
              <select id="depCur" class="form-control">
                <option value="EGP">EGP</option><option value="USD">USD</option><option value="RMB">RMB</option>
              </select></div>
          </div>
          <div class="form-group"><label class="form-label">البيان</label>
            <input id="depNote" class="form-control" placeholder="سبب الإيداع..."></div>
          <button class="btn btn-success w-full" id="depBtn" onclick="TreasuryView.deposit()">
            <i class="fa-solid fa-arrow-trend-up"></i> إيداع
          </button>
        </div>
      </div>
      <div class="card">
        <div class="card-header"><h3 class="card-title text-danger"><i class="fa-solid fa-arrow-trend-down"></i> سحب</h3></div>
        <div class="card-body">
          <div class="form-group"><label class="form-label">الخزينة</label>
            <select id="witTrId" class="form-control"></select></div>
          <div class="form-row">
            <div class="form-group"><label class="form-label">المبلغ</label>
              <input id="witAmount" class="form-control" type="number" step="0.01" placeholder="0.00"></div>
            <div class="form-group"><label class="form-label">العملة</label>
              <select id="witCur" class="form-control">
                <option value="EGP">EGP</option><option value="USD">USD</option><option value="RMB">RMB</option>
              </select></div>
          </div>
          <div class="form-group"><label class="form-label">البيان</label>
            <input id="witNote" class="form-control" placeholder="سبب السحب..."></div>
          <button class="btn btn-danger w-full" id="witBtn" onclick="TreasuryView.withdraw()">
            <i class="fa-solid fa-arrow-trend-down"></i> سحب
          </button>
        </div>
      </div>
    </div>`;
  },

  allTreasuries: [],

  async init() {
    await AppConfig.load();
    await Promise.all([this.loadMaster(), this.loadSub()]);
  },

  async loadMaster() {
    const el = document.getElementById('masterTrCard');
    try {
      const data = await API.get('/treasury/master');
      if (!data.length) { el.innerHTML = '<p class="text-muted">لا توجد بيانات خزينة أم بعد.</p>'; return; }
      el.innerHTML = `<div style="display:flex; gap:16px; flex-wrap:wrap;">
        ${data.map(m => `
          <div style="flex:1; min-width:150px; text-align:center; padding:16px; border-radius:var(--radius-sm); background:var(--bg);">
            <div class="text-muted text-sm">${m.currency}</div>
            <div style="font-size:1.8rem; font-weight:900; color:var(--primary);">${UI.money(m.balance)}</div>
            <button class="btn btn-outline btn-sm w-full mt-2" onclick="TreasuryView.loadMasterStatement(${m.id})"><i class="fa-solid fa-list"></i> كشف الإجمالي</button>
          </div>`).join('')}
      </div>`;
    } catch(e) { el.innerHTML = '<p class="text-danger text-sm">خطأ في التحميل</p>'; }
  },

  async loadSub() {
    const type = document.getElementById('trOwnerType')?.value || 'IMPORTER';
    const el = document.getElementById('subTrCard');
    try {
      const eps = { IMPORTER: '/importers', WAREHOUSE: '/warehouses', RETAIL: '/retail-stores' };
      const ents = await API.get(eps[type]);
      let html = '';
      this.allTreasuries = [];
      for (const ent of ents) {
        try {
          const trs = await API.get(`/treasury/owner?ownerType=${type}&ownerId=${ent.id}`);
          this.allTreasuries.push(...trs);
          if (trs.length) {
            html += `<div class="mb-3"><strong>${ent.name}</strong><div style="display:flex; gap:12px; flex-wrap:wrap; margin-top:8px;">
              ${trs.map(t => `
                <div style="flex:1; min-width:130px; padding:12px 16px; background:var(--bg); border-radius:var(--radius-sm); border-right:3px solid var(--primary);">
                  <div class="text-sm text-muted">${t.currency}</div>
                  <div class="font-black text-xl text-primary">${UI.money(t.balance)}</div>
                </div>`).join('')}
            </div></div>`;
          }
        } catch(e2) {}
      }
      el.innerHTML = html || '<p class="text-muted">لا توجد خزائن لهذا النوع.</p>';
      // Fill treasury selects
      const opts = this.allTreasuries.map(t => `<option value="${t.id}">${t.ownerType} #${t.ownerId} - ${t.currency}</option>`).join('');
      ['depTrId','witTrId','stmTrId'].forEach(id => { const el = document.getElementById(id); if(el) el.innerHTML = opts; });
    } catch(e) { el.innerHTML = '<p class="text-danger text-sm">خطأ في التحميل</p>'; }
  },

  async loadStatement(page = 0) {
    const trId = document.getElementById('stmTrId')?.value;
    if (!trId) return;
    const tbody = document.getElementById('stmBody');
    tbody.innerHTML = '<tr><td colspan="6" class="text-center"><div class="spinner spinner-dark"></div></td></tr>';
    try {
      const data = await API.get(`/treasury/${trId}/statement?page=${page}&size=20`);
      this.pageData = data;
      const txs = data.content || data.transactions || data;
      if (!txs || !txs.length) { tbody.innerHTML = '<tr><td colspan="6" class="text-center text-muted py-3">لا توجد حركات</td></tr>'; return; }
      tbody.innerHTML = txs.map(tx => `
        <tr>
          <td class="text-muted">${tx.transactionDate || tx.createdAt || '-'}</td>
          <td>-</td>
          <td>${tx.type === 'CREDIT' ? '<span class="badge badge-success">إيداع</span>' : '<span class="badge badge-danger">سحب</span>'}</td>
          <td class="font-bold ${tx.type === 'CREDIT' ? 'text-success' : 'text-danger'}">${UI.money(tx.amount)}</td>
          <td class="font-bold">${UI.money(tx.balanceAfter)}</td>
          <td class="text-muted">${tx.notes || tx.referenceType || '-'}</td>
        </tr>`).join('');
      UI.renderPagination(this.pageData, 'stmPagination', (p) => this.loadStatement(p));
    } catch(e) { tbody.innerHTML = `<tr><td colspan="6" class="text-center text-danger">${e.message}</td></tr>`; }
  },

  async loadMasterStatement(masterId, page = 0) {
    const tbody = document.getElementById('stmBody');
    tbody.innerHTML = '<tr><td colspan="6" class="text-center"><div class="spinner spinner-dark"></div></td></tr>';
    document.getElementById('stmBody').scrollIntoView({behavior: 'smooth', block: 'center'});
    
    try {
      const data = await API.get(`/treasury/master/${masterId}/statement?page=${page}&size=20`);
      this.pageData = data;
      const txs = data.content || data;
      if (!txs || !txs.length) { tbody.innerHTML = '<tr><td colspan="6" class="text-center text-muted py-3">لا توجد حركات</td></tr>'; return; }
      
      const ownerNames = { IMPORTER: 'مستورد', WAREHOUSE: 'مخزن', RETAIL: 'محل' };
      
      tbody.innerHTML = txs.map(tx => {
        let sourceLabel = '-';
        if (tx.treasury) {
            const t = tx.treasury;
            sourceLabel = `<span class="badge badge-outline">${ownerNames[t.ownerType] || t.ownerType} #${t.ownerId}</span>`;
        }
        return `
        <tr>
          <td class="text-muted">${tx.transactionDate || tx.createdAt || '-'}</td>
          <td>${sourceLabel}</td>
          <td>${tx.type === 'CREDIT' ? '<span class="badge badge-success">إيداع</span>' : '<span class="badge badge-danger">سحب</span>'}</td>
          <td class="font-bold ${tx.type === 'CREDIT' ? 'text-success' : 'text-danger'}">${UI.money(tx.amount)}</td>
          <td class="font-bold">${UI.money(tx.balanceAfter)}</td>
          <td class="text-muted">${tx.notes || tx.referenceType || '-'}</td>
        </tr>`;
      }).join('');
      UI.renderPagination(this.pageData, 'stmPagination', (p) => this.loadMasterStatement(masterId, p));
    } catch(e) { tbody.innerHTML = `<tr><td colspan="6" class="text-center text-danger">${e.message}</td></tr>`; }
  },

  async deposit() {
    const tId = parseInt(document.getElementById('depTrId').value);
    const tr = this.allTreasuries.find(t => t.id === tId);
    if (!tr) return UI.error('رجاء اختيار الخزينة');

    const body = {
      ownerType: tr.ownerType,
      ownerId: tr.ownerId,
      amount: parseFloat(document.getElementById('depAmount').value),
      currency: document.getElementById('depCur').value,
      notes: document.getElementById('depNote').value,
    };
    if (!body.amount) { UI.warning('أدخل مبلغ الإيداع'); return; }
    try {
      UI.setLoading('depBtn', true);
      await API.post('/treasury/deposit', body);
      UI.success(`تم إيداع ${body.amount} ${body.currency}`);
      await this.loadMaster(); await this.loadSub();
    } catch(e) { UI.error(e.message); }
    finally { UI.setLoading('depBtn', false); }
  },

  async withdraw() {
    const tId = parseInt(document.getElementById('witTrId').value);
    const tr = this.allTreasuries.find(t => t.id === tId);
    if (!tr) return UI.error('رجاء اختيار الخزينة');

    const body = {
      ownerType: tr.ownerType,
      ownerId: tr.ownerId,
      amount: parseFloat(document.getElementById('witAmount').value),
      currency: document.getElementById('witCur').value,
      notes: document.getElementById('witNote').value,
    };
    if (!body.amount) { UI.warning('أدخل مبلغ السحب'); return; }
    try {
      UI.setLoading('witBtn', true);
      await API.post('/treasury/withdraw', body);
      UI.success(`تم سحب ${body.amount} ${body.currency}`);
      await this.loadMaster(); await this.loadSub();
    } catch(e) { UI.error(e.message); }
    finally { UI.setLoading('witBtn', false); }
  }
};
