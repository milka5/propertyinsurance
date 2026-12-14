# Навчальна система страхування майна

Локальний MVC-вебзастосунок для перегляду, додавання, виправлення й видалення
майна. Залежність від Javalin зосереджена в адаптері вебсервера, предметні
правила перевіряє модель `Property`, SQL виконується лише в
`SqlitePropertyPersistence`, а HTTP-відповіді формує `PropertyView`.
Зовнішні сервери та мережеві системи даних не використовуються.

## Вимоги

- JDK 21 або новіший;
- Apache Maven 3.9 або новіший.

## Збірка й перевірка

Виконайте з кореня проєкту:

```powershell
mvn clean test
```

## Запуск

```powershell
mvn exec:java
```

Після запуску відкрийте `http://localhost:8080/`.

## Маршрути

- `GET /api/propertyinsurance` — усі записи майна;
- `POST /api/propertyinsurance` — додавання майна;
- `PUT` або `PATCH /api/propertyinsurance/{id}` — виправлення опису й вартості;
- `DELETE /api/propertyinsurance/{id}` — видалення майна.

Локальна база даних: `target/propertyinsurance.db`.