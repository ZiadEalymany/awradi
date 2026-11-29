# Awradi 1.0.0

Release candidate: native exact alarms, boot rescheduling, offline Arabic UI.

Configure repository Actions secrets `AWRADI_KEYSTORE_BASE64`, `AWRADI_STORE_PASSWORD`, `AWRADI_KEY_ALIAS`, `AWRADI_KEY_PASSWORD` using an owner-controlled Android signing keystore. Never commit the keystore. Preserve the key securely for future updates. Run Build Awradi APK and download `awradi-release-1.0.0` after signing succeeds. The debug artifact is for testing only. A differently signed APK cannot replace an existing debug install; export/record data before uninstalling. Verify notification permission, exact alarms, battery restrictions, reboot and locked-screen delivery before distributing.
