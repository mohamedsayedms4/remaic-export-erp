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
    if (!this.isLoggedIn()) location.href = 'index.html';
  }
};
