/** entities.js — Importer / Warehouse / RetailStore management */
window.EntitiesView = {
  activeTab: 'IMPORTER',
  data: { IMPORTER: [], WAREHOUSE: [], RETAIL: [] },

  async render() {
    return `
    <div class="page-header">
      <div><div class="page-title"><i class="fa-solid fa-building text-primary ml-2"></i>الكيانات الرئيسية</div>
      <div class="page-subtitle">إدارة شركة الاستيراد، المخازن، والمحلات</div></div>
    </div>

    <div class="tabs">
      <button class="tab-btn active" id="tab-IMPORTER" onclick="EntitiesView.switchTab('IMPORTER')"><i class="fa-solid fa-industry ml-1"></i>المستورد</button>
      <button class="tab-btn" id="tab-WAREHOUSE" onclick="EntitiesView.switchTab('WAREHOUSE')"><i class="fa-solid fa-warehouse ml-1"></i>المخزن</button>
      <button class="tab-btn" id="tab-RETAIL" onclick="EntitiesView.switchTab('RETAIL')"><i class="fa-solid fa-store ml-1"></i>محل قطاعي</button>
    </div>

    <div class="card">
      <div class="card-header">
        <h3 class="card-title" id="entityTitle">المستورد</h3>
        <button class="btn btn-primary btn-sm" onclick="EntitiesView.openAdd()"><i class="fa-solid fa-plus"></i> إضافة</button>
      </div>
      <div class="table-wrap">
        <table><thead><tr><th>#</th><th>الاسم</th><th>العنوان</th><th>التليفون</th><th>إجراءات</th></tr></thead>
        <tbody id="entitiesBody"><tr><td colspan="5" class="text-center text-muted py-3"><div class="spinner spinner-dark"></div></td></tr></tbody>
        </table>
      </div>
    </div>

    <!-- Modal -->
    <div class="modal-overlay" id="entityModal">
      <div class="modal modal-sm">
        <div class="modal-header">
          <h3 class="modal-title" id="entityModalTitle">إضافة</h3>
          <button class="modal-close" onclick="UI.closeModal('entityModal')"><i class="fa-solid fa-xmark"></i></button>
        </div>
        <div class="modal-body">
          <input type="hidden" id="entityId">
          <div class="form-group"><label class="form-label">الاسم <span class="text-danger">*</span></label>
            <input id="entityName" class="form-control" placeholder="اسم الكيان"></div>
          <div class="form-group"><label class="form-label">العنوان</label>
            <input id="entityAddress" class="form-control" placeholder="العنوان"></div>
          <div class="form-row">
            <div class="form-group"><label class="form-label">التليفون</label>
              <input id="entityPhone" class="form-control" placeholder="01xxxxxxxxx"></div>
            <div class="form-group"><label class="form-label">الرقم الضريبي</label>
              <input id="entityTax" class="form-control" placeholder="اختياري"></div>
          </div>
          <div class="form-group"><label class="form-label">ملاحظات</label>
            <textarea id="entityNotes" class="form-control" rows="2"></textarea></div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-outline" onclick="UI.closeModal('entityModal')">إلغاء</button>
          <button class="btn btn-primary" id="saveEntityBtn" onclick="EntitiesView.save()"><i class="fa-solid fa-check"></i> حفظ</button>
        </div>
      </div>
    </div>`;
  },

  async init() {
    await this.loadAll();
    this.render_table();
  },

  switchTab(type) {
    this.activeTab = type;
    document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
    document.getElementById('tab-' + type)?.classList.add('active');
    const titles = { IMPORTER: 'شركة الاستيراد', WAREHOUSE: 'المخزن', RETAIL: 'المحل القطاعي' };
    document.getElementById('entityTitle').textContent = titles[type];
    this.render_table();
  },

  async loadAll() {
    const [i, w, r] = await Promise.all([
      API.get('/importers').catch(() => []),
      API.get('/warehouses').catch(() => []),
      API.get('/retail-stores').catch(() => [])
    ]);
    this.data.IMPORTER = i; this.data.WAREHOUSE = w; this.data.RETAIL = r;
  },

  render_table() {
    const rows = this.data[this.activeTab] || [];
    const tbody = document.getElementById('entitiesBody');
    if (!rows.length) { tbody.innerHTML = '<tr><td colspan="5"><div class="empty-state"><i class="fa-solid fa-building"></i><p>لا توجد بيانات</p></div></td></tr>'; return; }
    tbody.innerHTML = rows.map((r, idx) => `
      <tr>
        <td class="text-muted">${idx+1}</td>
        <td class="font-bold">${r.name}</td>
        <td class="text-muted">${r.address || '-'}</td>
        <td class="text-muted">${r.phone || '-'}</td>
        <td>
          <button class="btn-icon primary" onclick="EntitiesView.openEdit(${r.id})" title="تعديل"><i class="fa-solid fa-pen"></i></button>
          <button class="btn-icon danger" onclick="EntitiesView.delete(${r.id})" title="حذف"><i class="fa-solid fa-trash"></i></button>
        </td>
      </tr>`).join('');
  },

  openAdd() {
    document.getElementById('entityId').value = '';
    ['entityName','entityAddress','entityPhone','entityTax','entityNotes'].forEach(id => document.getElementById(id).value = '');
    document.getElementById('entityModalTitle').textContent = 'إضافة كيان جديد';
    UI.openModal('entityModal');
  },

  openEdit(id) {
    const item = this.data[this.activeTab].find(x => x.id == id);
    if (!item) return;
    document.getElementById('entityId').value = id;
    document.getElementById('entityName').value = item.name || '';
    document.getElementById('entityAddress').value = item.address || '';
    document.getElementById('entityPhone').value = item.phone || '';
    document.getElementById('entityTax').value = item.taxId || '';
    document.getElementById('entityNotes').value = item.notes || '';
    document.getElementById('entityModalTitle').textContent = 'تعديل: ' + item.name;
    UI.openModal('entityModal');
  },

  async save() {
    const id = document.getElementById('entityId').value;
    const body = {
      name: document.getElementById('entityName').value,
      address: document.getElementById('entityAddress').value,
      phone: document.getElementById('entityPhone').value,
      taxId: document.getElementById('entityTax').value,
      notes: document.getElementById('entityNotes').value,
    };
    if (!body.name) { UI.warning('الاسم مطلوب'); return; }
    const eps = { IMPORTER: '/importers', WAREHOUSE: '/warehouses', RETAIL: '/retail-stores' };
    const ep = eps[this.activeTab];
    try {
      UI.setLoading('saveEntityBtn', true);
      if (id) await API.put(ep + '/' + id, body);
      else     await API.post(ep, body);
      UI.success('تم الحفظ بنجاح');
      UI.closeModal('entityModal');
      await this.loadAll();
      this.render_table();
    } catch(e) { UI.error(e.message); }
    finally { UI.setLoading('saveEntityBtn', false); }
  },

  async delete(id) {
    const ok = await UI.confirm('هل تريد حذف هذا الكيان؟ لا يمكن التراجع.');
    if (!ok) return;
    const eps = { IMPORTER: '/importers', WAREHOUSE: '/warehouses', RETAIL: '/retail-stores' };
    try {
      await API.del(eps[this.activeTab] + '/' + id);
      UI.success('تم الحذف');
      await this.loadAll();
      this.render_table();
    } catch(e) { UI.error(e.message); }
  }
};
