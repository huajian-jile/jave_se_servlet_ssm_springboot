async function apiGet(path) {
  const r = await fetch(path);
  if (!r.ok) throw new Error(await r.text());
  return await r.json();
}

async function apiJson(method, path, body) {
  const r = await fetch(path, {
    method,
    headers: { "Content-Type": "application/json" },
    body: body == null ? null : JSON.stringify(body)
  });
  if (!r.ok) throw new Error(await r.text());
  const t = await r.text();
  return t ? JSON.parse(t) : null;
}

function $(id) { return document.getElementById(id); }

function showError(e) {
  const el = $("error");
  if (!el) return;
  el.textContent = (e && e.message) ? e.message : String(e);
}

function clearError() {
  const el = $("error");
  if (!el) return;
  el.textContent = "";
}

