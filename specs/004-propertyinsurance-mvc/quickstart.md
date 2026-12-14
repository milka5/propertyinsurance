# Перевірка вебінтерфейсу

## Передумови

- Встановлено JDK 21.
- Встановлено Maven.
- Команди виконуються з кореня репозиторію.

## Збірка і запуск

```powershell
mvn clean test
mvn exec:java -Dexec.mainClass=propertyinsurance.PropertyInsuranceApp
```

Очікується доступність сторінки `http://localhost:8080/`.

## Перевірка браузерною сторінкою

1. Відкрити `http://localhost:8080/`.
2. Переконатися, що таблиця показує список або порожній стан.
3. Додати майно через форму.
4. Перевірити відображення нового рядка.
5. Виправити опис і оголошену вартість кнопкою поруч із рядком.
6. Видалити рядок кнопкою видалення.
7. Переконатися, що помилки показуються текстом і не змінюють успішно наявний стан.

Очікується звичайне HTML/CSS/JavaScript оформлення без підключення CDN-бібліотек.

## Перевірка API

Читання:

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/propertyinsurance" -Method Get
```

Додавання:

```powershell
$body = @{
  id = "PROP-002"
  description = "Будинок у Львові"
  declaredValue = 2500000
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/propertyinsurance" `
  -Method Post -ContentType "application/json" -Body $body
```

Повторне додавання того самого `id` має повернути `409 Conflict`.

Виправлення:

```powershell
$body = @{
  description = "Оновлений опис"
  declaredValue = 2750000
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/propertyinsurance/PROP-002" `
  -Method Put -ContentType "application/json" -Body $body
```

Видалення:

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/propertyinsurance/PROP-002" `
  -Method Delete
```

Повторне виправлення або видалення відсутнього `id` має повернути `404`.

## Перевірка предметних меж

- Непорожні після trim `id` і `description` є обов'язковими.
- `declaredValue` має бути скінченним числом більше нуля.
- Під час PUT/PATCH змінюються тільки опис і оголошена вартість.
- Повторне POST із тим самим `id` не змінює наявний рядок.
- Виправлення або видалення відсутнього запису не змінює БД.
- SQL присутній лише в реалізації `SqlitePropertyPersistence`.
- Контролер не містить Javalin і SQL.
- Вигляд не перевіряє предметні правила.
