# Yandex Disk API - Автоматизированные Тесты

Автоматизированное тестирование REST API Яндекс.Диска с использованием **RestAssured**, **JUnit 5**, **Allure** и **Maven**.

## Описание проекта

Проект содержит 133 автоматизированных теста для проверки функциональности Yandex Disk API:
- **Управление ресурсами**: создание, копирование, перемещение, удаление файлов и папок
- **Корзина**: перемещение в корзину, восстановление, очистка
- **Публичные ресурсы**: публикация, получение ссылок, сохранение публичных файлов
- **Операции**: отслеживание статуса асинхронных операций
- **Загрузка**: загрузка файлов из URL

📄 **Подробное описание тест-кейсов**: см. [TEST_CASES.md](TEST_CASES.md)

## Требования

- **JDK 17+** ([скачать](https://adoptium.net/))
- **Maven 3.8+** ([скачать](https://maven.apache.org/download.cgi))
- **Allure** (опционально, для красивых отчётов)

**Установка Allure:**

**macOS:**
```bash
brew install allure
```

**Linux:**
```bash
# Скачать и установить вручную
wget https://github.com/allure-framework/allure2/releases/download/2.25.0/allure-2.25.0.tgz
tar -zxvf allure-2.25.0.tgz
sudo mv allure-2.25.0 /opt/allure
export PATH=$PATH:/opt/allure/bin
```

**Windows:**
```powershell
# Используя Scoop
scoop install allure
```

**Проверка установки:**
```bash
java -version
mvn -version
allure --version
```

## Конфигурация

### 1. Настройка OAuth токенов

**⚠️ ВАЖНО**: Для запуска тестов необходимы OAuth токены Яндекс.Диска.

#### Получение токена:
1. Перейти на https://yandex.ru/dev/disk/poligon/, нажать `Получить OAuth токен`
2. Подтвердить получение на открывшейся странице, скопировать токен после перенаправления обратно на полигон. 
3. Создать второй аккаунт для тестирования отсутствия доступов (опционально)

#### Настройка через переменные окружения (рекомендуется):

**Linux / macOS:**
```bash
export YANDEX_OAUTH_TOKEN="ваш_токен_здесь"
export YANDEX_OAUTH_TOKEN_NO_ACCESS="токен_другого_аккаунта"  # Опционально
```

**Windows (Command Prompt):**
```cmd
set YANDEX_OAUTH_TOKEN=ваш_токен_здесь
set YANDEX_OAUTH_TOKEN_NO_ACCESS=токен_другого_аккаунта
```

**Windows (PowerShell):**
```powershell
$env:YANDEX_OAUTH_TOKEN="ваш_токен_здесь"
$env:YANDEX_OAUTH_TOKEN_NO_ACCESS="токен_другого_аккаунта"
```

#### Или через файл `src/test/resources/local.properties`:

Отредактируйте файл и замените плейсхолдеры на реальные значения:
```properties
oauth_token_valid=${YANDEX_OAUTH_TOKEN}
oauth_token_no_access=${YANDEX_OAUTH_TOKEN_NO_ACCESS}
```

**Примечание**: Публичные ресурсы (файлы и папки) создаются автоматически при запуске соответствующих тестов и удаляются после их завершения. Дополнительная настройка не требуется.

## Запуск тестов

```bash
mvn clean test
```

**Примечание**: При первом запуске тестов на пользователе, часть из них 

## Просмотр результатов

После запуска тестов результаты можно посмотреть двумя способами:

### Вариант 1: Maven Surefire Report (простой HTML отчёт)

**Сгенерировать отчёт:**
```bash
mvn surefire-report:report
```

**Открыть отчёт в браузере:**

**Linux:**
```bash
xdg-open target/site/surefire-report.html
```

**macOS:**
```bash
open target/site/surefire-report.html
```

**Windows:**
```cmd
start target\site\surefire-report.html
```

**Что показывает**:
- Общая статистика (passed/failed/skipped)
- Список всех тестовых классов
- Время выполнения
- Сообщения об ошибках

### Вариант 2: Allure Report (интерактивный отчёт с графиками) ⭐

```bash
# Сгенерировать и открыть отчёт (автоматически откроется в браузере)
allure serve allure-results
```

**Что показывает**:
- 📊 Дашборд с графиками и статистикой
- 📈 Тренды выполнения
- 🎯 Группировка по Features/Epics/Severity
- ⏱️ Timeline выполнения
- 📝 Подробные логи и вложения для каждого теста
- 🔍 История выполнения тестов

**Остановка Allure сервера:**

**Linux / macOS:**
```bash
# Нажать Ctrl+C в терминале или:
pkill -f "allure.*serve"
```

**Windows:**
```cmd
# Нажать Ctrl+C в терминале
```

## Структура проекта

```
autotests/
├── pom.xml                              # Maven конфигурация
├── README.md                            # Этот файл
├── TEST_CASES.md                        # Подробное описание тест-кейсов
├── allure-results/                      # Результаты Allure (генерируется)
├── target/
│   ├── site/surefire-report.html       # Maven HTML отчёт
│   └── surefire-reports/               # XML отчёты Surefire
└── src/test/
    ├── java/com/example/api/
    │   ├── base/
    │   │   └── BaseTest.java           # Базовый класс для тестов
    │   ├── config/
    │   │   └── LocalConfig.java        # Конфигурация
    │   ├── tests/
    │   │   ├── disk/                   # Тесты метаданных диска
    │   │   ├── resources/              # Тесты ресурсов
    │   │   ├── trash/                  # Тесты корзины
    │   │   ├── publicres/              # Тесты публичных ресурсов
    │   │   └── operations/             # Тесты операций
    │   └── utils/
    │       └── TestDataManager.java    # Утилиты для тестовых данных
    └── resources/
        └── local.properties            # Локальная конфигурация
```

## Статистика тестов

- **Всего тестов**: 133
- **Активных**: 120 (100% проходят успешно ✅)
- **Пропущенных**: 13 (требуют специальных условий)

### Покрытие по категориям:

| Категория | Кол-во тестов | Описание |
|-----------|---------------|----------|
| Resources | 45 | Создание, копирование, перемещение, удаление, обновление |
| Trash | 20 | Корзина: перемещение, восстановление, очистка |
| Public Resources | 18 | Публикация, получение ссылок, сохранение |
| Operations | 5 | Отслеживание статуса операций |
| Disk Metadata | 4 | Получение информации о диске |
| Upload from URL | 7 | Загрузка файлов из внешних URL |

### Приоритеты тестов:

- **P0 (BLOCKER)**: 89 тестов - критичная функциональность
- **P1 (CRITICAL)**: 41 тест - важная функциональность
- **P2 (MAJOR)**: 3 теста - дополнительная функциональность


## Troubleshooting

### Ошибка: "oauth_token_valid is not configured"
Убедитесь, что OAuth токен настроен через переменную окружения или в `local.properties`.

### Ошибка: "Connection timeout"
Проверьте доступ к `https://cloud-api.yandex.net` и увеличьте таймаут если нужно.

### Тесты падают с 401 Unauthorized
Проверьте срок действия OAuth токена (истекает через некоторое время).

## CI/CD интеграция

### GitHub Actions пример:
```yaml
name: Yandex Disk API Tests
on: [push, pull_request]
jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - uses: actions/setup-java@v3
        with:
          java-version: '17'
      - name: Run tests
        env:
          YANDEX_OAUTH_TOKEN: ${{ secrets.YANDEX_OAUTH_TOKEN }}
        run: mvn test
      - name: Generate Allure report
        if: always()
        run: |
          curl -o allure-2.25.0.tgz -L https://github.com/allure-framework/allure2/releases/download/2.25.0/allure-2.25.0.tgz
          tar -zxvf allure-2.25.0.tgz
          ./allure-2.25.0/bin/allure generate allure-results --clean -o allure-report
      - name: Upload Allure report
        uses: actions/upload-artifact@v3
        if: always()
        with:
          name: allure-report
          path: allure-report/
```

## Зависимости

| Библиотека | Версия | Назначение |
|-----------|---------|------------|
| JUnit 5 | 5.10.1 | Фреймворк для тестирования |
| RestAssured | 5.4.0 | HTTP клиент для API тестов |
| Allure | 2.25.0 | Генерация отчётов |
| Jackson | 2.16.0 | JSON обработка |
| SLF4J/Logback | 2.0.9/1.4.14 | Логирование |

---
