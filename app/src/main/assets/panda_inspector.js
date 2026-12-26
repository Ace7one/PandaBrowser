/*
 * PandaBrowser - DevTools Web Inspector (PandaInspector)
 * Copyright (C) 2026 Agnish Chatterjee
 *
 * SPDX-License-Identifier: GPL-3.0-only
 * Lightweight, self-contained, offline Web Inspector for Jetpack Compose WebView.
 */
(function () {
    if (window.__pandaInspector) {
        if (typeof window.__pandaInspectorToggle === 'function') {
            window.__pandaInspectorToggle();
        }
        return;
    }

    var logs = [];
    var networkLogs = [];
    var activeTab = 'console';
    var isInspectActive = false;

    // Hook console
    ['log', 'warn', 'error', 'info'].forEach(function (level) {
        var orig = console[level];
        console[level] = function () {
            var args = Array.prototype.slice.call(arguments);
            logs.push({ level: level, text: args.map(function (a) { try { return typeof a === 'object' ? JSON.stringify(a) : String(a); } catch (e) { return String(a); } }).join(' ') });
            if (orig) orig.apply(console, arguments);
            renderConsole();
        };
    });

    window.addEventListener('error', function (e) {
        logs.push({ level: 'error', text: (e.message || 'Error') + ' at ' + (e.filename || '') + ':' + (e.lineno || 0) });
        renderConsole();
    });

    // Hook fetch & XHR
    if (window.fetch) {
        var origFetch = window.fetch;
        window.fetch = function () {
            var url = arguments[0];
            var options = arguments[1] || {};
            var method = options.method || 'GET';
            var startTime = Date.now();
            return origFetch.apply(this, arguments).then(function (res) {
                networkLogs.push({ method: method, url: String(url), status: res.status, duration: Date.now() - startTime });
                renderNetwork();
                return res;
            }).catch(function (err) {
                networkLogs.push({ method: method, url: String(url), status: 'FAIL', duration: Date.now() - startTime });
                renderNetwork();
                throw err;
            });
        };
    }

    if (window.XMLHttpRequest) {
        var origOpen = XMLHttpRequest.prototype.open;
        var origSend = XMLHttpRequest.prototype.send;
        XMLHttpRequest.prototype.open = function (method, url) {
            this._pandaMethod = method;
            this._pandaUrl = url;
            return origOpen.apply(this, arguments);
        };
        XMLHttpRequest.prototype.send = function () {
            var self = this;
            var startTime = Date.now();
            this.addEventListener('loadend', function () {
                networkLogs.push({ method: self._pandaMethod || 'GET', url: String(self._pandaUrl || ''), status: self.status || 0, duration: Date.now() - startTime });
                renderNetwork();
            });
            return origSend.apply(this, arguments);
        };
    }

    // Create Panel Element
    var root = document.createElement('div');
    root.id = 'panda-inspector-root';
    root.style.cssText = 'position:fixed; bottom:0; left:0; right:0; height:320px; background:#1e1e24; color:#e0e0e0; font-family:monospace; font-size:12px; z-index:999999; display:flex; flex-direction:column; border-top:2px solid #8e44ad; padding-bottom:84px; box-shadow:0 -4px 12px rgba(0,0,0,0.5);';

    root.innerHTML = [
        '<div style="display:flex; background:#2c2c34; border-bottom:1px solid #3c3c44; align-items:center;">',
        '  <button id="pi-tab-console" style="padding:6px 12px; background:#8e44ad; color:#fff; border:none; cursor:pointer;">Console (' + logs.length + ')</button>',
        '  <button id="pi-tab-elements" style="padding:6px 12px; background:transparent; color:#bbb; border:none; cursor:pointer;">Elements</button>',
        '  <button id="pi-tab-network" style="padding:6px 12px; background:transparent; color:#bbb; border:none; cursor:pointer;">Network</button>',
        '  <button id="pi-tab-storage" style="padding:6px 12px; background:transparent; color:#bbb; border:none; cursor:pointer;">Storage</button>',
        '  <span style="flex:1;"></span>',
        '  <button id="pi-close" style="padding:6px 12px; background:#e74c3c; color:#fff; border:none; cursor:pointer; font-weight:bold;">✕</button>',
        '</div>',
        '<div id="pi-body" style="flex:1; overflow-y:auto; padding:8px;"></div>',
        '<div id="pi-footer" style="padding:4px; background:#121214; display:flex;">',
        '  <input id="pi-eval-input" placeholder="JS command..." style="flex:1; background:#222; color:#00ffcc; border:1px solid #444; padding:4px 8px; font-family:monospace;" />',
        '  <button id="pi-eval-btn" style="background:#8e44ad; color:#fff; border:none; padding:4px 12px; margin-left:4px; cursor:pointer;">Run</button>',
        '</div>'
    ].join('');

    document.body.appendChild(root);

    function getEl(id) { return document.getElementById(id); }

    function switchTab(tab) {
        activeTab = tab;
        ['console', 'elements', 'network', 'storage'].forEach(function (t) {
            var btn = getEl('pi-tab-' + t);
            if (btn) btn.style.background = (t === tab) ? '#8e44ad' : 'transparent';
            if (btn) btn.style.color = (t === tab) ? '#fff' : '#bbb';
        });
        if (tab === 'console') renderConsole();
        else if (tab === 'elements') renderElements();
        else if (tab === 'network') renderNetwork();
        else if (tab === 'storage') renderStorage();
    }

    function renderConsole() {
        if (activeTab !== 'console') return;
        var body = getEl('pi-body');
        if (!body) return;
        body.innerHTML = logs.map(function (l) {
            var color = l.level === 'error' ? '#ff6b6b' : (l.level === 'warn' ? '#feca57' : '#e0e0e0');
            return '<div style="color:' + color + '; margin-bottom:4px; word-break:break-all;">[' + l.level.toUpperCase() + '] ' + l.text + '</div>';
        }).join('');
        body.scrollTop = body.scrollHeight;
        var btn = getEl('pi-tab-console');
        if (btn) btn.innerText = 'Console (' + logs.length + ')';
    }

    function renderElements() {
        var body = getEl('pi-body');
        if (!body) return;
        body.innerHTML = '<div style="color:#00ffcc;">DOM Tree Preview:</div><pre style="white-space:pre-wrap; color:#aaa; font-size:11px;">' +
            escapeHtml(document.documentElement.outerHTML.substring(0, 3000)) + '...</pre>';
    }

    function renderNetwork() {
        if (activeTab !== 'network') return;
        var body = getEl('pi-body');
        if (!body) return;
        body.innerHTML = networkLogs.map(function (n) {
            var col = n.status === 200 ? '#2ecc71' : '#e74c3c';
            return '<div style="margin-bottom:4px;"><span style="color:#9b59b6; font-weight:bold;">' + n.method + '</span> <span style="color:' + col + ';">' + n.status + '</span> ' + escapeHtml(n.url) + ' (' + n.duration + 'ms)</div>';
        }).join('');
    }

    function renderStorage() {
        var body = getEl('pi-body');
        if (!body) return;
        var html = '<div style="color:#f39c12; font-weight:bold;">Local Storage:</div>';
        try {
            for (var i = 0; i < localStorage.length; i++) {
                var k = localStorage.key(i);
                html += '<div style="color:#ddd; margin-left:8px;">' + escapeHtml(k) + ' = ' + escapeHtml(localStorage.getItem(k)) + '</div>';
            }
        } catch (e) {}
        html += '<div style="color:#f39c12; font-weight:bold; margin-top:8px;">Cookies:</div>';
        html += '<div style="color:#ddd; margin-left:8px;">' + escapeHtml(document.cookie || '(none)') + '</div>';
        body.innerHTML = html;
    }

    function escapeHtml(str) {
        return String(str).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
    }

    getEl('pi-tab-console').onclick = function () { switchTab('console'); };
    getEl('pi-tab-elements').onclick = function () { switchTab('elements'); };
    getEl('pi-tab-network').onclick = function () { switchTab('network'); };
    getEl('pi-tab-storage').onclick = function () { switchTab('storage'); };
    getEl('pi-close').onclick = function () { window.__pandaInspectorToggle(); };

    getEl('pi-eval-btn').onclick = function () {
        var input = getEl('pi-eval-input');
        if (!input || !input.value) return;
        var cmd = input.value;
        input.value = '';
        logs.push({ level: 'info', text: '> ' + cmd });
        try {
            var res = eval(cmd);
            logs.push({ level: 'info', text: '< ' + (typeof res === 'object' ? JSON.stringify(res) : String(res)) });
        } catch (err) {
            logs.push({ level: 'error', text: '< Error: ' + err.message });
        }
        renderConsole();
    };

    window.__pandaInspectorToggle = function () {
        if (root.style.display === 'none') {
            root.style.display = 'flex';
            return "ON";
        } else {
            root.style.display = 'none';
            return "OFF";
        }
    };

    window.__pandaInspector = root;
    switchTab('console');
})();
