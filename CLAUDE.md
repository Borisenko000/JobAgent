# JobAgent — контекст проекта для Claude

## Что это

Личный AI-агент для ежедневной рабочей коммуникации через Telegram (iPhone).
Принимает текст и голос, ведёт контекст (Markdown-файлы), управляет задачами и контактами (SQLite),
проводит утренние планёрки, отвечает через GPT-4o.

## Команды

```bash
mvn spring-boot:run          # запуск локально
mvn test                     # тесты
mvn package -DskipTests      # сборка JAR
```

## Структура пакетов

```
src/main/java/job/agent/
  bot/        — TelegramBot, ChatIdFilter, BackupSender
  agent/      — JobAgent (AiServices интерфейс), PromptLoader
  ai/         — VoiceTranscriber
  handler/    — CommandHandler, CallbackHandler, MenuBuilder, TriggerMatcher,
                VoiceMessageHandler, BotReply (sealed interface), CallbackData,
                DocumentAttachment
  service/    — ContextService, TaskService, ContactService, TrashService,
                StandupService, TrashRotationService, SettingService, ZipBuilder
  tools/      — ContextTools, TaskTools, ContactTools, TrashTools  (@Tool методы)
  memory/     — MarkdownReader, MarkdownWriter
  db/
    entity/   — Task, TaskStatus, Contact, ContextLog, Setting,
                SqliteLocalDateTimeConverter
    repository/ — TaskRepository, ContactRepository, ContextLogRepository, SettingRepository
  config/     — BotConfig, AgentConfig, DatabaseConfig
```

## Переменные окружения (.env, не в git)

| Переменная | Описание |
|---|---|
| `TELEGRAM_BOT_TOKEN` | токен бота от @BotFather |
| `TELEGRAM_BOT_USERNAME` | username бота без @ |
| `TELEGRAM_CHAT_ID` | единственный разрешённый chat_id |
| `OPENAI_API_KEY` | ключ OpenAI (GPT-4o + Whisper) |
| `DB_ENCRYPTION_KEY` | пароль шифрования SQLite (SQLCipher AES-256) |
| `DATA_DIR` | путь к папке с .md файлами (локально: `./data/context`, prod: `/data/context`) |

## Архитектурные решения

**Langchain4j:** агент объявлен как Java-интерфейс через `AiServices.builder()`.
@Tool методы — в отдельных классах (ContextTools, TaskTools и т.д.), передаются в builder через `.tools(...)`.

**SQLite/SQLCipher:** Spring auto-config DataSource не используется — кастомный `DatabaseConfig`
создаёт `SQLiteDataSource` с `PRAGMA key` для шифрования. Пароль берётся из env.

**Flyway:** миграции в `resources/db/migration/V1__*.sql`. Применяются автоматически при старте.

**Markdown-хранилище:** все файлы лежат в `${DATA_DIR}/`.
- `permanent.md` — бессрочный контекст, не удаляется автоматически
- `temporary.md` — временный контекст, записи с тегами `[key:snake_case]`
- `trash.md` — записи старше 6 мес (ротация через TrashRotationService)
- `role_profile.md` — роль агента, создаётся пользователем вручную один раз

**Формат записи в temporary.md:**
```
## [2026-04-25] [key:proj_alpha_delay]
Проект Альфа сдвинулся на 2 недели из-за задержки подрядчика.
```

**Фильтрация chat_id:** whitelist в `application.yml` → `bot.allowed-chat-id`.
Любое сообщение не от этого ID — молча игнорируется.

**Триггер планёрки:** ключевое слово "планёрка" (любой регистр, в любом месте фразы)
→ `StandupService.generate()` → промпт из `standup_prompt.txt` + задачи из БД → GPT-4o.

## Telegram — команды и меню

**Постоянная клавиатура (всегда видна под полем ввода):**
```
[📅 Планёрка]  [📁 Контекст]
[👥 Контакты]  [✅ Задачи]
```
Кнопки распознаются через `TriggerMatcher` — то же что текстовые команды `/standup`, `/context`, etc.

**`📁 Контекст` → inline-клавиатура** (редактирует то же сообщение, не спамит чат):
```
[📝 Временный]  [📌 Бессрочный]
[📦 Выгрузка]   [🗑 Корзина]
```

