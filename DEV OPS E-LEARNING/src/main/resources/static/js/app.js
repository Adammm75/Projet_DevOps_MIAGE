/* ISMS — comportements communs à toutes les pages */
(function () {
    'use strict';

    // ------------------------------------------------------------------
    // 1. Jeton CSRF
    //    Spring Security protège toutes les requêtes POST/PUT/PATCH/DELETE.
    //    Les formulaires Thymeleaf (th:action) reçoivent le jeton automatiquement ;
    //    on le transmet aussi aux appels fetch() et aux formulaires créés en JS.
    // ------------------------------------------------------------------
    var tokenMeta = document.querySelector('meta[name="_csrf"]');
    var headerMeta = document.querySelector('meta[name="_csrf_header"]');
    var paramMeta = document.querySelector('meta[name="_csrf_parameter"]');
    var csrfToken = tokenMeta ? tokenMeta.getAttribute('content') : null;
    var csrfHeader = headerMeta ? headerMeta.getAttribute('content') : 'X-CSRF-TOKEN';
    var csrfParam = paramMeta ? paramMeta.getAttribute('content') : '_csrf';
    var SAFE = /^(GET|HEAD|OPTIONS|TRACE)$/i;

    function sameOrigin(url) {
        try {
            return new URL(url, window.location.href).origin === window.location.origin;
        } catch (e) {
            return true;
        }
    }

    if (csrfToken && window.fetch) {
        var nativeFetch = window.fetch.bind(window);
        window.fetch = function (input, init) {
            init = init || {};
            var method = (init.method || (input && input.method) || 'GET');
            var url = typeof input === 'string' ? input : (input && input.url) || '';
            if (!SAFE.test(method) && sameOrigin(url)) {
                var headers = new Headers(init.headers || (input && input.headers) || {});
                if (!headers.has(csrfHeader)) headers.set(csrfHeader, csrfToken);
                init.headers = headers;
                if (!init.credentials) init.credentials = 'same-origin';
            }
            return nativeFetch(input, init);
        };
    }

    function ensureCsrfField(form) {
        if (!csrfToken || !form || !form.getAttribute) return;
        var method = (form.getAttribute('method') || 'get').toUpperCase();
        if (method !== 'POST' || !sameOrigin(form.getAttribute('action') || window.location.href)) return;
        if (form.querySelector('input[name="' + csrfParam + '"]')) return;
        var input = document.createElement('input');
        input.type = 'hidden';
        input.name = csrfParam;
        input.value = csrfToken;
        form.appendChild(input);
    }

    // Formulaires soumis par l'utilisateur
    document.addEventListener('submit', function (e) { ensureCsrfField(e.target); }, true);
    // Formulaires soumis par programme (form.submit() ne déclenche pas l'évènement submit)
    var nativeSubmit = HTMLFormElement.prototype.submit;
    HTMLFormElement.prototype.submit = function () {
        ensureCsrfField(this);
        return nativeSubmit.call(this);
    };

    // ------------------------------------------------------------------
    // 2. Barre latérale sur mobile
    // ------------------------------------------------------------------
    document.addEventListener('click', function (e) {
        if (e.target.closest('[data-sidebar-toggle]')) {
            document.body.classList.toggle('sidebar-open');
        } else if (e.target.closest('.sidebar-backdrop')) {
            document.body.classList.remove('sidebar-open');
        }
    });
    document.addEventListener('keydown', function (e) {
        if (e.key === 'Escape') document.body.classList.remove('sidebar-open');
    });

    // ------------------------------------------------------------------
    // 3. Afficher / masquer un mot de passe
    // ------------------------------------------------------------------
    document.addEventListener('click', function (e) {
        var btn = e.target.closest('.toggle-visibility');
        if (!btn) return;
        var input = btn.parentElement.querySelector('input');
        if (!input) return;
        var show = input.type === 'password';
        input.type = show ? 'text' : 'password';
        btn.setAttribute('aria-label', show ? 'Masquer le mot de passe' : 'Afficher le mot de passe');
        var icon = btn.querySelector('.bi');
        if (icon) {
            icon.classList.toggle('bi-eye', !show);
            icon.classList.toggle('bi-eye-slash', show);
        }
    });

    // ------------------------------------------------------------------
    // 4. Confirmation déclarative : <button data-confirm="Supprimer ?">
    // ------------------------------------------------------------------
    document.addEventListener('click', function (e) {
        var el = e.target.closest('[data-confirm]');
        if (el && !window.confirm(el.getAttribute('data-confirm'))) {
            e.preventDefault();
            e.stopImmediatePropagation();
        }
    }, true);

    // ------------------------------------------------------------------
    // 5. Messages de succès : disparition automatique après quelques secondes
    // ------------------------------------------------------------------
    window.addEventListener('load', function () {
        document.querySelectorAll('.flash-stack .alert-success, .flash-stack .alert-info').forEach(function (alert) {
            setTimeout(function () {
                if (window.bootstrap && bootstrap.Alert) bootstrap.Alert.getOrCreateInstance(alert).close();
            }, 6000);
        });
        if (window.bootstrap && bootstrap.Tooltip) {
            document.querySelectorAll('[data-bs-toggle="tooltip"]').forEach(function (el) {
                bootstrap.Tooltip.getOrCreateInstance(el);
            });
        }
    });

    // ------------------------------------------------------------------
    // 6. Utilitaire d'échappement HTML pour les scripts des pages
    // ------------------------------------------------------------------
    window.escapeHtml = function (value) {
        return String(value == null ? '' : value)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
    };
})();
