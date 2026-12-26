package ro.ibaciu.concursier

import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader

/** Domain blocklist (same list as rss-player-app) + cosmetic ad hiding. */
object AdBlocker {
    @Volatile private var domains: Set<String> = emptySet()

    // First-party / functional hosts never blocked, even if listed.
    // gleam.io = contest entry platform (ASUS campaign form),
    // 2performant.com = affiliate redirect to organizer pages.
    // Both are in the blocklist and caused white external pages;
    // external main-frame links now open in the browser (NavPolicy),
    // this keeps embedded/redirected loads working as a fallback.
    private val allowSuffixes = listOf("concursier.ro", "gleam.io", "2performant.com")

    fun load(input: InputStream) {
        val set = HashSet<String>(100_000)
        BufferedReader(InputStreamReader(input)).useLines { lines ->
            lines.forEach { line ->
                val d = line.trim().lowercase()
                if (d.isNotEmpty() && !d.startsWith("#")) set.add(d)
            }
        }
        domains = set
    }

    fun isBlocked(host: String?): Boolean {
        if (host.isNullOrBlank()) return false
        val h = host.lowercase().trimEnd('.')
        if (allowSuffixes.any { h == it || h.endsWith(".$it") }) return false
        var candidate = h
        while (true) {
            if (candidate in domains) return true
            val dot = candidate.indexOf('.')
            if (dot < 0) return false
            candidate = candidate.substring(dot + 1)
            if (!candidate.contains('.')) return candidate in domains
        }
    }

    /**
     * Injected after page load: collapse ad slots the network block emptied,
     * plus first-party promos domain blocking cannot catch — the bottom
     * "PUBLICITATE" banner and the fixed "Newsletter" tab. Matched by exact
     * label text (selectors unknown / SPA-rendered), climbing only to a
     * fixed/sticky or short ancestor so page content is never hidden.
     * A MutationObserver re-runs the scan as the SPA injects them late.
     */
    val cosmeticJs: String = """
        (function(){
          if (window.__concursierCosmetic) { window.__concursierCosmetic(); return; }
          var css = 'ins.adsbygoogle,.adsbygoogle,iframe[src*="googlesyndication"],' +
            'iframe[src*="doubleclick"],div[id^="google_ads"],div[class*="ad-slot"],' +
            'div[class*="adsbygoogle"],.ad-container,.ad-wrapper{display:none!important}';
          var s=document.createElement('style'); s.textContent=css;
          (document.head||document.documentElement).appendChild(s);
          function hide(el){ if(el) el.style.setProperty('display','none','important'); }
          function norm(t){ return (t||'').replace(/[^A-Za-zĂÂÎȘȚăâîșț]/g,'').toLowerCase(); }
          function climb(el){
            var vh = window.innerHeight || 800, best = el, cur = el;
            for (var i=0;i<6 && cur && cur.parentElement;i++){
              cur = cur.parentElement;
              if (cur===document.body || cur===document.documentElement) break;
              var r = cur.getBoundingClientRect();
              if (r.height > vh*0.45) break;
              best = cur;
              var pos = getComputedStyle(cur).position;
              if (pos==='fixed' || pos==='sticky') break;
            }
            return best;
          }
          function scan(){
            var els = document.querySelectorAll('div,span,a,button,aside,section,ins');
            for (var i=0;i<els.length;i++){
              var el = els[i], t = norm(el.textContent);
              if (t==='publicitate') { hide(climb(el)); continue; }
              if (t==='newsletter'){
                var r = el.getBoundingClientRect(), vh = window.innerHeight||800;
                var pos = getComputedStyle(el).position;
                // Only the fixed bottom tab, not newsletter prose/links.
                if (pos==='fixed' || pos==='sticky' || r.bottom > vh-140) hide(climb(el));
              }
            }
          }
          window.__concursierCosmetic = scan;
          scan();
          var n=0, iv=setInterval(function(){ scan(); if(++n>20) clearInterval(iv); }, 500);
          try {
            new MutationObserver(function(){ scan(); })
              .observe(document.documentElement,{childList:true,subtree:true});
          } catch(e){}
        })();
    """.trimIndent()
}