Каждая кнопка → `editMessageText` с содержимым + кнопка `[← Назад]`.

**`[🗑 Корзина]` → вложенное меню:**
```
[🧹 Очистить корзину]  [← Назад]
```
`[🧹 Очистить корзину]` → подтверждение: `[✅ Да, удалить]` / `[❌ Отмена]`.

**`[📦 Выгрузка]` → немедленное действие:**
- Создаёт `backup_YYYY-MM-DD.zip` (см. раздел Бэкап)
- Удаляет предыдущий ZIP из чата (по `message_id` из `settings`)
- Отправляет новый ZIP, сохраняет новый `message_id` в `settings`

**Реализация:**
- `MenuBuilder.java` — строит InlineKeyboardMarkup и ReplyKeyboardMarkup для всех состояний меню
- `CallbackHandler.java` — роутит `callbackQuery.data` на нужный обработчик
- `CommandHandler.java` — маршрутизирует текстовые сообщения через `TriggerMatcher`
- `BotReply` — sealed interface: `Text`, `ContextMenu`, `Edit`, `WithDocument`

## Бэкап (ZipBuilder + BackupSender)

**Структура ZIP:**
```
backup_2026-04-26.zip
├── db/jobagent.db       ← весь SQLite (все таблицы внутри)
├── context/
│   ├── permanent.md
│   ├── temporary.md
│   ├── trash.md
│   └── role_profile.md
└── META.txt             ← дата, версия, инструкция восстановления
```

**Хранение в Telegram:** ZIP загружается на серверы Telegram через Bot API `sendDocument`.
Файл живёт на серверах Telegram — недоступен при падении VPS. Всегда одна актуальная копия:
перед отправкой нового — удаляем старый через `deleteMessage(chat_id, message_id)`.

**`message_id` последнего бэкапа** хранится в таблице `settings`:
```sql
key = 'backup_message_id', value = '12345'
```

**Расписание:** `@Scheduled` ежедневно в 03:00. Также запускается вручную через `[📦 Выгрузка]`.

**Восстановление:** скачать ZIP из Telegram → распаковать → `.db` и `.md` файлы на место → рестарт.

## Промпты

`resources/prompts/system_prompt.txt` — загружается при каждом запросе, содержит роль агента.
`resources/prompts/standup_prompt.txt` — шаблон планёрки, вставляются задачи из БД.

## Безопасность

- `.env`, `*.db`, `data/` — в `.gitignore`
- На VPS: `/data/` chmod 700, `.env` chmod 600
- Без Docker, деплой через systemd (`jobagent.service`)

## Зависимости pom.xml (целевые)

```xml
spring-boot-starter
telegrambots-spring-boot-starter
langchain4j-open-ai
langchain4j-core
sqlite-jdbc
sqlcipher  <!-- нативная библиотека -->
spring-data-jpa
flyway-core
```

## Тесты — что покрывать

Только критичная бизнес-логика:
- `ChatIdFilterTest` — фильтрация по chat_id
- `MarkdownWriterTest` — запись с `[key:...]` тегом, корректная дата
- `TaskRepositoryTest` — интеграционные тесты, сохранить/прочитать из SQLite
- `TrashRotationServiceTest` — записи >6 мес → переезжают в trash.md
- `TaskServiceTest` — статусные переходы задач (активна → заморожена → отменена)
- `TriggerMatcherTest` — параметризованные тесты всех триггеров (планёрка, контекст, задачи и т.д.)
- `CallbackHandlerTest` — каждый `callbackQuery.data` → нужный обработчик
- `ZipBuilderTest` — ZIP содержит все ожидаемые файлы
- `BackupSenderTest` — старый message_id удаляется перед отправкой нового

## Текущая фаза разработки

**Фаза 6 — Deploy (VPS + systemd)**

Все фазы:
1. TG Bot — Telegram Bot (основа) ✅
2. AI Core (GPT-4o + Whisper) ✅
3. Data Layer (SQLite + Flyway + Markdown) ✅
4. Tools (@Tool методы) ✅
5. Features (планёрка, команды, ротация) ✅
6. Deploy (VPS + systemd)
