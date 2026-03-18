/**
 * ui.js — Toast, Modal, Loading, Confirm helpers
 */
window.UI = {
  // ── Toast ──────────────────────────────────────────
  toast(msg, type = 'info', duration = 3500) {
    let container = document.getElementById('toastContainer');
    if (!container) {
      container = document.createElement('div');
      container.id = 'toastContainer';
      container.className = 'toast-container';
      document.body.appendChild(container);
    }
    const icons = { success: 'fa-circle-check', error: 'fa-circle-xmark', warning: 'fa-triangle-exclamation', info: 'fa-circle-info' };
    const t = document.createElement('div');
    t.className = `toast ${type}`;
    t.innerHTML = `<i class="fa-solid ${icons[type] || icons.info} toast-icon ${type}"></i><span class="toast-msg">${msg}</span>`;
    container.appendChild(t);
    setTimeout(() => { t.style.opacity = '0'; t.style.transition = 'opacity .3s'; setTimeout(() => t.remove(), 300); }, duration);
  },
  success(msg) { this.toast(msg, 'success'); },
  error(msg)   { this.toast(msg, 'error'); },
  warning(msg) { this.toast(msg, 'warning'); },
  info(msg)    { this.toast(msg, 'info'); },

  // ── Modal ──────────────────────────────────────────
  openModal(id)  {
    const el = document.getElementById(id);
    if (el) el.classList.add('open');
  },
  closeModal(id) {
    const el = document.getElementById(id);
    if (el) el.classList.remove('open');
  },

  // ── Loading button ──────────────────────────────────
  setLoading(btnId, loading, originalHTML) {
    const btn = document.getElementById(btnId);
    if (!btn) return;
    if (loading) {
      btn._orig = btn.innerHTML;
      btn.innerHTML = '<span class="spinner"></span>';
      btn.disabled = true;
    } else {
      btn.innerHTML = originalHTML || btn._orig || btn.innerHTML;
      btn.disabled = false;
    }
  },

  // ── Confirm dialog ──────────────────────────────────
  async confirm(msg) {
    return new Promise(resolve => {
      const overlay = document.createElement('div');
      overlay.className = 'modal-overlay open';
      overlay.innerHTML = `
        <div class="modal modal-sm">
          <div class="modal-header">
            <span class="modal-title"><i class="fa-solid fa-triangle-exclamation text-warning ml-2"></i> تأكيد</span>
          </div>
          <div class="modal-body">
            <p style="font-size:.9rem;">${msg}</p>
          </div>
          <div class="modal-footer">
            <button class="btn btn-outline" id="_cfCancel">إلغاء</button>
            <button class="btn btn-danger" id="_cfOk">تأكيد</button>
          </div>
        </div>`;
      document.body.appendChild(overlay);
      overlay.querySelector('#_cfOk').onclick    = () => { overlay.remove(); resolve(true); };
      overlay.querySelector('#_cfCancel').onclick = () => { overlay.remove(); resolve(false); };
    });
  },

  // ── Page loading ──────────────────────────────────
  showPageLoader() {
    let loader = document.getElementById('globalPageLoader');
    if (!loader) {
        loader = document.createElement('div');
        loader.id = 'globalPageLoader';
        loader.className = 'modal-overlay open';
        loader.style.zIndex = '9999';
        loader.innerHTML = '<div style="display:flex; flex-direction:column; justify-content:center; align-items:center; height:100%;"><div class="spinner" style="width:60px;height:60px;border-width:6px;border-top-color:var(--primary);"></div><h3 style="color:white;margin-top:20px;font-family:sans-serif;">جاري التحميل...</h3></div>';
        document.body.appendChild(loader);
    }
    loader.style.display = 'flex';
  },
  
  hidePageLoader() {
    const loader = document.getElementById('globalPageLoader');
    if (loader) loader.style.display = 'none';
  },

  // ── Topbar title ─────────────────────────────────
  setTitle(title) {
    const el = document.getElementById('topbarTitle');
    if (el) el.textContent = title;
  },

  // ── Sidebar active ───────────────────────────────
  setNavActive(hash) {
    document.querySelectorAll('.sidebar-link').forEach(a => {
      a.classList.toggle('active', a.getAttribute('href') === hash);
    });
  },

  // ── Format helpers ──────────────────────────────
  money(v, sym = '') { return (parseFloat(v) || 0).toLocaleString('ar-EG', {minimumFractionDigits: 2}) + (sym ? ' ' + sym : ''); },
  date(v)  { return v ? new Date(v).toLocaleDateString('ar-EG') : '-'; },
  badge(val, map) {
    const cfg = map[val] || { label: val, cls: 'gray' };
    return `<span class="badge badge-${cfg.cls}">${cfg.label}</span>`;
  },

  // ── Search Bar component ─────────────────────────
  searchBar(containerId, options = {}) {
    const container = document.getElementById(containerId);
    if (!container) return;

    const placeholder = options.placeholder || 'بحث شامل عن أي شيء...';
    const onSelect = options.onSelect || (item => console.log('Selected:', item));
    const showDates = options.showDates || false;

    container.innerHTML = `
      <div class="search-bar-wrapper">
        <div class="search-input-group">
          <i class="fa-solid fa-magnifying-glass search-icon"></i>
          <input type="text" class="search-input" placeholder="${placeholder}" id="${containerId}_input" autocomplete="off">
          ${showDates ? `<button class="search-filter-btn" id="${containerId}_filterToggle" title="تصفية بالتاريخ"><i class="fa-solid fa-calendar-days"></i></button>` : ''}
          <button class="search-clear-btn" id="${containerId}_clear" style="display:none;"><i class="fa-solid fa-xmark"></i></button>
        </div>
        ${showDates ? `
        <div class="search-date-popover" id="${containerId}_datePopover">
          <div class="popover-header">تحديد الفترة</div>
          <div class="popover-body">
            <div class="form-group">
              <label class="form-label">من</label>
              <input type="date" id="${containerId}_dateFrom" class="form-control mb-2">
            </div>
            <div class="form-group">
              <label class="form-label">إلى</label>
              <input type="date" id="${containerId}_dateTo" class="form-control mb-2">
            </div>
          </div>
          <div class="popover-footer">
            <button class="btn btn-sm btn-outline w-full" id="${containerId}_dateClear">مسح التواريخ</button>
          </div>
        </div>
        ` : ''}
        <div class="search-suggestions" id="${containerId}_results"></div>
      </div>
    `;

    const input = document.getElementById(`${containerId}_input`);
    const results = document.getElementById(`${containerId}_results`);
    const clearBtn = document.getElementById(`${containerId}_clear`);
    const filterToggle = document.getElementById(`${containerId}_filterToggle`);
    const datePopover = document.getElementById(`${containerId}_datePopover`);
    const dateFrom = document.getElementById(`${containerId}_dateFrom`);
    const dateTo = document.getElementById(`${containerId}_dateTo`);
    const dateClear = document.getElementById(`${containerId}_dateClear`);

    let debounceTimer;

    const getDates = () => ({ from: dateFrom?.value, to: dateTo?.value });

    if (filterToggle) {
      filterToggle.onclick = (e) => {
        e.stopPropagation();
        datePopover.classList.toggle('open');
      };
    }

    if (dateClear) {
      dateClear.onclick = () => {
        dateFrom.value = '';
        dateTo.value = '';
        input.oninput();
      };
    }

    input.oninput = () => {
      const q = input.value.trim();
      clearBtn.style.display = q ? 'block' : 'none';
      
      clearTimeout(debounceTimer);
      
      // If no query but has dates, or query long enough, trigger search
      const dates = getDates();
      if (q.length < 2 && !dates.from && !dates.to) {
        results.classList.remove('open');
        return;
      }

      debounceTimer = setTimeout(async () => {
        try {
          const config = window.AppConfig;
          const ownerType = config.importer ? 'IMPORTER' : (config.warehouse ? 'WAREHOUSE' : 'RETAIL');
          const ownerId = config.get(ownerType)?.id;

          const params = new URLSearchParams({
            query: q,
            ownerType: ownerType,
            ownerId: ownerId
          });
          if (dates.from) params.append('from', dates.from);
          if (dates.to) params.append('to', dates.to);

          const data = await API.get(`/search/predict?${params.toString()}`);
          
          if (data && data.length > 0) {
            results.innerHTML = data.map(item => `
              <div class="suggestion-item" data-id="${item.id}" data-type="${item.type}">
                <div class="suggestion-info">
                  <span class="suggestion-label">${item.label}</span>
                  <span class="suggestion-sub">${item.type} • ${item.value}</span>
                </div>
                <i class="fa-solid fa-chevron-left ml-2 text-muted" style="font-size: .7rem;"></i>
              </div>
            `).join('');
            results.classList.add('open');
            
            results.querySelectorAll('.suggestion-item').forEach(el => {
              el.onclick = () => {
                const item = data.find(i => i.id === el.dataset.id && i.type === el.dataset.type);
                onSelect(item, dates);
                input.value = '';
                results.classList.remove('open');
                clearBtn.style.display = 'none';
              };
            });
          } else {
            results.classList.remove('open');
            // If explicit call from a view, call onSelect even if results empty
            if (options.onSearch) options.onSearch(q, dates);
          }
        } catch (e) {
          console.error('Search failed', e);
        }
      }, 300);
    };

    if (dateFrom) dateFrom.onchange = () => input.oninput();
    if (dateTo) dateTo.onchange = () => input.oninput();

    clearBtn.onclick = () => {
      input.value = '';
      results.classList.remove('open');
      clearBtn.style.display = 'none';
      input.focus();
      if (options.onSearch) options.onSearch('', getDates());
    };

    document.addEventListener('click', (e) => {
      if (container && !container.contains(e.target)) {
        results?.classList.remove('open');
        datePopover?.classList.remove('open');
      }
    });
  },

  // ── Pagination component ─────────────────────────
  renderPagination(pageData, containerId, fetchFn) {
    const container = document.getElementById(containerId);
    if (!container) return;
    
    if (!pageData) {
      container.innerHTML = '';
      return;
    }

    const totalPages = Math.max(1, pageData.totalPages || 1);
    const number = pageData.number || 0;
    let html = '<div class="pagination-controls" style="display:flex; justify-content:center; align-items:center; gap:5px; margin-top:20px; flex-wrap:wrap;">';
    
    html += `<button class="btn btn-sm ${number === 0 ? 'disabled' : 'btn-outline'}" ${number === 0 ? 'disabled' : ''} data-page="${number - 1}">السابق</button>`;
    
    for (let i = 0; i < totalPages; i++) {
        if (i === 0 || i === totalPages - 1 || (i >= number - 1 && i <= number + 1)) {
            html += `<button class="btn btn-sm ${i === number ? 'btn-primary' : 'btn-outline'}" data-page="${i}">${i + 1}</button>`;
        } else if (i === number - 2 || i === number + 2) {
            html += `<span style="padding: 5px; color: var(--text-color);">...</span>`;
        }
    }
    
    html += `<button class="btn btn-sm ${number === totalPages - 1 ? 'disabled' : 'btn-outline'}" ${number === totalPages - 1 ? 'disabled' : ''} data-page="${number + 1}">التالي</button>`;
    
    html += '</div>';
    
    container.innerHTML = html;
    
    container.querySelectorAll('button[data-page]').forEach(btn => {
      btn.onclick = () => {
        const p = parseInt(btn.getAttribute('data-page'));
        if (!isNaN(p) && p !== number) {
          fetchFn(p);
        }
      };
    });
  }
};
