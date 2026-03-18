/** debts.js — Debt management (receivables & payables) */
window.DebtsView = {
  items: [],
  dirMap: { RECEIVABLE:{label:'لينا',cls:'success'}, PAYABLE:{label:'علينا',cls:'danger'} },
  statusMap: { PENDING:{label:'معلق',cls:'warning'}, PAID:{label:'مسدد',cls:'success'}, PARTIAL:{label:'جزئي',cls:'info'}, OVERDUE:{label:'متأخر',cls:'danger'} },

  async render() {
    return `
    <div class="page-header">
      <div><div class="page-title"><i class="fa-solid fa-hand-holding-dollar text-primary ml-2"></i>المديونيات</div></div>
      <button class="btn btn-primary" onclick="DebtsView.openAdd()"><i class="fa-solid fa-plus"></i> مديونية جديدة</button>
    </div>

    <!-- Summary Cards -->
    <div class="stats-grid mb-4" id="debtStats">
      <div class="stat-card green"><div class="stat-label">لينا (Receivable)</div><div class="stat-value" id="totalReceivable">—</div></div>
      <div class="stat-card red"><div class="stat-label">علينا (Payable)</div><div class="stat-value" id="totalPayable">—</div></div>
      <div class="stat-card blue"><div class="stat-label">صافي</div><div class="stat-value" id="netBalance">—</div></div>
    </div>

    <div class="card">
      <div class="card-header" style="flex-wrap:wrap; gap:10px;">
        <div class="flex gap-3 items-center">
          <select id="debtDirFilter" class="form-control" style="max-width:150px;" onchange="DebtsView.filter()">
            <option value="">الكل</option>
            <option value="RECEIVABLE">لينا</option>
            <option value="PAYABLE">علينا</option>
          </select>
          <select id="debtStatusFilter" class="form-control" style="max-width:150px;" onchange="DebtsView.filter()">
            <option value="">كل الحالات</option>
            <option value="PENDING">معلق</option>
            <option value="PARTIAL">جزئي</option>
            <option value="PAID">مسدد</option>
            <option value="OVERDUE">متأخر</option>
          </select>
        </div>
      </div>
      <div class="table-wrap">
        <table>
          <thead><tr><th>الاتجاه</th><th>مرتبط بـ</th><th>المبلغ الأصلي</th><th>المتبقي</th><th>تاريخ الاستحقاق</th><th>الحالة</th><th>إجراءات</th></tr></thead>
          <tbody id="debtBody"></tbody>
        </table>
      </div>
      <div id="debtPagination"></div>
    </div>

    <div class="modal-overlay" id="debtModal">
      <div class="modal">
        <div class="modal-header">
          <h3 class="modal-title" id="debtModalTitle">مديونية جديدة</h3>
          <button class="modal-close" onclick="UI.closeModal('debtModal')"><i class="fa-solid fa-xmark"></i></button>
        </div>
        <div class="modal-body">
          <input type="hidden" id="debtId">
          <div class="form-row">
            <div class="form-group"><label class="form-label">مرتبط بـ</label>
              <select id="debtLinkType" class="form-control" onchange="DebtsView.onLinkTypeChange()">
                <option value="">لا يوجد (مديونية عامة)</option>
                <option value="SUPPLIER">مورد</option>
                <option value="CUSTOMER">عميل</option>
              </select>
            </div>
            <div class="form-group" id="debtLinkEntityGroup" style="display:none;"><label class="form-label" id="debtLinkEntityLabel">الكيان</label>
              <select id="debtLinkId" class="form-control"></select>
            </div>
          </div>
          <div class="form-row">
            <div class="form-group"><label class="form-label">الاتجاه *</label>
              <select id="debtDir" class="form-control">
                <option value="RECEIVABLE">لينا (مديون لنا)</option>
                <option value="PAYABLE">علينا (نحن المدينون)</option>
              </select>
            </div>
            <div class="form-group"><label class="form-label">تاريخ الاستحقاق</label>
              <input id="debtDue" class="form-control" type="date">
            </div>
          </div>
          <div class="form-row">
            <div class="form-group"><label class="form-label">المبلغ *</label>
              <input id="debtAmount" class="form-control" type="number" step="0.01" placeholder="0.00">
            </div>
            <div class="form-group"><label class="form-label">العملة</label>
              <select id="debtCurrency" class="form-control">
                <option value="EGP">EGP</option><option value="USD">USD</option><option value="RMB">RMB</option>
              </select>
            </div>
          </div>
          <div class="form-group"><label class="form-label">ملاحظات</label>
            <textarea id="debtNotes" class="form-control" rows="2"></textarea>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-outline" onclick="UI.closeModal('debtModal')">إلغاء</button>
          <button class="btn btn-primary" id="saveDebtBtn" onclick="DebtsView.save()"><i class="fa-solid fa-check"></i> حفظ</button>
        </div>
      </div>
    </div>`;
  },

  async init() { await this.load(); },

  async load(page = 0) {
    const tbody = document.getElementById('debtBody');
    try {
      const res = await API.get(`/debts?page=${page}&size=20`);
      this.pageData = res;
      this.items = res.content || [];
      this._updateStats();
      this.filter();
      UI.renderPagination(this.pageData, 'debtPagination', (p) => this.load(p));
    } catch(e) { tbody.innerHTML = '<tr><td colspan="7" class="text-center text-danger">فشل التحميل</td></tr>'; }
  },

  _updateStats() {
    const totalR = this.items.filter(d => d.direction === 'RECEIVABLE').reduce((sum, d) => sum + parseFloat(d.remainingAmount || 0), 0);
    const totalP = this.items.filter(d => d.direction === 'PAYABLE').reduce((sum, d) => sum + parseFloat(d.remainingAmount || 0), 0);
    const el = (id) => document.getElementById(id);
    if(el('totalReceivable')) el('totalReceivable').textContent = UI.money(totalR) + ' ج.م';
    if(el('totalPayable'))   el('totalPayable').textContent   = UI.money(totalP) + ' ج.م';
    if(el('netBalance'))     el('netBalance').textContent     = UI.money(totalR - totalP) + ' ج.م';
  },

  filter() {
    const dir = document.getElementById('debtDirFilter')?.value || '';
    const stat = document.getElementById('debtStatusFilter')?.value || '';
    const rows = this.items.filter(d => (!dir || d.direction === dir) && (!stat || d.status === stat));
    const tbody = document.getElementById('debtBody');
    if (!rows.length) { tbody.innerHTML = '<tr><td colspan="7"><div class="empty-state"><i class="fa-solid fa-hand-holding-dollar"></i><p>لا توجد مديونيات</p></div></td></tr>'; return; }
    tbody.innerHTML = rows.map(d => `
      <tr>
        <td>${UI.badge(d.direction, this.dirMap)}</td>
        <td>
          ${d.supplierId ? `<span>مورد: ${d.supplierName || '...'}</span>` : 
            d.customerId ? `<span>عميل: ${d.customerName || '...'}</span>` : 
            '<span class="text-muted">عام</span>'}
        </td>
        <td class="font-bold">${UI.money(d.originalAmount)} ${d.currency}</td>
        <td class="font-bold ${d.remainingAmount > 0 ? 'text-danger' : 'text-success'}">${UI.money(d.remainingAmount)} ${d.currency}</td>
        <td class="text-muted">${d.dueDate || '-'}</td>
        <td>${UI.badge(d.status, this.statusMap)}</td>
        <td>
          ${d.status !== 'PAID' ? `<button class="btn btn-outline btn-sm" onclick="DebtsView.markPaid(${d.id})">سدد</button>` : ''}
          <button class="btn-icon danger" onclick="DebtsView.delete(${d.id})"><i class="fa-solid fa-trash"></i></button>
        </td>
      </tr>`).join('');
  },

  async onLinkTypeChange() {
    const type = document.getElementById('debtLinkType').value;
    const group = document.getElementById('debtLinkEntityGroup');
    const label = document.getElementById('debtLinkEntityLabel');
    const sel   = document.getElementById('debtLinkId');

    if (!type) { group.style.display = 'none'; return; }
    
    group.style.display = 'block';
    label.textContent = type === 'SUPPLIER' ? 'اختر المورد' : 'اختر العميل';
    
    try {
      const items = await API.get(type === 'SUPPLIER' ? '/suppliers' : '/customers');
      sel.innerHTML = items.map(x => `<option value="${x.id}">${x.name}</option>`).join('');
    } catch(e) { UI.error('فشل تحميل القائمة'); }
  },

  openAdd(preType, preId) {
    document.getElementById('debtId').value = '';
    document.getElementById('debtAmount').value = '';
    document.getElementById('debtNotes').value = '';
    document.getElementById('debtDue').valueAsDate = new Date();
    
    const linkType = document.getElementById('debtLinkType');
    linkType.value = preType || '';
    this.onLinkTypeChange().then(() => {
        if (preId) document.getElementById('debtLinkId').value = preId;
    });

    document.getElementById('debtModalTitle').textContent = 'مديونية جديدة';
    UI.openModal('debtModal');
  },

  async save() {
    const linkType = document.getElementById('debtLinkType').value;
    const linkId   = document.getElementById('debtLinkId').value;

    const body = {
      direction: document.getElementById('debtDir').value,
      amount: parseFloat(document.getElementById('debtAmount').value),
      currency: document.getElementById('debtCurrency').value,
      dueDate: document.getElementById('debtDue').value,
      notes: document.getElementById('debtNotes').value,
      supplierId: linkType === 'SUPPLIER' ? parseInt(linkId) : null,
      customerId: linkType === 'CUSTOMER' ? parseInt(linkId) : null
    };
    if (!body.amount) { UI.warning('المبلغ مطلوب'); return; }
    try {
      UI.setLoading('saveDebtBtn', true);
      await API.post('/debts', body);
      UI.success('تم تسجيل المديونية'); UI.closeModal('debtModal'); await this.load();
    } catch(e) { UI.error(e.message); }
    finally { UI.setLoading('saveDebtBtn', false); }
  },

  async markPaid(id) {
    const debt = this.items.find(d => d.id === id);
    const remaining = debt.remainingAmount || 0;
    const amountStr = prompt(`المبلغ المتبقي: ${UI.money(remaining)} ${debt.currency}\nأدخل المبلغ المراد سداده حالياً:`, remaining);
    if (amountStr === null) return;
    const amount = parseFloat(amountStr);
    if (isNaN(amount) || amount <= 0 || amount > remaining) {
      UI.error('مبلغ غير صحيح. يجب أن يكون بين 0 و ' + remaining);
      return;
    }

    try {
      await API.post(`/debts/${id}/pay`, {
        amount: amount,
        currency: debt.currency,
        paymentMethod: 'CASH',
        paymentDate: new Date().toISOString().split('T')[0],
        notes: 'سداد من شاشة المديونيات'
      });
      UI.success('تم تسجيل السداد بنجاح');
      await this.load();
    } catch(e) { UI.error(e.message); }
  },

  async delete(id) {
    if (!await UI.confirm('حذف هذه المديونية؟')) return;
    try { await API.del('/debts/' + id); UI.success('تم الحذف'); await this.load(); } catch(e) { UI.error(e.message); }
  }
};
