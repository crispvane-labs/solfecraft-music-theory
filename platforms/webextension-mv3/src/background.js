/*
 * Solfecraft: Music Theory — MV3 Background Service Worker
 * Developer: Solfecraft Contributors <contributors@users.noreply.github.com>
 */

const api = typeof browser !== 'undefined' ? browser : (typeof chrome !== 'undefined' ? chrome : null);

if (api?.runtime?.onInstalled) {
  api.runtime.onInstalled.addListener(() => {
    try {
      const res = api.storage?.local?.set({
        mtm_ext_initialized: true,
        mtm_vault_format: 'MTM_SNIPPET_VAULT_V1',
      });
      if (res && typeof res.catch === 'function') {
        res.catch(() => {});
      }
    } catch (_) {
      // ignore storage unavailability cleanly
    }
  });
}
