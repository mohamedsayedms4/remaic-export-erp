/**
 * API.js — Fetch wrapper with JWT auth, base URL, and error handling
 */
const API_BASE = (window.location.port === '8080' || !window.location.port)
  ? '/api/v1'
  : `http://localhost:8080/api/v1`;

window.API = {
  _token() { return localStorage.getItem('jwt'); },

  async _req(method, path, body) {
    const isPublic = path.startsWith('/auth/');
    const token = this._token();

    if (!isPublic && !token) {
      console.warn(`API: Blocked ${method} ${path} - No token found.`);
      return Promise.reject(new Error('Authentication required'));
    }

    const headers = { 'Content-Type': 'application/json' };
    if (token) headers['Authorization'] = `Bearer ${token}`;

    const opts = { method, headers };
    if (body !== undefined) opts.body = JSON.stringify(body);


    const res = await fetch(API_BASE + path, opts);

    if (res.status === 401 || res.status === 403) {
      if (!isPublic) {
        console.warn('API: Unauthorized for protected route, redirecting to login');
        localStorage.removeItem('jwt');
        location.href = 'index.html';
        return;
      }
      // If public (e.g. login), don't redirect, just fall through to error handling
    }

    if (!res.ok) {
      let msg = `HTTP ${res.status}`;
      try { 
        const e = await res.json(); 
        msg = e.message || e.error || msg; 
      } catch(_) {}
      throw new Error(msg);
    }

    if (res.status === 204) return null;
    try { return await res.json(); } catch(_) { return null; }
  },

  async get(path) { 
    let finalPath = path;
    const wantsPage = path.includes('page=');
    if (!wantsPage && !path.includes('size=')) {
      finalPath += (path.includes('?') ? '&' : '?') + 'size=1000';
    }
    const res = await this._req('GET', finalPath);
    if (!wantsPage && res && typeof res === 'object' && res.content !== undefined && res.totalPages !== undefined) {
      return res.content;
    }
    return res;
  },
  post(path, body)  { return this._req('POST', path, body); },
  put(path, body)   { return this._req('PUT', path, body); },
  patch(path, body) { return this._req('PATCH', path, body); },
  del(path)         { return this._req('DELETE', path); },

  async upload(path, formData) {
    const token = this._token();
    if (!token) {
      console.warn(`API: Blocked Upload ${path} - No token found.`);
      return Promise.reject(new Error('Authentication required'));
    }
    const headers = { 'Authorization': `Bearer ${token}` };


    const res = await fetch(API_BASE + path, {
      method: 'POST',
      headers,
      body: formData
    });

    if (!res.ok) {
        let msg = `Upload Error ${res.status}`;
        try { const e = await res.json(); msg = e.message || msg; } catch(_) {}
        throw new Error(msg);
    }
    return await res.json();
  }
};
