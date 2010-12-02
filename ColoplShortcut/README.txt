This directory contains COLOPL+ install shortcut app for au one Market.
The shortcut app will be preinstalled on au Android devices later than IS04.

Since the shortcut install is executed as upgrade, the app must be the same with the target app on the followings:

- package name (jp.colopl)
- activity class name with main & launcher intent (StartActivity)
- signing key (../keystore)

This app will firstly load a web page via WebView, then move to target app install page on au one Market.

The firstly loaded web page is currently set to http://i.pl.colopl.jp/pli/auone/android/shortcut/index.htm
(jp.colopl.StartActivity.URI).

The page contains JavaScript to call shortcut app interface (window.shortcutapp.downloadApp(uri)), to launch au one Market app to
navigate to the target app install page.
