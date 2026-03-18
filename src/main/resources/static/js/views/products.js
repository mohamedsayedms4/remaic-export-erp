/** products.js — Products catalog CRUD with 3-currency prices */
window.ProductsView = {
  items: [],

  async render() {
    return `
    <style>
      .table-sm th, .table-sm td { padding: 8px 6px; font-size: 11px; }
      .table-sm .btn-icon { width: 24px; height: 24px; font-size: 10px; }
      #summaryCount, #summaryEGP, #summaryUSD, #summaryRMB { font-family: 'Inter', sans-serif; letter-spacing: -0.5px; }
      .card-header select { font-size: 13px; height: 36px; }
    </style>
    <div class="page-header">
      <div><div class="page-title"><i class="fa-solid fa-box-open text-primary ml-2"></i>كتالوج الأصناف</div>
        <div class="page-subtitle">إدارة الأصناف مع التسعير بـ EGP / USD / RMB</div></div>
      <div class="flex gap-2">
        <button class="btn btn-outline" onclick="ProductsView.load()"><i class="fa-solid fa-rotate"></i> تحديث</button>
        <button class="btn btn-primary" onclick="ProductsView.openAdd()"><i class="fa-solid fa-plus"></i> صنف جديد</button>
      </div>
    </div>

    <!-- Summary Cards -->
    <div class="grid grid-cols-1 md:grid-cols-4 gap-4 mb-4">
      <div class="card p-3 flex flex-col items-center justify-center border-b-4 border-primary">
         <div class="text-xs text-muted mb-1">إجمالي الأصناف</div>
         <div id="summaryCount" class="text-xl font-black">0</div>
      </div>
      <div class="card p-3 flex flex-col items-center justify-center border-b-4 border-success">
         <div class="text-xs text-muted mb-1">إجمالي القيمة (EGP)</div>
         <div id="summaryEGP" class="text-xl font-black text-success">0</div>
      </div>
      <div class="card p-3 flex flex-col items-center justify-center border-b-4 border-blue-500">
         <div class="text-xs text-muted mb-1">إجمالي القيمة (USD)</div>
         <div id="summaryUSD" class="text-xl font-black text-primary">0</div>
      </div>
      <div class="card p-3 flex flex-col items-center justify-center border-b-4 border-red-500">
         <div class="text-xs text-muted mb-1">إجمالي القيمة (RMB)</div>
         <div id="summaryRMB" class="text-xl font-black" style="color:#e11d48;">0</div>
      </div>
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
        <table class="table-sm"><thead><tr>
          <th>الكود</th>
          <th>الصورة</th>
          <th>البيانات</th>
          <th>الكرتونة</th>
          <th>قطع/ك</th>
          <th>إجمالي ك</th>
          <th>سعر (USD)</th>
          <th>إجمالي (USD)</th>
          <th>سعر (RMB)</th>
          <th>إجمالي (RMB)</th>
          <th>سعر (EGP)</th>
          <th>إجمالي (EGP)</th>
          <th>إجراءات</th>
        </tr></thead>
        <tbody id="prodBody"></tbody></table>
      </div>
      <div id="prodPagination"></div>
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
            <div class="form-group">
              <label class="form-label">صورة الصنف</label>
              <div class="flex items-center gap-3">
                <div id="prodImgPreview" style="width:50px; height:50px; background:#eee; border-radius:4px; display:flex; align-items:center; justify-content:center; overflow:hidden;">
                  <i class="fa-solid fa-image text-gray-400"></i>
                </div>
                <input type="file" id="prodImgFile" style="display:none" onchange="ProductsView.onFileChange(this)">
                <button class="btn btn-sm btn-outline" onclick="document.getElementById('prodImgFile').click()">الصور</button>
              </div>
            </div>
          </div>
          <hr class="divider">
          <p class="text-sm text-muted mb-3">تفاصيل الكرتونة والتغليف (Carton Details)</p>
          <div class="form-row">
            <div class="form-group"><label class="form-label">وصف الكرتونة</label><input id="prodCarton" class="form-control" placeholder="مثلاً: كرتونة 50 قطعة"></div>
            <div class="form-group"><label class="form-label">قطع/كرتونة</label><input id="prodItemsPerCtn" class="form-control" type="number" oninput="ProductsView.updateTotals()"></div>
            <div class="form-group"><label class="form-label">إجمالي الكراتين</label><input id="prodTotalCtns" class="form-control" type="number" oninput="ProductsView.updateTotals()"></div>
          </div>
          <div id="prodValueContainer" class="flex gap-4 p-3 bg-gray-50 rounded mb-4 text-sm hidden">
             <div><span class="text-gray-500">إجمالي (EGP):</span> <span id="valEGP" class="font-bold">0</span></div>
             <div><span class="text-gray-500">إجمالي (USD):</span> <span id="valUSD" class="font-bold">0</span></div>
             <div><span class="text-gray-500">إجمالي (RMB):</span> <span id="valRMB" class="font-bold">0</span></div>
          </div>
          <hr class="divider">
          <p class="text-sm text-muted mb-3">التسعير (أدخل الأسعار بالعملات المطلوبة)</p>
          <div class="form-row">
            <div class="form-group"><label class="form-label"><i class="fa-solid fa-sterling-sign ml-1 text-success"></i> سعر الاستيراد (EGP)</label>
              <input id="prodPriceEGP" class="form-control" type="number" step="0.01" placeholder="0.00" oninput="ProductsView.updateTotals()"></div>
            <div class="form-group"><label class="form-label"><i class="fa-solid fa-dollar-sign ml-1 text-primary"></i> سعر الاستيراد (USD)</label>
              <input id="prodPriceUSD" class="form-control" type="number" step="0.0001" placeholder="0.0000" oninput="ProductsView.updateTotals()"></div>
            <div class="form-group"><label class="form-label" style="color:#e11d48;"><i class="fa-solid fa-yen-sign ml-1"></i> سعر الاستيراد (RMB)</label>
              <input id="prodPriceRMB" class="form-control" type="number" step="0.0001" placeholder="0.0000" oninput="ProductsView.updateTotals()"></div>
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
      await this.load(0);
    } catch(e) {}
  },

  async load(page = 0) {
    const type = document.getElementById('prodOwnerType')?.value || 'IMPORTER';
    const ownerId = document.getElementById('prodOwnerId')?.value;
    if (!ownerId) return;
    try {
      const res = await API.get(`/products?ownerType=${type}&ownerId=${ownerId}&page=${page}&size=30`);
      this.pageData = res;
      this.items = res.content || [];
      // Update categories datalist
      const cats = [...new Set(this.items.map(p => p.category).filter(Boolean))];
      const cs = document.getElementById('prodCatFilter');
      if (cs) cs.innerHTML = `<option value="">جميع الفئات</option>` + cats.map(c => `<option value="${c}">${c}</option>`).join('');
      const dl = document.getElementById('catList');
      if (dl) dl.innerHTML = cats.map(c => `<option value="${c}">`).join('');
      this.filter();
      UI.renderPagination(this.pageData, 'prodPagination', (p) => this.load(p));
    } catch(e) { document.getElementById('prodBody').innerHTML = '<tr><td colspan="13" class="text-center text-danger">فشل التحميل</td></tr>'; }
  },

  filter(query) {
    const q = (query !== undefined ? query : (document.getElementById('prodSearchContainer_input')?.value || '')).toLowerCase();
    const cat = document.getElementById('prodCatFilter')?.value || '';
    const rows = this.items.filter(p =>
      (!q || p.name.toLowerCase().includes(q) || (p.sku || '').toLowerCase().includes(q)) &&
      (!cat || p.category === cat)
    );
    const tbody = document.getElementById('prodBody');
    if (!rows.length) { 
        tbody.innerHTML = '<tr><td colspan="13"><div class="empty-state"><i class="fa-solid fa-box-open"></i><p>لا توجد أصناف</p></div></td></tr>'; 
        this.updateHeaderStats(0, 0, 0, 0);
        return; 
    }

    let tEGP = 0, tUSD = 0, tRMB = 0;
    rows.forEach(p => {
        tEGP += parseFloat(p.totalPriceEGP) || 0;
        tUSD += parseFloat(p.totalPriceUSD) || 0;
        tRMB += parseFloat(p.totalPriceRMB) || 0;
    });
    this.updateHeaderStats(rows.length, tEGP, tUSD, tRMB);
    tbody.innerHTML = rows.map(p => `
      <tr>
        <td><span class="badge badge-gray">${p.sku || '-'}</span></td>
        <td>
          <img src="${p.image || 'https://ui-avatars.com/api/?name=' + encodeURIComponent(p.name) + '&background=f3f4f6&color=999'}" 
               style="width:40px; height:40px; border-radius:4px; object-fit:cover; border:1px solid #eee;">
        </td>
        <td>
          <div class="font-bold">${p.name}</div>
          <div class="text-xs text-muted">${p.category || '-'}</div>
        </td>
        <td class="text-muted">${p.carton || '-'}</td>
        <td class="text-center">${p.itemsPerCarton || 0}</td>
        <td class="text-center font-bold">${p.totalCartons || 0}</td>
        <td class="text-primary">${p.importPriceUSD ? parseFloat(p.importPriceUSD).toFixed(4) : '-'}</td>
        <td class="text-primary font-bold">${p.totalPriceUSD ? parseFloat(p.totalPriceUSD).toFixed(2) : '-'}</td>
        <td style="color:#e11d48;">${p.importPriceRMB ? parseFloat(p.importPriceRMB).toFixed(4) : '-'}</td>
        <td style="color:#e11d48;" class="font-bold">${p.totalPriceRMB ? parseFloat(p.totalPriceRMB).toFixed(2) : '-'}</td>
        <td class="text-success">${p.importPriceEGP ? UI.money(p.importPriceEGP) : '-'}</td>
        <td class="text-success font-bold">${p.totalPriceEGP ? UI.money(p.totalPriceEGP) : '-'}</td>
        <td>
          <div class="flex gap-1">
            <button class="btn-icon primary" onclick="ProductsView.openEdit(${p.id})"><i class="fa-solid fa-pen"></i></button>
            <button class="btn-icon danger" onclick="ProductsView.delete(${p.id})"><i class="fa-solid fa-trash"></i></button>
          </div>
        </td>
      </tr>`).join('');
  },

  updateHeaderStats(count, egp, usd, rmb) {
    if (document.getElementById('summaryCount')) {
        document.getElementById('summaryCount').textContent = count;
        document.getElementById('summaryEGP').textContent = UI.money(egp);
        document.getElementById('summaryUSD').textContent = usd.toLocaleString('en-US', { minimumFractionDigits: 2 });
        document.getElementById('summaryRMB').textContent = rmb.toLocaleString('en-US', { minimumFractionDigits: 2 });
    }
  },

  updateTotals() {
    const pc = parseFloat(document.getElementById('prodItemsPerCtn').value) || 0;
    const tc = parseFloat(document.getElementById('prodTotalCtns').value) || 0;
    const qty = pc * tc;
    
    if (qty > 0) {
      document.getElementById('prodValueContainer').classList.remove('hidden');
      const pEGP = parseFloat(document.getElementById('prodPriceEGP').value) || 0;
      const pUSD = parseFloat(document.getElementById('prodPriceUSD').value) || 0;
      const pRMB = parseFloat(document.getElementById('prodPriceRMB').value) || 0;
      
      document.getElementById('valEGP').textContent = UI.money(pEGP * qty);
      document.getElementById('valUSD').textContent = (pUSD * qty).toFixed(2);
      document.getElementById('valRMB').textContent = (pRMB * qty).toFixed(2);
    } else {
      document.getElementById('prodValueContainer').classList.add('hidden');
    }
  },

  onFileChange(input) {
    if (input.files && input.files[0]) {
      const reader = new FileReader();
      reader.onload = e => {
        document.getElementById('prodImgPreview').innerHTML = `<img src="${e.target.result}" style="width:100%; height:100%; object-fit:cover;">`;
      };
      reader.readAsDataURL(input.files[0]);
    }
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
    document.getElementById('prodImgPreview').innerHTML = '<i class="fa-solid fa-image text-gray-400"></i>';
    document.getElementById('prodValueContainer').classList.add('hidden');
    ['prodCarton','prodItemsPerCtn','prodTotalCtns'].forEach(id => document.getElementById(id).value = '');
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
    
    document.getElementById('prodCarton').value = p.carton || '';
    document.getElementById('prodItemsPerCtn').value = p.itemsPerCarton || '';
    document.getElementById('prodTotalCtns').value = p.totalCartons || '';
    
    if (p.image) {
      document.getElementById('prodImgPreview').innerHTML = `<img src="${p.image}" style="width:100%; height:100%; object-fit:cover;">`;
    } else {
      document.getElementById('prodImgPreview').innerHTML = '<i class="fa-solid fa-image text-gray-400"></i>';
    }
    
    this.updateTotals();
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
      carton: document.getElementById('prodCarton').value || null,
      itemsPerCarton: parseInt(document.getElementById('prodItemsPerCtn').value) || null,
      totalCartons: parseInt(document.getElementById('prodTotalCtns').value) || null,
    };
    if (!body.name) { UI.warning('اسم الصنف مطلوب'); return; }
    try {
      UI.setLoading('saveProdBtn', true);
      let saved;
      if (id) {
        saved = await API.put('/products/' + id, body);
      } else {
        saved = await API.post('/products', body);
      }

      // Handle Image Upload
      const fileInput = document.getElementById('prodImgFile');
      if (fileInput.files && fileInput.files[0]) {
        const formData = new FormData();
        formData.append('file', fileInput.files[0]);
        await API.upload(`/products/${saved.id}/image`, formData);
      }
      
      UI.success('تم الحفظ'); UI.closeModal('prodModal'); await this.load();
    } catch(e) { UI.error(e.message); }
    finally { UI.setLoading('saveProdBtn', false); }
  },

  async delete(id) {
    if (!await UI.confirm('حذف هذا الصنف؟')) return;
    try { await API.del('/products/' + id); UI.success('تم الحذف'); await this.load(); } catch(e) { UI.error(e.message); }
  }
};
