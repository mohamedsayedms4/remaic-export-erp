/** products.js — Products catalog CRUD with 3-currency prices */
window.ProductsView = {
  items: [],

  async render() {
    return `
    <div class="page-header">
      <div><div class="page-title"><i class="fa-solid fa-box-open text-primary ml-2"></i>كتالوج الأصناف</div>
        <div class="page-subtitle">إدارة الأصناف مع التسعير بـ EGP / USD / RMB</div></div>
      <button class="btn btn-primary" onclick="ProductsView.openAdd()"><i class="fa-solid fa-plus"></i> صنف جديد</button>
    </div>
    <div class="card">
      <div class="card-header" style="flex-wrap:wrap; gap:10px;">
        <div class="flex gap-3 flex-wrap items-center">
          <select id="prodOwnerType" class="form-control" style="max-width:150px;" onchange="ProductsView.onTypeChange()">
            <option value="IMPORTER">مستورد</option>
            <option value="WAREHOUSE">مخزن</option>
            <option value="RETAIL">محل قطاعي</option>
          </select>
          <select id="prodOwnerId" class="form-control" style="max-width:200px;" onchange="ProductsView.load()">
            <option value="">-- اختر الكيان --</option>
          </select>
          <select id="prodCatFilter" class="form-control" style="max-width:160px;" onchange="ProductsView.filter()">
            <option value="">جميع الفئات</option>
          </select>
        </div>
        <div id="prodSearchContainer" style="flex: 1; min-width: 250px;"></div>
      </div>
      <div class="table-wrap">
        <table><thead><tr><th>الكود</th><th>الاسم</th><th>الفئة</th><th>سعر (EGP)</th><th>سعر (USD)</th><th>سعر (RMB)</th><th>الوحدة</th><th>إجراءات</th></tr></thead>
        <tbody id="prodBody"></tbody></table>
      </div>
    </div>

    <div class="modal-overlay" id="prodModal">
      <div class="modal modal-lg">
        <div class="modal-header">
          <h3 class="modal-title" id="prodModalTitle">صنف جديد</h3>
          <button class="modal-close" onclick="UI.closeModal('prodModal')"><i class="fa-solid fa-xmark"></i></button>
        </div>
        <div class="modal-body">
          <input type="hidden" id="prodId">
          <div class="form-row">
            <div class="form-group"><label class="form-label">اسم الصنف *</label><input id="prodName" class="form-control"></div>
            <div class="form-group"><label class="form-label">الكود (SKU)</label><input id="prodSku" class="form-control"></div>
          </div>
          <div class="form-row">
            <div class="form-group"><label class="form-label">الفئة</label><input id="prodCategory" class="form-control" list="catList">
              <datalist id="catList"></datalist>
            </div>
            <div class="form-group"><label class="form-label">الوحدة</label>
              <select id="prodUnit" class="form-control">
                <option value="قطعة">قطعة</option><option value="كيلو">كيلو</option>
                <option value="متر">متر</option><option value="صندوق">صندوق</option>
                <option value="كرتونة">كرتونة</option><option value="لتر">لتر</option>
              </select>
            </div>
          </div>
          <hr class="divider">
          <p class="text-sm text-muted mb-3">التسعير (أدخل الأسعار بالعملات المطلوبة)</p>
          <div class="form-row">
            <div class="form-group"><label class="form-label"><i class="fa-solid fa-sterling-sign ml-1 text-success"></i> سعر الاستيراد (EGP)</label>
              <input id="prodPriceEGP" class="form-control" type="number" step="0.01" placeholder="0.00"></div>
            <div class="form-group"><label class="form-label"><i class="fa-solid fa-dollar-sign ml-1 text-primary"></i> سعر الاستيراد (USD)</label>
              <input id="prodPriceUSD" class="form-control" type="number" step="0.0001" placeholder="0.0000"></div>
            <div class="form-group"><label class="form-label" style="color:#e11d48;"><i class="fa-solid fa-yen-sign ml-1"></i> سعر الاستيراد (RMB)</label>
              <input id="prodPriceRMB" class="form-control" type="number" step="0.0001" placeholder="0.0000"></div>
          </div>
          <div class="form-row">
            <div class="form-group"><label class="form-label">العملة الرئيسية</label>
              <select id="prodPrimaryCurrency" class="form-control">
                <option value="EGP">EGP</option><option value="USD">USD</option><option value="RMB">RMB</option>
              </select>
            </div>
            <div class="form-group"><label class="form-label">التابعية</label>
              <select id="prodModalType" class="form-control" onchange="ProductsView._fillModalOwnerIds()">
                <option value="IMPORTER">مستورد</option><option value="WAREHOUSE">مخزن</option><option value="RETAIL">محل قطاعي</option>
              </select>
            </div>
            <div class="form-group"><label class="form-label">الكيان</label><select id="prodModalOwnerId" class="form-control"></select></div>
          </div>
          <div class="form-group"><label class="form-label">ملاحظات</label><textarea id="prodNotes" class="form-control" rows="2"></textarea></div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-outline" onclick="UI.closeModal('prodModal')">إلغاء</button>
          <button class="btn btn-primary" id="saveProdBtn" onclick="ProductsView.save()"><i class="fa-solid fa-check"></i> حفظ</button>
        </div>
      </div>
    </div>`;
  },

  async init(params = {}) { 
    await AppConfig.load(); 
    await this.onTypeChange(); 
    UI.searchBar('prodSearchContainer', {
      placeholder: 'بحث سريع في المنتجات...',
      onSelect: (item) => {
        if (item.type === 'PRODUCT') {
          this.openEdit(item.id);
        }
      }
    });

    // Handle global search direction
    if (params.q) {
      this.openEdit(params.q);
    }

    document.getElementById('prodSearchContainer_input').oninput = (e) => {
        this.filter(e.target.value);
    };
  },

  async onTypeChange() {
    const type = document.getElementById('prodOwnerType')?.value || 'IMPORTER';
    const eps = { IMPORTER: '/importers', WAREHOUSE: '/warehouses', RETAIL: '/retail-stores' };
    try {
      const ents = await API.get(eps[type]);
      document.getElementById('prodOwnerId').innerHTML = ents.map(e => `<option value="${e.id}">${e.name}</option>`).join('');
      await this.load();
    } catch(e) {}
  },

  async load() {
    const type = document.getElementById('prodOwnerType')?.value || 'IMPORTER';
    const ownerId = document.getElementById('prodOwnerId')?.value;
    if (!ownerId) return;
    try {
      this.items = await API.get(`/products?ownerType=${type}&ownerId=${ownerId}`);
      // Update categories datalist
      const cats = [...new Set(this.items.map(p => p.category).filter(Boolean))];
      const cs = document.getElementById('prodCatFilter');
      if (cs) cs.innerHTML = `<option value="">جميع الفئات</option>` + cats.map(c => `<option value="${c}">${c}</option>`).join('');
      const dl = document.getElementById('catList');
      if (dl) dl.innerHTML = cats.map(c => `<option value="${c}">`).join('');
      this.filter();
    } catch(e) { document.getElementById('prodBody').innerHTML = '<tr><td colspan="8" class="text-center text-danger">فشل التحميل</td></tr>'; }
  },

  filter(query) {
    const q = (query !== undefined ? query : (document.getElementById('prodSearchContainer_input')?.value || '')).toLowerCase();
    const cat = document.getElementById('prodCatFilter')?.value || '';
    const rows = this.items.filter(p =>
      (!q || p.name.toLowerCase().includes(q) || (p.sku || '').toLowerCase().includes(q)) &&
      (!cat || p.category === cat)
    );
    const tbody = document.getElementById('prodBody');
    if (!rows.length) { tbody.innerHTML = '<tr><td colspan="8"><div class="empty-state"><i class="fa-solid fa-box-open"></i><p>لا توجد أصناف</p></div></td></tr>'; return; }
    tbody.innerHTML = rows.map(p => `
      <tr>
        <td><span class="badge badge-gray">${p.sku || '-'}</span></td>
        <td class="font-bold">${p.name}</td>
        <td class="text-muted">${p.category || '-'}</td>
        <td class="text-success font-bold">${p.importPriceEGP ? UI.money(p.importPriceEGP) : '-'}</td>
        <td class="text-primary">${p.importPriceUSD ? parseFloat(p.importPriceUSD).toFixed(4) : '-'}</td>
        <td style="color:#e11d48;">${p.importPriceRMB ? parseFloat(p.importPriceRMB).toFixed(4) : '-'}</td>
        <td class="text-muted">${p.unit || '-'}</td>
        <td>
          <button class="btn-icon primary" onclick="ProductsView.openEdit(${p.id})"><i class="fa-solid fa-pen"></i></button>
          <button class="btn-icon danger" onclick="ProductsView.delete(${p.id})"><i class="fa-solid fa-trash"></i></button>
        </td>
      </tr>`).join('');
  },

  async _fillModalOwnerIds() {
    const type = document.getElementById('prodModalType').value;
    const eps = { IMPORTER: '/importers', WAREHOUSE: '/warehouses', RETAIL: '/retail-stores' };
    try {
      const ents = await API.get(eps[type]);
      document.getElementById('prodModalOwnerId').innerHTML = ents.map(e => `<option value="${e.id}">${e.name}</option>`).join('');
    } catch(e) {}
  },

  async openAdd() {
    document.getElementById('prodId').value = '';
    ['prodName','prodSku','prodCategory','prodPriceEGP','prodPriceUSD','prodPriceRMB','prodNotes'].forEach(id => document.getElementById(id).value = '');
    document.getElementById('prodUnit').value = 'قطعة';
    document.getElementById('prodPrimaryCurrency').value = 'EGP';
    document.getElementById('prodModalType').value = document.getElementById('prodOwnerType').value;
    await this._fillModalOwnerIds();
    document.getElementById('prodModalOwnerId').value = document.getElementById('prodOwnerId').value;
    document.getElementById('prodModalTitle').textContent = 'إضافة صنف جديد';
    UI.openModal('prodModal');
  },

  async openEdit(id) {
    const p = this.items.find(x => x.id == id); if (!p) return;
    document.getElementById('prodId').value = id;
    document.getElementById('prodName').value = p.name || '';
    document.getElementById('prodSku').value = p.sku || '';
    document.getElementById('prodCategory').value = p.category || '';
    document.getElementById('prodUnit').value = p.unit || 'قطعة';
    document.getElementById('prodPriceEGP').value = p.importPriceEGP || '';
    document.getElementById('prodPriceUSD').value = p.importPriceUSD || '';
    document.getElementById('prodPriceRMB').value = p.importPriceRMB || '';
    document.getElementById('prodPrimaryCurrency').value = p.primaryCurrency || 'EGP';
    document.getElementById('prodNotes').value = p.notes || '';
    document.getElementById('prodModalType').value = p.ownerType || 'IMPORTER';
    await this._fillModalOwnerIds();
    document.getElementById('prodModalOwnerId').value = p.ownerId || '';
    document.getElementById('prodModalTitle').textContent = 'تعديل: ' + p.name;
    UI.openModal('prodModal');
  },

  async save() {
    const id = document.getElementById('prodId').value;
    const body = {
      name: document.getElementById('prodName').value,
      sku: document.getElementById('prodSku').value || null,
      category: document.getElementById('prodCategory').value || null,
      unit: document.getElementById('prodUnit').value,
      importPriceEGP: parseFloat(document.getElementById('prodPriceEGP').value) || null,
      importPriceUSD: parseFloat(document.getElementById('prodPriceUSD').value) || null,
      importPriceRMB: parseFloat(document.getElementById('prodPriceRMB').value) || null,
      primaryCurrency: document.getElementById('prodPrimaryCurrency').value,
      notes: document.getElementById('prodNotes').value || null,
      ownerType: document.getElementById('prodModalType').value,
      ownerId: parseInt(document.getElementById('prodModalOwnerId').value),
    };
    if (!body.name) { UI.warning('اسم الصنف مطلوب'); return; }
    try {
      UI.setLoading('saveProdBtn', true);
      if (id) await API.put('/products/' + id, body); else await API.post('/products', body);
      UI.success('تم الحفظ'); UI.closeModal('prodModal'); await this.load();
    } catch(e) { UI.error(e.message); }
    finally { UI.setLoading('saveProdBtn', false); }
  },

  async delete(id) {
    if (!await UI.confirm('حذف هذا الصنف؟')) return;
    try { await API.del('/products/' + id); UI.success('تم الحذف'); await this.load(); } catch(e) { UI.error(e.message); }
  }
};
