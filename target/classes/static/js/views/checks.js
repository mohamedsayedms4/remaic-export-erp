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
      <div id="chkPagination"></div>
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

  async load(page = 0) {
    const tbody = document.getElementById('chkBody');
    try {
      const res = await API.get(`/checks?page=${page}&size=20`);
      this.pageData = res;
      this.items = res.content || [];
      this.filter();
      UI.renderPagination(this.pageData, 'chkPagination', (p) => this.load(p));
    } catch(e) { tbody.innerHTML = '<tr><td colspan="8" class="text-center text-danger">فشل التحميل</td></tr>'; }
  },

  filter() {
    const dir = document.getElementById('chkDirFilter')?.value || '';
    const stat = document.getElementById('chkStatusFilter')?.value || '';
    const rows = this.items.filter(c => (!dir || c.direction === dir) && (!stat || c.status === stat));
    const tbody = document.getElementById('chkBody');
    if (!rows.length) { tbody.innerHTML = '<tr><td colspan="8"><div class="empty-state"><i class="fa-solid fa-money-check-dollar"></i><p>لا توجد شيكات أو حوالات</p></div></td></tr>'; return; }
    tbody.innerHTML = rows.map(c => `
      <tr onclick="ChecksView.viewDetails(${c.id})" style="cursor:pointer; transition: background 0.2s;">
        <td>${UI.badge(c.direction, this.dirMap)}</td>
        <td class="font-bold">${c.checkNumber || c.transferNumber || '-'}</td>
        <td class="font-bold text-primary">${UI.money(c.amount)}</td>
        <td><span class="badge badge-gray">${c.currency}</span></td>
        <td class="text-muted">${c.dueDate || '-'}</td>
        <td class="text-muted">${c.companyName || '-'}</td>
        <td>${UI.badge(c.status, this.statusMap)}</td>
        <td>
          <div style="display:flex; gap:5px;" onclick="event.stopPropagation()">
            ${c.status === 'PENDING' ? `
              <button class="btn btn-primary btn-sm" style="padding: 4px 10px;" onclick="ChecksView.updateStatus(${c.id}, 'COLLECTED')">حصل</button>
              <button class="btn-icon danger" onclick="ChecksView.updateStatus(${c.id}, 'REJECTED')" title="مرفوض"><i class="fa-solid fa-xmark"></i></button>
            ` : ''}
            <button class="btn-icon info" onclick="ChecksView.viewDetails(${c.id})" title="عرض التفاصيل"><i class="fa-solid fa-eye"></i></button>
            <button class="btn-icon secondary" onclick="ChecksView.printCheck(${c.id})" title="طباعة"><i class="fa-solid fa-print"></i></button>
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
      <div style="background: #f8faff; border-radius: 12px; padding: 25px; border: 1px solid #eef2f8; margin-bottom: 25px;">
        <div style="display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 30px;">
          <div>
            <h4 style="margin:0 0 5px 0; color:var(--primary); font-size: 1.2rem;">${it.checkNumber ? 'شيك بنكي' : 'حوالة بنكية'}</h4>
            <div class="text-muted">رقم المرجع: <strong>${it.checkNumber || it.transferNumber || it.id}</strong></div>
          </div>
          <div style="text-align: left;">
            <div style="font-size: 1.5rem; font-weight: 800; color: var(--primary);">${UI.money(it.amount)} <small>${it.currency}</small></div>
            <div class="badge ${it.direction === 'INCOMING' ? 'badge-success' : 'badge-danger'}" style="margin-top:5px; font-size:0.9rem; padding: 6px 15px;">
              ${it.direction === 'INCOMING' ? 'وارد (لينا)' : 'صادر (علينا)'}
            </div>
          </div>
        </div>

        <div style="display:grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap:25px;">
          <div class="info-card" style="background:#fff; padding:15px; border-radius:10px; box-shadow: 0 2px 10px rgba(0,0,0,0.03);">
            <div class="text-muted mb-2" style="font-size:0.8rem; font-weight:bold; text-transform:uppercase;">بيانات السجل</div>
            <p style="margin:5px 0;"><strong>الحالة:</strong> ${UI.badge(it.status, this.statusMap)}</p>
            <p style="margin:5px 0;"><strong>تاريخ الاستحقاق:</strong> <span class="text-danger font-bold">${it.dueDate || '-'}</span></p>
            <p style="margin:5px 0;"><strong>تاريخ الإصدار:</strong> ${it.issueDate || '-'}</p>
          </div>
          
          <div class="info-card" style="background:#fff; padding:15px; border-radius:10px; box-shadow: 0 2px 10px rgba(0,0,0,0.03);">
            <div class="text-muted mb-2" style="font-size:0.8rem; font-weight:bold; text-transform:uppercase;">بيانات الكيان</div>
            <p style="margin:5px 0;"><strong>الجهة:</strong> ${it.ownerType}</p>
            <p style="margin:5px 0;"><strong>اسم الشركة:</strong> ${it.companyName || '-'}</p>
            <p style="margin:5px 0;"><strong>الهاتف:</strong> ${it.companyPhone || '-'}</p>
          </div>

          <div class="info-card" style="background:#fff; padding:15px; border-radius:10px; box-shadow: 0 2px 10px rgba(0,0,0,0.03);">
            <div class="text-muted mb-2" style="font-size:0.8rem; font-weight:bold; text-transform:uppercase;">تفاصيل التحويل</div>
            <p style="margin:5px 0;"><strong>رقم الشيك:</strong> ${it.checkNumber || '-'}</p>
            <p style="margin:5px 0;"><strong>رقم الحوالة:</strong> ${it.transferNumber || '-'}</p>
            <p style="margin:5px 0;"><strong>القيمة بالجنيه:</strong> ${UI.money(it.amountEGP)} ج.م</p>
          </div>
        </div>

        ${it.notes ? `
          <div style="margin-top:25px; background: #fff8f0; padding:15px; border-radius:10px; border-right: 4px solid #f59e0b;">
            <strong>ملاحظات:</strong>
            <p style="margin: 5px 0 0 0; color: #92400e;">${it.notes}</p>
          </div>
        ` : ''}
      </div>

      <div>
        <div style="margin-bottom:15px; display:flex; justify-content:space-between; align-items:center;">
          <h4 style="margin:0;"><i class="fa-solid fa-images ml-2 text-muted"></i> المرفقات وصور الإيصالات (${it.images?.length || 0})</h4>
        </div>
        <div style="display:grid; grid-template-columns: repeat(auto-fill, minmax(150px, 1fr)); gap:15px;">
          ${it.images && it.images.length > 0 ? it.images.map(img => `
            <div class="img-preview-card" style="position:relative; group">
              <a href="/${img.imagePath}" target="_blank" style="display:block; height:120px; border-radius:10px; overflow:hidden; border:2px solid #eee; transition:all 0.3s;">
                <img src="/${img.imagePath}" style="width:100%; height:100%; object-fit:cover;">
                <div style="position:absolute; inset:0; background:rgba(0,0,0,0.4); display:flex; align-items:center; justify-content:center; opacity:0; transition:0.3s;" onmouseover="this.style.opacity=1" onmouseout="this.style.opacity=0">
                  <i class="fa-solid fa-magnifying-glass-plus text-white" style="font-size:1.5rem;"></i>
                </div>
              </a>
            </div>
          `).join('') : `
            <div style="grid-column: 1/-1; padding:30px; border:2px dashed #eee; border-radius:12px; text-align:center; color:#aaa;">
              <i class="fa-solid fa-camera-retro" style="font-size:2rem; margin-bottom:10px; display:block;"></i>
              لا توجد صور مرفقة لهذا السجل
            </div>
          `}
        </div>
      </div>
    `;

    const div = document.createElement('div');
    div.className = 'modal-overlay open';
    div.id = 'detailsModal';
    div.style.zIndex = '9999';
    div.innerHTML = `
      <div class="modal modal-lg" style="max-width: 850px;">
        <div class="modal-header" style="background: #fff; border-bottom: 1px solid #eee; padding: 20px 25px;">
          <h3 class="modal-title">تفاصيل المستند</h3>
          <div style="display:flex; gap:10px; align-items:center;">
            <button class="btn btn-primary" onclick="ChecksView.printCheck(${it.id})"><i class="fa-solid fa-print"></i> طباعة</button>
            <button class="modal-close" style="position:static; padding:10px;" onclick="document.getElementById('detailsModal').remove()"><i class="fa-solid fa-xmark"></i></button>
          </div>
        </div>
        <div class="modal-body" style="max-height:80vh; overflow-y:auto; padding:25px; background: #fff;">
          ${bodyHtml}
        </div>
        <div class="modal-footer" style="padding: 15px 25px;">
          <button class="btn btn-outline" onclick="document.getElementById('detailsModal').remove()">إغلاق</button>
          <button class="btn btn-danger btn-icon" onclick="ChecksView.delete(${it.id}); document.getElementById('detailsModal').remove()"><i class="fa-solid fa-trash"></i> حذف</button>
        </div>
      </div>
    `;
    document.body.appendChild(div);
    div.style.display = 'flex';
  },

  async printCheck(id) {
    let check;
    try {
      check = await API.get('/checks/' + id);
    } catch(e) {
      return UI.error('فشل تحميل بيانات الشيك');
    }
    
    const win = window.open('', '_blank', 'width=900,height=700,scrollbars=yes');
    if (!win) return UI.error('يرجى السماح بالنوافذ المنبثقة للطباعة');
    
    win.document.write(this._getPrintHtml(check));
    win.document.close();
    
    setTimeout(() => {
      win.print();
    }, 500);
  },

  _getPrintHtml(c) {
    const isCheck = !!c.checkNumber;
    return `
    <!DOCTYPE html>
    <html lang="ar" dir="rtl">
    <head>
      <meta charset="UTF-8">
      <title>طباعة ${isCheck ? 'شيك' : 'حوالة'} - ${c.checkNumber || c.transferNumber}</title>
      <style>
        @import url('https://fonts.googleapis.com/css2?family=Noto+Kufi+Arabic:wght@400;700&display=swap');
        body { font-family: 'Noto Kufi Arabic', sans-serif; margin: 0; padding: 40px; color: #333; }
        .print-container { max-width: 800px; margin: 0 auto; border: 1px solid #eee; padding: 30px; border-radius: 10px; position: relative; }
        .header { display: flex; justify-content: space-between; align-items: center; border-bottom: 2px solid var(--primary, #4f46e5); padding-bottom: 20px; margin-bottom: 30px; }
        .logo-box { display: flex; align-items: center; gap: 15px; }
        .logo-img { width: 60px; height: 60px; object-fit: contain; }
        .doc-title { text-align: left; }
        .doc-title h1 { margin: 0; font-size: 24px; color: #4f46e5; }
        .doc-title p { margin: 5px 0 0 0; color: #666; font-size: 14px; }
        
        .grid { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; margin-bottom: 30px; }
        .info-item { margin-bottom: 12px; }
        .info-label { color: #888; font-size: 12px; display: block; margin-bottom: 2px; }
        .info-value { font-weight: bold; font-size: 16px; }
        
        .amount-box { background: #f9fafb; padding: 20px; border-radius: 8px; text-align: center; margin-bottom: 30px; border: 1px solid #eef2f8; }
        .amount-label { font-size: 14px; color: #666; margin-bottom: 8px; }
        .amount-value { font-size: 32px; font-weight: bold; color: #111; }
        
        .footer { margin-top: 50px; display: flex; justify-content: space-between; }
        .signature { text-align: center; width: 200px; }
        .sig-line { margin-top: 40px; border-top: 1px solid #333; padding-top: 5px; font-size: 14px; }
        
        .images-section { margin-top: 40px; page-break-before: always; }
        .images-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; }
        .print-img { width: 100%; border: 1px solid #ddd; border-radius: 5px; }
        
        @media print {
          body { padding: 0; }
          .print-container { border: none; }
          .btn-print { display: none; }
        }
      </style>
    </head>
    <body>
      <div class="print-container">
        <div class="header">
          <div class="logo-box">
             <img src="images/logo.png" class="logo-img" onerror="this.src='https://ui-avatars.com/api/?name=Remarc+Group&background=4f46e5&color=fff'">
             <div>
               <div style="font-weight:900; font-size:18px;">ريماك جروب</div>
               <div style="font-size:12px; color:#666;">للاستيراد والتصدير</div>
             </div>
          </div>
          <div class="doc-title">
            <h1>إيصال ${isCheck ? 'شيك' : 'حوالة'}</h1>
            <p>تاريخ الطباعة: ${new Date().toLocaleDateString('ar-EG')}</p>
          </div>
        </div>

        <div class="amount-box">
          <div class="amount-label">إجمالي المبلغ المستحق</div>
          <div class="amount-value">${UI.money(c.amount)} ${c.currency}</div>
          <div style="margin-top:5px; color:#666; font-size:13px;">(يعادل ${UI.money(c.amountEGP)} جنيه مصري)</div>
        </div>

        <div class="grid">
          <div class="info-item">
            <span class="info-label">النوع</span>
            <span class="info-value">${isCheck ? 'شيك بنكي' : 'حوالة بنكية'}</span>
          </div>
          <div class="info-item">
            <span class="info-label">رقم المستند</span>
            <span class="info-value">${c.checkNumber || c.transferNumber || 'غير محدد'}</span>
          </div>
          <div class="info-item">
            <span class="info-label">الاتجاه</span>
            <span class="info-value">${c.direction === 'INCOMING' ? 'وارد (لينا)' : 'صادر (علينا)'}</span>
          </div>
          <div class="info-item">
            <span class="info-label">الحالة الحالية</span>
            <span class="info-value">${ChecksView.statusMap[c.status]?.label || c.status}</span>
          </div>
          <div class="info-item">
            <span class="info-label">الشركة / العميل</span>
            <span class="info-value">${c.companyName || '-'}</span>
          </div>
          <div class="info-item">
            <span class="info-label">الجهة التابعة</span>
            <span class="info-value">${c.ownerType} (#${c.ownerId})</span>
          </div>
          <div class="info-item">
            <span class="info-label">تاريخ الإصدار</span>
            <span class="info-value">${c.issueDate || '-'}</span>
          </div>
          <div class="info-item">
            <span class="info-label">تاريخ الاستحقاق</span>
            <span class="info-value">${c.dueDate || '-'}</span>
          </div>
        </div>

        <div style="margin-bottom: 20px;">
          <span class="info-label">ملاحظات</span>
          <div style="padding: 10px; background: #fff; border: 1px solid #eee; min-height: 50px; border-radius: 5px;">
            ${c.notes || 'لا توجد ملاحظات'}
          </div>
        </div>

        <div class="footer">
          <div class="signature">
            <div class="sig-line">توقيع المستلم</div>
          </div>
          <div class="signature">
            <div class="sig-line">توقيع المدير المالي</div>
          </div>
        </div>

        ${c.images && c.images.length > 0 ? `
          <div class="images-section">
            <h3 style="border-bottom: 1px solid #eee; padding-bottom: 10px; margin-bottom: 20px;">المرفقات المصورة</h3>
            <div class="images-grid">
              ${c.images.map(img => `<img src="/${img.imagePath}" class="print-img">`).join('')}
            </div>
          </div>
        ` : ''}
      </div>
    </body>
    </html>
    `;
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
