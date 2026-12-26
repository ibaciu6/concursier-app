package ro.ibaciu.concursier

fun main() {
    AdBlocker.load(
        ("googlesyndication.com\ndoubleclick.net\nconcursier.ro\n" +
            "gleam.io\n2performant.com\n").byteInputStream()
    )
    check(AdBlocker.isBlocked("pagead2.googlesyndication.com"))
    check(AdBlocker.isBlocked("googleads.g.doubleclick.net"))
    check(!AdBlocker.isBlocked("concursier.ro")) { "first party allowlisted" }
    check(!AdBlocker.isBlocked("www.concursier.ro"))
    // Entry platform + affiliate redirect allowlisted (white ASUS page).
    check(!AdBlocker.isBlocked("gleam.io"))
    check(!AdBlocker.isBlocked("app.gleam.io"))
    check(!AdBlocker.isBlocked("event.2performant.com"))
    // NavPolicy: concursier in-app, organizer pages to browser.
    check(!NavPolicy.openExternal("https", "concursier.ro", isMainFrame = true))
    check(!NavPolicy.openExternal("https", "www.concursier.ro", isMainFrame = true))
    check(NavPolicy.openExternal("https", "www.asus.com", isMainFrame = true))
    check(NavPolicy.openExternal("https", "gleam.io", isMainFrame = true))
    check(NavPolicy.openExternal("https", "event.2performant.com", isMainFrame = true))
    check(NavPolicy.openExternal("tel", null, isMainFrame = true))
    check(!NavPolicy.openExternal("https", "www.asus.com", isMainFrame = false)) {
        "subframe embeds stay"
    }
    // Default start: free contests page, altele filter once.
    check(NavPolicy.START_URL == "https://concursier.ro/concurs-gratis")
    check(NavPolicy.isFreeContestsPage(NavPolicy.START_URL))
    check(NavPolicy.isFreeContestsPage("https://concursier.ro/concurs-gratis/"))
    check(NavPolicy.isFreeContestsPage("https://www.concursier.ro/concurs-gratis?x=1"))
    check(!NavPolicy.isFreeContestsPage("https://concursier.ro/"))
    check(!NavPolicy.isFreeContestsPage("https://concursier.ro/concurs-gratis/instagram"))
    check(!NavPolicy.isFreeContestsPage(null))
    check(NavPolicy.defaultFilterJs.contains("altele"))
    check(NavPolicy.defaultFilterJs.contains("checkbox"))
    check(!NavPolicy.isInternalHost("evilconcursier.ro"))
    check(!NavPolicy.isInternalHost("concursier.ro.evil.com"))
    check(!AdBlocker.isBlocked("example.com"))
    check(!AdBlocker.isBlocked(null))
    // Cosmetic: first-party PUBLICITATE banner + fixed Newsletter tab.
    check(AdBlocker.cosmeticJs.contains("publicitate"))
    check(AdBlocker.cosmeticJs.contains("newsletter"))
    check(AdBlocker.cosmeticJs.contains("MutationObserver"))
    println("AdBlockerTest OK")
}
