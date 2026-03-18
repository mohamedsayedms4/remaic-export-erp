/**
 * auth.js — JWT login / logout
 */
window.Auth = {
  async login(username, password) {
    const data = await API.post('/auth/login', { username, password });
    if (!data) throw new Error('فشل تسجيل الدخول: استجابة غير صالحة من الخادم');
    const token = data.token || data.accessToken || data.jwt;
    if (!token) throw new Error('فشل تسجيل الدخول: لم يتم العثور على توكين في الاستجابة');
    localStorage.setItem('jwt', token);
    localStorage.setItem('username', data.username || username);
    localStorage.setItem('userRoles', JSON.stringify(data.roles || []));
    return data;
  },

  logout() {
    localStorage.removeItem('jwt');
    localStorage.removeItem('username');
    location.href = 'index.html';
  },

  isLoggedIn() { 
    const t = localStorage.getItem('jwt');
    return t && t !== 'undefined' && t !== 'null';
  },
  getUsername() { return localStorage.getItem('username') || 'مستخدم'; },

  guard() {
    if (!this.isLoggedIn()) {
        location.href = 'index.html';
        return;
    }
    
    // Role-based access control
    const rolesStr = localStorage.getItem('userRoles');
    if (rolesStr) {
        try {
            const roles = JSON.parse(rolesStr);
            const isWarehouseManager = roles.some(r => r.name === 'WAREHOUSE_MANAGER');
            const isRetailManager = roles.some(r => r.name === 'RETAIL_MANAGER');
            const isSuperAdmin = roles.some(r => r.name === 'SUPER_ADMIN');
            
            const currentPath = window.location.pathname;
            
            const isMainDashboard = currentPath.includes('dashboard.html') && !currentPath.includes('warehouse-dashboard') && !currentPath.includes('retail-store-dashboard');
            const isBasePage = currentPath === '/' || currentPath === '/index.html' || currentPath.endsWith('/') || isMainDashboard;

            // Protect Main Dashboard
            if (isMainDashboard && !isSuperAdmin) {
                // If they are WB/Retail manager, let the below blocks redirect them. Otherwise, show 403.
                if (!isWarehouseManager && !isRetailManager) {
                    document.body.innerHTML = '<div style="text-align:center; padding:100px; font-family:sans-serif;"><h1>403 - غير مصرح</h1><p>هذه الصفحة مخصصة للمدير العام فقط.</p><a href="index.html">العودة للرئيسية</a></div>';
                    throw new Error("Unauthorized page access");
                }
            }
            
            // If they are a Warehouse Manager, they can ONLY access warehouse-dashboard.html
            if (isWarehouseManager) {
                if (!currentPath.includes('warehouse-dashboard.html')) {
                    if (isBasePage) {
                        location.href = 'warehouse-dashboard.html';
                    } else {
                        document.body.innerHTML = '<div style="text-align:center; padding:100px; font-family:sans-serif;"><h1>403 - غير مصرح</h1><p>عفواً، لا تملك الصلاحية للدخول لهذه الصفحة.</p><a href="warehouse-dashboard.html">العودة للوحة تحكم المخزن</a></div>';
                        throw new Error("Unauthorized page access");
                    }
                }
            } 
            // If they are a Retail Manager, they can ONLY access retail-store-dashboard.html
            else if (isRetailManager) {
                if (!currentPath.includes('retail-store-dashboard.html')) {
                    if (isBasePage) {
                        location.href = 'retail-store-dashboard.html';
                    } else {
                        document.body.innerHTML = '<div style="text-align:center; padding:100px; font-family:sans-serif;"><h1>403 - غير مصرح</h1><p>عفواً، لا تملك الصلاحية للدخول لهذه الصفحة.</p><a href="retail-store-dashboard.html">العودة للوحة تحكم المحل</a></div>';
                        throw new Error("Unauthorized page access");
                    }
                }
            }
        } catch(e) {
            console.error("Error parsing roles", e);
        }
    }
  }
};
