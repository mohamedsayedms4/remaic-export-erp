/** warehouse-dashboard.js — Specialized Warehouse Overview */
window.WarehouseDashboardView = {
  warehouses: [],
  selectedId: null,

  async render() {
    return `
    <div class="page-header" style="flex-direction: column; align-items: flex-start; gap: 15px;">
      <div style="display:flex; justify-content:space-between; width:100%; align-items:center;">
        <div class="page-title"><i class="fa-solid fa-warehouse text-primary ml-2"></i>لوحة تحكم المخزن</div>
        <div class="flex gap-2">
           <select id="dashWarehouseSelect" class="form-control" style="min-width:200px;" onchange="WarehouseDashboardView.onWarehouseChange()">
             <option value="">-- اختر المخزن --</option>
           </select>
        </div>
      </div>
    </div>

    <div id="warehouseContent" style="display:none;">
        <div class="stats-grid" id="wStatsGrid">
            <div class="stat-card blue">
                <div class="stat-icon"><i class="fa-solid fa-boxes-stacked"></i></div>
                <div class="stat-label">إجمالي الأصناف</div>
                <div class="stat-value" id="statsItemCount">0</div>
            </div>
            <div class="stat-card green">
                <div class="stat-icon"><i class="fa-solid fa-money-bill-trend-up"></i></div>
                <div class="stat-label">قيمة المخزون الإجمالية</div>
                <div class="stat-value" id="statsTotalValue">0</div>
            </div>
            <div class="stat-card red">
                <div class="stat-icon"><i class="fa-solid fa-triangle-exclamation"></i></div>
                <div class="stat-label">أصناف أوشكت على النفاد</div>
                <div class="stat-value" id="statsLowStock">0</div>
            </div>
            <div class="stat-card amber">
                <div class="stat-icon"><i class="fa-solid fa-file-invoice"></i></div>
                <div class="stat-label">فواتير معلقة</div>
                <div class="stat-value" id="statsPendingInvoices">0</div>
            </div>
        </div>

        <div style="display:grid; grid-template-columns: 2fr 1fr; gap:20px; margin-top:20px;">
            <div class="card">
                <div class="card-header">
                    <h3 class="card-title"><i class="fa-solid fa-list-check"></i> حركة المخزون الأخيرة</h3>
                    <a href="#/invoices" class="btn btn-outline btn-sm">كل الفواتير</a>
                </div>
                <div class="table-wrap">
                    <table>
                        <thead>
                            <tr>
                                <th>رقم الفاتورة</th>
                                <th>التاريخ</th>
                                <th>النوع</th>
                                <th>الإجمالي</th>
                                <th>الحالة</th>
                            </tr>
                        </thead>
                        <tbody id="wRecentInvoices">
                            <tr><td colspan="5" class="text-center text-muted py-4">جاري التحميل...</td></tr>
                        </tbody>
                    </table>
                </div>
            </div>

            <div class="card">
                <div class="card-header"><h3 class="card-title"><i class="fa-solid fa-vault"></i> أرصدة الخزينة</h3></div>
                <div class="card-body" id="wTreasuryCard">
                    <div class="empty-state"><div class="spinner spinner-dark"></div></div>
                </div>
            </div>
        </div>

        <div class="card mt-4">
            <div class="card-header">
                <h3 class="card-title"><i class="fa-solid fa-warehouse"></i> حالة المخزون الحالية</h3>
                <a href="#/inventory" class="btn btn-outline btn-sm">إدارة المخزون</a>
            </div>
            <div class="table-wrap">
                <table>
                    <thead>
                        <tr>
                            <th>الصنف</th>
                            <th>الكمية قطع</th>
                            <th>التعبئة</th>
                            <th>الحالة</th>
                        </tr>
                    </thead>
                    <tbody id="wInventoryBody">
                        <tr><td colspan="4" class="text-center text-muted py-4">جاري التحميل...</td></tr>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <div id="noWarehouseSelected" class="empty-state" style="margin-top:50px;">
        <i class="fa-solid fa-warehouse-circle-check" style="font-size:4rem; color:var(--primary-20);"></i>
        <h3 class="mt-4">مرحباً بك في لوحة تحكم المخزن</h3>
        <p class="text-muted">من فضلك اختر المخزن من القائمة أعلاه لعرض البيانات والإحصائيات.</p>
    </div>
    `;
  },

  async init() {
    try {
      this.warehouses = await API.get('/warehouses');
      const select = document.getElementById('dashWarehouseSelect');
      if (select) {
        select.innerHTML = '<option value="">-- اختر المخزن --</option>' + 
          this.warehouses.map(w => `<option value="${w.id}">${w.name}</option>`).join('');
      }
    } catch(e) {
      UI.error('فشل تحميل قائمة المخازن');
    }
  },

  async onWarehouseChange() {
    const id = document.getElementById('dashWarehouseSelect').value;
    if (!id) {
      document.getElementById('warehouseContent').style.display = 'none';
      document.getElementById('noWarehouseSelected').style.display = 'flex';
      return;
    }
    this.selectedId = id;
    document.getElementById('warehouseContent').style.display = 'block';
    document.getElementById('noWarehouseSelected').style.display = 'none';
    
    UI.showPageLoader();
    await Promise.all([
      this.loadDashboardData()
    ]);
  },

  async loadDashboardData() {
    const warehouseId = this.selectedId;
    try {
      // 1. Load Inventory
      const inventory = await API.get(`/inventory/owner?ownerType=WAREHOUSE&ownerId=${warehouseId}`);
      this.renderInventory(inventory);
      
      // Compute stats
      const itemCount = inventory.length;
      let totalValue = 0;
      let lowStockCount = 0;
      
      inventory.forEach(item => {
        if (item.quantity <= (item.minQuantity || 0)) lowStockCount++;
        // Use selling price for estimation if cost is not available in inventory object
        if (item.sellingPrice) {
            totalValue += (item.sellingPrice * item.quantity);
        }
      });
      
      document.getElementById('statsItemCount').textContent = itemCount;
      document.getElementById('statsTotalValue').textContent = UI.money(totalValue) + ' EGP';
      document.getElementById('statsLowStock').textContent = lowStockCount;

      // 2. Load Invoices (Filter manually as backend might not have specific endpoint)
      const allInvoices = await API.get('/invoices');
      const wInvoices = allInvoices.filter(inv => 
        (inv.fromType === 'WAREHOUSE' && inv.fromId == warehouseId) || 
        (inv.toType === 'WAREHOUSE' && inv.toId == warehouseId)
      );
      this.renderInvoices(wInvoices);
      document.getElementById('statsPendingInvoices').textContent = wInvoices.filter(i => (i.status || i.paymentStatus) === 'PENDING').length;

      // 3. Load Treasury
      const tRes = await API.get('/treasury/master');
      // Filter masters that belong to this warehouse
      const wTreasury = tRes.filter(m => m.ownerType === 'WAREHOUSE' && m.ownerId == warehouseId);
      this.renderTreasury(wTreasury);

    } catch(e) {
      UI.error('خطأ في تحميل بيانات المخزن');
      console.error(e);
    }
  },

  renderInventory(items) {
    const tbody = document.getElementById('wInventoryBody');
    if (!items.length) {
      tbody.innerHTML = '<tr><td colspan="4" class="text-center py-4">لا يوجد مخزون حالياً</td></tr>';
      return;
    }
    const filtered = items.slice(0, 10); // Show top 10
    tbody.innerHTML = filtered.map(i => {
      const p = i.product || {};
      const low = i.quantity <= (i.minQuantity || 0);
      return `
        <tr>
          <td>
            <div class="font-bold">${p.name || '-'}</div>
            <div class="text-xs text-muted">${p.sku || ''}</div>
          </td>
          <td class="font-bold ${low ? 'text-danger' : ''}">${i.quantity}</td>
          <td class="text-xs text-muted">${p.itemsPerCarton || 0} قطعة/كرتونة</td>
          <td>${low ? '<span class="badge badge-danger">منخفض</span>' : '<span class="badge badge-success">مستقر</span>'}</td>
        </tr>
      `;
    }).join('');
  },

  renderInvoices(invoices) {
    const tbody = document.getElementById('wRecentInvoices');
    const recent = invoices.slice(-10).reverse();
    const typeMap = { IMPORT:'استيراد', WHOLESALE:'جملة', RETAIL_PURCHASE:'نقل للمحل', RETAIL_SALE:'بيع قطاعي' };
    const statusMap = { PAID:{label:'مسدد',cls:'success'}, PENDING:{label:'معلق',cls:'warning'}, PARTIAL:{label:'جزئي',cls:'info'}, CANCELLED:{label:'ملغي',cls:'danger'} };
    
    if (!recent.length) {
      tbody.innerHTML = '<tr><td colspan="5" class="text-center py-4">لا توجد حركات مؤخراً</td></tr>';
      return;
    }
    
    tbody.innerHTML = recent.map(i => `
      <tr>
        <td class="font-bold">${i.invoiceNumber || '-'}</td>
        <td class="text-xs">${i.invoiceDate || '-'}</td>
        <td><span class="badge badge-gray">${typeMap[i.type] || i.type}</span></td>
        <td class="font-bold">${UI.money(i.totalAmount)} ${i.currency || ''}</td>
        <td>${UI.badge(i.status || i.paymentStatus, statusMap)}</td>
      </tr>
    `).join('');
  },

  renderTreasury(masters) {
    const el = document.getElementById('wTreasuryCard');
    if (!masters.length) {
      el.innerHTML = '<div class="empty-state text-muted text-sm">لا تتوفر أرصدة نقدية لهذا المخزن</div>';
      return;
    }
    el.innerHTML = masters.map(m => `
      <div style="display:flex; justify-content:space-between; align-items:center; padding:12px 0; border-bottom:1px solid var(--border);">
        <span class="text-muted font-bold">${m.currency}</span>
        <div style="text-align:left;">
            <div class="text-xl font-black text-primary">${UI.money(m.totalBalance)}</div>
            <div class="text-xs text-muted">رصيد متاح</div>
        </div>
      </div>
    `).join('');
  }
};
