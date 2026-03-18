<!DOCTYPE html>
<html lang="ar" dir="rtl">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>لوحة تحكم المخزن - ريماك جروب</title>
    <link rel="stylesheet" href="css/variables.css">
    <link rel="stylesheet" href="css/base.css">
    <link rel="stylesheet" href="css/layout.css">
    <link rel="stylesheet" href="css/components.css">
    <link rel="stylesheet" href="css/utilities.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://fonts.googleapis.com/css2?family=Cairo:wght@300;400;600;700;900&display=swap" rel="stylesheet">
    <style>
        :root {
            --premium-gradient: linear-gradient(135deg, #0f172a 0%, #1e293b 100%);
            --accent-gold: #c8a84b;
        }

        body {
            background-color: #f8fafc;
            font-family: 'Cairo', sans-serif;
        }

        .dashboard-header {
            background: var(--premium-gradient);
            color: white;
            padding: 2rem;
            border-radius: 0 0 30px 30px;
            box-shadow: 0 10px 25px rgba(0,0,0,0.1);
            margin-bottom: 2rem;
            position: relative;
            overflow: hidden;
        }

        .dashboard-header::after {
            content: '';
            position: absolute;
            top: -50%;
            right: -10%;
            width: 300px;
            height: 300px;
            background: rgba(200, 168, 75, 0.05);
            border-radius: 50%;
            z-index: 0;
        }

        .header-content {
            position: relative;
            z-index: 1;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }

        .warehouse-selector-wrapper {
            background: rgba(255,255,255,0.1);
            backdrop-filter: blur(10px);
            padding: 10px 20px;
            border-radius: 15px;
            border: 1px solid rgba(255,255,255,0.1);
        }

        .warehouse-selector-wrapper select {
            background: transparent;
            border: none;
            color: white;
            font-weight: 700;
            outline: none;
            cursor: pointer;
            font-size: 1.1rem;
        }

        .warehouse-selector-wrapper select option {
            color: #0f172a;
        }

        .premium-stat-card {
            background: white;
            border-radius: 20px;
            padding: 1.5rem;
            box-shadow: 0 4px 15px rgba(0,0,0,0.02);
            border: 1px solid rgba(0,0,0,0.05);
            transition: transform 0.3s ease, box-shadow 0.3s ease;
            position: relative;
            overflow: hidden;
        }

        .premium-stat-card:hover {
            transform: translateY(-5px);
            box-shadow: 0 10px 25px rgba(0,0,0,0.05);
        }

        .premium-stat-card::before {
            content: '';
            position: absolute;
            top: 0;
            left: 0;
            width: 4px;
            height: 100%;
            background: var(--accent-gold);
            opacity: 0;
            transition: opacity 0.3s;
        }

        .premium-stat-card:hover::before {
            opacity: 1;
        }

        .stat-icon-box {
            width: 50px;
            height: 50px;
            border-radius: 12px;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 1.5rem;
            margin-bottom: 1rem;
        }

        .stat-label {
            color: var(--text-muted);
            font-size: 0.9rem;
            font-weight: 600;
        }

        .stat-value {
            font-size: 1.8rem;
            font-weight: 900;
            margin-top: 5px;
            color: var(--text);
        }

        .table-premium {
            background: white;
            border-radius: 20px;
            overflow: hidden;
            box-shadow: 0 4px 15px rgba(0,0,0,0.02);
        }

        .table-premium thead th {
            background: #f1f5f9;
            color: #475569;
            font-weight: 700;
            text-transform: uppercase;
            font-size: 0.8rem;
            letter-spacing: 0.5px;
            padding: 15px 20px;
        }

        .table-premium tbody td {
            padding: 15px 20px;
            border-bottom: 1px solid #f1f5f9;
        }

        .glass-card {
            background: white;
            border-radius: 20px;
            padding: 1.5rem;
            border: 1px solid rgba(0,0,0,0.05);
        }

        .btn-premium {
            background: var(--accent-gold);
            color: white;
            border: none;
            padding: 10px 25px;
            border-radius: 12px;
            font-weight: 700;
            cursor: pointer;
            transition: all 0.3s;
            display: inline-flex;
            align-items: center;
            gap: 10px;
        }

        .btn-premium:hover {
            background: #b69842;
            transform: scale(1.02);
        }

        .no-selection-state {
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            height: 400px;
            text-align: center;
        }

        .no-selection-state i {
            font-size: 5rem;
            color: var(--accent-gold);
            opacity: 0.2;
            margin-bottom: 2rem;
        }
        /* --- Premium UI Enhancements --- */
        body {
            background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
            background-attachment: fixed;
            font-family: 'Cairo', sans-serif;
        }

        .dashboard-header {
            background: linear-gradient(135deg, #0f172a 0%, #1e293b 50%, #0f172a 100%);
            box-shadow: 0 15px 35px rgba(15, 23, 42, 0.2);
            border-bottom: 2px solid rgba(200, 168, 75, 0.3);
            position: relative;
            overflow: hidden;
        }
        
        .dashboard-header::before {
            content: '';
            position: absolute;
            top: 0; left: 0; right: 0; bottom: 0;
            background: radial-gradient(circle at top right, rgba(200, 168, 75, 0.15) 0%, transparent 60%);
            pointer-events: none;
        }

        .card, .stat-card {
            background: rgba(255, 255, 255, 0.85) !important;
            backdrop-filter: blur(20px);
            -webkit-backdrop-filter: blur(20px);
            border: 1px solid rgba(255, 255, 255, 0.5) !important;
            border-radius: 24px !important;
            box-shadow: 0 15px 35px rgba(0, 0, 0, 0.05), 0 5px 15px rgba(0,0,0,0.03) !important;
            transition: transform 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275), box-shadow 0.4s ease !important;
            overflow: hidden;
        }

        .stat-card:hover {
            transform: translateY(-8px) scale(1.02) !important;
            box-shadow: 0 25px 45px rgba(0, 0, 0, 0.1), 0 10px 20px rgba(0,0,0,0.06) !important;
            border-color: rgba(200, 168, 75, 0.4) !important;
            z-index: 10;
        }
        
        .stat-icon {
            background: linear-gradient(135deg, rgba(200, 168, 75, 0.2), rgba(200, 168, 75, 0.05)) !important;
            color: var(--accent-gold) !important;
            border-radius: 50% !important;
            padding: 20px !important;
            box-shadow: inset 0 2px 5px rgba(255,255,255,0.5) !important;
            transition: all 0.5s ease;
        }
        
        .stat-card:hover .stat-icon {
            transform: rotateY(180deg) scale(1.1);
            background: linear-gradient(135deg, var(--accent-gold), #b3923d) !important;
            color: #fff !important;
        }

        .btn-premium {
            background: linear-gradient(135deg, var(--accent-gold) 0%, #b3923d 100%) !important;
            border: none !important;
            color: #fff !important;
            font-weight: 700 !important;
            padding: 12px 28px !important;
            border-radius: 50px !important;
            box-shadow: 0 8px 20px rgba(200, 168, 75, 0.3), inset 0 2px 0 rgba(255,255,255,0.2) !important;
            text-transform: uppercase;
            letter-spacing: 0.5px;
            transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1) !important;
            position: relative;
            overflow: hidden;
            display: inline-flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
        }

        .btn-premium::after {
            content: '';
            position: absolute;
            top: -50%; right: -50%; bottom: -50%; left: -50%;
            background: linear-gradient(to bottom, rgba(255,255,255,0) 0%, rgba(255,255,255,0.3) 50%, rgba(255,255,255,0) 100%);
            transform: rotateZ(45deg) translate(-100%, 100%);
            animation: shimmer 4s infinite linear;
            pointer-events: none;
        }
        
        @keyframes shimmer {
            0% { transform: rotateZ(45deg) translate(-200%, 200%); }
            100% { transform: rotateZ(45deg) translate(200%, -200%); }
        }

        .btn-premium:hover {
            transform: translateY(-3px) scale(1.03) !important;
            box-shadow: 0 15px 30px rgba(200, 168, 75, 0.4), inset 0 2px 0 rgba(255,255,255,0.4) !important;
            filter: brightness(1.1);
        }
        
        .btn-premium:active {
            transform: translateY(1px) scale(0.98) !important;
            box-shadow: 0 5px 15px rgba(200, 168, 75, 0.3) !important;
        }

        .table-premium th {
            background-color: rgba(15, 23, 42, 0.03) !important;
            color: #334155 !important;
            font-weight: 800 !important;
            font-size: 0.95rem;
            text-transform: uppercase;
            letter-spacing: 0.5px;
            border-bottom: 2px solid rgba(200, 168, 75, 0.2) !important;
            padding: 16px 20px !important;
        }

        .table-premium td {
            padding: 16px 20px !important;
            border-bottom: 1px solid rgba(0,0,0,0.04) !important;
            vertical-align: middle;
            transition: background-color 0.2s ease;
            font-weight: 600;
        }
        
        .table-premium tbody tr {
            transition: all 0.2s ease;
        }
        
        .table-premium tbody tr:hover {
            background-color: rgba(200, 168, 75, 0.04) !important;
            transform: scale(1.002);
            box-shadow: 0 4px 15px rgba(0,0,0,0.03);
            z-index: 1;
            position: relative;
        }
        
        .badge {
            padding: 6px 14px !important;
            border-radius: 20px !important;
            font-weight: 700 !important;
            font-size: 0.85rem !important;
            box-shadow: 0 4px 10px rgba(0,0,0,0.05);
            letter-spacing: 0.3px;
        }
        
        /* Stylized Header Title */
        .page-title h1 {
            font-size: 2.8rem;
            font-weight: 900;
            background: linear-gradient(135deg, #ffffff 0%, #e2e8f0 100%);
            -webkit-background-clip: text;
            -webkit-text-fill-color: transparent;
            text-shadow: 0 4px 20px rgba(0,0,0,0.1);
            margin-bottom: 0.5rem;
        }
        
        .page-title p {
            font-size: 1.1rem;
            color: #cbd5e1;
            font-weight: 400;
            letter-spacing: 0.5px;
        }
        
        /* Warehouse Selector styling */
        .warehouse-selector-wrapper {
            background: rgba(255, 255, 255, 0.1);
            border: 1px solid rgba(255,255,255,0.2);
            border-radius: 16px;
            padding: 5px 15px;
            backdrop-filter: blur(10px);
            transition: all 0.3s ease;
            box-shadow: inset 0 2px 10px rgba(0,0,0,0.1);
        }
        .warehouse-selector-wrapper:hover {
            background: rgba(255, 255, 255, 0.15);
            border-color: rgba(200, 168, 75, 0.5);
            box-shadow: inset 0 2px 10px rgba(0,0,0,0.05), 0 0 15px rgba(200, 168, 75, 0.2);
            transform: translateY(-2px);
        }
        
        #warehousePicker {
            background: transparent;
            border: none;
            color: #fff;
            font-size: 1.1rem;
            font-weight: 600;
            outline: none;
            cursor: pointer;
        }
        #warehousePicker option {
            background: #1e293b;
            color: #fff;
            padding: 10px;
        }
        
        /* Animations on Load */
        @keyframes slideFadeUp {
            from { opacity: 0; transform: translateY(30px); }
            to { opacity: 1; transform: translateY(0); }
        }
        
        .stat-card {
            animation: slideFadeUp 0.6s cubic-bezier(0.165, 0.84, 0.44, 1) both;
        }
        .stat-card:nth-child(1) { animation-delay: 0.1s; }
        .stat-card:nth-child(2) { animation-delay: 0.2s; }
        .stat-card:nth-child(3) { animation-delay: 0.3s; }
        .stat-card:nth-child(4) { animation-delay: 0.4s; }
        
        .card.table-premium {
            animation: slideFadeUp 0.8s cubic-bezier(0.165, 0.84, 0.44, 1) both;
            animation-delay: 0.3s;
        }
    </style>
</head>
<body>

<div class="app-shell" style="grid-template-columns: 1fr;"> <!-- Full width -->
    <header class="dashboard-header">
        <div class="header-content container mx-auto">
            <div>
                <h1 style="font-weight: 900; font-size: 2.2rem; margin:0;">لوحة تحكم المخزن</h1>
                <p style="opacity:0.7; font-weight: 600;">نظرة شاملة ودقيقة على أداء وحالة المستودعات</p>
            </div>
            
            <div class="flex items-center gap-3">
                <div class="warehouse-selector-wrapper">
                    <i class="fa-solid fa-warehouse ml-2" style="color:var(--accent-gold)"></i>
                    <select id="warehousePicker" onchange="loadWarehouseDashboard()">
                        <option value="">-- اختر المخزن --</option>
                    </select>
                </div>
                <div id="actionButtons" style="display:none;" class="flex gap-2">
                    <button type="button" class="btn-premium" onclick="openInventoryModal()" style="background:var(--accent-gold);">
                        <i class="fa-solid fa-plus"></i> إضافة صنف
                    </button>
                    <button type="button" class="btn-premium" onclick="openInvoiceModal()" style="background:var(--primary);">
                        <i class="fa-solid fa-file-circle-plus"></i> فاتورة جديدة
                    </button>
                    <button type="button" class="btn-premium" onclick="openDebtModal()" style="background:var(--danger);">
                        <i class="fa-solid fa-hand-holding-dollar"></i> مديونية جديدة
                    </button>
                </div>
            </div>
        </div>
    </header>

    <main class="container mx-auto px-4" id="mainDashboardView">
        <!-- Dashboard Content will be injected here -->
        <div id="noSelection" class="no-selection-state">
            <i class="fa-solid fa-warehouse"></i>
            <h2 style="font-weight: 900; color: #1e293b;">برجاء اختيار مخزن</h2>
            <p style="color: #64748b; max-width: 400px;">قم باختيار المخزن من القائمة العلوية لعرض كافة الإحصائيات، المخزون الحالي، وحركة الفواتير المتعلقة به.</p>
        </div>

        <div id="dashboardData" style="display:none;">
            <!-- Stats Grid -->
            <div class="stats-grid mb-4">
                <div class="premium-stat-card">
                    <div class="stat-icon-box" style="background: rgba(79, 70, 229, 0.1); color: #4F46E5;">
                        <i class="fa-solid fa-boxes-stacked"></i>
                    </div>
                    <div class="stat-label">إجمالي الأصناف</div>
                    <div class="stat-value" id="valItemCount">0</div>
                </div>
                <div class="premium-stat-card">
                    <div class="stat-icon-box" style="background: rgba(16, 185, 129, 0.1); color: #10B981;">
                        <i class="fa-solid fa-coins"></i>
                    </div>
                    <div class="stat-label">قيمة المخزون (تقديرية)</div>
                    <div class="stat-value" id="valTotalValue">0</div>
                </div>
                <div class="premium-stat-card">
                    <div class="stat-icon-box" style="background: rgba(239, 68, 68, 0.1); color: #EF4444;">
                        <i class="fa-solid fa-triangle-exclamation"></i>
                    </div>
                    <div class="stat-label">أصناف تحت حد الطلب</div>
                    <div class="stat-value" id="valLowStock">0</div>
                </div>
                <div class="premium-stat-card">
                    <div class="stat-icon-box" style="background: rgba(245, 158, 11, 0.1); color: #F59E0B;">
                        <i class="fa-solid fa-file-invoice-dollar"></i>
                    </div>
                    <div class="stat-label">فواتير معلقة</div>
                    <div class="stat-value" id="valPendingInv">0</div>
                </div>
            </div>

            <div style="display:grid; grid-template-columns: 2fr 1fr; gap:25px;" class="mb-4">
                <!-- Recent Invoices -->
                <div class="card table-premium">
                    <div class="card-header" style="background:transparent; border:none; padding:20px; display:flex; justify-content:space-between; align-items:center;">
                        <h3 class="card-title"><i class="fa-solid fa-receipt ml-2 text-primary"></i> آخر تحركات المخزن</h3>
                        <div class="text-xs text-muted">لا يمكن تعديل الفواتير من هذه الشاشة</div>
                    </div>
                    <div class="table-wrap">
                        <table style="width:100%">
                            <thead>
                                <tr>
                                    <th>رقم الفاتورة</th>
                                    <th>التاريخ</th>
                                    <th>النوع</th>
                                    <th>القيمة</th>
                                    <th>الحالة</th>
                                </tr>
                            </thead>
                            <tbody id="tblInvoices"></tbody>
                        </table>
                    </div>
                </div>

                <!-- Treasury -->
                <div class="glass-card">
                    <h3 style="font-weight:900; font-size:1.1rem; margin-bottom:1.5rem;">
                        <i class="fa-solid fa-vault ml-2 text-warning"></i> أرصدة الخزينة
                    </h3>
                    <div id="treasuryList"></div>
                </div>
            </div>

            <!-- Current Inventory -->
            <div class="card table-premium mb-5">
                <div class="card-header" style="background:transparent; border:none; padding:20px; display:flex; justify-content:space-between; align-items:center;">
                    <h3 class="card-title"><i class="fa-solid fa-cubes ml-2" style="color:var(--accent-gold)"></i> جرد المخزون الحالي</h3>
                    <button type="button" class="btn-premium" onclick="openInventoryModal()">
                        <i class="fa-solid fa-boxes-packing"></i> إدارة المخزون كاملة
                    </button>
                </div>
                <div class="table-wrap">
                    <table style="width:100%">
                        <thead>
                            <tr>
                                <th>الصنف / SKU</th>
                                <th>الكمية المتاحة</th>
                                <th>التعبئة</th>
                                <th>سعر البيع</th>
                                <th>الحالة</th>
                                <th>إجراءات</th>
                            </tr>
                        </thead>
                        <tbody id="tblInventory"></tbody>
                    </table>
                </div>
            </div>
        </div>              <th>الكمية المتاحة</th>
                                <th>التعبئة</th>
                                <th>سعر البيع</th>
                                <th>الحالة</th>
                            </tr>
                        </thead>
                        <tbody id="tblInventory"></tbody>
                    </table>
                </div>
            </div>
        </div>
    </main>
</div>

<!-- Invoice Modal -->
<div class="modal-overlay" id="invModal">
  <div class="modal modal-lg">
    <div class="modal-header">
      <h3 class="modal-title">فاتورة جديدة للمخزن</h3>
      <button class="modal-close" onclick="UI.closeModal('invModal')"><i class="fa-solid fa-xmark"></i></button>
    </div>
    <div class="modal-body">
      <div class="form-row">
        <div class="form-group"><label class="form-label">نوع الفاتورة *</label>
          <select id="invType" class="form-control" onchange="onInvoiceTypeChange()">
            <option value="WHOLESALE">شراء جملة (مستورد → مخزننا الحالي)</option>
            <option value="RETAIL_PURCHASE">تغذية محل (مخزننا الحالي → محل)</option>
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
        <button class="btn btn-outline btn-sm" onclick="addInvoiceItem()"><i class="fa-solid fa-plus"></i> إضافة بند</button>
      </div>
      <div class="table-wrap">
        <table class="table-premium" style="width:100%">
          <thead><tr><th>الصنف</th><th>الكمية</th><th>سعر الوحدة</th><th>الخصم</th><th>الإجمالي</th><th></th></tr></thead>
          <tbody id="invItemsBody"></tbody>
        </table>
      </div>
      <div class="flex justify-between items-center mt-3 pt-3 border-t">
        <div class="flex gap-3 items-center">
          <label class="form-label mb-0">خصم إجمالي:</label>
          <input id="invDiscount" class="form-control" type="number" style="max-width:120px;" value="0" step="0.01" onchange="calcInvoiceTotal()">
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
      <button class="btn btn-primary" id="saveInvBtn" onclick="saveInvoice()"><i class="fa-solid fa-check"></i> إنشاء الفاتورة</button>
    </div>
  </div>
</div>

<!-- Debt Modal -->
<div class="modal-overlay" id="debtModal">
  <div class="modal">
    <div class="modal-header">
      <h3 class="modal-title">مديونية جديدة للمخزن</h3>
      <button class="modal-close" onclick="UI.closeModal('debtModal')"><i class="fa-solid fa-xmark"></i></button>
    </div>
    <div class="modal-body">
      <div class="form-group">
        <label class="form-label">نوع المديونية *</label>
        <select id="debtDir" class="form-control">
            <option value="PAYABLE">علينا (للموردين)</option>
            <option value="RECEIVABLE">لنا (عند الغير)</option>
        </select>
      </div>
      <div class="form-row">
        <div class="form-group"><label class="form-label">مرتبط بـ</label>
          <select id="debtLinkType" class="form-control" onchange="onDebtLinkTypeChange()">
            <option value="SUPPLIER">مورد</option>
            <option value="CUSTOMER">عميل</option>
            <option value="">عام</option>
          </select>
        </div>
        <div class="form-group" id="debtLinkEntityGroup"><label class="form-label" id="debtLinkEntityLabel">الكيان</label>
          <select id="debtLinkId" class="form-control"></select>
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
      <div class="form-group"><label class="form-label">تاريخ الاستحقاق</label>
        <input id="debtDue" class="form-control" type="date">
      </div>
      <div class="form-group"><label class="form-label">ملاحظات</label>
        <textarea id="debtNotes" class="form-control" rows="2"></textarea>
      </div>
    </div>
    <div class="modal-footer">
      <button class="btn btn-outline" onclick="UI.closeModal('debtModal')">إلغاء</button>
      <button class="btn btn-primary" id="saveDebtBtn" onclick="saveDebt()"><i class="fa-solid fa-check"></i> حفظ المديونية</button>
    </div>
  </div>
</div>

<!-- Inventory Modal -->
<div class="modal-overlay" id="inventoryModalWrapper">
  <div class="modal" style="max-width: 95%; width: 1200px; height: 90vh; overflow-y: auto;">
    <div class="modal-header">
      <h3>إدارة المخزون شاملة</h3>
      <button type="button" class="modal-close" onclick="UI.closeModal('inventoryModalWrapper')"><i class="fa-solid fa-xmark"></i></button>
    </div>
    <div class="modal-body" id="inventoryModalContent">
      <!-- Injected by InventoryView.render() -->
    </div>
  </div>
</div>
<script src="js/api.js"></script>

<script src="js/auth.js"></script>
<script src="js/ui.js"></script>
<script src="js/views/inventory.js"></script>
<script>
    // Guard
    Auth.guard();

    let state = {
        warehouses: [],
        products: [],
        suppliers: [],
        retailStores: [],
        importers: [],
        selectedWarehouseId: null
    };

    async function init() {
        try {
            const [w, p, s, rs, imp] = await Promise.all([
                API.get('/warehouses'),
                API.get('/products'),
                API.get('/suppliers'),
                API.get('/retail-stores'),
                API.get('/importers')
            ]);
            state.warehouses = w;
            state.products = p;
            state.suppliers = s;
            state.retailStores = rs;
            state.importers = imp;

            const picker = document.getElementById('warehousePicker');
            picker.innerHTML = '<option value="">-- اختر المخزن --</option>' + 
                state.warehouses.map(w => `<option value="${w.id}">${w.name}</option>`).join('');
        } catch(e) {
            console.error('Failed to load initial data', e);
        }
    }

    async function loadWarehouseDashboard() {
        const id = document.getElementById('warehousePicker').value;
        state.selectedWarehouseId = id;

        if (!id) {
            document.getElementById('dashboardData').style.display = 'none';
            document.getElementById('noSelection').style.display = 'flex';
            document.getElementById('actionButtons').style.display = 'none';
            return;
        }

        document.getElementById('noSelection').style.display = 'none';
        document.getElementById('dashboardData').style.display = 'block';
        document.getElementById('actionButtons').style.display = 'flex';
        
        UI.showPageLoader();
        
        try {
            // Fetch All Needed Data
            const [inventory, allInvoices, treasuryBalances] = await Promise.all([
                API.get(`/inventory/owner?ownerType=WAREHOUSE&ownerId=${id}`),
                API.get('/invoices'),
                API.get('/treasury/master')
            ]);

            // 1. Process Stats
            let itemCount = inventory.length;
            let totalValue = 0;
            let lowStock = 0;
            inventory.forEach(item => {
                if (item.quantity <= (item.minQuantity || 0)) lowStock++;
                if (item.sellingPrice) totalValue += (item.sellingPrice * item.quantity);
            });

            const filteredInvoices = allInvoices.filter(i => 
                (i.fromType === 'WAREHOUSE' && i.fromId == id) || 
                (i.toType === 'WAREHOUSE' && i.toId == id)
            );
            const pendingInv = filteredInvoices.filter(i => (i.status || i.paymentStatus) === 'PENDING').length;

            // Update UI Stats
            document.getElementById('valItemCount').textContent = itemCount;
            document.getElementById('valTotalValue').textContent = UI.money(totalValue) + ' EGP';
            document.getElementById('valLowStock').textContent = lowStock;
            document.getElementById('valPendingInv').textContent = pendingInv;

            // 2. Render Invoices Table
            const typeMap = { IMPORT:'استيراد', WHOLESALE:'جملة', RETAIL_PURCHASE:'نقل للمحل', RETAIL_SALE:'بيع قطاعي' };
            const statusMap = { PAID:{label:'مسدد',cls:'success'}, PENDING:{label:'معلق',cls:'warning'}, PARTIAL:{label:'جزئي',cls:'info'}, CANCELLED:{label:'ملغي',cls:'danger'} };
            
            const invBody = document.getElementById('tblInvoices');
            const recentInvoices = filteredInvoices.slice(-8).reverse();
            invBody.innerHTML = recentInvoices.length ? recentInvoices.map(i => `
                <tr>
                    <td class="font-bold">${i.invoiceNumber || '-'}</td>
                    <td class="text-xs">${i.invoiceDate || '-'}</td>
                    <td><span class="badge badge-gray" style="font-size:11px;">${typeMap[i.type] || i.type}</span></td>
                    <td class="font-bold">${UI.money(i.totalAmount)} ${i.currency || ''}</td>
                    <td>${UI.badge(i.status || i.paymentStatus, statusMap)}</td>
                </tr>
            `).join('') : '<tr><td colspan="5" class="text-center py-4">لا توجد حركات مؤخراً</td></tr>';

            // 3. Render Treasury
            const wTreasury = treasuryBalances.filter(m => m.ownerType === 'WAREHOUSE' && m.ownerId == id);
            const treasuryEl = document.getElementById('treasuryList');
            treasuryEl.innerHTML = wTreasury.length ? wTreasury.map(m => `
                <div style="display:flex; justify-content:space-between; align-items:center; padding:15px 0; border-bottom:1px solid #f1f5f9;">
                    <div>
                        <div style="font-weight:900; color:var(--text); font-size:1.1rem;">${UI.money(m.totalBalance)}</div>
                        <div class="text-xs text-muted">${m.currency}</div>
                    </div>
                    <div class="stat-icon-box" style="width:35px; height:35px; background:rgba(79,70,229,0.05); color:var(--primary); font-size:0.9rem; margin:0;">
                         <i class="fa-solid fa-vault"></i>
                    </div>
                </div>
            `).join('') : '<div class="text-muted text-sm text-center">لا توجد أرصدة مرتبطة</div>';

            // 4. Render Inventory Table
            const invTblBody = document.getElementById('tblInventory');
            const sortedInv = inventory.sort((a,b) => a.quantity - b.quantity).slice(0, 15);
            invTblBody.innerHTML = sortedInv.length ? sortedInv.map(i => {
                const p = i.product || {};
                const low = i.quantity <= (i.minQuantity || 0);
                return `
                    <tr>
                        <td>
                            <div class="font-bold" style="color:#1e293b;">${p.name || '-'}</div>
                            <div style="font-size:10px; color:#94a3b8; font-weight:700;">${p.sku || 'N/A'}</div>
                        </td>
                        <td class="font-bold ${low ? 'text-danger' : 'text-primary'}" style="font-size:1.1rem;">${i.quantity}</td>
                        <td class="text-xs text-muted">${p.itemsPerCarton || 0} قطعة/كرتونة</td>
                        <td class="font-bold text-success">${i.sellingPrice ? UI.money(i.sellingPrice) : '-'}</td>
                        <td>${low ? '<span class="badge badge-danger">بحاجة لطلب</span>' : '<span class="badge badge-success">مستقر</span>'}</td>
                    </tr>
                `;
            }).join('') : '<tr><td colspan="5" class="text-center py-4">لا يوجد مخزون مسجل</td></tr>';

        } catch(e) {
            UI.error('حدث خطأ أثناء تحميل البيانات');
            console.error(e);
        } finally {
            UI.hidePageLoader();
        }
    }

    // --- Invoice Logic ---
    async function openInventoryModal() {
        const modalContent = document.getElementById('inventoryModalContent');
        if (!modalContent.innerHTML.trim() || modalContent.innerHTML.indexOf('<!-- Injected') !== -1) {
            modalContent.innerHTML = '<div style="text-align:center; padding: 50px;"><i class="fa-solid fa-spinner fa-spin fa-3x" style="color:var(--primary)"></i></div>';
            UI.openModal('inventoryModalWrapper');
            try {
                modalContent.innerHTML = await InventoryView.render();
                if (InventoryView.afterRender) {
                    await InventoryView.afterRender();
                }
                setTimeout(async () => {
                    const ownerIdEl = document.getElementById('invOwnerId');
                    const ownerTypeEl = document.getElementById('invOwnerType');
                    const picker = document.getElementById('warehousePicker');
                    if (ownerTypeEl && ownerIdEl && picker && picker.value) {
                        ownerTypeEl.value = 'WAREHOUSE';
                        ownerTypeEl.style.display = 'none';
                        ownerIdEl.style.display = 'none';
                        
                        // Hide transfer type selectors and lock to WAREHOUSE
                        if (!window.inventoryLockedForWH) {
                            window.inventoryLockedForWH = true;
                            const style = document.createElement('style');
                            style.textContent = '#trFromType, label[for="trFromType"], #trToType, label[for="trToType"] { display: none !important; }';
                            document.head.appendChild(style);

                            const oldOpenTransfer = InventoryView.openTransfer;
                            if (oldOpenTransfer) {
                                InventoryView.openTransfer = async () => {
                                    await oldOpenTransfer.call(InventoryView);
                                    setTimeout(() => {
                                        const trFrom = document.getElementById('trFromType');
                                        const trTo = document.getElementById('trToType');
                                        if (trFrom && trFrom.value !== 'WAREHOUSE') { 
                                            trFrom.value = 'WAREHOUSE'; 
                                            InventoryView.loadTransferProducts(); 
                                        }
                                        if (trTo && trTo.value !== 'WAREHOUSE') { 
                                            trTo.value = 'WAREHOUSE'; 
                                            InventoryView.loadTransferDestinations(); 
                                        }
                                    }, 100);
                                };
                            }
                        }
                        if (InventoryView.onTypeChange) await InventoryView.onTypeChange();
                        ownerIdEl.value = picker.value;
                        if (InventoryView.load) await InventoryView.load();
                    }
                }, 100);
            } catch (err) {
                console.error('Error loading inventory view', err);
                modalContent.innerHTML = '<div class="alert danger">حدث خطأ أثناء تحميل إدارة المخزون</div>';
            }
        } else {
            UI.openModal('inventoryModalWrapper');
            if (InventoryView.load) await InventoryView.load();
        }
    }

    function openInvoiceModal() {

        document.getElementById('invDate').valueAsDate = new Date();
        document.getElementById('invDiscount').value = 0;
        document.getElementById('invNotes').value = '';
        document.getElementById('invItemsBody').innerHTML = '';
        document.getElementById('invTotal').textContent = '0.00';
        onInvoiceTypeChange();
        addInvoiceItem();
        UI.openModal('invModal');
    }

    function onInvoiceTypeChange() {
        const type = document.getElementById('invType').value;
        const area = document.getElementById('invEntityArea');
        const warehouse = state.warehouses.find(w => w.id == state.selectedWarehouseId);
        
        let html = '';
        if (type === 'WHOLESALE') {
            html = `
                <div class="form-group"><label class="form-label">المصدر (المستورد)</label>
                    <select id="srcId" class="form-control"><option value="">-- اختر --</option>
                        ${state.importers.map(i => `<option value="${i.id}">${i.name}</option>`).join('')}
                    </select>
                </div>
                <div class="form-group"><label class="form-label">الوجهة (المخزن)</label>
                    <input class="form-control" value="${warehouse.name}" disabled>
                    <input type="hidden" id="destId" value="${warehouse.id}">
                </div>`;
        } else {
            html = `
                <div class="form-group"><label class="form-label">المصدر (المخزن)</label>
                    <input class="form-control" value="${warehouse.name}" disabled>
                    <input type="hidden" id="srcId" value="${warehouse.id}">
                </div>
                <div class="form-group"><label class="form-label">الوجهة (المحل)</label>
                    <select id="destId" class="form-control"><option value="">-- اختر --</option>
                        ${state.retailStores.map(rs => `<option value="${rs.id}">${rs.name}</option>`).join('')}
                    </select>
                </div>`;
        }
        area.innerHTML = html;
    }

    function addInvoiceItem() {
        const tbody = document.getElementById('invItemsBody');
        const opts = state.products.map(p => `<option value="${p.id}" data-egp="${p.importPriceEGP||0}" data-usd="${p.importPriceUSD||0}" data-rmb="${p.importPriceRMB||0}">${p.name}</option>`).join('');
        const tr = document.createElement('tr');
        tr.innerHTML = `
            <td><select class="form-control item-prod" onchange="onInvoiceProdSelect(this)"><option value="">-- الصنف --</option>${opts}</select></td>
            <td><input type="number" class="form-control item-qty" value="1" min="1" onchange="calcInvoiceTotal()"></td>
            <td><input type="number" class="form-control item-price" value="0" step="0.01" onchange="calcInvoiceTotal()"></td>
            <td><input type="number" class="form-control item-disc" value="0" step="0.01" onchange="calcInvoiceTotal()"></td>
            <td class="item-total font-bold">0.00</td>
            <td><button class="btn-icon danger" onclick="this.closest('tr').remove();calcInvoiceTotal()"><i class="fa-solid fa-trash"></i></button></td>`;
        tbody.appendChild(tr);
    }

    function onInvoiceProdSelect(sel) {
        const opt = sel.options[sel.selectedIndex];
        const cur = document.getElementById('invCurrency').value;
        const row = sel.closest('tr');
        const priceField = row.querySelector('.item-price');
        if (cur === 'USD') priceField.value = opt.dataset.usd || 0;
        else if (cur === 'RMB') priceField.value = opt.dataset.rmb || 0;
        else priceField.value = opt.dataset.egp || 0;
        calcInvoiceTotal();
    }

    function calcInvoiceTotal() {
        let sub = 0;
        document.querySelectorAll('#invItemsBody tr').forEach(tr => {
            const qty = parseFloat(tr.querySelector('.item-qty').value) || 0;
            const price = parseFloat(tr.querySelector('.item-price').value) || 0;
            const disc = parseFloat(tr.querySelector('.item-disc').value) || 0;
            const line = qty * price - disc;
            tr.querySelector('.item-total').textContent = line.toFixed(2);
            sub += line;
        });
        const mainDisc = parseFloat(document.getElementById('invDiscount').value) || 0;
        document.getElementById('invTotal').textContent = Math.max(0, sub - mainDisc).toFixed(2);
    }

    async function saveInvoice() {
        const type = document.getElementById('invType').value;
        const items = [];
        document.querySelectorAll('#invItemsBody tr').forEach(tr => {
            const prodId = parseInt(tr.querySelector('.item-prod').value);
            const qty = parseFloat(tr.querySelector('.item-qty').value);
            const price = parseFloat(tr.querySelector('.item-price').value);
            const disc = parseFloat(tr.querySelector('.item-disc').value) || 0;
            if (prodId && qty > 0) items.push({ productId: prodId, quantity: qty, unitPrice: price, discount: disc });
        });

        if (!items.length) { UI.warning('أضف بنود صحيحة'); return; }

        const payload = {
            type,
            invoiceDate: document.getElementById('invDate').value,
            currency: document.getElementById('invCurrency').value,
            paymentMethod: document.getElementById('invPayment').value,
            discount: parseFloat(document.getElementById('invDiscount').value) || 0,
            notes: document.getElementById('invNotes').value,
            items,
            sourceType: type === 'WHOLESALE' ? 'IMPORTER' : 'WAREHOUSE',
            sourceId: parseInt(document.getElementById('srcId').value),
            destinationType: type === 'WHOLESALE' ? 'WAREHOUSE' : 'RETAIL',
            destinationId: parseInt(document.getElementById('destId').value)
        };

        try {
            UI.setLoading('saveInvBtn', true);
            await API.post('/invoices', payload);
            UI.success('تم إنشاء الفاتورة بنجاح ✅');
            UI.closeModal('invModal');
            loadWarehouseDashboard();
        } catch(e) { UI.error(e.message); }
        finally { UI.setLoading('saveInvBtn', false); }
    }

    // --- Debt Logic ---
    function openDebtModal() {
        document.getElementById('debtAmount').value = '';
        document.getElementById('debtNotes').value = '';
        document.getElementById('debtDue').valueAsDate = new Date();
        onDebtLinkTypeChange();
        UI.openModal('debtModal');
    }

    async function onDebtLinkTypeChange() {
        const type = document.getElementById('debtLinkType').value;
        const group = document.getElementById('debtLinkEntityGroup');
        const sel = document.getElementById('debtLinkId');
        if (!type) { group.style.display = 'none'; return; }
        group.style.display = 'block';
        try {
            const items = await API.get(type === 'SUPPLIER' ? '/suppliers' : '/customers');
            sel.innerHTML = items.map(x => `<option value="${x.id}">${x.name}</option>`).join('');
        } catch(e) { UI.error('فشل تحميل القائمة'); }
    }

    async function saveDebt() {
        const linkType = document.getElementById('debtLinkType').value;
        const linkId = document.getElementById('debtLinkId').value;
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
            UI.success('تم تسجيل المديونية');
            UI.closeModal('debtModal');
        } catch(e) { UI.error(e.message); }
        finally { UI.setLoading('saveDebtBtn', false); }
    }

    init();
</script>

</body>
</html>
