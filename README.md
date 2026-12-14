# Навчальна система страхування майна

Локальний MVC-вебзастосунок для перегляду, додавання, виправлення й видалення
майна. TypeScript, Express і `tsyringe` замінюють Java, Javalin і Guice;
предметні правила лишаються в моделі `Property`, SQL — лише в
`SqlitePropertyPersistence`. Вихідні Java-файли та статичні ресурси збережені
без змін у `legacy-java/`.

## Вимоги

- Node.js і npm;
- Windows, macOS або Linux із можливістю встановити залежність `better-sqlite3`.

## Встановлення, перевірка й запуск

Виконайте з кореня проєкту:

```powershell
npm ci
npm test
npm run build
npm start
```

`npm test` запускає весь набір Vitest без створення чи читання файла бази даних.
Застосунок запускає локальний вебсервер на `http://localhost:8080/`. Дані
зберігаються у `data/propertyinsurance.db`; каталог `data/` виключений з Git.

## Маршрути

- `GET /api/propertyinsurance` — усі записи майна;
- `POST /api/propertyinsurance` — додавання майна;
- `PUT` або `PATCH /api/propertyinsurance/{id}` — виправлення опису й вартості;
- `DELETE /api/propertyinsurance/{id}` — видалення майна.

## Відповідність поведінки

| Поведінка до міграції (Java) | TypeScript-компонент | Перевірка |
|---|---|---|
| `Property` обрізає `id` і `description`; приймає лише непорожні значення та скінченну додатну вартість | `Property` | `tests/Property.test.ts` |
| `GET` повертає записи, впорядковані за `id`, або порожній список | `PropertyController`, `PropertyView`, `SqlitePropertyPersistence` | `tests/PropertyController.test.ts`, `tests/PropertyWebServer.test.ts` |
| `POST` створює запис; повторний `id` дає `409`, невалідні дані — `400` | `PropertyController`, `ExpressPropertyWebServer` | `tests/PropertyController.test.ts`, `tests/PropertyWebServer.test.ts` |
| `PUT`/`PATCH` змінюють лише опис і вартість, використовуючи `id` маршруту; відсутній запис дає `404` | `PropertyController`, `ExpressPropertyWebServer` | `tests/PropertyWebServer.test.ts` |
| `DELETE` повертає `204`, а для відсутнього запису — `404` | `PropertyController`, `PropertyView` | `tests/PropertyController.test.ts`, `tests/PropertyWebServer.test.ts` |
| Помилка сховища перетворюється на `500` із JSON-полем `error` | `PropertyController`, `PropertyView` | `tests/PropertyController.test.ts`, `tests/PropertyWebServer.test.ts` |
| Страхова заявка оцінюється, тариф становить 1% вартості, поліс активується; позитивний збиток симулює виплату, нульовий/від'ємний не нараховується | `InsuranceApplication`, `InsuranceAgent`, `InsurancePolicy`, `Claim`, `Payment` | `tests/InsuranceScenario.test.ts` |
| Сторінка та `styles.css`/`app.js` віддаються без змін на порту 8080 | `ExpressPropertyWebServer` віддає ресурси з `legacy-java/` | `tests/PropertyWebServer.test.ts` |

`docs/behavior-mapping.md` містить розгорнуту таблицю відповідності, а
`docs/crc.md` — актуальні CRC-картки. `legacy-java/` залишається джерелом
звірки; базова CRC-таблиця `docs/crc.xlsx` та діаграма `docs/usecase.puml` не
змінювалися.
