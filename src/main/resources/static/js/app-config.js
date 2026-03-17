/**
 * app-config.js — Loads the single importer/warehouse/retail IDs
 */
window.AppConfig = {
  importer: null,
  warehouse: null,
  retail: null,
  loaded: false,

  async load() {
    if (this.loaded) return;
    try {
      const [i, w, r] = await Promise.all([
        API.get('/importers').catch(() => []),
        API.get('/warehouses').catch(() => []),
        API.get('/retail-stores').catch(() => [])
      ]);
      this.importer  = i[0] || null;
      this.warehouse = w[0] || null;
      this.retail    = r[0] || null;
      this.loaded = true;
    } catch(e) {
      console.warn('AppConfig: could not load entities', e);
    }
  },

  get(ownerType) {
    if (ownerType === 'IMPORTER')  return this.importer;
    if (ownerType === 'WAREHOUSE') return this.warehouse;
    if (ownerType === 'RETAIL')    return this.retail;
    return null;
  }
};
