/** invoices.js — Full invoice management (4 types) */
window.InvoicesView = {
  items: [], products: [], suppliers: [], importers: [], warehouses: [], retails: [],
  typeMap: { IMPORT:'استيراد', WHOLESALE:'بيع جملة', RETAIL_PURCHASE:'نقل للمحل', RETAIL_SALE:'بيع قطاعي' },
  statusMap: { PAID:{label:'مسدد',cls:'success'}, PENDING:{label:'معلق',cls:'warning'}, PARTIAL:{label:'جزئي',cls:'info'}, CANCELLED:{label:'ملغي',cls:'danger'} },

  async render() {
    return `
    <div class="page-header">
      <div><div class="page-title"><i class="fa-solid fa-file-invoice-dollar text-primary ml-2"></i>الفواتير</div>
        <div class="page-subtitle">الاستيراد — الجملة — نقل للمحل — البيع القطاعي</div></div>
      <button class="btn btn-primary" onclick="InvoicesView.openAdd()"><i class="fa-solid fa-plus"></i> فاتورة جديدة</button>
    </div>
    <div class="card">
        <div id="invSearchContainer" style="flex: 1; min-width: 300px;"></div>
      </div>
      <div class="table-wrap">
        <table>
          <thead><tr><th>رقم الفاتورة</th><th>النوع</th><th>التاريخ</th><th>المورد/المصدر</th><th>الإجمالي</th><th>العملة</th><th>الحالة</th><th>إجراءات</th></tr></thead>
          <tbody id="invBody"></tbody>
        </table>
      </div>
      <div id="invPagination"></div>
    </div>

    <!-- Modal -->
    <div class="modal-overlay" id="invModal">
      <div class="modal modal-lg">
        <div class="modal-header">
          <h3 class="modal-title">فاتورة جديدة</h3>
          <button class="modal-close" onclick="UI.closeModal('invModal')"><i class="fa-solid fa-xmark"></i></button>
        </div>
        <div class="modal-body">
          <div class="form-row">
            <div class="form-group"><label class="form-label">نوع الفاتورة *</label>
              <select id="invType" class="form-control" onchange="InvoicesView.onTypeChange()">
                <option value="IMPORT">استيراد (من مورد → مستورد)</option>
                <option value="WHOLESALE">بيع جملة (مستورد → مخزن)</option>
                <option value="RETAIL_PURCHASE">نقل للمحل (مخزن → محل)</option>
                <option value="RETAIL_SALE">بيع قطاعي (محل → عميل)</option>
              </select>
            </div>
            <div class="form-group"><label class="form-label">التاريخ *</label>
              <input id="invDate" class="form-control" type="date"></div>
          </div>
          <div class="form-row">
            <div class="form-group"><label class="form-label">العملة</label>
              <select id="invCurrency" class="form-control">
                <option value="EGP">EGP — جنيه مصري</option>
                <option value="USD">USD — دولار</option>
                <option value="RMB">RMB — ريمبي</option>
              </select>
            </div>
            <div class="form-group"><label class="form-label">طريقة الدفع</label>
              <select id="invPayment" class="form-control">
                <option value="CASH">نقدي</option>
                <option value="CREDIT">آجل</option>
                <option value="CHEQUE">شيك</option>
                <option value="TRANSFER">تحويل بنكي</option>
              </select>
            </div>
          </div>
          <div id="invEntityArea" class="form-row"></div>
          <hr class="divider">
          <div class="flex justify-between items-center mb-3">
            <strong>بنود الفاتورة</strong>
            <button class="btn btn-outline btn-sm" onclick="InvoicesView.addItem()"><i class="fa-solid fa-plus"></i> بند</button>
          </div>
          <div class="table-wrap">
            <table>
              <thead><tr><th>الصنف</th><th>الكمية</th><th>سعر الوحدة</th><th>الخصم</th><th>الإجمالي</th><th></th></tr></thead>
              <tbody id="invItemsBody"></tbody>
            </table>
          </div>
          <div class="flex justify-between items-center mt-3 pt-3 border-t">
            <div class="flex gap-3 items-center">
              <label class="form-label mb-0">خصم إجمالي:</label>
              <input id="invDiscount" class="form-control" type="number" style="max-width:120px;" value="0" step="0.01" onchange="InvoicesView.calcTotal()">
            </div>
            <div style="font-size:1.4rem; font-weight:800; color:var(--primary)">
              الإجمالي: <span id="invTotal">0.00</span>
            </div>
          </div>
          <div class="form-group mt-3"><label class="form-label">ملاحظات</label>
            <textarea id="invNotes" class="form-control" rows="2"></textarea></div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-outline" onclick="UI.closeModal('invModal')">إلغاء</button>
          <button class="btn btn-primary" id="saveInvBtn" onclick="InvoicesView.save()"><i class="fa-solid fa-check"></i> إنشاء الفاتورة</button>
        </div>
      </div>
    </div>`;
  },

  async init(params = {}) {
    document.getElementById('invDate') && (document.getElementById('invDate').valueAsDate = new Date());
    await Promise.all([
      API.get('/products').then(d => this.products = d).catch(() => []),
      API.get('/suppliers').then(d => this.suppliers = d).catch(() => []),
      API.get('/importers').then(d => this.importers = d).catch(() => []),
      API.get('/warehouses').then(d => this.warehouses = d).catch(() => []),
      API.get('/retail-stores').then(d => this.retails = d).catch(() => []),
    ]);
    
    UI.searchBar('invSearchContainer', {
      placeholder: 'بحث برقم الفاتورة أو ملاحظات...',
      showDates: true,
      onSearch: (q, dates) => this.loadData(q, dates),
      onSelect: (item, dates) => {
        if (item.type === 'INVOICE') {
            this.loadData(item.label.replace('فاتورة #', ''), dates);
        }
      }
    });

    await this.loadData(params.q);
  },

  async loadData(query, dates, page = 0) {
    const tbody = document.getElementById('invBody');
    try {
      const q = query || '';
      const params = new URLSearchParams({ query: q, page: page, size: 20 });
      if (dates?.from) params.append('from', dates.from);
      if (dates?.to) params.append('to', dates.to);
      
      const res = await API.get(`/search/invoices?${params.toString()}`);
      this.pageData = res;
      this.items = res.content || res || [];
      this.filter();
      UI.renderPagination(this.pageData, 'invPagination', (p) => this.loadData(query, dates, p));
    } catch(e) { 
      // Fallback to regular load if search fails
      const res = await API.get(`/invoices?page=${page}&size=20`);
      this.pageData = res;
      this.items = res.content || res || [];
      this.filter();
      UI.renderPagination(this.pageData, 'invPagination', (p) => this.loadData(query, dates, p));
    }
  },

  filter() {
    const typeF  = document.getElementById('invTypeFilter')?.value || '';
    const statF  = document.getElementById('invStatusFilter')?.value || '';
    const rows = this.items.filter(i =>
      (!typeF || i.type === typeF) &&
      (!statF || (i.status || i.paymentStatus) === statF)
    );
    const tbody = document.getElementById('invBody');
    if (!rows.length) { tbody.innerHTML = '<tr><td colspan="8"><div class="empty-state"><i class="fa-solid fa-file-invoice-dollar"></i><p>لا توجد فواتير</p></div></td></tr>'; return; }
    tbody.innerHTML = rows.map(i => `
      <tr>
        <td class="font-bold">${i.invoiceNumber || '-'}</td>
        <td><span class="badge badge-info">${this.typeMap[i.type] || i.type}</span></td>
        <td class="text-muted">${i.invoiceDate || '-'}</td>
        <td class="text-muted">${i.supplierName || i.fromType || '-'}</td>
        <td class="font-bold">
          ${UI.money(i.totalAmount)}
          ${i.paidAmount ? `<br><small class="text-muted">مدفوع: ${UI.money(i.paidAmount)}</small><br><small class="text-danger">متبقي: ${UI.money(i.totalAmount - i.paidAmount)}</small>` : ''}
        </td>
        <td><span class="badge badge-gray">${i.currency}</span></td>
        <td>${UI.badge(i.status || i.paymentStatus, this.statusMap)}</td>
        <td>
          <div style="display:flex; gap:4px;">
            <button class="btn-icon" onclick="InvoicesView.printInvoice(${i.id})" title="طباعة الفاتورة" style="color:var(--gold, #c8a84b); border-color:var(--gold, #c8a84b);"><i class="fa-solid fa-print"></i></button>
            ${(i.status || i.paymentStatus) === 'PENDING' ? `
              <button class="btn btn-outline btn-sm" onclick="InvoicesView.updateStatus(${i.id}, 'PAID')" title="تسديد الفاتورة كاملة">سداد</button>
              <button class="btn btn-outline btn-sm" onclick="InvoicesView.updateStatus(${i.id}, 'PARTIAL')" style="color:var(--info); border-color:var(--info);" title="تسديد جزء من الفاتورة والباقي مديونية">سداد جزئي</button>
            ` : ''}
            ${(i.status || i.paymentStatus) !== 'CANCELLED' ? `
              <button class="btn-icon danger" onclick="InvoicesView.updateStatus(${i.id}, 'CANCELLED')" title="إلغاء الفاتورة"><i class="fa-solid fa-ban"></i></button>
            ` : ''}
            <button class="btn-icon danger" onclick="InvoicesView.delete(${i.id})" title="حذف نهائي"><i class="fa-solid fa-trash"></i></button>
          </div>
        </td>
      </tr>`).join('');
  },

  openAdd() {
    ['invDate'].forEach(id => { const el = document.getElementById(id); if(el) el.valueAsDate = new Date(); });
    document.getElementById('invDiscount').value = 0;
    document.getElementById('invNotes').value = '';
    document.getElementById('invItemsBody').innerHTML = '';
    document.getElementById('invTotal').textContent = '0.00';
    this.onTypeChange();
    this.addItem();
    UI.openModal('invModal');
  },

  onTypeChange() {
    const type = document.getElementById('invType').value;
    const area = document.getElementById('invEntityArea');
    const sel = (id, label, items) => `
      <div class="form-group"><label class="form-label">${label}</label>
        <select id="${id}" class="form-control"><option value="">-- اختر --</option>
          ${items.map(i => `<option value="${i.id}">${i.name}</option>`).join('')}
        </select>
      </div>`;
    let html = '';
    if (type === 'IMPORT') html = sel('supId','المورد الخارجي', this.suppliers) + sel('destId','المستورد (الوجهة)', this.importers);
    if (type === 'WHOLESALE') html = sel('srcId','المستورد (المصدر)', this.importers) + sel('destId','المخزن (الوجهة)', this.warehouses);
    if (type === 'RETAIL_PURCHASE') html = sel('srcId','المخزن (المصدر)', this.warehouses) + sel('destId','المحل (الوجهة)', this.retails);
    if (type === 'RETAIL_SALE') html = sel('srcId','المحل (المصدر)', this.retails) + `<div class="form-group"><label class="form-label">اسم العميل (اختياري)</label><input id="custNameInput" class="form-control"></div>`;
    area.innerHTML = html;
  },

  addItem() {
    const tbody = document.getElementById('invItemsBody');
    const opts = this.products.map(p => {
        const ctnInfo = p.itemsPerCarton ? ` (${p.totalCartons || 0} كرتونة)` : '';
        return `<option value="${p.id}" data-egp="${p.importPriceEGP||0}" data-usd="${p.importPriceUSD||0}" data-rmb="${p.importPriceRMB||0}" data-carton="${p.carton||''}" data-ipc="${p.itemsPerCarton||0}">${p.name}${ctnInfo}</option>`;
    }).join('');
    const tr = document.createElement('tr');
    tr.innerHTML = `
      <td>
        <select class="form-control item-prod" onchange="InvoicesView.onProdSelect(this)" style="padding:5px;">
          <option value="">-- الصنف --</option>${opts}
        </select>
        <div class="item-carton-info text-xs text-muted mt-1" style="min-height:14px;"></div>
      </td>
      <td><input type="number" class="form-control item-qty" value="1" min="1" style="padding:5px;width:70px;" onchange="InvoicesView.calcTotal()"></td>
      <td><input type="number" class="form-control item-price" value="0" step="0.01" style="padding:5px;width:90px;" onchange="InvoicesView.calcTotal()"></td>
      <td><input type="number" class="form-control item-disc" value="0" step="0.01" style="padding:5px;width:70px;" onchange="InvoicesView.calcTotal()"></td>
      <td class="item-total font-bold" style="min-width:80px;">0.00</td>
      <td><button class="btn-icon danger" onclick="this.closest('tr').remove();InvoicesView.calcTotal()"><i class="fa-solid fa-xmark"></i></button></td>`;
    tbody.appendChild(tr);
  },

  onProdSelect(sel) {
    const opt = sel.options[sel.selectedIndex];
    const cur = document.getElementById('invCurrency').value;
    const row = sel.closest('tr');
    const priceField = row.querySelector('.item-price');
    const infoArea = row.querySelector('.item-carton-info');
    
    if (cur === 'USD') priceField.value = opt.dataset.usd || 0;
    else if (cur === 'RMB') priceField.value = opt.dataset.rmb || 0;
    else priceField.value = opt.dataset.egp || 0;
    
    if (opt.value) {
        infoArea.innerHTML = `<i class="fa-solid fa-box text-xs"></i> ${opt.dataset.carton || 'كرتونة'} (${opt.dataset.ipc} قطعة)`;
    } else {
        infoArea.innerHTML = '';
    }
    this.calcTotal();
  },

  calcTotal() {
    let sub = 0;
    document.querySelectorAll('#invItemsBody tr').forEach(tr => {
      const qty = parseFloat(tr.querySelector('.item-qty').value) || 0;
      const price = parseFloat(tr.querySelector('.item-price').value) || 0;
      const disc = parseFloat(tr.querySelector('.item-disc').value) || 0;
      const line = qty * price - disc;
      tr.querySelector('.item-total').textContent = line.toFixed(2);
      sub += line;
    });
    const mainDisc = parseFloat(document.getElementById('invDiscount')?.value) || 0;
    document.getElementById('invTotal').textContent = Math.max(0, sub - mainDisc).toFixed(2);
  },

  async save() {
    const type = document.getElementById('invType').value;
    const items = [];
    let valid = true;
    document.querySelectorAll('#invItemsBody tr').forEach(tr => {
      const prodId = parseInt(tr.querySelector('.item-prod').value);
      const qty    = parseFloat(tr.querySelector('.item-qty').value);
      const price  = parseFloat(tr.querySelector('.item-price').value);
      const disc   = parseFloat(tr.querySelector('.item-disc').value) || 0;
      if (prodId && qty > 0) items.push({ productId: prodId, quantity: qty, unitPrice: price, discount: disc });
      else if (!prodId) valid = false;
    });
    if (!valid || !items.length) { UI.warning('أضف بنود صحيحة للفاتورة'); return; }

    const payload = {
      type,
      invoiceDate: document.getElementById('invDate').value,
      currency: document.getElementById('invCurrency').value,
      paymentMethod: document.getElementById('invPayment').value,
      discount: parseFloat(document.getElementById('invDiscount').value) || 0,
      notes: document.getElementById('invNotes').value,
      items,
      supplierId: document.getElementById('supId') ? parseInt(document.getElementById('supId').value) || null : null,
      sourceType: type === 'WHOLESALE' ? 'IMPORTER' : (type === 'RETAIL_PURCHASE' ? 'WAREHOUSE' : (type === 'RETAIL_SALE' ? 'RETAIL' : null)),
      sourceId: document.getElementById('srcId') ? parseInt(document.getElementById('srcId').value) || null : null,
      destinationType: type === 'IMPORT' ? 'IMPORTER' : (type === 'WHOLESALE' ? 'WAREHOUSE' : (type === 'RETAIL_PURCHASE' ? 'RETAIL' : null)),
      destinationId: document.getElementById('destId') ? parseInt(document.getElementById('destId').value) || null : null,
      customerName: document.getElementById('custNameInput') ? document.getElementById('custNameInput').value : null,
    };

    try {
      UI.setLoading('saveInvBtn', true);
      await API.post('/invoices', payload);
      UI.success('تم إنشاء الفاتورة — تم تحديث المخزون والخزينة تلقائياً ✅');
      UI.closeModal('invModal');
      await this.loadData();
    } catch(e) { UI.error(e.message); }
    finally { UI.setLoading('saveInvBtn', false); }
  },

  async delete(id) {
    if (!await UI.confirm('حذف الفاتورة سيؤثر على المخزون والخزينة. متأكد؟')) return;
    try { await API.del('/invoices/' + id); UI.success('تم الحذف'); await this.loadData(); } catch(e) { UI.error(e.message); }
  },

  async updateStatus(id, status) {
    let msg = status === 'PAID' ? 'تسديد كامل' : (status === 'PARTIAL' ? 'سداد جزئي' : 'إلغاء');
    if (!await UI.confirm(`هل أنت متأكد من ${msg} الفاتورة؟`)) return;

    let body = { status };

    if (status === 'PARTIAL') {
      const inv = this.items.find(it => it.id === id);
      const paidAlready = inv.paidAmount || 0;
      const remaining = inv.totalAmount - paidAlready;
      const paidStr = prompt(`إجمالي الفاتورة: ${inv.totalAmount} ${inv.currency}\nالمبلغ المدفوع مسبقاً: ${paidAlready} ${inv.currency}\nالمتبقي: ${remaining} ${inv.currency}\nأدخل المبلغ المراد سداده حالياً:`, '0');
      if (paidStr === null) return;
      const paid = parseFloat(paidStr);
      if (isNaN(paid) || paid <= 0 || paid > remaining) {
        UI.error('مبلغ غير صحيح. يجب أن يكون أكبر من 0 وأقل من أو يساوي المتبقي');
        return;
      }
      body.paidAmount = paid;
    }

    try {
      await API.patch(`/invoices/${id}/status`, body);
      UI.success('تم تحديث حالة الفاتورة بنجاح' + (status === 'PARTIAL' ? ' وتم تسجيل الباقي كمديونية' : ''));
      await this.loadData();
    } catch(e) { UI.error(e.message); }
  },
  async printInvoice(id) {
    let inv;
    try {
      inv = await API.get('/invoices/' + id);
    } catch(e) {
      return UI.error('فشل تحميل بيانات الفاتورة');
    }
    
    const win = window.open('', '_blank', 'width=900,height=700,scrollbars=yes');
    if (!win) return UI.error('يرجى السماح بالنوافذ المنبثقة للطباعة');
    
    win.document.write(this._getPrintHtml(inv));
    win.document.close();
    
    // Automatically print after a short delay for images/styles to load
    setTimeout(() => {
      win.print();
    }, 500);
  },
  
  _getPrintHtml(inv) {
    const fmt = n => Number(n || 0).toLocaleString('ar-EG', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
    
    let fromName, fromSub, toName, toSub;
    
    // Use denormalized names if available, fallback to resolve logic
    fromName = inv.fromName || inv.supplierName || inv.supplierNameAr || this.typeMap[inv.fromType] || inv.fromType || '—';
    toName = inv.toName || inv.customerName || inv.customerNameAr || this.typeMap[inv.toType] || inv.toType || '—';

    if (inv.type === 'IMPORT') {
      fromSub = 'المورد (Supplier)';
      toSub = 'المستورد (Importer)';
    } else if (inv.type === 'RETAIL_SALE') {
      fromSub = 'المحل (Store)';
      toSub = 'العميل (Customer)';
    } else if (inv.type === 'WHOLESALE') {
        fromSub = 'المصدر (Warehouse)';
        toSub = 'الوجهة (Recipient)';
    } else {
      fromSub = 'المصدر';
      toSub = 'الوجهة';
    }

    const itemsHtml = (inv.items || []).map((it, i) => {
      const p = it.product || {};
      const pack = p.carton ? `${p.carton} (${p.itemsPerCarton} قطعة)` : '—';
      return `
        <tr>
          <td>${i + 1}</td>
          <td>
            <div style="font-weight:700;">${it.productName || p.name || '—'}</div>
            <div style="font-size:10px; color:var(--gray);">${pack}</div>
          </td>
          <td>${it.quantity}</td>
          <td>${fmt(it.unitPrice)} ${inv.currency}</td>
          <td>${fmt(it.discount)}</td>
          <td>${fmt(it.subtotal)} ${inv.currency}</td>
        </tr>
      `;
    }).join('') || '<tr><td colspan="6" style="text-align:center; color:#aaa; padding:16px;">لا توجد بنود</td></tr>';

    const sub = (inv.items || []).reduce((s, it) => s + (Number(it.subtotal) || 0), 0);
    const disc = Number(inv.totalDiscount) || 0;
    const stL = this.statusMap[inv.status]?.label || inv.status;
    const stC = this.statusMap[inv.status]?.cls || ''; // from statusMap above

    const payMap = { CASH: 'نقدي', CREDIT: 'آجل', CHEQUE: 'شيك', TRANSFER: 'تحويل بنكي' };

    return `
<!DOCTYPE html>
<html lang="ar" dir="rtl">
<head>
  <meta charset="UTF-8">
  <title>فاتورة ${inv.invoiceNumber}</title>
  <style>
    @import url('https://fonts.googleapis.com/css2?family=Cairo:wght@400;600;700;800;900&display=swap');
    :root { --gold: #c8a84b; --gold-light: #e8c97a; --dark: #1a1a1a; --gray: #666; --light: #f8f8f8; --border: #ddd; }
    * { margin:0; padding:0; box-sizing:border-box; }
    body { font-family:'Cairo',sans-serif; background:#fff; color:var(--dark); direction:rtl; padding: 20px; }
    
    .invoice-page { max-width:210mm; margin:0 auto; background:#fff; }
    /* Header */
    .invoice-header { background:linear-gradient(135deg, #1a1a1a, #2d2d2d); padding:24px; display:flex; justify-content:space-between; align-items:center; border-bottom:4px solid var(--gold); }
    .company-info { display:flex; align-items:center; gap:14px; }
    .company-text .name { font-size:22px; font-weight:900; color:var(--gold-light); line-height:1.2; }
    .company-text .sub { font-size:13px; color:#aaa; font-weight:600; }
    .invoice-title-box { text-align:left; color:#fff; }
    .invoice-title-box .label { font-size:11px; color:var(--gold); font-weight:700; letter-spacing:2px; text-transform:uppercase; }
    .invoice-title-box .number { font-size:20px; font-weight:900; color:#fff; }
    .invoice-title-box .date { font-size:12px; color:#aaa; margin-top:4px; }
    
    /* Meta */
    .meta-bar { background:var(--light); border-bottom:2px solid var(--border); padding:14px 24px; display:flex; gap:30px; flex-wrap:wrap; }
    .meta-item { display:flex; flex-direction:column; }
    .meta-item .key { font-size:10px; color:var(--gray); font-weight:700; text-transform:uppercase; }
    .meta-item .val { font-size:14px; font-weight:700; color:var(--dark); }
    .badge-type { background:var(--gold); color:#fff; padding:2px 10px; border-radius:12px; font-size:12px; font-weight:700; }
    
    /* Parties */
    .parties { display:grid; grid-template-columns:1fr 1fr; border-bottom:2px solid var(--border); }
    .party { padding:16px 24px; }
    .party:first-child { border-left:1px solid var(--border); }
    .party-label { font-size:10px; font-weight:800; color:var(--gold); margin-bottom:6px; display:flex; align-items:center; gap:6px; }
    .party-label::before { content:''; display:inline-block; width:3px; height:14px; background:var(--gold); border-radius:2px; }
    .party-name { font-size:16px; font-weight:800; }
    .party-sub { font-size:12px; color:var(--gray); }
    
    /* Items */
    .items-section { padding:20px 24px; }
    .section-title { font-size:12px; font-weight:800; color:var(--gold); margin-bottom:12px; display:flex; align-items:center; gap:8px; }
    .section-title::after { content:''; flex:1; height:1px; background:linear-gradient(90deg, var(--gold), transparent); }
    .items-table { width:100%; border-collapse:collapse; }
    .items-table thead tr { background:linear-gradient(90deg, #1a1a1a, #333); color:#fff; }
    .items-table th, .items-table td { padding:10px 12px; text-align:right; font-size:12px; }
    .items-table th:last-child, .items-table td:last-child { text-align:left; font-weight:700; }
    .items-table tbody tr:nth-child(even) { background:var(--light); }
    .items-table tbody td { border-bottom:1px solid var(--border); }
    
    /* Totals */
    .totals-section { padding:0 24px 20px; display:flex; justify-content:flex-start; /* rtl moves this left */ gap:40px; }
    .totals-box { margin-right:auto; min-width:240px; }
    .total-row { display:flex; justify-content:space-between; padding:6px 0; border-bottom:1px dashed var(--border); font-size:13px; }
    .total-row .lbl { color:var(--gray); font-weight:600; }
    .total-row .amt { font-weight:700; }
    .total-grand { display:flex; justify-content:space-between; padding:10px 12px; background:linear-gradient(135deg, #1a1a1a, #333); border-radius:8px; margin-top:8px; }
    .total-grand .lbl { color:var(--gold); font-weight:800; font-size:14px; }
    .total-grand .amt { color:#fff; font-weight:900; font-size:18px; }
    
    /* Footer */
    .invoice-footer { background:linear-gradient(135deg, #1a1a1a, #2d2d2d); padding:16px 24px; display:flex; justify-content:space-between; align-items:center; border-top:3px solid var(--gold); margin-top:40px; }
    .footer-brand { font-size:13px; color:var(--gold); font-weight:800; }
    .footer-brand span { color:#aaa; font-weight:400; }
    .footer-thanks { font-size:12px; color:#aaa; font-weight:600; text-align:center; }
    
    /* Print Styles */
    @media print {
      body { padding: 0; }
      @page { size: A4; margin: 0; }
    }
  </style>
</head>
<body>
  <div class="invoice-page">
    <div class="invoice-header">
      <div class="company-info">
        <img src="images/logo.png" style="width:60px; height:60px; object-fit:contain;" onerror="this.onerror=null; this.src='https://ui-avatars.com/api/?name=Remarc+Group&background=c8a84b&color=fff'">
        <div class="company-text">
          <div class="name">ريماك جروب</div>
          <div class="sub">للاستيراد والتصدير</div>
        </div>
      </div>
      <div class="invoice-title-box">
        <div class="label">INVOICE</div>
        <div class="number">${inv.invoiceNumber || '—'}</div>
        <div class="date">${inv.invoiceDate || '—'}</div>
      </div>
    </div>
    
    <div class="meta-bar">
      <div class="meta-item"><span class="key">النوع (Type)</span><span class="val"><span class="badge-type">${this.typeMap[inv.type] || inv.type}</span></span></div>
      <div class="meta-item"><span class="key">الدفع (Payment)</span><span class="val">${payMap[inv.paymentMethod] || inv.paymentMethod || '—'}</span></div>
      <div class="meta-item"><span class="key">العملة (Currency)</span><span class="val">${inv.currency || 'EGP'}</span></div>
      <div class="meta-item"><span class="key">الحالة (Status)</span><span class="val">${stL}</span></div>
    </div>
    
    <div class="parties">
      <div class="party">
        <div class="party-label">من</div>
        <div class="party-name">${fromName}</div>
        <div class="party-sub">${fromSub}</div>
      </div>
      <div class="party">
        <div class="party-label">إلى</div>
        <div class="party-name">${toName}</div>
        <div class="party-sub">${toSub}</div>
      </div>
    </div>
    
    <div class="items-section">
      <div class="section-title">البنود</div>
      <table class="items-table">
        <thead>
          <tr><th>#</th><th>الصنف</th><th>الكمية</th><th>السعر</th><th>الخصم</th><th>الإجمالي</th></tr>
        </thead>
        <tbody>
          ${itemsHtml}
        </tbody>
      </table>
    </div>
    
    <div class="totals-section">
      <div class="totals-box">
        <div class="total-row"><span class="lbl">المجموع الفرعي (Subtotal)</span><span class="amt">${fmt(sub)} ${inv.currency}</span></div>
        <div class="total-row"><span class="lbl">الخصم الإجمالي (Discount)</span><span class="amt" style="color:#ef4444">- ${fmt(disc)} ${inv.currency}</span></div>
        <div class="total-grand">
          <span class="lbl">الإجمالي النهائي (Grand Total)</span>
          <span class="amt">${fmt(inv.totalAmount)} <span style="font-size:13px;opacity:0.8">${inv.currency}</span></span>
        </div>
        ${inv.status === 'PARTIAL' || inv.status === 'PENDING' ? `
        <div style="margin-top:10px; border-top:1px solid #ddd; padding-top:10px;">
          <div class="total-row"><span class="lbl">المبلغ المدفوع (Paid)</span><span class="amt" style="color:#10b981">${fmt(inv.paidAmount)} ${inv.currency}</span></div>
          <div class="total-row"><span class="lbl">المبلغ المتبقي (Remaining)</span><span class="amt" style="color:#ef4444; font-size:16px;">${fmt(inv.totalAmount - (inv.paidAmount || 0))} ${inv.currency}</span></div>
        </div>
        ` : ''}
      </div>
    </div>
    ${inv.notes ? '<div style="padding:0 24px 20px;"><div class="section-title">ملاحظات</div><div style="background:var(--light); border-right:3px solid var(--gold); padding:10px 14px; font-size:12px; line-height:1.6;">' + inv.notes + '</div></div>' : ''}

    <div class="invoice-footer">
      <div class="footer-brand">ريماك جروب<br><span>لأدوات المنزلية</span></div>
      <div class="footer-thanks">شكراً لتعاملكم معنا 🌟<br><span style="font-size:10px; color:#666">${inv.invoiceNumber || ''}</span></div>
      <div style="width:40px; height:40px; background:#fff; border-radius:4px; display:flex; align-items:center; justify-content:center; font-size:24px;">📄</div>
    </div>
  </div>
</body>
</html>`;
  }
};
