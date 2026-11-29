# Awradi 1.0.1

Native exact reminders (tested by owner in 1.0.0), light/dark/system appearance and six offline palettes. Appearance settings persist locally. Version code 101.

Configure repository Actions secrets `AWRADI_KEYSTORE_BASE64`, `AWRADI_STORE_PASSWORD`, `AWRADI_KEY_ALIAS`, `AWRADI_KEY_PASSWORD` using an owner-controlled Android signing keystore. Never commit the keystore. Preserve it securely for future updates. Run Build Awradi APK and download `awradi-release-1.0.1` after signing succeeds. The debug artifact is for testing only. A differently signed APK cannot replace an existing debug install; preserve data before uninstalling. Verify all appearance options and notification regression before distribution.
