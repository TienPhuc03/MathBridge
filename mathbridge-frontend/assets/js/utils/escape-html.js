// Lọc dữ liệu trước khi chèn vào HTML (innerHTML) để chặn XSS.
// Gắn vào window vì cả file module lẫn file script thường đều dùng.
window.escapeHtml = function (value) {
  return String(value ?? "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#039;");
};

// Dùng cho href nhận từ người dùng: chỉ cho http/https, chặn "javascript:"
window.safeUrl = function (url) {
  try {
    const { protocol } = new URL(url, window.location.href);
    return /^https?:$/.test(protocol) ? window.escapeHtml(url) : "#";
  } catch {
    return "#";
  }
};
