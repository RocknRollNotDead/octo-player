# Заметки для Claude: octo-player (форк)

Приложения Android, iPhone, Windows, macOS, Linux. Сервер и веб: отдельный репозиторий `octo`.
Общие правила работы и список задач лежат в `octo/claude/README.md`.

## Где что
- `app/` Android, `desktop/` Windows/macOS/Linux (Compose), `shared/core/` общий код, `ios/` iPhone.
- Переводы: `shared/core/src/commonMain/resources/app/winters/octo/i18n/{en,ru}.json`,
  копии в `fixtures/i18n/` и `ios/Sources/OctoWords/Locales/` (см. `scripts/sync-i18n.py`).
- Список языков: `OFFERED_LOCALES` в `shared/core/.../i18n/OctoLanguage.kt`.
- Проверка английских строк в коде: `python3 scripts/i18n_guard.py --report`.
- Правила русского (из i18n_guard.py): без буквы «ё», кавычки «ёлочки».

## Сборка
`.github/workflows/fork-build.yml`: debug-APK и портативный zip для Windows. Ключи не нужны.
