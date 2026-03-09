# Тест-кейсы Yandex Disk API

---

## Оглавление
### Disk (Информация о диске)
- [GET /v1/disk](#get-v1disk)

### Resources (Файлы и папки)
- [GET /v1/disk/resources](#get-v1diskresources)
- [PUT /v1/disk/resources](#put-v1diskresources)
- [DELETE /v1/disk/resources](#delete-v1diskresources)
- [PATCH /v1/disk/resources](#patch-v1diskresources)
- [POST /v1/disk/resources/copy](#post-v1diskresourcescopy)
- [POST /v1/disk/resources/move](#post-v1diskresourcesmove)
- [GET /v1/disk/resources/download](#get-v1diskresourcesdownload)
- [GET /v1/disk/resources/upload](#get-v1diskresourcesupload)
- [POST /v1/disk/resources/upload](#post-v1diskresourcesupload)
- [GET /v1/disk/resources/files](#get-v1diskresourcesfiles)
- [GET /v1/disk/resources/last-uploaded](#get-v1diskresourceslast-uploaded)
- [PUT /v1/disk/resources/publish](#put-v1diskresourcespublish)
- [PUT /v1/disk/resources/unpublish](#put-v1diskresourcesunpublish)
- [GET /v1/disk/resources/public](#get-v1diskresourcespublic)

### Public Resources (Публичные ресурсы)
- [GET /v1/disk/public/resources](#get-v1diskpublicresources)
- [GET /v1/disk/public/resources/download](#get-v1diskpublicresourcesdownload)
- [POST /v1/disk/public/resources/save-to-disk](#post-v1diskpublicresourcessave-to-disk)

### Trash (Корзина)
- [GET /v1/disk/trash/resources](#get-v1disktrashresources)
- [DELETE /v1/disk/trash/resources](#delete-v1disktrashresources)
- [PUT /v1/disk/trash/resources/restore](#put-v1disktrashresourcesrestore)

### Operations (Асинхронные операции)
- [GET /v1/disk/operations/{operation_id}](#get-v1diskoperationsoperation_id)

---

## GET /v1/disk
### Общая информация
- **Авторизация:** OAuth2 (scopes: `cloud_api:disk.info`)
- **Опциональные параметры:** `fields`

### Positive scenarios
#### TC-001: Получить метаданные диска с валидным токеном
**Классификация:** P0 | Positive  
**Endpoint:** `GET /v1/disk`

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`) — scopes: `cloud_api:disk.info`

**Ожидаемый результат:**
- HTTP статус: `200`
- Проверки:
  - Схема ответа: `#/components/schemas/Disk`
  - Поле `$.total_space`: field должно присутствовать и быть int64
  - Поле `$.used_space`: field должно присутствовать и быть int64
  - Поле `$.trash_size`: field должно присутствовать и быть int64
  - Поле `$.system_folders`: field должно присутствовать и быть объектом

#### TC-002: Получить метаданные диска с параметром fields
**Классификация:** P1 | Positive  
**Endpoint:** `GET /v1/disk`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `fields` | `total_space,used_space` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`) — scopes: `cloud_api:disk.info`

**Ожидаемый результат:**
- HTTP статус: `200`
- Проверки:
  - Поле `$.total_space`: field должно присутствовать (выбрано через fields)
  - Поле `$.used_space`: field должно присутствовать (выбрано через fields)


### Authentication tests
#### TC-003: Запрос метаданных диска без токена авторизации
**Классификация:** P0 | Auth  
**Endpoint:** `GET /v1/disk`

**Авторизация:** OAuth2 (`${NONE}`)

**Ожидаемый результат:**
- HTTP статус: `401`
- Проверки:
  - Схема ответа: `#/components/schemas/Error`
  - Поле `$.error`: код ошибки должен присутствовать

#### TC-004: Запрос метаданных диска с недостаточными правами/доступом
**Классификация:** P1 | Auth  
**Endpoint:** `GET /v1/disk`

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_INSUFFICIENT_SCOPE}`)

**Ожидаемый результат:**
- HTTP статус: `403`

---

## GET /v1/disk/resources
### Общая информация
- **Авторизация:** OAuth2 (scopes: `cloud_api:disk.read`)
- **Обязательные параметры:** `path`
- **Опциональные параметры:** `limit`, `offset`, `sort`, `preview_size`, `preview_crop`, `fields`

### Positive scenarios
#### TC-005: Получить метаданные существующего ресурса
**Классификация:** P0 | Positive  
**Endpoint:** `GET /v1/disk/resources`

**Предусловия:**
- Ресурс с путем existing_resource_path должен существовать

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<existing_resource_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`) — scopes: `cloud_api:disk.read`

**Ожидаемый результат:**
- HTTP статус: `200`
- Проверки:
  - Схема ответа: `#/components/schemas/Resource`
  - Поле `$.path`: должно присутствовать
  - Поле `$.type`: должно быть 'file' или 'dir'
  - Поле `$.name`: должно присутствовать
  - Поле `$.created`: должно быть ISO 8601 date-time
  - Поле `$.modified`: должно быть ISO 8601 date-time

#### TC-006: Запрос с параметрами пагинации limit и offset
**Классификация:** P1 | Positive  
**Endpoint:** `GET /v1/disk/resources`

**Предусловия:**
- Ресурс должен быть папкой с множеством вложенных ресурсов

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<existing_folder_path>` |
| `limit` | `10` |
| `offset` | `5` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `200`
- Проверки:
  - Поле `$._embedded.limit`: должно равняться 10
  - Поле `$._embedded.offset`: должно равняться 5


### Authentication tests
#### TC-007: Запрос метаданных ресурса без токена
**Классификация:** P0 | Auth  
**Endpoint:** `GET /v1/disk/resources`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<existing_resource_path>` |

**Авторизация:** OAuth2 (`${NONE}`)

**Ожидаемый результат:**
- HTTP статус: `401`

### Validation tests
#### TC-008: Запрос метаданных ресурса без обязательного параметра path
**Классификация:** P0 | Validation  
**Endpoint:** `GET /v1/disk/resources`

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `400`
- Проверки:
  - Схема ответа: `#/components/schemas/Error`

#### TC-009: Запрос с валидным значением параметра sort из enum
**Классификация:** P1 | Validation  
**Endpoint:** `GET /v1/disk/resources`

**Предусловия:**
- Ресурс должен быть папкой с вложенными ресурсами

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<existing_folder_path>` |
| `sort` | `name` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `200`
- Проверки:
  - Поле `$._embedded.sort`: должно присутствовать в ответе


### Contract tests
#### TC-010: Запрос метаданных несуществующего ресурса
**Классификация:** P1 | Contract  
**Endpoint:** `GET /v1/disk/resources`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<non_existing_resource_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `404`
#### TC-011: Превышение rate limit (слишком много запросов)
**Классификация:** P2 | Contract  
**Endpoint:** `GET /v1/disk/resources`

**Предусловия:**
- Выполнить множество запросов в короткий промежуток времени

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<existing_resource_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `429`

---

## PUT /v1/disk/resources
### Общая информация
- **Авторизация:** OAuth2 (scopes: `cloud_api:disk.write`)
- **Обязательные параметры:** `path`
- **Опциональные параметры:** `fields`

### Positive scenarios
#### TC-012: Создать новую папку с валидным путем
**Классификация:** P0 | Positive  
**Endpoint:** `PUT /v1/disk/resources`

**Предусловия:**
- Папка с путем new_folder_path не должна существовать

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<new_folder_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`) — scopes: `cloud_api:disk.write`

**Ожидаемый результат:**
- HTTP статус: `201`
- Проверки:
  - Схема ответа: `#/components/schemas/Link`
  - Поле `$.href`: URL для получения метаданных созданной папки
  - Поле `$.method`: должно быть 'GET'

#### TC-013: Создать папку с параметром fields
**Классификация:** P2 | Positive  
**Endpoint:** `PUT /v1/disk/resources`

**Предусловия:**
- Папка не должна существовать

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<new_folder_path>` |
| `fields` | `href,method` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `201`
- Проверки:
  - Поле `$.href`: должно присутствовать
  - Поле `$.method`: должно присутствовать


### Authentication tests
#### TC-014: Попытка создать папку без токена авторизации
**Классификация:** P0 | Auth  
**Endpoint:** `PUT /v1/disk/resources`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<new_folder_path>` |

**Авторизация:** OAuth2 (`${NONE}`)

**Ожидаемый результат:**
- HTTP статус: `401`

### Validation tests
#### TC-015: Попытка создать папку без обязательного параметра path
**Классификация:** P0 | Validation  
**Endpoint:** `PUT /v1/disk/resources`

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `400`

### Contract tests
#### TC-016: Попытка создать папку с уже существующим путем
**Классификация:** P1 | Contract  
**Endpoint:** `PUT /v1/disk/resources`

**Предусловия:**
- Папка с путем existing_folder_path уже существует

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<existing_folder_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `409`
#### TC-017: Попытка создать папку при недостатке места на диске
**Классификация:** P2 | Contract  
**Endpoint:** `PUT /v1/disk/resources`

**Предусловия:**
- Диск пользователя должен быть полностью заполнен

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<new_folder_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `507`
- Проверки:
  - Поле `$.error`: код ошибки 'DiskNotFoundError' или 'InsufficientStorageError'

#### TC-018: Попытка создать папку при превышении квоты
**Классификация:** P2 | Contract  
**Endpoint:** `PUT /v1/disk/resources`

**Предусловия:**
- Файлы занимают больше места, чем доступно

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<new_folder_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `403`

---

## DELETE /v1/disk/resources
### Общая информация
- **Авторизация:** OAuth2 (scopes: `cloud_api:disk.write`)
- **Обязательные параметры:** `path`
- **Опциональные параметры:** `permanently`, `force_async`, `md5`, `fields`

### Positive scenarios
#### TC-019: Удалить файл в корзину (синхронно)
**Классификация:** P0 | Positive  
**Endpoint:** `DELETE /v1/disk/resources`

**Предусловия:**
- Файл с путем existing_file_path должен существовать

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<existing_file_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`) — scopes: `cloud_api:disk.write`

**Ожидаемый результат:**
- HTTP статус: `204`
#### TC-020: Удалить непустую папку асинхронно
**Классификация:** P0 | Positive  
**Endpoint:** `DELETE /v1/disk/resources`

**Предусловия:**
- Папка с путем existing_nonempty_folder_path должна существовать и содержать файлы

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<existing_nonempty_folder_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `202`
- Проверки:
  - Схема ответа: `#/components/schemas/Link`
  - Поле `$.href`: URL для проверки статуса операции
  - Поле `$.method`: должно быть 'GET'

#### TC-021: Удалить ресурс асинхронно с force_async=true
**Классификация:** P1 | Positive  
**Endpoint:** `DELETE /v1/disk/resources`

**Предусловия:**
- Ресурс должен существовать

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<existing_file_path>` |
| `force_async` | `true` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `202`
- Проверки:
  - Схема ответа: `#/components/schemas/Link`

#### TC-022: Удалить ресурс навсегда с permanently=true
**Классификация:** P1 | Positive  
**Endpoint:** `DELETE /v1/disk/resources`

**Предусловия:**
- Ресурс должен существовать

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<existing_file_path>` |
| `permanently` | `true` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `204`

### Authentication tests
#### TC-023: Попытка удалить ресурс без токена авторизации
**Классификация:** P0 | Auth  
**Endpoint:** `DELETE /v1/disk/resources`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<existing_file_path>` |

**Авторизация:** OAuth2 (`${NONE}`)

**Ожидаемый результат:**
- HTTP статус: `401`

### Validation tests
#### TC-024: Попытка удалить ресурс без обязательного параметра path
**Классификация:** P0 | Validation  
**Endpoint:** `DELETE /v1/disk/resources`

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `400`
#### TC-025: Попытка удалить папку с параметром md5 (только для файлов)
**Классификация:** P2 | Validation  
**Endpoint:** `DELETE /v1/disk/resources`

**Предусловия:**
- Ресурс должен быть папкой

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<existing_folder_path>` |
| `md5` | `abc123` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `400`

### Contract tests
#### TC-026: Попытка удалить несуществующий ресурс
**Классификация:** P1 | Contract  
**Endpoint:** `DELETE /v1/disk/resources`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<non_existing_resource_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `404`

---

## PATCH /v1/disk/resources
### Общая информация
- **Авторизация:** OAuth2 (scopes: `cloud_api:disk.write`)
- **Обязательные параметры:** `path`
- **Опциональные параметры:** `fields`

### Positive scenarios
#### TC-027: Обновить custom_properties существующего ресурса
**Классификация:** P0 | Positive  
**Endpoint:** `PATCH /v1/disk/resources`

**Предусловия:**
- Ресурс должен существовать

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<existing_resource_path>` |

**Тело запроса** (`application/json`):
```json
{
  "custom_properties": {
    "test_key": "test_value",
    "another_key": "another_value"
  }
}
```

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`) — scopes: `cloud_api:disk.write`

**Ожидаемый результат:**
- HTTP статус: `200`
- Проверки:
  - Схема ответа: `#/components/schemas/Resource`
  - Поле `$.custom_properties.test_key`: должно равняться 'test_value'


### Authentication tests
#### TC-028: Попытка обновить ресурс без токена авторизации
**Классификация:** P0 | Auth  
**Endpoint:** `PATCH /v1/disk/resources`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<existing_resource_path>` |

**Тело запроса** (`application/json`):
```json
{
  "custom_properties": {
    "test_key": "test_value"
  }
}
```

**Авторизация:** OAuth2 (`${NONE}`)

**Ожидаемый результат:**
- HTTP статус: `401`

### Validation tests
#### TC-029: Попытка обновить ресурс без обязательного параметра path
**Классификация:** P0 | Validation  
**Endpoint:** `PATCH /v1/disk/resources`

**Тело запроса** (`application/json`):
```json
{
  "custom_properties": {
    "test_key": "test_value"
  }
}
```

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `400`
#### TC-030: Попытка обновить ресурс без обязательного requestBody
**Классификация:** P0 | Validation  
**Endpoint:** `PATCH /v1/disk/resources`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<existing_resource_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `400`

### Contract tests
#### TC-031: Попытка обновить несуществующий ресурс
**Классификация:** P1 | Contract  
**Endpoint:** `PATCH /v1/disk/resources`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<non_existing_resource_path>` |

**Тело запроса** (`application/json`):
```json
{
  "custom_properties": {
    "test_key": "test_value"
  }
}
```

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `404`

---

## POST /v1/disk/resources/copy
### Общая информация
- **Авторизация:** OAuth2 (scopes: `cloud_api:disk.write`)
- **Обязательные параметры:** `from`, `path`
- **Опциональные параметры:** `overwrite`, `force_async`, `fields`

### Positive scenarios
#### TC-032: Копировать файл синхронно
**Классификация:** P0 | Positive  
**Endpoint:** `POST /v1/disk/resources/copy`

**Предусловия:**
- Файл file_to_copy_from должен существовать
- Путь file_to_copy_to не должен существовать

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `from` | `<file_to_copy_from>` |
| `path` | `<file_to_copy_to>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`) — scopes: `cloud_api:disk.write`

**Ожидаемый результат:**
- HTTP статус: `201`
- Проверки:
  - Схема ответа: `#/components/schemas/Link`

#### TC-033: Копировать непустую папку асинхронно
**Классификация:** P0 | Positive  
**Endpoint:** `POST /v1/disk/resources/copy`

**Предусловия:**
- Папка folder_to_copy_from должна существовать и содержать файлы
- Путь folder_to_copy_to не должен существовать

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `from` | `<folder_to_copy_from>` |
| `path` | `<folder_to_copy_to>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `202`
- Проверки:
  - Схема ответа: `#/components/schemas/Link`
  - Поле `$.href`: URL для проверки статуса операции

#### TC-034: Копировать ресурс асинхронно с force_async=true
**Классификация:** P1 | Positive  
**Endpoint:** `POST /v1/disk/resources/copy`

**Предусловия:**
- Ресурс должен существовать

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `from` | `<file_to_copy_from>` |
| `path` | `<file_to_copy_to>` |
| `force_async` | `true` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `202`
#### TC-035: Копировать ресурс с перезаписью (overwrite=true)
**Классификация:** P1 | Positive  
**Endpoint:** `POST /v1/disk/resources/copy`

**Предусловия:**
- Исходный и целевой ресурсы существуют

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `from` | `<file_to_copy_from>` |
| `path` | `<file_to_copy_to>` |
| `overwrite` | `true` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `201`

### Authentication tests
#### TC-036: Попытка копировать ресурс без токена авторизации
**Классификация:** P0 | Auth  
**Endpoint:** `POST /v1/disk/resources/copy`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `from` | `<file_to_copy_from>` |
| `path` | `<file_to_copy_to>` |

**Авторизация:** OAuth2 (`${NONE}`)

**Ожидаемый результат:**
- HTTP статус: `401`

### Validation tests
#### TC-037: Попытка копировать ресурс без обязательного параметра from
**Классификация:** P0 | Validation  
**Endpoint:** `POST /v1/disk/resources/copy`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<file_to_copy_to>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `400`
#### TC-038: Попытка копировать ресурс без обязательного параметра path
**Классификация:** P0 | Validation  
**Endpoint:** `POST /v1/disk/resources/copy`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `from` | `<file_to_copy_from>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `400`

### Contract tests
#### TC-039: Попытка копировать ресурс в уже существующий путь
**Классификация:** P1 | Contract  
**Endpoint:** `POST /v1/disk/resources/copy`

**Предусловия:**
- Исходный ресурс существует
- Целевой путь уже существует

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `from` | `<file_to_copy_from>` |
| `path` | `<file_to_copy_to>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `409`
#### TC-040: Попытка копировать несуществующий ресурс
**Классификация:** P1 | Contract  
**Endpoint:** `POST /v1/disk/resources/copy`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `from` | `<non_existing_resource_path>` |
| `path` | `<file_to_copy_to>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `404`

---

## POST /v1/disk/resources/move
### Общая информация
- **Авторизация:** OAuth2 (scopes: `cloud_api:disk.write`)
- **Обязательные параметры:** `from`, `path`
- **Опциональные параметры:** `overwrite`, `force_async`, `fields`

### Positive scenarios
#### TC-041: Переместить файл синхронно
**Классификация:** P0 | Positive  
**Endpoint:** `POST /v1/disk/resources/move`

**Предусловия:**
- Файл должен существовать
- Целевой путь не должен существовать

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `from` | `<file_to_move_from>` |
| `path` | `<file_to_move_to>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`) — scopes: `cloud_api:disk.write`

**Ожидаемый результат:**
- HTTP статус: `201`
- Проверки:
  - Схема ответа: `#/components/schemas/Link`

#### TC-042: Переместить непустую папку асинхронно
**Классификация:** P0 | Positive  
**Endpoint:** `POST /v1/disk/resources/move`

**Предусловия:**
- Папка должна существовать и содержать файлы

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `from` | `<folder_to_move_from>` |
| `path` | `<folder_to_move_to>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `202`

### Authentication tests
#### TC-043: Попытка переместить без токена
**Классификация:** P0 | Auth  
**Endpoint:** `POST /v1/disk/resources/move`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `from` | `<file_to_move_from>` |
| `path` | `<file_to_move_to>` |

**Авторизация:** OAuth2 (`${NONE}`)

**Ожидаемый результат:**
- HTTP статус: `401`

### Contract tests
#### TC-044: Попытка переместить в существующий путь
**Классификация:** P1 | Contract  
**Endpoint:** `POST /v1/disk/resources/move`

**Предусловия:**
- Исходный и целевой ресурсы существуют

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `from` | `<file_to_move_from>` |
| `path` | `<file_to_move_to>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `409`

---

## GET /v1/disk/resources/download
### Общая информация
- **Авторизация:** OAuth2 (scopes: `cloud_api:disk.read`)
- **Обязательные параметры:** `path`

### Positive scenarios
#### TC-045: Получить ссылку для скачивания файла
**Классификация:** P0 | Positive  
**Endpoint:** `GET /v1/disk/resources/download`

**Предусловия:**
- Файл должен существовать

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<file_to_download_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`) — scopes: `cloud_api:disk.read`

**Ожидаемый результат:**
- HTTP статус: `200`
- Проверки:
  - Схема ответа: `#/components/schemas/Link`
  - Поле `$.href`: URL для скачивания


### Authentication tests
#### TC-046: Попытка получить ссылку без токена
**Классификация:** P0 | Auth  
**Endpoint:** `GET /v1/disk/resources/download`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<file_to_download_path>` |

**Авторизация:** OAuth2 (`${NONE}`)

**Ожидаемый результат:**
- HTTP статус: `401`

### Contract tests
#### TC-047: Попытка получить ссылку на несуществующий файл
**Классификация:** P1 | Contract  
**Endpoint:** `GET /v1/disk/resources/download`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<non_existing_resource_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `404`

---

## GET /v1/disk/resources/upload
### Общая информация
- **Авторизация:** OAuth2 (scopes: `cloud_api:disk.write`)
- **Обязательные параметры:** `path`
- **Опциональные параметры:** `overwrite`, `fields`

### Positive scenarios
#### TC-048: Получить ссылку для загрузки файла
**Классификация:** P0 | Positive  
**Endpoint:** `GET /v1/disk/resources/upload`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<file_to_upload_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`) — scopes: `cloud_api:disk.write`

**Ожидаемый результат:**
- HTTP статус: `200`
- Проверки:
  - Схема ответа: `#/components/schemas/ResourceUploadLink`
  - Поле `$.href`: URL для загрузки файла
  - Поле `$.method`: должно быть 'PUT'
  - Поле `$.operation_id`: ID операции для отслеживания

#### TC-049: Получить ссылку с перезаписью существующего файла (overwrite=true)
**Классификация:** P1 | Positive  
**Endpoint:** `GET /v1/disk/resources/upload`

**Предусловия:**
- Файл может существовать или нет

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<file_to_upload_path>` |
| `overwrite` | `true` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `200`

### Authentication tests
#### TC-050: Попытка получить ссылку без токена
**Классификация:** P0 | Auth  
**Endpoint:** `GET /v1/disk/resources/upload`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<file_to_upload_path>` |

**Авторизация:** OAuth2 (`${NONE}`)

**Ожидаемый результат:**
- HTTP статус: `401`

### Validation tests
#### TC-051: Попытка получить ссылку без обязательного параметра path
**Классификация:** P0 | Validation  
**Endpoint:** `GET /v1/disk/resources/upload`

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `400`

### Contract tests
#### TC-052: Попытка получить ссылку для существующего файла без overwrite
**Классификация:** P1 | Contract  
**Endpoint:** `GET /v1/disk/resources/upload`

**Предусловия:**
- Файл с путем file_to_upload_path уже существует

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<existing_file_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `409`
#### TC-053: Попытка получить ссылку при недостатке места
**Классификация:** P2 | Contract  
**Endpoint:** `GET /v1/disk/resources/upload`

**Предусловия:**
- Диск пользователя заполнен

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<file_to_upload_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `507`
#### TC-054: Попытка загрузить слишком большой файл
**Классификация:** P2 | Contract  
**Endpoint:** `GET /v1/disk/resources/upload`

**Предусловия:**
- Размер файла превышает лимит тарифа

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<file_to_upload_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `413`
- Проверки:
  - Поле `$.error`: должно быть 'UPLOAD_FILE_SIZE_LIMIT_EXCEEDED'

#### TC-055: Попытка загрузить при превышении месячного лимита трафика
**Классификация:** P2 | Contract  
**Endpoint:** `GET /v1/disk/resources/upload`

**Предусловия:**
- Превышен месячный лимит загрузки

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<file_to_upload_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `423`

---

## POST /v1/disk/resources/upload
### Общая информация
- **Авторизация:** OAuth2 (scopes: `cloud_api:disk.write`)
- **Обязательные параметры:** `path`, `url`
- **Опциональные параметры:** `disable_redirects`, `fields`

### Positive scenarios
#### TC-056: Загрузить файл из URL (асинхронная операция)
**Классификация:** P0 | Positive  
**Endpoint:** `POST /v1/disk/resources/upload`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<file_to_upload_path>` |
| `url` | `<valid_url_for_upload>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`) — scopes: `cloud_api:disk.write`

**Ожидаемый результат:**
- HTTP статус: `202`
- Проверки:
  - Схема ответа: `#/components/schemas/Link`
  - Поле `$.href`: URL для проверки статуса операции
  - Поле `$.method`: должно быть 'GET'

#### TC-057: Загрузить файл с отключением редиректов
**Классификация:** P2 | Positive  
**Endpoint:** `POST /v1/disk/resources/upload`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<file_to_upload_path>` |
| `url` | `<valid_url_for_upload>` |
| `disable_redirects` | `true` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `202`

### Authentication tests
#### TC-058: Попытка загрузить без токена
**Классификация:** P0 | Auth  
**Endpoint:** `POST /v1/disk/resources/upload`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<file_to_upload_path>` |
| `url` | `<valid_url_for_upload>` |

**Авторизация:** OAuth2 (`${NONE}`)

**Ожидаемый результат:**
- HTTP статус: `401`

### Validation tests
#### TC-059: Попытка загрузить без обязательного параметра path
**Классификация:** P0 | Validation  
**Endpoint:** `POST /v1/disk/resources/upload`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `url` | `<valid_url_for_upload>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `400`
#### TC-060: Попытка загрузить без обязательного параметра url
**Классификация:** P0 | Validation  
**Endpoint:** `POST /v1/disk/resources/upload`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<file_to_upload_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `400`
#### TC-061: Попытка загрузить с невалидным URL
**Классификация:** P1 | Validation  
**Endpoint:** `POST /v1/disk/resources/upload`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<file_to_upload_path>` |
| `url` | `not_a_valid_url` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `400`

### Contract tests
#### TC-062: Попытка загрузить в уже существующий путь
**Классификация:** P1 | Contract  
**Endpoint:** `POST /v1/disk/resources/upload`

**Предусловия:**
- Файл с путем file_to_upload_path уже существует

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<existing_file_path>` |
| `url` | `<valid_url_for_upload>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `409`

---

## GET /v1/disk/resources/files
### Общая информация
- **Авторизация:** OAuth2 (scopes: `cloud_api:disk.read`)
- **Опциональные параметры:** `limit`, `media_type`, `offset`, `fields`, `preview_size`, `preview_crop`

### Positive scenarios
#### TC-063: Получить плоский список всех файлов
**Классификация:** P0 | Positive  
**Endpoint:** `GET /v1/disk/resources/files`

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`) — scopes: `cloud_api:disk.read`

**Ожидаемый результат:**
- HTTP статус: `200`
- Проверки:
  - Схема ответа: `#/components/schemas/FilesResourceList`
  - Поле `$.items`: Массив файлов
  - Поле `$.limit`: Лимит
  - Поле `$.offset`: Смещение

#### TC-064: Получить список с пагинацией (limit)
**Классификация:** P1 | Positive  
**Endpoint:** `GET /v1/disk/resources/files`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `limit` | `10` |
| `offset` | `0` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `200`
#### TC-065: Получить список файлов определенного типа (media_type=image)
**Классификация:** P1 | Positive  
**Endpoint:** `GET /v1/disk/resources/files`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `media_type` | `image` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `200`
- Проверки:
  - Поле `$.items`: Все элементы должны быть типа image

#### TC-066: Получить список с выборочными полями (fields)
**Классификация:** P2 | Positive  
**Endpoint:** `GET /v1/disk/resources/files`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `fields` | `items.name,items.size,items.path` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `200`

### Authentication tests
#### TC-067: Попытка получить список без токена
**Классификация:** P0 | Auth  
**Endpoint:** `GET /v1/disk/resources/files`

**Авторизация:** OAuth2 (`${NONE}`)

**Ожидаемый результат:**
- HTTP статус: `401`

---

## GET /v1/disk/resources/last-uploaded
### Общая информация
- **Авторизация:** OAuth2 (scopes: `cloud_api:disk.read`)
- **Опциональные параметры:** `limit`, `media_type`, `fields`, `preview_size`, `preview_crop`

### Positive scenarios
#### TC-068: Получить список последних загруженных файлов
**Классификация:** P0 | Positive  
**Endpoint:** `GET /v1/disk/resources/last-uploaded`

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`) — scopes: `cloud_api:disk.read`

**Ожидаемый результат:**
- HTTP статус: `200`
- Проверки:
  - Схема ответа: `#/components/schemas/LastUploadedResourceList`
  - Поле `$.items`: Массив последних файлов
  - Поле `$.limit`: Лимит

#### TC-069: Получить список с ограничением (limit)
**Классификация:** P1 | Positive  
**Endpoint:** `GET /v1/disk/resources/last-uploaded`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `limit` | `5` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `200`
#### TC-070: Получить последние видео (media_type=video)
**Классификация:** P1 | Positive  
**Endpoint:** `GET /v1/disk/resources/last-uploaded`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `media_type` | `video` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `200`

### Authentication tests
#### TC-071: Попытка получить список без токена
**Классификация:** P0 | Auth  
**Endpoint:** `GET /v1/disk/resources/last-uploaded`

**Авторизация:** OAuth2 (`${NONE}`)

**Ожидаемый результат:**
- HTTP статус: `401`

---

## PUT /v1/disk/resources/publish
### Общая информация
- **Авторизация:** OAuth2 (scopes: `cloud_api:disk.write`)
- **Обязательные параметры:** `path`
- **Опциональные параметры:** `allow_address_access`

### Positive scenarios
#### TC-072: Опубликовать ресурс (без настроек доступа)
**Классификация:** P0 | Positive  
**Endpoint:** `PUT /v1/disk/resources/publish`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<resource_to_publish_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`) — scopes: `cloud_api:disk.write`

**Ожидаемый результат:**
- HTTP статус: `200`
- Проверки:
  - Схема ответа: `#/components/schemas/Link`
  - Поле `$.href`: Ссылка на опубликованный ресурс

#### TC-073: Опубликовать с настройками доступа (пароль, время жизни)
**Классификация:** P1 | Positive  
**Endpoint:** `PUT /v1/disk/resources/publish`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<resource_to_publish_path>` |
| `allow_address_access` | `true` |

**Тело запроса** (`application/json`):
```json
{
  "public_settings": {
    "available_until": 604800,
    "password": "test123",
    "accesses": [
      {
        "macros": ["all"],
        "rights": ["read_with_password"]
      }
    ]
  }
}

```

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `200`

### Authentication tests
#### TC-074: Попытка опубликовать без токена
**Классификация:** P0 | Auth  
**Endpoint:** `PUT /v1/disk/resources/publish`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<resource_to_publish_path>` |

**Авторизация:** OAuth2 (`${NONE}`)

**Ожидаемый результат:**
- HTTP статус: `401`

### Validation tests
#### TC-075: Попытка опубликовать без обязательного параметра path
**Классификация:** P0 | Validation  
**Endpoint:** `PUT /v1/disk/resources/publish`

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `400`

### Contract tests
#### TC-076: Попытка опубликовать несуществующий ресурс
**Классификация:** P1 | Contract  
**Endpoint:** `PUT /v1/disk/resources/publish`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<non_existing_resource_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `404`
#### TC-077: Попытка опубликовать при технических работах
**Классификация:** P2 | Contract  
**Endpoint:** `PUT /v1/disk/resources/publish`

**Предусловия:**
- Технические работы на сервере

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<resource_to_publish_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `423`

---

## PUT /v1/disk/resources/unpublish
### Общая информация
- **Авторизация:** OAuth2 (scopes: `cloud_api:disk.write`)
- **Обязательные параметры:** `path`

### Positive scenarios
#### TC-078: Закрыть публичный доступ к ресурсу
**Классификация:** P0 | Positive  
**Endpoint:** `PUT /v1/disk/resources/unpublish`

**Предусловия:**
- Ресурс должен быть опубликован

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<published_resource_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`) — scopes: `cloud_api:disk.write`

**Ожидаемый результат:**
- HTTP статус: `200`
- Проверки:
  - Схема ответа: `#/components/schemas/Link`
  - Поле `$.href`: Ссылка на ресурс


### Authentication tests
#### TC-079: Попытка закрыть доступ без токена
**Классификация:** P0 | Auth  
**Endpoint:** `PUT /v1/disk/resources/unpublish`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<published_resource_path>` |

**Авторизация:** OAuth2 (`${NONE}`)

**Ожидаемый результат:**
- HTTP статус: `401`

### Validation tests
#### TC-080: Попытка закрыть доступ без обязательного параметра path
**Классификация:** P0 | Validation  
**Endpoint:** `PUT /v1/disk/resources/unpublish`

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `400`

### Contract tests
#### TC-081: Попытка закрыть доступ к несуществующему ресурсу
**Классификация:** P1 | Contract  
**Endpoint:** `PUT /v1/disk/resources/unpublish`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<non_existing_resource_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `404`
#### TC-082: Попытка закрыть доступ при технических работах
**Классификация:** P2 | Contract  
**Endpoint:** `PUT /v1/disk/resources/unpublish`

**Предусловия:**
- Технические работы на сервере

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<published_resource_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `423`

---

## GET /v1/disk/resources/public
### Общая информация
- **Авторизация:** OAuth2 (scopes: `cloud_api:disk.read`)
- **Опциональные параметры:** `limit`, `offset`, `type`, `fields`, `preview_size`, `preview_crop`

### Positive scenarios
#### TC-083: Получить список публичных ресурсов пользователя
**Классификация:** P0 | Positive  
**Endpoint:** `GET /v1/disk/resources/public`

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`) — scopes: `cloud_api:disk.read`

**Ожидаемый результат:**
- HTTP статус: `200`
- Проверки:
  - Схема ответа: `#/components/schemas/PublicResourcesList`
  - Поле `$.items`: Массив публичных ресурсов

#### TC-084: Получить список с пагинацией
**Классификация:** P1 | Positive  
**Endpoint:** `GET /v1/disk/resources/public`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `limit` | `20` |
| `offset` | `0` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `200`
#### TC-085: Получить только файлы (type=file)
**Классификация:** P1 | Positive  
**Endpoint:** `GET /v1/disk/resources/public`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `type` | `file` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `200`

### Authentication tests
#### TC-086: Попытка получить список без токена
**Классификация:** P0 | Auth  
**Endpoint:** `GET /v1/disk/resources/public`

**Авторизация:** OAuth2 (`${NONE}`)

**Ожидаемый результат:**
- HTTP статус: `401`

---

## GET /v1/disk/public/resources
### Общая информация
- **Авторизация:** Не требуется
- **Обязательные параметры:** `public_key`
- **Опциональные параметры:** `path`, `sort`, `limit`, `offset`, `fields`, `preview_size`, `preview_crop`

### Positive scenarios
#### TC-087: Получить метаданные публичного ресурса по ключу
**Классификация:** P0 | Positive  
**Endpoint:** `GET /v1/disk/public/resources`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `public_key` | `<valid_public_key>` |

**Авторизация:** OAuth2 (`${NONE}`)

**Ожидаемый результат:**
- HTTP статус: `200`
- Проверки:
  - Схема ответа: `#/components/schemas/PublicResource`
  - Поле `$.public_key`: Ключ публичного ресурса
  - Поле `$.name`: Имя ресурса

#### TC-088: Получить метаданные файла внутри публичной папки (с параметром path)
**Классификация:** P1 | Positive  
**Endpoint:** `GET /v1/disk/public/resources`

**Предусловия:**
- public_key указывает на публичную папку

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `public_key` | `<valid_public_folder_key>` |
| `path` | `/file.txt` |

**Авторизация:** OAuth2 (`${NONE}`)

**Ожидаемый результат:**
- HTTP статус: `200`
#### TC-089: Получить метаданные публичной папки с содержимым (_embedded)
**Классификация:** P1 | Positive  
**Endpoint:** `GET /v1/disk/public/resources`

**Предусловия:**
- public_key указывает на непустую публичную папку

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `public_key` | `<valid_public_folder_key>` |
| `limit` | `20` |

**Авторизация:** OAuth2 (`${NONE}`)

**Ожидаемый результат:**
- HTTP статус: `200`
- Проверки:
  - Поле `$._embedded`: Объект ResourceList с вложенными ресурсами
  - Поле `$._embedded.items`: Массив вложенных ресурсов


### Validation tests
#### TC-090: Попытка получить метаданные без обязательного параметра public_key
**Классификация:** P0 | Validation  
**Endpoint:** `GET /v1/disk/public/resources`

**Авторизация:** OAuth2 (`${NONE}`)

**Ожидаемый результат:**
- HTTP статус: `400`

### Contract tests
#### TC-091: Попытка получить метаданные по несуществующему ключу
**Классификация:** P1 | Contract  
**Endpoint:** `GET /v1/disk/public/resources`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `public_key` | `invalid_public_key_123` |

**Авторизация:** OAuth2 (`${NONE}`)

**Ожидаемый результат:**
- HTTP статус: `404`

---

## GET /v1/disk/public/resources/download
### Общая информация
- **Авторизация:** Не требуется
- **Обязательные параметры:** `public_key`
- **Опциональные параметры:** `path`

### Positive scenarios
#### TC-092: Получить ссылку для скачивания публичного файла
**Классификация:** P0 | Positive  
**Endpoint:** `GET /v1/disk/public/resources/download`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `public_key` | `<valid_public_file_key>` |

**Авторизация:** OAuth2 (`${NONE}`)

**Ожидаемый результат:**
- HTTP статус: `200`
- Проверки:
  - Схема ответа: `#/components/schemas/Link`
  - Поле `$.href`: URL для скачивания файла
  - Поле `$.method`: должно быть 'GET'

#### TC-093: Скачать файл из публичной папки (с параметром path)
**Классификация:** P1 | Positive  
**Endpoint:** `GET /v1/disk/public/resources/download`

**Предусловия:**
- public_key указывает на публичную папку

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `public_key` | `<valid_public_folder_key>` |
| `path` | `/photo.png` |

**Авторизация:** OAuth2 (`${NONE}`)

**Ожидаемый результат:**
- HTTP статус: `200`

### Validation tests
#### TC-094: Попытка получить ссылку без обязательного параметра public_key
**Классификация:** P0 | Validation  
**Endpoint:** `GET /v1/disk/public/resources/download`

**Авторизация:** OAuth2 (`${NONE}`)

**Ожидаемый результат:**
- HTTP статус: `400`

### Contract tests
#### TC-095: Попытка получить ссылку по несуществующему ключу
**Классификация:** P1 | Contract  
**Endpoint:** `GET /v1/disk/public/resources/download`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `public_key` | `invalid_public_key_123` |

**Авторизация:** OAuth2 (`${NONE}`)

**Ожидаемый результат:**
- HTTP статус: `404`

---

## POST /v1/disk/public/resources/save-to-disk
### Общая информация
- **Авторизация:** OAuth2 (scopes: `cloud_api:disk.write`)
- **Обязательные параметры:** `public_key`
- **Опциональные параметры:** `path`, `name`

### Positive scenarios
#### TC-096: Сохранить публичный файл в Загрузки (синхронно)
**Классификация:** P0 | Positive  
**Endpoint:** `POST /v1/disk/public/resources/save-to-disk`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `public_key` | `<valid_public_file_key>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`) — scopes: `cloud_api:disk.write`

**Ожидаемый результат:**
- HTTP статус: `201`
- Проверки:
  - Схема ответа: `#/components/schemas/Link`
  - Поле `$.href`: Ссылка на сохраненный файл

#### TC-097: Сохранить публичный файл (асинхронно)
**Классификация:** P0 | Positive  
**Endpoint:** `POST /v1/disk/public/resources/save-to-disk`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `public_key` | `<valid_public_file_key>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `202`
- Проверки:
  - Схема ответа: `#/components/schemas/Link`
  - Поле `$.href`: Ссылка на операцию для отслеживания статуса

#### TC-098: Сохранить файл с пользовательским именем (параметр name)
**Классификация:** P1 | Positive  
**Endpoint:** `POST /v1/disk/public/resources/save-to-disk`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `public_key` | `<valid_public_file_key>` |
| `name` | `my_saved_file.txt` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `201`

### Authentication tests
#### TC-099: Попытка сохранить файл без токена
**Классификация:** P0 | Auth  
**Endpoint:** `POST /v1/disk/public/resources/save-to-disk`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `public_key` | `<valid_public_file_key>` |

**Авторизация:** OAuth2 (`${NONE}`)

**Ожидаемый результат:**
- HTTP статус: `401`

### Validation tests
#### TC-100: Попытка сохранить без обязательного параметра public_key
**Классификация:** P0 | Validation  
**Endpoint:** `POST /v1/disk/public/resources/save-to-disk`

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `400`

### Contract tests
#### TC-101: Попытка сохранить по несуществующему ключу
**Классификация:** P1 | Contract  
**Endpoint:** `POST /v1/disk/public/resources/save-to-disk`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `public_key` | `invalid_public_key_123` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `404`
#### TC-102: Попытка сохранить при недостатке места
**Классификация:** P2 | Contract  
**Endpoint:** `POST /v1/disk/public/resources/save-to-disk`

**Предусловия:**
- Диск пользователя заполнен

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `public_key` | `<valid_public_file_key>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `507`

---

## GET /v1/disk/trash/resources
### Общая информация
- **Авторизация:** OAuth2 (scopes: `cloud_api:disk.read`)
- **Обязательные параметры:** `path`
- **Опциональные параметры:** `sort`, `limit`, `offset`, `fields`, `preview_size`, `preview_crop`

### Positive scenarios
#### TC-103: Получить метаданные ресурса в корзине
**Классификация:** P0 | Positive  
**Endpoint:** `GET /v1/disk/trash/resources`

**Предусловия:**
- Ресурс должен быть в корзине

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<trash_resource_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`) — scopes: `cloud_api:disk.read`

**Ожидаемый результат:**
- HTTP статус: `200`
- Проверки:
  - Схема ответа: `#/components/schemas/Resource`
  - Поле `$.name`: Имя ресурса


### Authentication tests
#### TC-104: Попытка получить метаданные без токена
**Классификация:** P0 | Auth  
**Endpoint:** `GET /v1/disk/trash/resources`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<trash_resource_path>` |

**Авторизация:** OAuth2 (`${NONE}`)

**Ожидаемый результат:**
- HTTP статус: `401`

### Validation tests
#### TC-105: Попытка получить метаданные без обязательного параметра path
**Классификация:** P0 | Validation  
**Endpoint:** `GET /v1/disk/trash/resources`

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `400`

### Contract tests
#### TC-106: Попытка получить метаданные несуществующего ресурса в корзине
**Классификация:** P1 | Contract  
**Endpoint:** `GET /v1/disk/trash/resources`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `trash:/non_existing_resource` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `404`

---

## DELETE /v1/disk/trash/resources
### Общая информация
- **Авторизация:** OAuth2 (scopes: `cloud_api:disk.write`)
- **Опциональные параметры:** `path`, `force_async`

### Positive scenarios
#### TC-107: Удалить отдельный ресурс из корзины (синхронно)
**Классификация:** P0 | Positive  
**Endpoint:** `DELETE /v1/disk/trash/resources`

**Предусловия:**
- Ресурс должен быть в корзине

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<trash_resource_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`) — scopes: `cloud_api:disk.write`

**Ожидаемый результат:**
- HTTP статус: `204`
#### TC-108: Удалить ресурс из корзины (асинхронно)
**Классификация:** P0 | Positive  
**Endpoint:** `DELETE /v1/disk/trash/resources`

**Предусловия:**
- Ресурс должен быть в корзине

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<trash_resource_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `202`
- Проверки:
  - Схема ответа: `#/components/schemas/Link`
  - Поле `$.href`: Ссылка на операцию

#### TC-109: Очистить всю корзину (без параметра path)
**Классификация:** P1 | Positive  
**Endpoint:** `DELETE /v1/disk/trash/resources`

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `204`
#### TC-110: Удалить с принудительной асинхронностью (force_async=true)
**Классификация:** P2 | Positive  
**Endpoint:** `DELETE /v1/disk/trash/resources`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<trash_resource_path>` |
| `force_async` | `true` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `202`

### Authentication tests
#### TC-111: Попытка очистить корзину без токена
**Классификация:** P0 | Auth  
**Endpoint:** `DELETE /v1/disk/trash/resources`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<trash_resource_path>` |

**Авторизация:** OAuth2 (`${NONE}`)

**Ожидаемый результат:**
- HTTP статус: `401`

### Contract tests
#### TC-112: Попытка удалить несуществующий ресурс из корзины
**Классификация:** P1 | Contract  
**Endpoint:** `DELETE /v1/disk/trash/resources`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `trash:/non_existing_resource` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `404`
#### TC-113: Попытка удалить при технических работах
**Классификация:** P2 | Contract  
**Endpoint:** `DELETE /v1/disk/trash/resources`

**Предусловия:**
- Технические работы на сервере

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<trash_resource_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `423`

---

## PUT /v1/disk/trash/resources/restore
### Общая информация
- **Авторизация:** OAuth2 (scopes: `cloud_api:disk.write`)
- **Обязательные параметры:** `path`
- **Опциональные параметры:** `name`, `overwrite`

### Positive scenarios
#### TC-114: Восстановить ресурс из корзины (синхронно)
**Классификация:** P0 | Positive  
**Endpoint:** `PUT /v1/disk/trash/resources/restore`

**Предусловия:**
- Ресурс должен быть в корзине

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<trash_resource_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`) — scopes: `cloud_api:disk.write`

**Ожидаемый результат:**
- HTTP статус: `201`
- Проверки:
  - Схема ответа: `#/components/schemas/Link`
  - Поле `$.href`: Ссылка на восстановленный ресурс

#### TC-115: Восстановить ресурс из корзины (асинхронно)
**Классификация:** P0 | Positive  
**Endpoint:** `PUT /v1/disk/trash/resources/restore`

**Предусловия:**
- Ресурс должен быть в корзине

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<trash_resource_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `202`
- Проверки:
  - Схема ответа: `#/components/schemas/Link`
  - Поле `$.href`: Ссылка на операцию

#### TC-116: Восстановить с переименованием (параметр name)
**Классификация:** P1 | Positive  
**Endpoint:** `PUT /v1/disk/trash/resources/restore`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<trash_resource_path>` |
| `name` | `restored_file.txt` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `201`
#### TC-117: Восстановить с перезаписью существующего (overwrite=true)
**Классификация:** P1 | Positive  
**Endpoint:** `PUT /v1/disk/trash/resources/restore`

**Предусловия:**
- Ресурс может существовать на целевом пути

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<trash_resource_path>` |
| `overwrite` | `true` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `201`

### Authentication tests
#### TC-118: Попытка восстановить без токена
**Классификация:** P0 | Auth  
**Endpoint:** `PUT /v1/disk/trash/resources/restore`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<trash_resource_path>` |

**Авторизация:** OAuth2 (`${NONE}`)

**Ожидаемый результат:**
- HTTP статус: `401`

### Validation tests
#### TC-119: Попытка восстановить без обязательного параметра path
**Классификация:** P0 | Validation  
**Endpoint:** `PUT /v1/disk/trash/resources/restore`

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `400`

### Contract tests
#### TC-120: Попытка восстановить несуществующий ресурс
**Классификация:** P1 | Contract  
**Endpoint:** `PUT /v1/disk/trash/resources/restore`

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `trash:/non_existing_resource` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `404`
#### TC-121: Попытка восстановить когда ресурс уже существует на прежнем месте
**Классификация:** P1 | Contract  
**Endpoint:** `PUT /v1/disk/trash/resources/restore`

**Предусловия:**
- Ресурс уже существует на целевом пути

**Параметры запроса:**

| Параметр | Значение |
|----------|----------|
| `path` | `<trash_resource_path>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `409`

---

## GET /v1/disk/operations/{operation_id}
### Общая информация
- **Авторизация:** OAuth2 (scopes: `cloud_api:disk.read`)
- **Обязательные параметры:** `operation_id`

### Positive scenarios
#### TC-122: Получить статус успешной операции (status=success)
**Классификация:** P0 | Positive  
**Endpoint:** `GET /v1/disk/operations/{operation_id}`

**Предусловия:**
- Асинхронная операция должна быть запущена

**Path параметры:**

| Параметр | Значение |
|----------|----------|
| `operation_id` | `<valid_operation_id>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`) — scopes: `cloud_api:disk.read`

**Ожидаемый результат:**
- HTTP статус: `200`
- Проверки:
  - Схема ответа: `#/components/schemas/Operation`
  - Поле `$.status`: Статус операции (success, in-progress, failed)

#### TC-123: Получить статус операции в процессе (status=in-progress)
**Классификация:** P0 | Positive  
**Endpoint:** `GET /v1/disk/operations/{operation_id}`

**Предусловия:**
- Асинхронная операция выполняется

**Path параметры:**

| Параметр | Значение |
|----------|----------|
| `operation_id` | `<in_progress_operation_id>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `200`
- Проверки:
  - Поле `$.status`: должно быть 'in-progress'

#### TC-124: Получить статус неудачной операции (status=failed)
**Классификация:** P1 | Positive  
**Endpoint:** `GET /v1/disk/operations/{operation_id}`

**Предусловия:**
- Операция завершилась с ошибкой

**Path параметры:**

| Параметр | Значение |
|----------|----------|
| `operation_id` | `<failed_operation_id>` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `200`
- Проверки:
  - Поле `$.status`: должно быть 'failed'


### Authentication tests
#### TC-125: Попытка получить статус без токена
**Классификация:** P0 | Auth  
**Endpoint:** `GET /v1/disk/operations/{operation_id}`

**Path параметры:**

| Параметр | Значение |
|----------|----------|
| `operation_id` | `<valid_operation_id>` |

**Авторизация:** OAuth2 (`${NONE}`)

**Ожидаемый результат:**
- HTTP статус: `401`

### Contract tests
#### TC-126: Попытка получить статус несуществующей операции
**Классификация:** P1 | Contract  
**Endpoint:** `GET /v1/disk/operations/{operation_id}`

**Path параметры:**

| Параметр | Значение |
|----------|----------|
| `operation_id` | `invalid_operation_id_123` |

**Авторизация:** OAuth2 (`${OAUTH_TOKEN_VALID}`)

**Ожидаемый результат:**
- HTTP статус: `404`

---

---

## Итоговая сводка

- **Обработано файлов:** 22/22
- **Всего тест-кейсов:** 127
- **Дата генерации:** 2026-03-09 19:21:27
