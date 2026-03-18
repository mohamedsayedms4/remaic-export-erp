/** suppliers.js — Suppliers CRUD */
window.SuppliersView = {
  items: [],

  async render() {
    return `
    <div class="page-header">
      <div><div class="page-title"><i class="fa-solid fa-truck-ramp-box text-primary ml-2"></i>الموردون</div>
        <div class="page-subtitle">إدارة الموردين الخارجيين</div></div>
      <button class="btn btn-primary" onclick="SuppliersView.openAdd()"><i class="fa-solid fa-plus"></i> مورد جديد</button>
    </div>
    <div class="card">
      <div class="card-header">
        <div id="supSearchContainer" style="flex: 1;"></div>
      </div>
      <div class="table-wrap">
        <table><thead><tr><th>#</th><th>الاسم</th><th>البلد</th><th>العملة</th><th>الرصيد</th><th>التليفون</th><th>إجراءات</th></tr></thead>
        <tbody id="supBody"></tbody></table>
      </div>
      <div id="supPagination"></div>
    </div>

    <div class="modal-overlay" id="supModal">
      <div class="modal">
        <div class="modal-header">
          <h3 class="modal-title" id="supModalTitle">مورد جديد</h3>
          <button class="modal-close" onclick="UI.closeModal('supModal')"><i class="fa-solid fa-xmark"></i></button>
        </div>
        <div class="modal-body">
          <input type="hidden" id="supId">
          <div class="form-row">
            <div class="form-group"><label class="form-label">اسم المورد *</label><input id="supName" class="form-control" placeholder="اسم الشركة/المورد"></div>
            <div class="form-group"><label class="form-label">البلد</label><input id="supCountry" class="form-control" placeholder="الصين، تركيا..."></div>
          </div>
          <div class="form-row">
            <div class="form-group"><label class="form-label">العملة الرئيسية</label>
              <select id="supCurrency" class="form-control">
                <option value="USD">USD - دولار</option>
                <option value="RMB">RMB - ريمبي</option>
                <option value="EGP">EGP - جنيه</option>
              </select>
            </div>
            <div class="form-group"><label class="form-label">التليفون</label><input id="supPhone" class="form-control"></div>
          </div>
          <div class="form-row">
            <div class="form-group"><label class="form-label">الإيميل</label><input id="supEmail" class="form-control" type="email"></div>
            <div class="form-group"><label class="form-label">الموقع / WeChat</label><input id="supContact" class="form-control"></div>
          </div>
          <div class="form-group"><label class="form-label">ملاحظات</label><textarea id="supNotes" class="form-control" rows="2"></textarea></div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-outline" onclick="UI.closeModal('supModal')">إلغاء</button>
          <button class="btn btn-primary" id="saveSupBtn" onclick="SuppliersView.save()"><i class="fa-solid fa-check"></i> حفظ</button>
        </div>
      </div>
    </div>`;
  },

  async init() { 
    await this.load(); 
    UI.searchBar('supSearchContainer', {
      placeholder: 'بحث عن مورد...',
      onSelect: (item) => {
        if (item.type === 'SUPPLIER') {
          this.openEdit(item.id);
        }
      }
    });

    document.getElementById('supSearchContainer_input').oninput = (e) => {
        this.filter(e.target.value);
    };
  },

  async load(page = 0) {
    const tbody = document.getElementById('supBody');
    try {
      const res = await API.get(`/suppliers?page=${page}&size=20`);
      this.pageData = res;
      this.items = res.content || [];
      // Fetch balances for all suppliers
      for (const s of this.items) {
          try {
              s.balance = await API.get(`/reports/quick-balance/supplier/${s.id}?currency=${s.currency || 'USD'}`);
          } catch(e) { s.balance = 0; }
      }
      this.filter();
      UI.renderPagination(this.pageData, 'supPagination', (p) => this.load(p));
    } catch(e) {
      tbody.innerHTML = `<tr><td colspan="7" class="text-center text-danger">خطأ في التحميل</td></tr>`;
    }
  },

  filter(query) {
    const q = (query !== undefined ? query : (document.getElementById('supSearchContainer_input')?.value || '')).toLowerCase();
    const rows = this.items.filter(s => s.name.toLowerCase().includes(q));
    const tbody = document.getElementById('supBody');
    if (!rows.length) { tbody.innerHTML = '<tr><td colspan="6"><div class="empty-state"><i class="fa-solid fa-truck-ramp-box"></i><p>لا يوجد موردون</p></div></td></tr>'; return; }
    tbody.innerHTML = rows.map((s, i) => `
      <tr>
        <td class="text-muted">${i+1}</td>
        <td class="font-bold">${s.name}</td>
        <td>${s.country || '-'}</td>
        <td><span class="badge badge-info">${s.currency || '-'}</span></td>
        <td class="font-bold ${s.balance < 0 ? 'text-danger' : s.balance > 0 ? 'text-success' : ''}">${UI.money(s.balance)}</td>
        <td class="text-muted">${s.phone || '-'}</td>
        <td>
          <button class="btn-icon info" onclick="window.open('#/reports?tab=1&supplierId=${s.id}', '_blank')" title="عرض الفواتير والمديونيات (كشف الحساب)"><i class="fa-solid fa-file-invoice-dollar"></i></button>
          <button class="btn-icon primary" onclick="SuppliersView.openEdit(${s.id})" title="تعديل"><i class="fa-solid fa-pen"></i></button>
          <button class="btn-icon success" onclick="SuppliersView.addDebt(${s.id})" title="تسجيل مديونية جديدة لهذا المورد"><i class="fa-solid fa-plus"></i></button>
          <button class="btn-icon danger" onclick="SuppliersView.delete(${s.id})" title="حذف"><i class="fa-solid fa-trash"></i></button>
        </td>
      </tr>`).join('');
  },

  addDebt(id) {
    const s = this.items.find(x => x.id == id);
    if (!s) return;
    location.hash = '#/debts';
    setTimeout(() => {
        if (window.DebtsView) window.DebtsView.openAdd('SUPPLIER', id);
    }, 100);
  },

  openAdd() {
    document.getElementById('supId').value = '';
    ['supName','supCountry','supPhone','supEmail','supContact','supNotes'].forEach(id => document.getElementById(id).value = '');
    document.getElementById('supCurrency').value = 'USD';
    document.getElementById('supModalTitle').textContent = 'إضافة مورد جديد';
    UI.openModal('supModal');
  },

  openEdit(id) {
    const s = this.items.find(x => x.id == id); if (!s) return;
    document.getElementById('supId').value = id;
    document.getElementById('supName').value = s.name || '';
    document.getElementById('supCountry').value = s.country || '';
    document.getElementById('supCurrency').value = s.currency || 'USD';
    document.getElementById('supPhone').value = s.phone || '';
    document.getElementById('supEmail').value = s.email || '';
    document.getElementById('supContact').value = s.contactInfo || '';
    document.getElementById('supNotes').value = s.notes || '';
    document.getElementById('supModalTitle').textContent = 'تعديل: ' + s.name;
    UI.openModal('supModal');
  },

  async save() {
    const id = document.getElementById('supId').value;
    const body = {
      name: document.getElementById('supName').value,
      country: document.getElementById('supCountry').value,
      currency: document.getElementById('supCurrency').value,
      phone: document.getElementById('supPhone').value,
      email: document.getElementById('supEmail').value,
      contactInfo: document.getElementById('supContact').value,
      notes: document.getElementById('supNotes').value,
    };
    if (!body.name) { UI.warning('الاسم مطلوب'); return; }
    try {
      UI.setLoading('saveSupBtn', true);
      if (id) await API.put('/suppliers/' + id, body); else await API.post('/suppliers', body);
      UI.success('تم الحفظ'); UI.closeModal('supModal'); await this.load();
    } catch(e) { UI.error(e.message); }
    finally { UI.setLoading('saveSupBtn', false); }
  },

  async delete(id) {
    if (!await UI.confirm('حذف هذا المورد؟')) return;
    try { await API.del('/suppliers/' + id); UI.success('تم الحذف'); await this.load(); } catch(e) { UI.error(e.message); }
  }
};
