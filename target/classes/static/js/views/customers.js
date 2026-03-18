/** customers.js — Customers CRUD grouped by owner */
window.CustomersView = {
  items: [],
  ownerType: 'IMPORTER',

  async render() {
    return `
    <div class="page-header">
      <div><div class="page-title"><i class="fa-solid fa-users text-primary ml-2"></i>العملاء</div>
        <div class="page-subtitle">إدارة عملاء كل كيان</div></div>
      <button class="btn btn-primary" onclick="CustomersView.openAdd()"><i class="fa-solid fa-plus"></i> عميل جديد</button>
    </div>

    <div class="card">
      <div class="card-header" style="flex-wrap:wrap; gap:10px;">
        <div class="flex gap-3 items-center flex-wrap">
          <select id="custOwnerType" class="form-control" style="max-width:160px;" onchange="CustomersView.onTypeChange()">
            <option value="IMPORTER">مستورد</option>
            <option value="WAREHOUSE">مخزن</option>
            <option value="RETAIL">محل قطاعي</option>
          </select>
          <select id="custOwnerId" class="form-control" style="max-width:200px;" onchange="CustomersView.load()">
            <option value="">-- اختر الكيان --</option>
          </select>
        </div>
        <div class="search-input"><i class="fa-solid fa-magnifying-glass"></i>
          <input type="text" class="form-control" id="custSearch" placeholder="بحث..." oninput="CustomersView.filter()">
        </div>
      </div>
      <div class="table-wrap">
        <table><thead><tr><th>#</th><th>الاسم</th><th>الكود</th><th>الرصيد (ج.م)</th><th>التليفون</th><th>الحالة</th><th>إجراءات</th></tr></thead>
        <tbody id="custBody"><tr><td colspan="7" class="text-center text-muted py-3">اختر الكيان أولاً</td></tr></tbody></table>
      </div>
      <div id="custPagination"></div>
    </div>

    <div class="modal-overlay" id="custModal">
      <div class="modal">
        <div class="modal-header">
          <h3 class="modal-title" id="custModalTitle">عميل جديد</h3>
          <button class="modal-close" onclick="UI.closeModal('custModal')"><i class="fa-solid fa-xmark"></i></button>
        </div>
        <div class="modal-body">
          <input type="hidden" id="custId">
          <div class="form-row">
            <div class="form-group"><label class="form-label">اسم العميل *</label><input id="custName" class="form-control"></div>
            <div class="form-group"><label class="form-label">الكود</label><input id="custCode" class="form-control"></div>
          </div>
          <div class="form-row">
            <div class="form-group"><label class="form-label">التليفون</label><input id="custPhone" class="form-control"></div>
            <div class="form-group"><label class="form-label">الإيميل</label><input id="custEmail" class="form-control"></div>
          </div>
          <div class="form-group"><label class="form-label">العنوان</label><input id="custAddress" class="form-control"></div>
          <div class="form-row">
            <div class="form-group"><label class="form-label">التابعية</label>
              <select id="custModalType" class="form-control">
                <option value="IMPORTER">مستورد</option>
                <option value="WAREHOUSE">مخزن</option>
                <option value="RETAIL">محل قطاعي</option>
              </select>
            </div>
            <div class="form-group"><label class="form-label">الكيان</label>
              <select id="custModalOwnerId" class="form-control"></select>
            </div>
          </div>
          <div class="form-group"><label class="form-label">ملاحظات</label><textarea id="custNotes" class="form-control" rows="2"></textarea></div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-outline" onclick="UI.closeModal('custModal')">إلغاء</button>
          <button class="btn btn-primary" id="saveCustBtn" onclick="CustomersView.save()"><i class="fa-solid fa-check"></i> حفظ</button>
        </div>
      </div>
    </div>`;
  },

  async init() {
    await AppConfig.load();
    await this.onTypeChange();
  },

  async onTypeChange() {
    const type = document.getElementById('custOwnerType')?.value || 'IMPORTER';
    this.ownerType = type;
    const eps = { IMPORTER: '/importers', WAREHOUSE: '/warehouses', RETAIL: '/retail-stores' };
    try {
      const entities = await API.get(eps[type]);
      const sel = document.getElementById('custOwnerId');
      sel.innerHTML = entities.map(e => `<option value="${e.id}">${e.name}</option>`).join('');
      await this.load(0);
    } catch(e) { console.error(e); }
  },

  async load(page = 0) {
    const type = document.getElementById('custOwnerType')?.value || 'IMPORTER';
    const ownerId = document.getElementById('custOwnerId')?.value;
    if (!ownerId) return;
    const tbody = document.getElementById('custBody');
    try {
      const res = await API.get(`/customers?ownerType=${type}&ownerId=${ownerId}&page=${page}&size=20`);
      this.pageData = res;
      this.items = res.content || [];
      // Fetch balances for all customers (assuming EGP for now)
      for (const c of this.items) {
          try {
              c.balance = await API.get(`/reports/quick-balance/customer/${c.id}?currency=EGP`);
          } catch(e) { c.balance = 0; }
      }
      this.filter();
      UI.renderPagination(this.pageData, 'custPagination', (p) => this.load(p));
    } catch(e) { tbody.innerHTML = `<tr><td colspan="7" class="text-center text-danger">فشل التحميل</td></tr>`; }
  },

  filter() {
    const q = document.getElementById('custSearch')?.value.toLowerCase() || '';
    const rows = this.items.filter(c => c.name.toLowerCase().includes(q));
    const tbody = document.getElementById('custBody');
    if (!rows.length) { tbody.innerHTML = '<tr><td colspan="6"><div class="empty-state"><i class="fa-solid fa-users"></i><p>لا يوجد عملاء</p></div></td></tr>'; return; }
    tbody.innerHTML = rows.map((c, i) => `
      <tr>
        <td class="text-muted">${i+1}</td>
        <td class="font-bold">${c.name}</td>
        <td><span class="badge badge-gray">${c.code || '-'}</span></td>
        <td class="font-bold ${c.balance > 0 ? 'text-success' : c.balance < 0 ? 'text-danger' : ''}">${UI.money(c.balance)}</td>
        <td class="text-muted">${c.phone || '-'}</td>
        <td>${c.isActive !== false ? '<span class="badge badge-success">نشط</span>' : '<span class="badge badge-danger">موقوف</span>'}</td>
        <td>
          <button class="btn-icon info" onclick="window.open('#/reports?tab=2&ownerType=${c.ownerType}&ownerId=${c.ownerId}&customerId=${c.id}', '_blank')" title="عرض الفواتير والمديونيات (كشف الحساب)"><i class="fa-solid fa-file-invoice-dollar"></i></button>
          <button class="btn-icon primary" onclick="CustomersView.openEdit(${c.id})" title="تعديل"><i class="fa-solid fa-pen"></i></button>
          <button class="btn-icon success" onclick="CustomersView.addDebt(${c.id})" title="تسجيل مديونية جديدة لهذا العميل"><i class="fa-solid fa-plus"></i></button>
          <button class="btn-icon" onclick="CustomersView.toggleActive(${c.id})" title="تفعيل/إيقاف"><i class="fa-solid fa-toggle-on"></i></button>
          <button class="btn-icon danger" onclick="CustomersView.delete(${c.id})" title="حذف"><i class="fa-solid fa-trash"></i></button>
        </td>
      </tr>`).join('');
  },

  addDebt(id) {
    location.hash = '#/debts';
    setTimeout(() => {
        if (window.DebtsView) window.DebtsView.openAdd('CUSTOMER', id);
    }, 100);
  },

  async _fillModalEntities(type) {
    const eps = { IMPORTER: '/importers', WAREHOUSE: '/warehouses', RETAIL: '/retail-stores' };
    try {
      const ents = await API.get(eps[type]);
      document.getElementById('custModalOwnerId').innerHTML = ents.map(e => `<option value="${e.id}">${e.name}</option>`).join('');
    } catch(e) {}
  },

  async openAdd() {
    document.getElementById('custId').value = '';
    ['custName','custCode','custPhone','custEmail','custAddress','custNotes'].forEach(id => document.getElementById(id).value = '');
    const t = document.getElementById('custOwnerType').value;
    document.getElementById('custModalType').value = t;
    await this._fillModalEntities(t);
    const ownerId = document.getElementById('custOwnerId').value;
    if (ownerId) document.getElementById('custModalOwnerId').value = ownerId;
    document.getElementById('custModalTitle').textContent = 'إضافة عميل جديد';
    UI.openModal('custModal');
  },

  async openEdit(id) {
    const c = this.items.find(x => x.id == id); if (!c) return;
    document.getElementById('custId').value = id;
    document.getElementById('custName').value = c.name || '';
    document.getElementById('custCode').value = c.code || '';
    document.getElementById('custPhone').value = c.phone || '';
    document.getElementById('custEmail').value = c.email || '';
    document.getElementById('custAddress').value = c.address || '';
    document.getElementById('custNotes').value = c.notes || '';
    document.getElementById('custModalType').value = c.ownerType || 'IMPORTER';
    await this._fillModalEntities(c.ownerType || 'IMPORTER');
    document.getElementById('custModalOwnerId').value = c.ownerId || '';
    document.getElementById('custModalTitle').textContent = 'تعديل: ' + c.name;
    UI.openModal('custModal');
  },

  async save() {
    const id = document.getElementById('custId').value;
    const body = {
      name: document.getElementById('custName').value,
      code: document.getElementById('custCode').value,
      phone: document.getElementById('custPhone').value,
      email: document.getElementById('custEmail').value,
      address: document.getElementById('custAddress').value,
      notes: document.getElementById('custNotes').value,
      ownerType: document.getElementById('custModalType').value,
      ownerId: parseInt(document.getElementById('custModalOwnerId').value),
    };
    if (!body.name || !body.ownerId) { UI.warning('الاسم والكيان مطلوبان'); return; }
    try {
      UI.setLoading('saveCustBtn', true);
      if (id) await API.put('/customers/' + id, body); else await API.post('/customers', body);
      UI.success('تم الحفظ'); UI.closeModal('custModal'); await this.load();
    } catch(e) { UI.error(e.message); }
    finally { UI.setLoading('saveCustBtn', false); }
  },

  async toggleActive(id) {
    try { await API.patch('/customers/' + id + '/toggle-active'); await this.load(); } catch(e) { UI.error(e.message); }
  },

  async delete(id) {
    if (!await UI.confirm('حذف هذا العميل؟')) return;
    try { await API.del('/customers/' + id); UI.success('تم الحذف'); await this.load(); } catch(e) { UI.error(e.message); }
  }
};
