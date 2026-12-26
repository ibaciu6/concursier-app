# Changelog

## [0.1.3] - 2026-12-26
- Start by default on free contests (/concurs-gratis) with the
  "altele" platform filter applied once at app start (real checkbox
  clicked in-page; deep links unchanged, filter stays user-changeable).

## [0.1.2] - 2026-12-26
- Fix white external contest pages (ASUS/Gleam): organizer/entry main-frame links (incl. target=_blank) open in the browser where cookies/popups work; concursier.ro stays in-app adblocked. Allowlist gleam.io + 2performant.com, which the blocklist was killing.

## [0.1.1] - 2026-12-26
- Hide first-party "PUBLICITATE" bottom banner and fixed "Newsletter" tab (cosmetic, label-matched, MutationObserver for SPA injection).

## [0.1.0] - 2026-12-26
- Initial private Android WebView wrapper for concursier.ro with ad/tracker domain blocking (same list as rss-player-app), cosmetic ad-slot hiding, third-party cookies off, popups off, file chooser for receipt uploads, camera only for concursier.ro scanner.
