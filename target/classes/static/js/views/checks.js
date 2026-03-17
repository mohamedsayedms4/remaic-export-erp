/** checks.js — Checks and bank transfers */
window.ChecksView = {
  items: [],
  dirMap:    { INCOMING:{label:'وارد (لينا)',cls:'success'}, OUTGOING:{label:'صادر (علينا)',cls:'danger'} },
  statusMap: { PENDING:{label:'قيد التحصيل',cls:'warning'}, COLLECTED:{label:'محصل',cls:'success'}, REJECTED:{label:'مرفوض',cls:'danger'}, CANCELLED:{label:'ملغي',cls:'gray'} },

  async render() {
    return `
    <div class="page-header">
      <div><div class="page-title"><i class="fa-solid fa-money-check-dollar text-primary ml-2"></i>الشيكات والحوالات</div></div>
      <button class="btn btn-primary" onclick="ChecksView.openAdd()"><i class="fa-solid fa-plus"></i> إضافة شيك/حوالة</button>
    </div>
    <div class="card">
      <div class="card-header" style="flex-wrap:wrap; gap:10px;">
        <div class="flex gap-3 items-center flex-wrap">
          <select id="chkDirFilter" class="form-control" style="max-width:160px;" onchange="ChecksView.filter()">
            <option value="">الكل</option>
            <option value="INCOMING">وارد (لينا)</option>
            <option value="OUTGOING">صادر (علينا)</option>
          </select>
          <select id="chkStatusFilter" class="form-control" style="max-width:160px;" onchange="ChecksView.filter()">
            <option value="">كل الحالات</option>
            <option value="PENDING">قيد التحصيل</option>
            <option value="COLLECTED">محصل</option>
            <option value="REJECTED">مرفوض</option>
            <option value="CANCELLED">ملغي</option>
          </select>
        </div>
      </div>
      <div class="table-wrap">
        <table>
          <thead><tr><th>الاتجاه</th><th>رقم الشيك/الحوالة</th><th>المبلغ</th><th>العملة</th><th>تاريخ الاستحقاق</th><th>الشركة</th><th>الحالة</th><th>إجراءات</th></tr></thead>
          <tbody id="chkBody"></tbody>
        </table>
      </div>
    </div>

    <div class="modal-overlay" id="chkModal">
      <div class="modal modal-lg">
        <div class="modal-header">
          <h3 class="modal-title" id="chkModalTitle">إضافة شيك/حوالة</h3>
          <button class="modal-close" onclick="UI.closeModal('chkModal')"><i class="fa-solid fa-xmark"></i></button>
        </div>
        <div class="modal-body">
          <input type="hidden" id="chkId">
          <div class="form-row">
            <div class="form-group"><label class="form-label">الاتجاه *</label>
              <select id="chkDir" class="form-control">
                <option value="INCOMING">وارد (لينا)</option>
                <option value="OUTGOING">صادر (علينا)</option>
              </select>
            </div>
            <div class="form-group"><label class="form-label">التابعية</label>
              <select id="chkOwnerType" class="form-control" onchange="ChecksView._fillOwners()">
                <option value="IMPORTER">مستورد</option>
                <option value="WAREHOUSE">مخزن</option>
                <option value="RETAIL">محل قطاعي</option>
              </select>
            </div>
            <div class="form-group"><label class="form-label">الكيان</label>
              <select id="chkOwnerId" class="form-control"></select>
            </div>
          </div>
          <div class="form-row">
            <div class="form-group"><label class="form-label">رقم الشيك</label>
              <input id="chkNum" class="form-control" placeholder="اختياري"></div>
            <div class="form-group"><label class="form-label">رقم الحوالة</label>
              <input id="chkTransferNum" class="form-control" placeholder="اختياري"></div>
          </div>
          <div class="form-row">
            <div class="form-group"><label class="form-label">المبلغ *</label>
              <input id="chkAmount" class="form-control" type="number" step="0.01"></div>
            <div class="form-group"><label class="form-label">العملة</label>
              <select id="chkCurrency" class="form-control">
                <option value="EGP">EGP</option><option value="USD">USD</option><option value="RMB">RMB</option>
              </select>
            </div>
          </div>
          <div class="form-row">
            <div class="form-group"><label class="form-label">تاريخ الإصدار</label>
              <input id="chkIssue" class="form-control" type="date"></div>
            <div class="form-group"><label class="form-label">تاريخ الاستحقاق</label>
              <input id="chkDue" class="form-control" type="date"></div>
          </div>
          <div class="form-row">
            <div class="form-group"><label class="form-label">اسم الشركة</label>
              <input id="chkCompany" class="form-control"></div>
            <div class="form-group"><label class="form-label">تليفون الشركة</label>
              <input id="chkCompanyPhone" class="form-control"></div>
          </div>
          <div class="form-group"><label class="form-label">ملاحظات</label>
            <textarea id="chkNotes" class="form-control" rows="2"></textarea></div>
          <div class="form-group mt-3">
            <label class="form-label">صور الإيصالات/الشيكات (يمكن اختيار أكثر من ملف)</label>
            <input type="file" id="chkFiles" class="form-control" multiple accept="image/*">
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-outline" onclick="UI.closeModal('chkModal')">إلغاء</button>
          <button class="btn btn-primary" id="saveChkBtn" onclick="ChecksView.save()"><i class="fa-solid fa-check"></i> حفظ</button>
        </div>
      </div>
    </div>`;
  },

  async init() { await this.load(); },

  async load() {
    const tbody = document.getElementById('chkBody');
    try {
      this.items = await API.get('/checks');
      this.filter();
    } catch(e) { tbody.innerHTML = '<tr><td colspan="8" class="text-center text-danger">فشل التحميل</td></tr>'; }
  },

  filter() {
    const dir = document.getElementById('chkDirFilter')?.value || '';
    const stat = document.getElementById('chkStatusFilter')?.value || '';
    const rows = this.items.filter(c => (!dir || c.direction === dir) && (!stat || c.status === stat));
    const tbody = document.getElementById('chkBody');
    if (!rows.length) { tbody.innerHTML = '<tr><td colspan="8"><div class="empty-state"><i class="fa-solid fa-money-check-dollar"></i><p>لا توجد شيكات أو حوالات</p></div></td></tr>'; return; }
    tbody.innerHTML = rows.map(c => `
      <tr onclick="ChecksView.viewDetails(${c.id})" style="cursor:pointer;">
        <td>${UI.badge(c.direction, this.dirMap)}</td>
        <td class="font-bold">${c.checkNumber || c.transferNumber || '-'}</td>
        <td class="font-bold">${UI.money(c.amount)}</td>
        <td><span class="badge badge-gray">${c.currency}</span></td>
        <td class="text-muted">${c.dueDate || '-'}</td>
        <td class="text-muted">${c.companyName || '-'}</td>
        <td>${UI.badge(c.status, this.statusMap)}</td>
        <td>
          <div style="display:flex; gap:5px;" onclick="event.stopPropagation()">
            ${c.status === 'PENDING' ? `
              <button class="btn btn-outline btn-sm" onclick="ChecksView.updateStatus(${c.id}, 'COLLECTED')">حصل</button>
              <button class="btn-icon danger" onclick="ChecksView.updateStatus(${c.id}, 'REJECTED')" title="مرفوض"><i class="fa-solid fa-xmark"></i></button>
            ` : ''}
            <button class="btn-icon info" onclick="ChecksView.viewDetails(${c.id})" title="عرض التفاصيل"><i class="fa-solid fa-eye"></i></button>
            <button class="btn-icon danger" onclick="ChecksView.delete(${c.id})" title="حذف نهائي"><i class="fa-solid fa-trash"></i></button>
          </div>
        </td>
      </tr>`).join('');
  },

  async _fillOwners() {
    const type = document.getElementById('chkOwnerType').value;
    const eps = { IMPORTER: '/importers', WAREHOUSE: '/warehouses', RETAIL: '/retail-stores' };
    try {
      const ents = await API.get(eps[type]);
      document.getElementById('chkOwnerId').innerHTML = ents.map(e => `<option value="${e.id}">${e.name}</option>`).join('');
    } catch(e) {}
  },

  async openAdd() {
    document.getElementById('chkId').value = '';
    ['chkNum','chkTransferNum','chkAmount','chkCompany','chkCompanyPhone','chkNotes'].forEach(id => document.getElementById(id).value = '');
    document.getElementById('chkIssue').valueAsDate = new Date();
    document.getElementById('chkDue').valueAsDate = new Date();
    document.getElementById('chkFiles').value = '';
    await this._fillOwners();
    UI.openModal('chkModal');
  },

  async save() {
    const body = {
      direction: document.getElementById('chkDir').value,
      ownerType: document.getElementById('chkOwnerType').value,
      ownerId: parseInt(document.getElementById('chkOwnerId').value),
      checkNumber: document.getElementById('chkNum').value || null,
      transferNumber: document.getElementById('chkTransferNum').value || null,
      amount: parseFloat(document.getElementById('chkAmount').value),
      currency: document.getElementById('chkCurrency').value,
      issueDate: document.getElementById('chkIssue').value,
      dueDate: document.getElementById('chkDue').value,
      companyName: document.getElementById('chkCompany').value || null,
      companyPhone: document.getElementById('chkCompanyPhone').value || null,
      notes: document.getElementById('chkNotes').value || null,
    };
    if (!body.amount || !body.ownerId) { UI.warning('المبلغ والكيان مطلوبان'); return; }
    try {
      UI.setLoading('saveChkBtn', true);
      const res = await API.post('/checks', body);
      
      const files = document.getElementById('chkFiles').files;
      if (files && files.length > 0) {
        const formData = new FormData();
        for (let i = 0; i < files.length; i++) {
          formData.append('files', files[i]);
        }
        await API.upload('/checks/' + res.id + '/upload-images', formData);
      }

      UI.success('تم التسجيل وحفظ الصور'); UI.closeModal('chkModal'); await this.load();
    } catch(e) { UI.error(e.message); }
    finally { UI.setLoading('saveChkBtn', false); }
  },

  viewDetails(id) {
    const it = this.items.find(i => i.id === id);
    if (!it) return;

    const ownerName = `${it.ownerType} #${it.ownerId}`;
    
    const bodyHtml = `
      <div style="display:grid; grid-template-columns: 1fr 1fr; gap:20px;">
        <div class="info-group">
          <div style="margin-bottom:10px;"><strong class="text-muted">بيانات السجل:</strong></div>
          <p><strong>الاتجاه:</strong> ${it.direction === 'INCOMING' ? 'وارد (لينا)' : 'صادر (علينا)'}</p>
          <p><strong>التبعية:</strong> ${it.ownerType} (${ownerName})</p>
          <p><strong>الحالة:</strong> ${UI.badge(it.status, this.statusMap)}</p>
          <p><strong>تاريخ الإصدار:</strong> ${it.issueDate || '-'}</p>
          <p><strong>تاريخ الاستحقاق:</strong> ${it.dueDate || '-'}</p>
        </div>
        <div class="info-group">
          <div style="margin-bottom:10px;"><strong class="text-muted">القيم المالية:</strong></div>
          <p style="font-size:1.4rem; color:var(--primary)"><strong>المبلغ:</strong> ${UI.money(it.amount)} ${it.currency}</p>
          <p class="text-muted">المبلغ بالجنيه المصري: ${UI.money(it.amountEGP)}</p>
          <p class="text-muted">سعر الصرف: ${it.exchangeRate}</p>
        </div>
        <div class="info-group">
          <div style="margin-bottom:10px;"><strong class="text-muted">بيانات الشيك/الحوالة:</strong></div>
          <p><strong>رقم الشيك:</strong> ${it.checkNumber || '-'}</p>
          <p><strong>رقم الحوالة:</strong> ${it.transferNumber || '-'}</p>
          <p><strong>ملاحظات:</strong> ${it.notes || '-'}</p>
        </div>
        <div class="info-group">
          <div style="margin-bottom:10px;"><strong class="text-muted">بيانات الشركة:</strong></div>
          <p><strong>اسم الشركة:</strong> ${it.companyName || '-'}</p>
          <p><strong>كود الشركة:</strong> ${it.companyCode || '-'}</p>
          <p><strong>تليفون الشركة:</strong> ${it.companyPhone || '-'}</p>
        </div>
      </div>
      <hr style="margin:20px 0; border:0; border-top:1px solid #eee;">
      <div>
        <div style="margin-bottom:15px;"><strong>المرفقات وصور الإيصالات (${it.images?.length || 0}):</strong></div>
        <div style="display:flex; gap:10px; flex-wrap:wrap;">
          ${it.images && it.images.length > 0 ? it.images.map(img => `
            <div style="width:120px; text-align:center;">
              <a href="/${img.imagePath}" target="_blank">
                <img src="/${img.imagePath}" style="width:100%; height:100px; object-fit:cover; border-radius:8px; border:1px solid #ddd;">
              </a>
              <div style="font-size:0.75rem; margin-top:4px;"><a href="/${img.imagePath}" target="_blank" class="text-primary">تكبير</a></div>
            </div>
          `).join('') : '<p class="text-muted italic">لا توجد صور مرفقة</p>'}
        </div>
      </div>
    `;

    const div = document.createElement('div');
    div.className = 'modal-overlay';
    div.id = 'detailsModal';
    div.style.zIndex = '9999';
    div.innerHTML = `
      <div class="modal modal-lg">
        <div class="modal-header">
          <h3 class="modal-title">تفاصيل الشيك/الحوالة: ${it.checkNumber || it.transferNumber || '#' + it.id}</h3>
          <button class="modal-close" onclick="document.getElementById('detailsModal').remove()"><i class="fa-solid fa-xmark"></i></button>
        </div>
        <div class="modal-body" style="max-height:85vh; overflow-y:auto; padding:25px;">
          ${bodyHtml}
        </div>
        <div class="modal-footer">
          <button class="btn btn-outline" onclick="document.getElementById('detailsModal').remove()">إغلاق</button>
        </div>
      </div>
    `;
    document.body.appendChild(div);
    div.style.display = 'flex';
  },

  async updateStatus(id, status) {
    try {
      await API.patch('/checks/' + id + '/status', { status });
      UI.success('تم تحديث الحالة'); await this.load();
    } catch(e) { UI.error(e.message); }
  },

  async delete(id) {
    if (!await UI.confirm('حذف هذا الشيك/الحوالة؟')) return;
    try { await API.del('/checks/' + id); UI.success('تم الحذف'); await this.load(); } catch(e) { UI.error(e.message); }
  }
};
