package ro.ibaciu.concursier

import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader

/** Domain blocklist (same list as rss-player-app) + cosmetic ad hiding. */
object AdBlocker {
    @Volatile private var domains: Set<String> = emptySet()

    // First-party / functional hosts never blocked, even if listed.
    private val allowSuffixes = listOf("concursier.ro")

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

    /** Injected after page load: collapse ad slots the network block emptied. */
    val cosmeticJs: String = """
        (function(){
          var css = 'ins.adsbygoogle,.adsbygoogle,iframe[src*="googlesyndication"],' +
            'iframe[src*="doubleclick"],div[id^="google_ads"],div[class*="ad-slot"],' +
            'div[class*="adsbygoogle"],.ad-container,.ad-wrapper{display:none!important}';
          var s=document.createElement('style'); s.textContent=css;
          (document.head||document.documentElement).appendChild(s);
        })();
    """.trimIndent()
}
