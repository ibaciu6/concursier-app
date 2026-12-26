package ro.ibaciu.concursier

fun main() {
    AdBlocker.load(
        "googlesyndication.com\ndoubleclick.net\nconcursier.ro\n"
            .byteInputStream()
    )
    check(AdBlocker.isBlocked("pagead2.googlesyndication.com"))
    check(AdBlocker.isBlocked("googleads.g.doubleclick.net"))
    check(!AdBlocker.isBlocked("concursier.ro")) { "first party allowlisted" }
    check(!AdBlocker.isBlocked("www.concursier.ro"))
    check(!AdBlocker.isBlocked("example.com"))
    check(!AdBlocker.isBlocked(null))
    // Cosmetic: first-party PUBLICITATE banner + fixed Newsletter tab.
    check(AdBlocker.cosmeticJs.contains("publicitate"))
    check(AdBlocker.cosmeticJs.contains("newsletter"))
    check(AdBlocker.cosmeticJs.contains("MutationObserver"))
    println("AdBlockerTest OK")
}
