(function () {
  var STORAGE_KEY = 'theme';

  function getPreferredTheme() {
    var stored = localStorage.getItem(STORAGE_KEY);
    if (stored === 'dark' || stored === 'light') return stored;
    return window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light';
  }

  function applyTheme(theme) {
    document.documentElement.setAttribute('data-theme', theme);
  }

  function updateToggleButtons(theme) {
    document.querySelectorAll('[data-theme-toggle]').forEach(function (btn) {
      btn.textContent = theme === 'dark' ? '☀️' : '🌙';
      btn.setAttribute('aria-label', theme === 'dark' ? 'Switch to light mode' : 'Switch to dark mode');
    });
  }

  function toggleTheme() {
    var next = document.documentElement.getAttribute('data-theme') === 'dark' ? 'light' : 'dark';
    localStorage.setItem(STORAGE_KEY, next);
    applyTheme(next);
    updateToggleButtons(next);
  }

  applyTheme(getPreferredTheme());

  document.addEventListener('click', function (e) {
    if (e.target.closest('[data-theme-toggle]')) toggleTheme();
  });

  document.addEventListener('DOMContentLoaded', function () {
    updateToggleButtons(document.documentElement.getAttribute('data-theme'));
  });

  window.addEventListener('pageshow', function () {
    var theme = getPreferredTheme();
    applyTheme(theme);
    updateToggleButtons(theme);
  });
})();