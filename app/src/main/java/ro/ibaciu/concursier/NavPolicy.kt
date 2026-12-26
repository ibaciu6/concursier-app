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

    /** True = hand to the browser instead of loading in the WebView. */
    fun openExternal(scheme: String?, host: String?, isMainFrame: Boolean): Boolean {
        if (!isMainFrame) return false
        return when (scheme?.lowercase()) {
            "http", "https" -> !isInternalHost(host)
            else -> true // tel:, mailto:, intent:, market:, …
        }
    }
}
