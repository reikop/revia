# Display text catalog

`en.json` maps existing Korean display keys to English. `ko.json` contains Korean display overrides for older bilingual keys. Other Korean keys display unchanged. The generated `UiText.java` is shared by both apps; it has no Android dependency and does not call `Locale.setDefault()`.

After editing a catalog:

```sh
python3 scripts/generate_translations.py
python3 scripts/generate_translations.py --check
python3 scripts/test.py --java /path/to/jdk17/bin/java
python3 -m unittest discover -s tests -p 'test_*.py'
```

Translation is applied only at presentation boundaries. Keep telemetry label arrays, signal IDs, units, service command strings and preference keys stable. Media/user/device strings must not be translated. New languages need an explicit resolver/selector addition and complete coverage; adding a JSON filename alone does not enable a language.

Application labels also live in each app's Android `res/values` (English fallback) and `res/values-ko` resources. UI language overrides are persisted separately in each package's `ui_language` preferences; the system locale is not changed.

The vehicle connection and update views use the dashboard preference. Translate the display label after extracting any control markers. Persisted update and patch states remain unchanged. Use `UiText.status` only for statuses produced by REVIA. The OTA viewer translates matching lines after reading the verified notes.

Phone pages embed `webapp/assets/language.js` and a page-specific English JSON catalog. Call `rvText` on display strings in scripts. Keep storage values and protocol fields independent of the selected language. Test with `node webapp/tests/language.cjs` and `python3 webapp/build.py`.

See [language selection](../docs/LANGUAGES.md) for desktop and mobile installers.
