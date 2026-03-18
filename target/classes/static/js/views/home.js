/** home.js — Dashboard overview */
window.HomeView = {
  async render() {
    return `
    <div class="stats-grid" id="statsGrid">
      ${['','','',''].map(() => `
        <div class="stat-card">
          <div class="spinner spinner-dark" style="margin:20px auto;"></div>
        </div>`).join('')}
    </div>

    <div style="display:grid; grid-template-columns: repeat(auto-fit, minmax(300px, 1fr)); gap:20px;">
      <div class="card">
        <div class="card-header"><h3 class="card-title"><i class="fa-solid fa-coins"></i> أسعار الصرف</h3></div>
        <div class="card-body" id="ratesCard"><div class="empty-state"><div class="spinner spinner-dark"></div></div></div>
      </div>
      <div class="card">
        <div class="card-header"><h3 class="card-title"><i class="fa-solid fa-building-columns"></i> الخزينة الأم</h3></div>
        <div class="card-body" id="treasuryCard"><div class="empty-state"><div class="spinner spinner-dark"></div></div></div>
      </div>
    </div>

    <div class="card mt-4">
      <div class="card-header">
        <h3 class="card-title"><i class="fa-solid fa-file-invoice-dollar"></i> آخر الفواتير</h3>
        <a href="#/invoices" class="btn btn-outline btn-sm">عرض الكل</a>
      </div>
      <div class="table-wrap">
        <table>
          <thead><tr><th>رقم الفاتورة</th><th>النوع</th><th>التاريخ</th><th>الإجمالي</th><th>الحالة</th></tr></thead>
          <tbody id="recentInvoices"><tr><td colspan="5" class="text-center text-muted py-3">جاري التحميل...</td></tr></tbody>
        </table>
      </div>
    </div>`;
  },

  async init() {
    await Promise.all([
      this.loadStats(),
      this.loadRates(),
      this.loadTreasury(),
      this.loadRecentInvoices()
    ]);
    this.initWebSocket();
  },

  async loadStats() {
    try {
      const [invoicesRes, productsRes, suppliersRes] = await Promise.all([
        API.get('/invoices').catch(() => []),
        API.get('/products').catch(() => []),
        API.get('/suppliers').catch(() => [])
      ]);
      const invoices = invoicesRes || [];
      const products = productsRes || [];
      const suppliers = suppliersRes || [];
      const paid = invoices.filter(i => i.status === 'PAID' || i.paymentStatus === 'PAID').length;
      document.getElementById('statsGrid').innerHTML = `
        <div class="stat-card blue">
          <div class="stat-icon"><i class="fa-solid fa-file-invoice-dollar"></i></div>
          <div class="stat-label">إجمالي الفواتير</div>
          <div class="stat-value">${invoices.length}</div>
          <div class="stat-sub">${paid} مسددة</div>
        </div>
        <div class="stat-card green">
          <div class="stat-icon"><i class="fa-solid fa-box-open"></i></div>
          <div class="stat-label">الأصناف</div>
          <div class="stat-value">${products.length}</div>
          <div class="stat-sub">صنف في الكتالوج</div>
        </div>
        <div class="stat-card amber">
          <div class="stat-icon"><i class="fa-solid fa-truck-ramp-box"></i></div>
          <div class="stat-label">الموردون</div>
          <div class="stat-value">${suppliers.length}</div>
          <div class="stat-sub">مورد نشط</div>
        </div>
        <div class="stat-card red">
          <div class="stat-icon"><i class="fa-solid fa-file-circle-exclamation"></i></div>
          <div class="stat-label">فواتير معلقة</div>
          <div class="stat-value">${invoices.filter(i => (i.status || i.paymentStatus) === 'PENDING').length}</div>
          <div class="stat-sub">تحتاج متابعة</div>
        </div>`;
    } catch(e) { console.error(e); }
  },

  initWebSocket() {
    if (this.stompClient && this.stompClient.connected) return;
    
    console.log('🔌 Attempting WebSocket connection...');
    // Derived from API_BASE to ensure it points to the backend port (e.g., 8080)
    const wsUrl = (typeof API_BASE !== 'undefined') ? API_BASE.replace('/api/v1', '/ws').replace('/api', '/ws') : '/ws';
    const socket = new SockJS(wsUrl);
    this.stompClient = Stomp.over(socket);
    // this.stompClient.debug = null; // Re-enable for debugging
    
    this.stompClient.connect({}, (frame) => {
      console.log('✅ WebSocket Connected: ' + frame);
      this.updateWsStatus(true);
      this.stompClient.subscribe('/topic/rates', (message) => {
        console.log('📥 Received rates update:', message.body);
        const rates = JSON.parse(message.body);
        this.renderRates(rates);
      });
    }, (error) => {
      console.error('❌ WebSocket connection failed:', error);
      this.updateWsStatus(false);
      setTimeout(() => this.initWebSocket(), 5000);
    });
  },

  updateWsStatus(connected) {
    const dot = document.getElementById('wsStatusDot');
    if (dot) {
      dot.style.background = connected ? '#22c55e' : '#ef4444';
      dot.title = connected ? 'Live' : 'Disconnected';
    }
  },

  async loadRates() {
    try {
      const r = await API.get('/exchange-rates/current');
      this.renderRates(r);
    } catch(e) {
      document.getElementById('ratesCard').innerHTML = 
        '<p class="text-muted text-sm">لم يتم تسجيل أسعار الصرف بعد. <a href="#/import-accounting" class="text-primary">سجل الآن</a></p>';
    }
  },

  renderRates(r) {
    const el = document.getElementById('ratesCard');
    if (!el) return;
    const isConnected = this.stompClient && this.stompClient.connected;
    el.innerHTML = `
      <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:10px;">
        <span class="text-xs text-muted">تحديث تلقائي</span>
        <div id="wsStatusDot" style="width:8px; height:8px; border-radius:50%; background:${isConnected ? '#22c55e' : '#ef4444'}; transition:background .3s;"></div>
      </div>
      <div style="display:flex; gap:12px; flex-wrap:wrap;">
        <div style="flex:1; min-width:140px; text-align:center; padding:14px; background:var(--primary-10); border-radius:var(--radius-sm);">
          <div class="text-sm text-muted">دولار → جنيه</div>
          <div class="text-2xl font-black text-primary mt-1">${parseFloat(r.usdToEgp || 0).toFixed(2)}</div>
          <div class="text-sm text-muted">${r.usdRateDate || '-'}</div>
        </div>
        <div style="flex:1; min-width:140px; text-align:center; padding:14px; background:rgba(239,68,68,.08); border-radius:var(--radius-sm);">
          <div class="text-sm text-muted">ريمبي → جنيه</div>
          <div class="text-2xl font-black" style="color:var(--danger); margin-top:4px;">${parseFloat(r.rmbToEgp || 0).toFixed(4)}</div>
          <div class="text-sm text-muted">${r.rmbRateDate || '-'}</div>
        </div>
      </div>
      <div class="mt-3 text-center">
        <a href="#/import-accounting" class="btn btn-outline btn-sm">تحديث الأسعار</a>
      </div>`;
  },

  async loadTreasury() {
    const el = document.getElementById('treasuryCard');
    try {
      const masters = await API.get('/treasury/master');
      if (!masters.length) { el.innerHTML = '<p class="text-muted text-sm">لا توجد بيانات خزينة بعد.</p>'; return; }
      el.innerHTML = masters.map(m => `
        <div style="display:flex; justify-content:space-between; align-items:center; padding:10px 0; border-bottom:1px solid var(--border);">
          <span class="text-muted font-bold">${m.currency}</span>
          <span class="text-2xl font-black text-primary">${UI.money(m.totalBalance)}</span>
        </div>`).join('');
    } catch(e) {
      el.innerHTML = '<p class="text-muted text-sm">خطأ في تحميل الخزينة.</p>';
    }
  },

  async loadRecentInvoices() {
    const tbody = document.getElementById('recentInvoices');
    const typeMap = { IMPORT:'استيراد', WHOLESALE:'جملة', RETAIL_PURCHASE:'نقل للمحل', RETAIL_SALE:'بيع قطاعي' };
    const statusMap = { PAID:{label:'مسدد',cls:'success'}, PENDING:{label:'معلق',cls:'warning'}, PARTIAL:{label:'جزئي',cls:'info'}, CANCELLED:{label:'ملغي',cls:'danger'} };
    try {
      const inv = await API.get('/invoices');
      const recent = inv.slice(-8).reverse();
      if (!recent.length) { tbody.innerHTML = '<tr><td colspan="5" class="text-center text-muted py-3">لا توجد فواتير</td></tr>'; return; }
      tbody.innerHTML = recent.map(i => `
        <tr>
          <td class="font-bold">${i.invoiceNumber || '-'}</td>
          <td><span class="badge badge-info">${typeMap[i.type] || i.type}</span></td>
          <td>${i.invoiceDate || '-'}</td>
          <td class="font-bold">${UI.money(i.totalAmount)} ${i.currency || ''}</td>
          <td>${UI.badge(i.status || i.paymentStatus, statusMap)}</td>
        </tr>`).join('');
    } catch(e) {
      tbody.innerHTML = '<tr><td colspan="5" class="text-center text-danger py-3">خطأ في التحميل</td></tr>';
    }
  }
};
