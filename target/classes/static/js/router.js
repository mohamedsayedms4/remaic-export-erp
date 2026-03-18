/**
 * router.js — Hash-based SPA router
 */
const ROUTES = {
  '#/':                  { title: 'لوحة التحكم',           script: 'js/views/home.js',                view: 'HomeView' },
  '#/entities':          { title: 'الكيانات الرئيسية',      script: 'js/views/entities.js',            view: 'EntitiesView' },
  '#/suppliers':         { title: 'الموردون',               script: 'js/views/suppliers.js',           view: 'SuppliersView' },
  '#/customers':         { title: 'العملاء',                script: 'js/views/customers.js',           view: 'CustomersView' },
  '#/employees':         { title: 'الموظفون والرواتب',       script: 'js/views/employees.js',           view: 'EmployeesView' },
  '#/products':          { title: 'كتالوج الأصناف',         script: 'js/views/products.js',            view: 'ProductsView' },
  '#/inventory':         { title: 'المخزون',                script: 'js/views/inventory.js',           view: 'InventoryView' },
  '#/invoices':          { title: 'الفواتير',               script: 'js/views/invoices.js',            view: 'InvoicesView' },
  '#/import-accounting': { title: 'محاسبة الاستيراد',       script: 'js/views/import-accounting.js',   view: 'ImportAccountingView' },
  '#/treasury':          { title: 'الخزينة',                script: 'js/views/treasury.js',            view: 'TreasuryView' },
  '#/exchange':          { title: 'الصرافة',                script: 'js/views/exchange.js',            view: 'ExchangeView' },
  '#/expenses':          { title: 'المصروفات',              script: 'js/views/expenses.js',            view: 'ExpensesView' },
  '#/debts':             { title: 'المديونيات',             script: 'js/views/debts.js',               view: 'DebtsView' },
  '#/checks':            { title: 'الشيكات والحوالات',      script: 'js/views/checks.js',              view: 'ChecksView' },
  '#/reports':           { title: 'التقارير',               script: 'js/views/reports.js',             view: 'ReportsView' },
  '#/users':             { title: 'المستخدمون',             script: 'js/views/users.js',               view: 'UsersView' },
};

const _loaded = new Set();

async function loadScript(src) {
  if (_loaded.has(src)) return;
  return new Promise((res, rej) => {
    const s = document.createElement('script');
    s.src = src;
    s.onload  = () => { _loaded.add(src); res(); };
    s.onerror = () => rej(new Error('Failed to load: ' + src));
    document.head.appendChild(s);
  });
}

async function navigate() {
  const fullHash = location.hash || '#/';
  const [hash, queryStr] = fullHash.split('?');
  const route = ROUTES[hash] || ROUTES['#/'];

  const params = {};
  if (queryStr) {
    const usp = new URLSearchParams(queryStr);
    usp.forEach((v, k) => params[k] = v);
  }

  if (!Auth.isLoggedIn() && !location.pathname.endsWith('index.html')) {
    console.warn('Router: Unauthenticated user, redirecting to index.html');
    location.href = 'index.html';
    return;
  }

  UI.setTitle(route.title);
  UI.setNavActive(route.hash || hash);
  UI.showPageLoader();
  
  // Close sidebar on mobile after navigation
  const sidebar = document.getElementById('sidebar');
  const overlay = document.getElementById('sidebarOverlay');
  if (sidebar && sidebar.classList.contains('open')) {
      sidebar.classList.remove('open');
      if (overlay) overlay.classList.remove('open');
  }

  try {
    await loadScript(route.script);
    const view = window[route.view];
    if (!view) throw new Error(`View not found: ${route.view}`);
    const html = await view.render();
    const main = document.getElementById('mainContent');
    main.innerHTML = html;
    if (view.init) await view.init(params);
  } catch(e) {
    document.getElementById('mainContent').innerHTML =
      `<div class="empty-state"><i class="fa-solid fa-circle-exclamation text-danger"></i><p class="text-danger mt-3">${e.message}</p></div>`;
    console.error(e);
  } finally {
    if (UI.hidePageLoader) UI.hidePageLoader();
  }
}

window.addEventListener('hashchange', navigate);
window.addEventListener('load', navigate);
