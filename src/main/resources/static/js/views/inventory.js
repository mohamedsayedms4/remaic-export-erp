/** inventory.js — Inventory management with transfer */
window.InventoryView = {
  items: [],

  async render() {
    return `
    <div class="page-header">
      <div><div class="page-title"><i class="fa-solid fa-warehouse text-primary ml-2"></i>المخزون</div></div>
      <div class="flex gap-2">
        <button class="btn btn-outline btn-sm" onclick="InventoryView.openTransfer()"><i class="fa-solid fa-arrows-rotate"></i> تحويل</button>
        <button class="btn btn-primary btn-sm" onclick="InventoryView.openAdd()"><i class="fa-solid fa-plus"></i> إضافة</button>
      </div>
    </div>
    <div class="card">
      <div class="card-header" style="flex-wrap:wrap; gap:10px;">
        <div class="flex gap-3 items-center flex-wrap">
          <select id="invOwnerType" class="form-control" style="max-width:150px;" onchange="InventoryView.onTypeChange()">
            <option value="IMPORTER">مستورد</option>
            <option value="WAREHOUSE">مخزن</option>
            <option value="RETAIL">محل قطاعي</option>
          </select>
          <select id="invOwnerId" class="form-control" style="max-width:200px;" onchange="InventoryView.load()">
            <option value="">-- اختر الكيان --</option>
          </select>
        </div>
        <div class="search-input"><i class="fa-solid fa-magnifying-glass"></i>
          <input type="text" class="form-control" id="invSearch" placeholder="بحث بالصنف..." oninput="InventoryView.filter()">
        </div>
      </div>
      <div class="table-wrap">
        <table>
          <thead><tr>
            <th>الصنف</th>
            <th>الكمية (قطع)</th>
            <th>التعبئة</th>
            <th>إجمالي ك</th>
            <th>سعر البيع</th>
            <th>الحالة</th>
            <th>إجراءات</th>
          </tr></thead>
          <tbody id="invBody"></tbody>
        </table>
      </div>
      <div id="invPagination"></div>
    </div>

    <!-- Add/Edit Modal -->
    <div class="modal-overlay" id="invModal">
      <div class="modal">
        <div class="modal-header">
          <h3 class="modal-title" id="invModalTitle">إضافة للمخزون</h3>
          <button class="modal-close" onclick="UI.closeModal('invModal')"><i class="fa-solid fa-xmark"></i></button>
        </div>
        <div class="modal-body">
          <input type="hidden" id="invItemId">
          <div class="form-group"><label class="form-label">الصنف *</label>
            <select id="invProductId" class="form-control"></select>
          </div>
          <div class="form-row">
            <div class="form-group"><label class="form-label">الكمية الحالية</label><input id="invQty" class="form-control" type="number" min="0" value="0"></div>
            <div class="form-group"><label class="form-label">الحد الأدنى للتنبيه</label><input id="invMinQty" class="form-control" type="number" min="0" value="5"></div>
          </div>
          <div class="form-group"><label class="form-label">سعر البيع (EGP)</label><input id="invSellPrice" class="form-control" type="number" step="0.01"></div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-outline" onclick="UI.closeModal('invModal')">إلغاء</button>
          <button class="btn btn-primary" id="saveInvBtn" onclick="InventoryView.save()"><i class="fa-solid fa-check"></i> حفظ</button>
        </div>
      </div>
    </div>

    <!-- Adjust Modal -->
    <div class="modal-overlay" id="adjustModal">
      <div class="modal modal-sm">
        <div class="modal-header">
          <h3 class="modal-title">تعديل كمية</h3>
          <button class="modal-close" onclick="UI.closeModal('adjustModal')"><i class="fa-solid fa-xmark"></i></button>
        </div>
        <div class="modal-body">
          <input type="hidden" id="adjustId">
          <div class="form-group"><label class="form-label">الكمية الجديدة</label>
            <input id="adjustQty" class="form-control" type="number" min="0"></div>
          <div class="form-group"><label class="form-label">ملاحظة</label>
            <input id="adjustNote" class="form-control" placeholder="سبب التعديل..."></div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-outline" onclick="UI.closeModal('adjustModal')">إلغاء</button>
          <button class="btn btn-primary" id="saveAdjBtn" onclick="InventoryView.confirmAdjust()"><i class="fa-solid fa-check"></i> تعديل</button>
        </div>
      </div>
    </div>

    <!-- Transfer Modal -->
    <div class="modal-overlay" id="transferModal">
      <div class="modal">
        <div class="modal-header">
          <h3 class="modal-title"><i class="fa-solid fa-arrows-rotate ml-1"></i>تحويل مخزون</h3>
          <button class="modal-close" onclick="UI.closeModal('transferModal')"><i class="fa-solid fa-xmark"></i></button>
        </div>
        <div class="modal-body">
          <div class="form-row">
            <div class="form-group"><label class="form-label">الكيان المصدر</label>
              <select id="trFromType" class="form-control" onchange="InventoryView.loadTransferProducts()">
                <option value="IMPORTER">مستورد</option><option value="WAREHOUSE">مخزن</option><option value="RETAIL">محل قطاعي</option>
              </select>
            </div>
            <div class="form-group"><label class="form-label">الكيان الوجهة</label>
              <select id="trToType" class="form-control">
                <option value="WAREHOUSE">مخزن</option><option value="IMPORTER">مستورد</option><option value="RETAIL">محل قطاعي</option>
              </select>
            </div>
          </div>
          <div class="form-group"><label class="form-label">الصنف</label><select id="trProductId" class="form-control"></select></div>
          <div class="form-group"><label class="form-label">الكمية</label><input id="trQty" class="form-control" type="number" min="1" value="1"></div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-outline" onclick="UI.closeModal('transferModal')">إلغاء</button>
          <button class="btn btn-primary" id="saveTrBtn" onclick="InventoryView.doTransfer()"><i class="fa-solid fa-arrows-rotate"></i> تحويل</button>
        </div>
      </div>
    </div>`;
  },

  async init() { await AppConfig.load(); await this.onTypeChange(); },

  async onTypeChange() {
    const type = document.getElementById('invOwnerType')?.value || 'IMPORTER';
    const eps = { IMPORTER: '/importers', WAREHOUSE: '/warehouses', RETAIL: '/retail-stores' };
    try {
      const ents = await API.get(eps[type]);
      document.getElementById('invOwnerId').innerHTML = ents.map(e => `<option value="${e.id}">${e.name}</option>`).join('');
      await this.load();
    } catch(e) {}
  },

  async load(page = 0) {
    const type = document.getElementById('invOwnerType')?.value || 'IMPORTER';
    const ownerId = document.getElementById('invOwnerId')?.value;
    if (!ownerId) return;
    try {
      const res = await API.get(`/inventory/owner?ownerType=${type}&ownerId=${ownerId}&page=${page}&size=20`);
      this.pageData = res;
      this.items = res.content || [];
      this.filter();
      UI.renderPagination(this.pageData, 'invPagination', (p) => this.load(p));
    } catch(e) { document.getElementById('invBody').innerHTML = '<tr><td colspan="7" class="text-center text-danger">فشل التحميل</td></tr>'; }
  },

  filter() {
    const q = document.getElementById('invSearch')?.value.toLowerCase() || '';
    const rows = this.items.filter(i => (i.product?.name || '').toLowerCase().includes(q));
    const tbody = document.getElementById('invBody');
    if (!rows.length) { tbody.innerHTML = '<tr><td colspan="6"><div class="empty-state"><i class="fa-solid fa-warehouse"></i><p>لا يوجد مخزون</p></div></td></tr>'; return; }
    tbody.innerHTML = rows.map(i => {
      const low = i.quantity <= i.minQuantity;
      const p = i.product || {};
      const ctnCount = (p.itemsPerCarton && p.itemsPerCarton > 0) ? Math.floor(i.quantity / p.itemsPerCarton) : 0;
      const rem = (p.itemsPerCarton && p.itemsPerCarton > 0) ? (i.quantity % p.itemsPerCarton) : 0;
      
      return `<tr>
        <td>
          <div class="font-bold">${p.name || '-'}</div>
          <div class="text-xs text-muted">${p.sku || ''}</div>
        </td>
        <td>
           <span style="font-size:1.1rem; font-weight:800; color:${low ? 'var(--danger)' : 'var(--text)'}">${i.quantity}</span>
           <div class="text-xs text-muted">حد: ${i.minQuantity || 0}</div>
        </td>
        <td>
          <div class="text-xs font-bold text-primary">${p.carton || '—'}</div>
          <div class="text-xs text-muted">${p.itemsPerCarton || 0} قطعة/ك</div>
        </td>
        <td>
          <div class="badge badge-gray" style="font-size:14px; font-weight:900;">
            ${ctnCount} <small style="font-weight:400; opacity:0.7">ك</small>
            ${rem > 0 ? ` + ${rem} <small style="font-weight:400; opacity:0.7">ق</small>` : ''}
          </div>
        </td>
        <td class="text-success font-bold">${i.sellingPrice ? UI.money(i.sellingPrice) : '-'}</td>
        <td>${low ? '<span class="badge badge-danger">نفاد قريب</span>' : '<span class="badge badge-success">متوفر</span>'}</td>
        <td>
          <div class="flex gap-1">
            <button class="btn-icon primary" onclick="InventoryView.openAdjust(${i.id}, ${i.quantity})" title="تعديل الكمية"><i class="fa-solid fa-sliders"></i></button>
            <button class="btn-icon primary" onclick="InventoryView.openEdit(${i.id})" title="تعديل"><i class="fa-solid fa-pen"></i></button>
          </div>
        </td>
      </tr>`;
    }).join('');
  },

  async _loadProducts(ownerType, ownerId, selectId) {
    try {
      const prods = await API.get(`/products?ownerType=${ownerType}&ownerId=${ownerId}`);
      document.getElementById(selectId).innerHTML = prods.map(p => `<option value="${p.id}">${p.name}</option>`).join('');
    } catch(e) {}
  },

  async openAdd() {
    document.getElementById('invItemId').value = '';
    document.getElementById('invQty').value = 0;
    document.getElementById('invMinQty').value = 5;
    document.getElementById('invSellPrice').value = '';
    const type = document.getElementById('invOwnerType').value;
    const ownerId = document.getElementById('invOwnerId').value;
    await this._loadProducts(type, ownerId, 'invProductId');
    document.getElementById('invModalTitle').textContent = 'إضافة صنف للمخزون';
    UI.openModal('invModal');
  },

  async openEdit(id) {
    const item = this.items.find(x => x.id == id); if (!item) return;
    document.getElementById('invItemId').value = id;
    document.getElementById('invQty').value = item.quantity || 0;
    document.getElementById('invMinQty').value = item.minQuantity || 5;
    document.getElementById('invSellPrice').value = item.sellingPrice || '';
    const type = document.getElementById('invOwnerType').value;
    const ownerId = document.getElementById('invOwnerId').value;
    await this._loadProducts(type, ownerId, 'invProductId');
    if (item.product) document.getElementById('invProductId').value = item.product.id;
    document.getElementById('invModalTitle').textContent = 'تعديل: ' + (item.product?.name || '');
    UI.openModal('invModal');
  },

  async save() {
    const id = document.getElementById('invItemId').value;
    const type = document.getElementById('invOwnerType').value;
    const ownerId = document.getElementById('invOwnerId').value;
    const body = {
      productId: parseInt(document.getElementById('invProductId').value),
      ownerType: type, ownerId: parseInt(ownerId),
      quantity: parseInt(document.getElementById('invQty').value) || 0,
      minQuantity: parseInt(document.getElementById('invMinQty').value) || 0,
      sellingPrice: parseFloat(document.getElementById('invSellPrice').value) || null,
    };
    try {
      UI.setLoading('saveInvBtn', true);
      if (id) await API.put('/inventory/' + id, body); else await API.post('/inventory', body);
      UI.success('تم الحفظ'); UI.closeModal('invModal'); await this.load();
    } catch(e) { UI.error(e.message); }
    finally { UI.setLoading('saveInvBtn', false); }
  },

  openAdjust(id, current) {
    document.getElementById('adjustId').value = id;
    document.getElementById('adjustQty').value = current;
    document.getElementById('adjustNote').value = '';
    UI.openModal('adjustModal');
  },

  async confirmAdjust() {
    const id = document.getElementById('adjustId').value;
    const qty = parseInt(document.getElementById('adjustQty').value) || 0;
    const note = document.getElementById('adjustNote').value;
    try {
      UI.setLoading('saveAdjBtn', true);
      await API.patch('/inventory/' + id + '/adjust', { quantity: qty, notes: note });
      UI.success('تم التعديل'); UI.closeModal('adjustModal'); await this.load();
    } catch(e) { UI.error(e.message); }
    finally { UI.setLoading('saveAdjBtn', false); }
  },

  async openTransfer() {
    await this.loadTransferProducts();
    UI.openModal('transferModal');
  },

  async loadTransferProducts() {
    const fromType = document.getElementById('trFromType')?.value || 'IMPORTER';
    const eps = { IMPORTER: '/importers', WAREHOUSE: '/warehouses', RETAIL: '/retail-stores' };
    try {
      const ents = await API.get(eps[fromType]);
      if (ents.length) await this._loadProducts(fromType, ents[0].id, 'trProductId');
    } catch(e) {}
  },

  async doTransfer() {
    const body = {
      productId: parseInt(document.getElementById('trProductId').value),
      fromType: document.getElementById('trFromType').value,
      toType: document.getElementById('trToType').value,
      quantity: parseInt(document.getElementById('trQty').value) || 0,
    };
    if (!body.productId || !body.quantity) { UI.warning('حدد الصنف والكمية'); return; }
    try {
      UI.setLoading('saveTrBtn', true);
      await API.post('/inventory/transfer', body);
      UI.success('تم التحويل بنجاح'); UI.closeModal('transferModal'); await this.load();
    } catch(e) { UI.error(e.message); }
    finally { UI.setLoading('saveTrBtn', false); }
  }
};
