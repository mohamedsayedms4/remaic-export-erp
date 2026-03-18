/** reports.js — Reports and statements */
window.ReportsView = {
  async render() {
    return `
    <div class="page-title mb-4"><i class="fa-solid fa-chart-bar text-primary ml-2"></i>التقارير وكشوف الحساب</div>

    <div class="tabs">
      <button class="tab-btn active" id="rep-tab-1" onclick="ReportsView.showTab(1)">كشف حساب مورد</button>
      <button class="tab-btn" id="rep-tab-2" onclick="ReportsView.showTab(2)">كشف حساب عميل</button>
      <button class="tab-btn" id="rep-tab-3" onclick="ReportsView.showTab(3)">ملخص الخزينة</button>
    </div>

    <!-- TAB 1: Supplier Statement -->
    <div id="rep-panel-1">
      <div class="card mb-3">
        <div class="card-header"><h3 class="card-title">اختر المورد</h3>
          <button class="btn btn-primary btn-sm" onclick="ReportsView.loadSupplierStatement()"><i class="fa-solid fa-file-alt"></i> عرض الكشف</button>
        </div>
        <div class="card-body">
          <div class="form-row">
            <div class="form-group"><label class="form-label">المورد</label>
              <select id="repSupplierId" class="form-control"></select>
            </div>
            <div class="form-group"><label class="form-label">العملة</label>
              <select id="repSupCurrency" class="form-control">
                <option value="EGP">EGP</option><option value="USD">USD</option><option value="RMB">RMB</option>
              </select>
            </div>
            <div class="form-group"><label class="form-label">من تاريخ</label>
              <input type="date" id="repSupFrom" class="form-control">
            </div>
            <div class="form-group"><label class="form-label">إلى تاريخ</label>
              <input type="date" id="repSupTo" class="form-control">
            </div>
          </div>
        </div>
      </div>
      <div id="supplierStmResult"></div>
    </div>

    <!-- TAB 2: Customer Statement -->
    <div id="rep-panel-2" class="hidden">
      <div class="card mb-3">
        <div class="card-header"><h3 class="card-title">اختر العميل</h3>
          <button class="btn btn-primary btn-sm" onclick="ReportsView.loadCustomerStatement()"><i class="fa-solid fa-file-alt"></i> عرض الكشف</button>
        </div>
        <div class="card-body">
          <div class="form-row">
            <div class="form-group"><label class="form-label">نوع التابعية</label>
              <select id="repCustType" class="form-control" onchange="ReportsView.loadCustomersList()">
                <option value="IMPORTER">مستورد</option>
                <option value="WAREHOUSE">مخزن</option>
                <option value="RETAIL">محل قطاعي</option>
              </select>
            </div>
            <div class="form-group"><label class="form-label">الكيان</label>
              <select id="repCustOwner" class="form-control" onchange="ReportsView.loadCustomersList()"></select>
            </div>
            <div class="form-group"><label class="form-label">العميل</label>
              <select id="repCustomerId" class="form-control"></select>
            </div>
            <div class="form-group"><label class="form-label">العملة</label>
              <select id="repCustCurrency" class="form-control">
                <option value="EGP">EGP</option><option value="USD">USD</option><option value="RMB">RMB</option>
              </select>
            </div>
            <div class="form-group"><label class="form-label">من تاريخ</label>
              <input type="date" id="repCustFrom" class="form-control">
            </div>
            <div class="form-group"><label class="form-label">إلى تاريخ</label>
              <input type="date" id="repCustTo" class="form-control">
            </div>
          </div>
        </div>
      </div>
      <div id="customerStmResult"></div>
    </div>

    <!-- TAB 3: Treasury Summary -->
    <div id="rep-panel-3" class="hidden">
      <div class="card mb-3">
        <div class="card-header"><h3 class="card-title">ملخص الخزينة</h3>
          <button class="btn btn-primary btn-sm" onclick="ReportsView.loadTreasurySummary()"><i class="fa-solid fa-rotate"></i> تحديث</button>
        </div>
        <div class="card-body" id="treasurySummaryResult">
          <div class="empty-state"><div class="spinner spinner-dark"></div></div>
        </div>
      </div>
    </div>`;
  },

  async init(params) {
    this.params = params || {};
    await this.loadSuppliers();
    await this.loadCustomerOwners();
    
    const tabToWait = this.params.tab ? parseInt(this.params.tab) : 1;
    this.showTab(tabToWait);
    
    if (this.params.supplierId && tabToWait === 1) {
        document.getElementById('repSupplierId').value = this.params.supplierId;
        setTimeout(() => this.loadSupplierStatement(), 200);
    }
    
    if (this.params.customerId && tabToWait === 2) {
        if (this.params.ownerType) {
            document.getElementById('repCustType').value = this.params.ownerType;
            await this.loadCustomerOwners();
        }
        if (this.params.ownerId) {
            document.getElementById('repCustOwner').value = this.params.ownerId;
            await this.loadCustomersList();
        }
        document.getElementById('repCustomerId').value = this.params.customerId;
        setTimeout(() => this.loadCustomerStatement(), 200);
    }
  },

  showTab(n) {
    for (let i = 1; i <= 3; i++) {
      document.getElementById(`rep-panel-${i}`)?.classList.toggle('hidden', i !== n);
      document.getElementById(`rep-tab-${i}`)?.classList.toggle('active', i === n);
    }
    if (n === 3) this.loadTreasurySummary();
  },

  async loadSuppliers() {
    try {
      const sups = await API.get('/suppliers');
      document.getElementById('repSupplierId').innerHTML = sups.map(s => `<option value="${s.id}">${s.name}</option>`).join('');
    } catch(e) {}
  },

  async loadCustomerOwners() {
    const type = document.getElementById('repCustType')?.value || 'IMPORTER';
    const eps = { IMPORTER: '/importers', WAREHOUSE: '/warehouses', RETAIL: '/retail-stores' };
    try {
      const ents = await API.get(eps[type]);
      const sel = document.getElementById('repCustOwner');
      if (sel) sel.innerHTML = ents.map(e => `<option value="${e.id}">${e.name}</option>`).join('');
      await this.loadCustomersList();
    } catch(e) {}
  },

  async loadCustomersList() {
    const type = document.getElementById('repCustType')?.value || 'IMPORTER';
    const ownerId = document.getElementById('repCustOwner')?.value;
    if (!ownerId) return;
    try {
      const custs = await API.get(`/customers?ownerType=${type}&ownerId=${ownerId}`);
      document.getElementById('repCustomerId').innerHTML = custs.map(c => `<option value="${c.id}">${c.name}</option>`).join('');
    } catch(e) {}
  },

  async loadSupplierStatement() {
    const id = document.getElementById('repSupplierId')?.value;
    const currency = document.getElementById('repSupCurrency')?.value || 'EGP';
    const from = document.getElementById('repSupFrom')?.value;
    const to = document.getElementById('repSupTo')?.value;
    const el = document.getElementById('supplierStmResult');
    if (!id) { UI.warning('اختر المورد أولاً'); return; }
    el.innerHTML = '<div class="empty-state"><div class="spinner spinner-dark"></div></div>';
    try {
      const data = await API.get(`/reports/statements/supplier/${id}?currency=${currency}&from=${from||''}&to=${to||''}`);
      
      const balanceLabel = data.balance >= 0 ? 'رصيد مستحق للمورد' : 'رصيد مستحق لنا';
      const absBalance = Math.abs(data.balance);

      el.innerHTML = `
        <div class="stats-grid mb-4">
          <div class="stat-card gray"><div class="stat-label">الرصيد الافتتاحي</div><div class="stat-value">${UI.money(data.openingBalance)} ${currency}</div></div>
          <div class="stat-card blue"><div class="stat-label">إجمالي الفواتير</div><div class="stat-value">${UI.money(data.totalInvoiced)} ${currency}</div></div>
          <div class="stat-card green"><div class="stat-label">إجمالي المدفوعات</div><div class="stat-value">${UI.money(data.totalPaid)} ${currency}</div></div>
          <div class="stat-card ${data.balance >= 0 ? 'red' : 'green'}"><div class="stat-label">${balanceLabel}</div><div class="stat-value">${UI.money(absBalance)} ${currency}</div></div>
        </div>
        <div class="card">
          <div class="card-header"><h3 class="card-title">حركات المورد</h3></div>
          <div class="table-wrap"><table>
            <thead><tr><th>التاريخ</th><th>البيان</th><th>مدين (دفعنا)</th><th>دائن (شرينا)</th><th>الرصيد</th></tr></thead>
            <tbody>
              ${data.openingBalance !== 0 ? `
              <tr>
                <td class="text-muted">${from || '-'}</td>
                <td class="font-bold">رصيد سابق</td>
                <td>-</td><td>-</td>
                <td class="font-bold">${UI.money(data.openingBalance)}</td>
              </tr>` : ''}
              ${(data.lines || []).map(e => `
              <tr>
                <td class="text-muted">${e.date || '-'}</td>
                <td>
                  <div class="font-bold">${e.description || '-'}</div>
                  <div class="text-xs text-muted">${e.referenceType}: ${e.referenceNumber}</div>
                </td>
                <td class="text-success">${e.debit ? UI.money(e.debit) : '-'}</td>
                <td class="text-danger">${e.credit ? UI.money(e.credit) : '-'}</td>
                <td class="font-bold">${UI.money(e.balance || e.runningBalance)}</td>
              </tr>`).join('')}
            </tbody>
          </table></div>
        </div>`;
    } catch(e) { el.innerHTML = `<div class="empty-state text-danger">${e.message}</div>`; }
  },

  async loadCustomerStatement() {
    const id = document.getElementById('repCustomerId')?.value;
    const currency = document.getElementById('repCustCurrency')?.value || 'EGP';
    const from = document.getElementById('repCustFrom')?.value;
    const to = document.getElementById('repCustTo')?.value;
    const el = document.getElementById('customerStmResult');
    if (!id) { UI.warning('اختر العميل أولاً'); return; }
    el.innerHTML = '<div class="empty-state"><div class="spinner spinner-dark"></div></div>';
    try {
      const data = await API.get(`/reports/statements/customer/${id}?currency=${currency}&from=${from||''}&to=${to||''}`);
      
      const balanceLabel = data.balance >= 0 ? 'رصيد مستحق لنا' : 'رصيد مستحق للعميل';
      const absBalance = Math.abs(data.balance);

      el.innerHTML = `
        <div class="stats-grid mb-4">
          <div class="stat-card gray"><div class="stat-label">الرصيد الافتتاحي</div><div class="stat-value">${UI.money(data.openingBalance)} ${currency}</div></div>
          <div class="stat-card blue"><div class="stat-label">إجمالي المبيعات</div><div class="stat-value">${UI.money(data.totalInvoiced)} ${currency}</div></div>
          <div class="stat-card green"><div class="stat-label">إجمالي المحصل</div><div class="stat-value">${UI.money(data.totalPaid)} ${currency}</div></div>
          <div class="stat-card ${data.balance >= 0 ? 'red' : 'green'}"><div class="stat-label">${balanceLabel}</div><div class="stat-value">${UI.money(absBalance)} ${currency}</div></div>
        </div>
        <div class="card">
          <div class="card-header"><h3 class="card-title">حركات العميل</h3></div>
          <div class="table-wrap"><table>
            <thead><tr><th>التاريخ</th><th>البيان</th><th>مدين (عليه)</th><th>دائن (له)</th><th>الرصيد</th></tr></thead>
            <tbody>
              ${data.openingBalance !== 0 ? `
              <tr>
                <td class="text-muted">${from || '-'}</td>
                <td class="font-bold">رصيد سابق</td>
                <td>-</td><td>-</td>
                <td class="font-bold">${UI.money(data.openingBalance)}</td>
              </tr>` : ''}
              ${(data.lines || []).map(e => `
              <tr>
                <td class="text-muted">${e.date || '-'}</td>
                <td>
                  <div class="font-bold">${e.description || '-'}</div>
                  <div class="text-xs text-muted">${e.referenceType}: ${e.referenceNumber}</div>
                </td>
                <td class="text-danger">${e.debit ? UI.money(e.debit) : '-'}</td>
                <td class="text-success">${e.credit ? UI.money(e.credit) : '-'}</td>
                <td class="font-bold">${UI.money(e.balance || e.runningBalance)}</td>
              </tr>`).join('')}
            </tbody>
          </table></div>
        </div>`;
    } catch(e) { el.innerHTML = `<div class="empty-state text-danger">${e.message}</div>`; }
  },

  async loadTreasurySummary() {
    const el = document.getElementById('treasurySummaryResult');
    try {
      const data = await API.get('/reports/treasury-summary').catch(() => API.get('/treasury/master'));
      el.innerHTML = `
        <div style="display:flex; gap:16px; flex-wrap:wrap;">
          ${(Array.isArray(data) ? data : [data]).map(d => `
            <div style="flex:1; min-width:160px; padding:20px; border-radius:var(--radius); background:var(--primary-10); text-align:center;">
              <div class="text-muted text-sm font-bold">${d.currency}</div>
              <div style="font-size:2rem; font-weight:900; color:var(--primary)">${UI.money(d.totalBalance || d.balance || 0)}</div>
            </div>`).join('')}
        </div>`;
    } catch(e) { el.innerHTML = `<p class="text-danger">${e.message}</p>`; }
  }
};
