/** users.js — User management */
window.UsersView = {
  items: [],

  async render() {
    return `
    <div class="page-header">
      <div><div class="page-title"><i class="fa-solid fa-shield-halved text-primary ml-2"></i>المستخدمون والصلاحيات</div></div>
      <button class="btn btn-primary" onclick="UsersView.openAdd()"><i class="fa-solid fa-plus"></i> مستخدم جديد</button>
    </div>
    <div class="card">
      <div class="table-wrap">
        <table>
          <thead><tr><th>#</th><th>اسم المستخدم</th><th>التابعية</th><th>الرتبة</th><th>تاريخ الإنشاء</th><th>إجراءات</th></tr></thead>
          <tbody id="usersBody"><tr><td colspan="6" class="text-center py-3"><div class="spinner spinner-dark"></div></td></tr></tbody>
        </table>
      </div>
      <div id="usersPagination"></div>
    </div>

    <div class="modal-overlay" id="userModal">
      <div class="modal">
        <div class="modal-header">
          <h3 class="modal-title" id="userModalTitle">مستخدم جديد</h3>
          <button class="modal-close" onclick="UI.closeModal('userModal')"><i class="fa-solid fa-xmark"></i></button>
        </div>
        <div class="modal-body">
          <input type="hidden" id="userId">
          <div class="form-row">
            <div class="form-group"><label class="form-label">اسم المستخدم *</label>
              <input id="uName" class="form-control" placeholder="username" autocomplete="off">
            </div>
            <div class="form-group"><label class="form-label">كلمة المرور *</label>
              <input id="uPass" class="form-control" type="password" placeholder="••••••••" autocomplete="new-password">
            </div>
          </div>
          <div class="form-row">
            <div class="form-group"><label class="form-label">التابعية</label>
              <select id="uOwnerType" class="form-control" onchange="UsersView._fillOwners()">
                <option value="IMPORTER">مستورد</option>
                <option value="WAREHOUSE">مخزن</option>
                <option value="RETAIL">محل قطاعي</option>
              </select>
            </div>
            <div class="form-group"><label class="form-label">الكيان</label>
              <select id="uOwnerId" class="form-control"></select>
            </div>
          </div>
          <div class="form-group"><label class="form-label">الدور</label>
            <select id="uRole" class="form-control">
              <option value="ADMIN">ADMIN — مدير</option>
              <option value="ACCOUNTANT">ACCOUNTANT — محاسب</option>
              <option value="WAREHOUSE_MANAGER">WAREHOUSE_MANAGER — مدير مخزن</option>
              <option value="VIEWER">VIEWER — مشاهدة فقط</option>
            </select>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-outline" onclick="UI.closeModal('userModal')">إلغاء</button>
          <button class="btn btn-primary" id="saveUserBtn" onclick="UsersView.save()"><i class="fa-solid fa-check"></i> حفظ</button>
        </div>
      </div>
    </div>`;
  },

  async init() { await AppConfig.load(); await this.load(); },

  async load(page = 0) {
    const tbody = document.getElementById('usersBody');
    try {
      const res = await API.get(`/users?page=${page}&size=20`);
      this.pageData = res;
      this.items = res.content || res || [];
      if (!this.items.length) { tbody.innerHTML = '<tr><td colspan="6"><div class="empty-state"><i class="fa-solid fa-shield-halved"></i><p>لا يوجد مستخدمون</p></div></td></tr>'; UI.renderPagination(this.pageData, 'usersPagination', () => {}); return; }
      tbody.innerHTML = this.items.map((u, i) => `
        <tr>
          <td class="text-muted">${(page * 20) + i + 1}</td>
          <td class="font-bold">${u.username}</td>
          <td class="text-muted">${u.ownerType || '-'}</td>
          <td>${(u.roles || []).map(r => `<span class="badge badge-primary">${r}</span>`).join(' ') || '<span class="badge badge-gray">-</span>'}</td>
          <td class="text-muted">${u.createdAt ? new Date(u.createdAt).toLocaleDateString('ar-EG') : '-'}</td>
          <td>
            <button class="btn-icon danger" onclick="UsersView.delete(${u.id})" title="حذف المستخدم"><i class="fa-solid fa-trash"></i></button>
          </td>
        </tr>`).join('');
      UI.renderPagination(this.pageData, 'usersPagination', (p) => this.load(p));
    } catch(e) { tbody.innerHTML = `<tr><td colspan="6" class="text-center text-danger">${e.message}</td></tr>`; }
  },

  async _fillOwners() {
    const type = document.getElementById('uOwnerType').value;
    const eps = { IMPORTER: '/importers', WAREHOUSE: '/warehouses', RETAIL: '/retail-stores' };
    try {
      const ents = await API.get(eps[type]);
      document.getElementById('uOwnerId').innerHTML = ents.map(e => `<option value="${e.id}">${e.name}</option>`).join('');
    } catch(e) {}
  },

  async openAdd() {
    document.getElementById('userId').value = '';
    document.getElementById('uName').value = '';
    document.getElementById('uPass').value = '';
    document.getElementById('uRole').value = 'VIEWER';
    await this._fillOwners();
    document.getElementById('userModalTitle').textContent = 'مستخدم جديد';
    UI.openModal('userModal');
  },

  async save() {
    const body = {
      username: document.getElementById('uName').value,
      password: document.getElementById('uPass').value,
      ownerType: document.getElementById('uOwnerType').value,
      ownerId: parseInt(document.getElementById('uOwnerId').value),
      role: document.getElementById('uRole').value,
    };
    if (!body.username || !body.password) { UI.warning('اسم المستخدم وكلمة المرور مطلوبان'); return; }
    try {
      UI.setLoading('saveUserBtn', true);
      await API.post('/users', body);
      UI.success('تم إنشاء المستخدم بنجاح'); UI.closeModal('userModal'); await this.load();
    } catch(e) { UI.error(e.message); }
    finally { UI.setLoading('saveUserBtn', false); }
  },

  async delete(id) {
    if (!await UI.confirm('حذف هذا المستخدم نهائياً؟')) return;
    try { await API.del('/users/' + id); UI.success('تم الحذف'); await this.load(); } catch(e) { UI.error(e.message); }
  }
};
