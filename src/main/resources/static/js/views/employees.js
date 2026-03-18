/** employees.js — Employees CRUD */
window.EmployeesView = {
  items: [],

  async render() {
    return `
    <div class="page-header">
      <div><div class="page-title"><i class="fa-solid fa-id-badge text-primary ml-2"></i>الموظفون والرواتب</div></div>
      <button class="btn btn-primary" onclick="EmployeesView.openAdd()"><i class="fa-solid fa-plus"></i> موظف جديد</button>
    </div>
    <div class="card">
      <div class="card-header">
        <div class="flex gap-3 items-center">
          <select id="empOwnerType" class="form-control" style="max-width:160px;" onchange="EmployeesView.onTypeChange()">
            <option value="IMPORTER">مستورد</option>
            <option value="WAREHOUSE">مخزن</option>
            <option value="RETAIL">محل قطاعي</option>
          </select>
          <select id="empOwnerId" class="form-control" style="max-width:200px;" onchange="EmployeesView.load()">
            <option value="">-- اختر الكيان --</option>
          </select>
        </div>
      </div>
      <div class="table-wrap">
        <table><thead><tr><th>#</th><th>الاسم</th><th>المنصب</th><th>الراتب الأساسي</th><th>التليفون</th><th>إجراءات</th></tr></thead>
        <tbody id="empBody"><tr><td colspan="6" class="text-center text-muted py-3">اختر الكيان أولاً</td></tr></tbody></table>
      </div>
      <div id="empPagination"></div>
    </div>

    <div class="modal-overlay" id="empModal">
      <div class="modal">
        <div class="modal-header">
          <h3 class="modal-title" id="empModalTitle">موظف جديد</h3>
          <button class="modal-close" onclick="UI.closeModal('empModal')"><i class="fa-solid fa-xmark"></i></button>
        </div>
        <div class="modal-body">
          <input type="hidden" id="empId">
          <div class="form-row">
            <div class="form-group"><label class="form-label">الاسم *</label><input id="empName" class="form-control"></div>
            <div class="form-group"><label class="form-label">المنصب</label><input id="empPosition" class="form-control" placeholder="مدير، محاسب..."></div>
          </div>
          <div class="form-row">
            <div class="form-group"><label class="form-label">الراتب الأساسي (EGP)</label><input id="empSalary" class="form-control" type="number" step="0.01"></div>
            <div class="form-group"><label class="form-label">التليفون</label><input id="empPhone" class="form-control"></div>
          </div>
          <div class="form-row">
            <div class="form-group"><label class="form-label">التابعية</label>
              <select id="empModalType" class="form-control" onchange="EmployeesView._fillModalEntities()">
                <option value="IMPORTER">مستورد</option>
                <option value="WAREHOUSE">مخزن</option>
                <option value="RETAIL">محل قطاعي</option>
              </select>
            </div>
            <div class="form-group"><label class="form-label">الكيان</label><select id="empModalOwnerId" class="form-control"></select></div>
          </div>
          <div class="form-group"><label class="form-label">ملاحظات</label><textarea id="empNotes" class="form-control" rows="2"></textarea></div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-outline" onclick="UI.closeModal('empModal')">إلغاء</button>
          <button class="btn btn-primary" id="saveEmpBtn" onclick="EmployeesView.save()"><i class="fa-solid fa-check"></i> حفظ</button>
        </div>
      </div>
    </div>`;
  },

  async init() { await AppConfig.load(); await this.onTypeChange(); },

  async onTypeChange() {
    const type = document.getElementById('empOwnerType')?.value || 'IMPORTER';
    const eps = { IMPORTER: '/importers', WAREHOUSE: '/warehouses', RETAIL: '/retail-stores' };
    try {
      const ents = await API.get(eps[type]);
      document.getElementById('empOwnerId').innerHTML = ents.map(e => `<option value="${e.id}">${e.name}</option>`).join('');
      await this.load();
    } catch(e) {}
  },

  async load(page = 0) {
    const type = document.getElementById('empOwnerType')?.value || 'IMPORTER';
    const ownerId = document.getElementById('empOwnerId')?.value;
    if (!ownerId) return;
    try {
      const res = await API.get(`/employees?ownerType=${type}&ownerId=${ownerId}&page=${page}&size=20`);
      this.pageData = res;
      this.items = res.content || [];
      this._render();
      UI.renderPagination(this.pageData, 'empPagination', (p) => this.load(p));
    } catch(e) { document.getElementById('empBody').innerHTML = '<tr><td colspan="6" class="text-center text-danger">فشل التحميل</td></tr>'; }
  },

  _render() {
    const tbody = document.getElementById('empBody');
    if (!this.items.length) { tbody.innerHTML = '<tr><td colspan="6"><div class="empty-state"><i class="fa-solid fa-id-badge"></i><p>لا يوجد موظفون</p></div></td></tr>'; return; }
    tbody.innerHTML = this.items.map((e, i) => `
      <tr>
        <td class="text-muted">${i+1}</td>
        <td class="font-bold">${e.fullName}</td>
        <td class="text-muted">${e.position || '-'}</td>
        <td class="text-primary font-bold">${UI.money(e.baseSalary)} ج.م</td>
        <td class="text-muted">${e.phone || '-'}</td>
        <td>
          <button class="btn-icon primary" onclick="EmployeesView.openEdit(${e.id})"><i class="fa-solid fa-pen"></i></button>
          <button class="btn-icon danger" onclick="EmployeesView.delete(${e.id})"><i class="fa-solid fa-trash"></i></button>
        </td>
      </tr>`).join('');
  },

  async _fillModalEntities() {
    const type = document.getElementById('empModalType').value;
    const eps = { IMPORTER: '/importers', WAREHOUSE: '/warehouses', RETAIL: '/retail-stores' };
    try {
      const ents = await API.get(eps[type]);
      document.getElementById('empModalOwnerId').innerHTML = ents.map(e => `<option value="${e.id}">${e.name}</option>`).join('');
    } catch(e) {}
  },

  async openAdd() {
    document.getElementById('empId').value = '';
    ['empName','empPosition','empSalary','empPhone','empNotes'].forEach(id => document.getElementById(id).value = '');
    document.getElementById('empModalType').value = document.getElementById('empOwnerType').value;
    await this._fillModalEntities();
    document.getElementById('empModalOwnerId').value = document.getElementById('empOwnerId').value;
    document.getElementById('empModalTitle').textContent = 'إضافة موظف جديد';
    UI.openModal('empModal');
  },

  async openEdit(id) {
    const e = this.items.find(x => x.id == id); if (!e) return;
    document.getElementById('empId').value = id;
    document.getElementById('empName').value = e.fullName || '';
    document.getElementById('empPosition').value = e.position || '';
    document.getElementById('empSalary').value = e.baseSalary || '';
    document.getElementById('empPhone').value = e.phone || '';
    document.getElementById('empNotes').value = e.notes || '';
    document.getElementById('empModalType').value = e.ownerType || 'IMPORTER';
    await this._fillModalEntities();
    document.getElementById('empModalOwnerId').value = e.ownerId || '';
    document.getElementById('empModalTitle').textContent = 'تعديل: ' + e.fullName;
    UI.openModal('empModal');
  },

  async save() {
    const id = document.getElementById('empId').value;
    const body = {
      fullName: document.getElementById('empName').value,
      position: document.getElementById('empPosition').value,
      baseSalary: parseFloat(document.getElementById('empSalary').value) || 0,
      phone: document.getElementById('empPhone').value,
      notes: document.getElementById('empNotes').value,
      ownerType: document.getElementById('empModalType').value,
      ownerId: parseInt(document.getElementById('empModalOwnerId').value),
    };
    if (!body.fullName) { UI.warning('الاسم مطلوب'); return; }
    try {
      UI.setLoading('saveEmpBtn', true);
      if (id) await API.put('/employees/' + id, body); else await API.post('/employees', body);
      UI.success('تم الحفظ'); UI.closeModal('empModal'); await this.load();
    } catch(e) { UI.error(e.message); }
    finally { UI.setLoading('saveEmpBtn', false); }
  },

  async delete(id) {
    if (!await UI.confirm('حذف هذا الموظف؟')) return;
    try { await API.del('/employees/' + id); UI.success('تم الحذف'); await this.load(); } catch(e) { UI.error(e.message); }
  }
};
