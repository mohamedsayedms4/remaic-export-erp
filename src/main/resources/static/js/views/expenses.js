/** expenses.js — Expenses management */
window.ExpensesView = {
  items: [],

  async render() {
    return `
    <div class="page-header">
      <div><div class="page-title"><i class="fa-solid fa-receipt text-primary ml-2"></i>المصروفات</div></div>
      <button class="btn btn-primary" onclick="ExpensesView.openAdd()"><i class="fa-solid fa-plus"></i> مصروف جديد</button>
    </div>
    <div class="card">
        <div id="expSearchContainer" style="flex: 1; min-width: 300px;"></div>
      </div>
      <div class="table-wrap">
        <table><thead><tr><th>التاريخ</th><th>الفئة</th><th>المبلغ</th><th>العملة</th><th>البيان</th><th>إجراءات</th></tr></thead>
        <tbody id="expBody"></tbody></table>
      </div>
      <div id="expPagination"></div>
    </div>

    <!-- Summary -->
    <div class="card mt-4" id="expSummaryCard" style="display:none;">
      <div class="card-header"><h3 class="card-title"><i class="fa-solid fa-chart-pie"></i> ملخص المصروفات</h3></div>
      <div class="card-body" id="expSummary"></div>
    </div>

    <div class="modal-overlay" id="expModal">
      <div class="modal">
        <div class="modal-header">
          <h3 class="modal-title" id="expModalTitle">مصروف جديد</h3>
          <button class="modal-close" onclick="UI.closeModal('expModal')"><i class="fa-solid fa-xmark"></i></button>
        </div>
        <div class="modal-body">
          <input type="hidden" id="expId">
          <div class="form-row">
            <div class="form-group"><label class="form-label">الفئة *</label>
              <select id="expCat" class="form-control">
                <option value="إيجار">إيجار</option><option value="شحن">شحن</option>
                <option value="جمارك">جمارك وضرائب</option><option value="مرتبات">مرتبات</option>
                <option value="صيانة">صيانة</option><option value="كهرباء">كهرباء وماء</option>
                <option value="نثريات">نثريات</option><option value="أخرى">أخرى</option>
              </select>
            </div>
            <div class="form-group"><label class="form-label">تاريخ المصروف</label>
              <input id="expDate" class="form-control" type="date">
            </div>
          </div>
          <div class="form-row">
            <div class="form-group"><label class="form-label">المبلغ *</label>
              <input id="expAmount" class="form-control" type="number" step="0.01" placeholder="0.00">
            </div>
            <div class="form-group"><label class="form-label">العملة</label>
              <select id="expCurrency" class="form-control">
                <option value="EGP">EGP</option><option value="USD">USD</option><option value="RMB">RMB</option>
              </select>
            </div>
          </div>
          <div class="form-row">
            <div class="form-group"><label class="form-label">التابعية</label>
              <select id="expModalType" class="form-control" onchange="ExpensesView._fillModalOwners()">
                <option value="IMPORTER">مستورد</option><option value="WAREHOUSE">مخزن</option><option value="RETAIL">محل قطاعي</option>
              </select>
            </div>
            <div class="form-group"><label class="form-label">الكيان</label>
              <select id="expModalOwnerId" class="form-control"></select>
            </div>
          </div>
          <div class="form-group"><label class="form-label">ملاحظات</label>
            <textarea id="expNotes" class="form-control" rows="2"></textarea>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-outline" onclick="UI.closeModal('expModal')">إلغاء</button>
          <button class="btn btn-primary" id="saveExpBtn" onclick="ExpensesView.save()"><i class="fa-solid fa-check"></i> حفظ</button>
        </div>
      </div>
    </div>`;
  },

  async init() { 
    await AppConfig.load(); 
    await this.onTypeChange(); 
    UI.searchBar('expSearchContainer', {
      placeholder: 'بحث في المصروفات (فئة أو بيان)...',
      showDates: true,
      onSearch: (q, dates) => this.load(q, dates),
      onSelect: (item, dates) => {
        if (item.type === 'EXPENSE') {
            this.load(item.label.replace('مصروف: ', ''), dates);
        }
      }
    });
  },

  async onTypeChange() {
    const type = document.getElementById('expOwnerType')?.value || 'IMPORTER';
    const eps = { IMPORTER: '/importers', WAREHOUSE: '/warehouses', RETAIL: '/retail-stores' };
    try {
      const ents = await API.get(eps[type]);
      document.getElementById('expOwnerId').innerHTML = ents.map(e => `<option value="${e.id}">${e.name}</option>`).join('');
      await this.load();
    } catch(e) {}
  },

  async load(query, dates, page = 0) {
    const type = document.getElementById('expOwnerType')?.value || 'IMPORTER';
    const ownerId = document.getElementById('expOwnerId')?.value;
    if (!ownerId && !query && (!dates || (!dates.from && !dates.to))) return;
    const tbody = document.getElementById('expBody');
    try {
      const q = query || '';
      const params = new URLSearchParams({ 
          query: q,
          ownerType: type,
          ownerId: ownerId || 0,
          page: page,
          size: 20
      });
      if (dates?.from) params.append('from', dates.from);
      if (dates?.to) params.append('to', dates.to);

      const res = await API.get(`/search/expenses?${params.toString()}`);
      this.pageData = res;
      this.items = res.content || res || [];
      
      if (!this.items.length) { tbody.innerHTML = '<tr><td colspan="6"><div class="empty-state"><i class="fa-solid fa-receipt"></i><p>لا توجد مصروفات</p></div></td></tr>'; this._hideSummary(); UI.renderPagination(this.pageData, 'expPagination', () => {}); return; }
      tbody.innerHTML = this.items.map(e => `
        <tr>
          <td class="text-muted">${e.expenseDate || '-'}</td>
          <td><span class="badge badge-warning">${e.category}</span></td>
          <td class="font-bold text-danger">${UI.money(e.amount)}</td>
          <td><span class="badge badge-gray">${e.currency}</span></td>
          <td class="text-muted">${e.notes || '-'}</td>
          <td><button class="btn-icon danger" onclick="ExpensesView.delete(${e.id})"><i class="fa-solid fa-trash"></i></button></td>
        </tr>`).join('');
      this._showSummary();
      UI.renderPagination(this.pageData, 'expPagination', (p) => this.load(query, dates, p));
    } catch(e2) { tbody.innerHTML = '<tr><td colspan="6" class="text-center text-danger">فشل التحميل</td></tr>'; }
  },

  _showSummary() {
    const card = document.getElementById('expSummaryCard');
    const summary = document.getElementById('expSummary');
    if (!card) return;
    card.style.display = '';
    const byCat = {};
    this.items.forEach(e => { byCat[e.category] = (byCat[e.category] || 0) + parseFloat(e.amount || 0); });
    summary.innerHTML = `<div style="display:flex; gap:12px; flex-wrap:wrap;">
      ${Object.entries(byCat).map(([cat, amt]) => `
        <div style="flex:1; min-width:130px; padding:12px; background:rgba(245,158,11,.08); border-radius:var(--radius-sm); text-align:center;">
          <div class="text-sm text-muted">${cat}</div>
          <div class="font-bold text-warning">${UI.money(amt)} ج.م</div>
        </div>`).join('')}
    </div>`;
  },
  _hideSummary() { const c = document.getElementById('expSummaryCard'); if(c) c.style.display = 'none'; },

  async _fillModalOwners() {
    const type = document.getElementById('expModalType').value;
    const eps = { IMPORTER: '/importers', WAREHOUSE: '/warehouses', RETAIL: '/retail-stores' };
    try {
      const ents = await API.get(eps[type]);
      document.getElementById('expModalOwnerId').innerHTML = ents.map(e => `<option value="${e.id}">${e.name}</option>`).join('');
    } catch(e) {}
  },

  async openAdd() {
    document.getElementById('expId').value = '';
    document.getElementById('expAmount').value = '';
    document.getElementById('expNotes').value = '';
    document.getElementById('expDate').valueAsDate = new Date();
    document.getElementById('expModalType').value = document.getElementById('expOwnerType').value;
    await this._fillModalOwners();
    document.getElementById('expModalOwnerId').value = document.getElementById('expOwnerId').value;
    document.getElementById('expModalTitle').textContent = 'إضافة مصروف';
    UI.openModal('expModal');
  },

  async save() {
    const body = {
      category: document.getElementById('expCat').value,
      expenseDate: document.getElementById('expDate').value,
      amount: parseFloat(document.getElementById('expAmount').value),
      currency: document.getElementById('expCurrency').value,
      notes: document.getElementById('expNotes').value,
      ownerType: document.getElementById('expModalType').value,
      ownerId: parseInt(document.getElementById('expModalOwnerId').value),
    };
    if (!body.amount || !body.category) { UI.warning('الفئة والمبلغ مطلوبان'); return; }
    try {
      UI.setLoading('saveExpBtn', true);
      await API.post('/expenses', body);
      UI.success('تم تسجيل المصروف'); UI.closeModal('expModal'); await this.load();
    } catch(e) { UI.error(e.message); }
    finally { UI.setLoading('saveExpBtn', false); }
  },

  async delete(id) {
    if (!await UI.confirm('حذف هذا المصروف؟')) return;
    try { await API.del('/expenses/' + id); UI.success('تم الحذف'); await this.load(); } catch(e) { UI.error(e.message); }
  }
};
