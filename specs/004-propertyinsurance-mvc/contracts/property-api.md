# HTTP-контракт Property

Усі маршрути приймають і повертають JSON через `Content-Type: application/json`.

## GET /api/propertyinsurance

Успішна відповідь `200 OK`:

```json
[
  {
    "id": "PROP-001",
    "description": "Квартира в Києві",
    "declaredValue": 1000000
  }
]
```

Порожній список повертається як `[]`. Помилка сховища повертає `500`.

## POST /api/propertyinsurance

Тіло запиту:

```json
{
  "id": "PROP-002",
  "description": "Будинок у Львові",
  "declaredValue": 2500000
}
```

- Успіх: `201 Created` і JSON-об'єкт створеного запису.
- Непорожні після trim поля обов'язкові.
- `declaredValue` має бути скінченним і більшим за нуль.
- Невалідне тіло: `400 Bad Request` або `422 Unprocessable Entity`.
- Повторний `id`: `409 Conflict`.

## PUT або PATCH /api/propertyinsurance/{id}

Тіло запиту містить оновлювані поля:

```json
{
  "description": "Оновлений опис",
  "declaredValue": 2750000
}
```

Якщо у тіло також передано поле `id`, воно ігнорується на користь ідентифікатора
маршруту `{id}`.

- Успіх: `200 OK` і JSON-об'єкт оновленого запису.
- Невалідні дані: `400/422`.
- Відсутній запис: `404 Not Found`.

## DELETE /api/propertyinsurance/{id}

- Успіх: `204 No Content`.
- Відсутній запис: `404 Not Found`.

## Формат помилки

```json
{
  "error": "Майно з указаним ідентифікатором не знайдено."
}
```
