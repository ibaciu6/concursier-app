# concursier-app

Android wrapper for https://concursier.ro without ads.
WebView + domain adblock (same ~97k list as rss-player-app) + cosmetic
hiding of ad slots. concursier.ro stays in-app so blocking applies;
external organizer/entry links open in the browser (cookies, popups,
Gleam forms break in-app). File chooser kept for receipt uploads.
Links to concursier.ro open in the app. Starts on free contests
(/concurs-gratis) with the "altele" platform filter applied once.

Not affiliated with Concursier. Personal use only.

## Install / update with Obtainium
Add this repository in Obtainium:
https://github.com/ibaciu6/concursier-app

## Releases
VERSION + CHANGELOG bump on main -> CI builds APK and cuts GitHub Release.
Signing secret: `DEBUG_KEYSTORE_BASE64` (concursier-debug.keystore).
