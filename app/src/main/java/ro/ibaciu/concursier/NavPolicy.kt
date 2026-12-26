package ro.ibaciu.concursier

/**
 * Where a main-frame navigation goes.
 *
 * concursier.ro stays in-app so adblocking applies. Every other
 * http/https main-frame navigation is an organizer / entry page
 * (ASUS campaign, Gleam form, affiliate redirect, social login…)
 * and opens in the browser: those pages broke white in-app because
 * the blocklist contains gleam.io / 2performant.com, third-party
 * cookies are off, and popups/multiple windows are disabled —
 * all deliberate for concursier.ro, all fatal for entry forms.
 * Subframe (iframe) loads never reach this policy.
 */
object NavPolicy {
    fun isInternalHost(host: String?): Boolean {
        if (host.isNullOrBlank()) return false
        val h = host.lowercase().trimEnd('.')
        return h == "concursier.ro" || h.endsWith(".concursier.ro")
    }

    /** Default start page: free contests (no purchase / receipt). */
    const val START_URL = "https://concursier.ro/concurs-gratis"

    fun isFreeContestsPage(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val path = url.substringBefore('?').substringBefore('#')
            .trimEnd('/')
        return path == START_URL || path == "https://www.concursier.ro/concurs-gratis"
    }

    /**
     * Apply the "altele" (other platforms) filter once at app start.
     * The site has SEO subpages for facebook/instagram but none for
     * altele, and the filter is client-side state, so click the real
     * platform checkbox in the DOM instead of guessing a query param.
     * Only controls containing a checkbox qualify, so the removable
     * "altele ×" selected-filter chip is never clicked (that would
     * clear the filter). If the filter panel is not in the DOM yet,
     * open it, tick altele, then close/apply it. Retries cover SPA
     * hydration; already-selected is a no-op.
     */
    val defaultFilterJs: String = """
        (function(){
          if (window.__concursierDefaultFilter) return;
          window.__concursierDefaultFilter = true;
          var tries = 0, opened = false;
          function norm(s){ return (s||'').trim().toLowerCase(); }
          function alteleControl(){
            var els = document.querySelectorAll(
              'label,button,[role="checkbox"],[role="button"]');
            for (var i=0;i<els.length;i++){
              var el = els[i];
              if (norm(el.textContent) !== 'altele') continue;
              var box = el.querySelector &&
                el.querySelector('input[type="checkbox"]');
              if (box || el.getAttribute('role') === 'checkbox' ||
                  el.querySelector('[role="checkbox"]')) {
                return {el: el, box: box};
              }
            }
            return null;
          }
          function isSelected(c){
            if (c.box && c.box.checked) return true;
            if (c.el.getAttribute('aria-checked') === 'true') return true;
            var inner = c.el.querySelector &&
              c.el.querySelector('[aria-checked="true"]');
            return !!inner;
          }
          function clickEl(el){
            el.dispatchEvent(new MouseEvent('mousedown',{bubbles:true}));
            el.dispatchEvent(new MouseEvent('mouseup',{bubbles:true}));
            el.click();
          }
          function closePanel(){
            var els = document.querySelectorAll('button,[role="button"]');
            var fallback = null;
            for (var i=0;i<els.length;i++){
              var t = norm(els[i].textContent);
              var a = norm(els[i].getAttribute('aria-label'));
              if (/^(aplic|vezi|arat|gata)/.test(t)) { clickEl(els[i]); return; }
              if (t === '×' || t === 'x' || a.indexOf('nchide') >= 0 ||
                  a === 'close') fallback = els[i];
            }
            if (fallback) clickEl(fallback);
          }
          function openPanel(){
            var els = document.querySelectorAll('button,[role="button"],a');
            for (var i=0;i<els.length;i++){
              var t = norm(els[i].textContent);
              var a = norm(els[i].getAttribute('aria-label'));
              if (t.indexOf('filtre') >= 0 || a.indexOf('filtre') >= 0 ||
                  a.indexOf('filter') >= 0) { clickEl(els[i]); return true; }
            }
            return false;
          }
          var timer = setInterval(function(){
            tries++;
            var c = alteleControl();
            if (c) {
              if (!isSelected(c)) clickEl(c.box || c.el);
              clearInterval(timer);
              if (opened) setTimeout(closePanel, 350);
              return;
            }
            if (!opened && tries >= 8) opened = openPanel();
            if (tries >= 40) clearInterval(timer);
          }, 300);
        })();
    """.trimIndent()

    /** True = hand to the browser instead of loading in the WebView. */
    fun openExternal(scheme: String?, host: String?, isMainFrame: Boolean): Boolean {
        if (!isMainFrame) return false
        return when (scheme?.lowercase()) {
            "http", "https" -> !isInternalHost(host)
            else -> true // tel:, mailto:, intent:, market:, …
        }
    }
}
