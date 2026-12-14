# План розробки: міграція Java на TypeScript

**Гілка**: `005-java-typescript-migration`
**Дата**: 2026-12-14
**Специфікація**: [spec.md](spec.md)

## Підсумок

Перенести Java-вебзастосунок PropertyInsurance на локальний TypeScript/Express
застосунок без зміни предметної поведінки, HTTP-контракту або статичних файлів.
Java-проєкт у `legacy-java/` лишається джерелом і архівом лише для читання;
дані з `target/propertyinsurance.db` не імпортуються.

Реалізаційна основа: Node.js 26 LTS, TypeScript 7.0.2, npm, Express 5.3.0,
`tsyringe` 4.10.0, `better-sqlite3` 13.2.0, Vitest 5.1.2 і статичні ресурси з наявного каталогу
`legacy-java/src/main/resources/public`. Впровадження залежностей і Express
ізолюються в окремих модулях і адаптері; предметні правила залишаються поза
web-фреймворком і БД.

## Технічний контекст

**Мова/версія**: TypeScript 7.0.2 на Node.js 26.15.0 LTS.

**Основні залежності**: Express 5.3.0, `tsyringe` 4.10.0,
`better-sqlite3` 13.2.0, `reflect-metadata` 0.2.2.

**Сховище**: локальний SQLite-файл `data/propertyinsurance.db`; тести мають
використовувати SQLite в пам'яті.

**Тестування**: Vitest 5.1.2 і Supertest 7.3.2 через єдину команду `npm test`.

**Платформа**: локальний Node.js-сервер порту 8080 для Windows, macOS або Linux.

**Тип проєкту**: єдиний npm-застосунок із MVC backend і статичним клієнтом без
окремого frontend-збірника.

**Цілі продуктивності**: навчальний локальний застосунок; навантаження одного
користувача, без вимог високого трафіку.

**Обмеження**: без зовнішніх мережевих/API-систем, зовнішньої БД, зміни даних
сторінкою поза сервером або нової предметної функціональності.

**Масштаб**: сутність `Property`, її CRUD-контракт, сценарії заяв/полісів/претензій/
виплат і документаційна відповідність Java/TypeScript.

**Невизначеності**: усі технологічні невизначеності розв’язані в [research.md](research.md).

## Перевірка конституції

*Gate до Phase 0: проходить.*

- **І. Мінімальна складність**: нової предметної сутності чи додаткового
  frontend-проєкту не створювати; окремі класи відповідають лише реальним межам MVC.
- **ІІ. Єдина відповідальність**: модель перевіряє предметні дані; контролер
  оркеструє; view формує HTTP; адаптер Express оголошує маршрути й JSON; сервіс
  збереження містить SQL.
- **ІІІ. Симуляція зовнішніх операцій**: страхові й платіжні операції лишаються
  консольними повідомленнями/імітаціями.
- **IV. npm/TypeScript/Express/SQLite**: збірка й запуск тільки через npm/tsc,
  локальний сервер порту 8080, SQLite без зовнішнього сервера.
- **V. tsyringe**: конструкторна ін’єкція й явні токени для runtime-інтерфейсів
  у композиційному корені.
- **VI. Мова**: англійські ідентифікатори програмного коду, українські пояснення.
- **VII. UML**: існуючі UML/текстові матеріали оновлювати лише дозволеним способом;
  заборонені `docs/crc.xlsx` і `docs/usecase.puml` не змінювати.
- **VIII. Специфікація**: українською у поточних артефактах.
- **IX. MVC**: модель не повертає HTTP-коди; контролер не містить SQL або
  web-фреймворк-залежностей; view не перевіряє предметні правила.
- **X. Вебклієнт**: статичні файли обслуговуються сервером; JavaScript лише викликає
  API й показує відповіді; CSS оформлює сторінку.

**Результат gate до Phase 0:** проходить.

**Результат gate після Phase 1:** проходить після перевірки генерованих артефактів;
прямі порушення меж або невизначені технології відсутні.

## Структура проєкту

### Документація цільової функціональності

```text
specs/005-java-typescript-migration/
├── spec.md
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── property-api.md
└── tasks.md
```

### Код репозиторію

```text
src/
├── Property.ts
├── PropertyRecord.ts
├── PropertyPersistence.ts
├── SqlitePropertyPersistence.ts
├── PersistenceModule.ts
├── PropertyController.ts
├── PropertyView.ts
├── WebServer.ts
├── ExpressPropertyWebServer.ts
├── WebServerModule.ts
├── PropertyInsuranceApp.ts
├── InsuranceApplication.ts
├── InsurancePolicy.ts
├── Claim.ts
├── Payment.ts
└── ConsoleOperationSimulator.ts

tests/
├── Property.test.ts
├── PropertyController.test.ts
├── PropertyView.test.ts
├── PropertyWebServer.test.ts
├── SqlitePropertyPersistence.test.ts
└── InsuranceScenario.test.ts

legacy-java/
└── src/main/resources/public/
    ├── index.html
    ├── styles.css
    └── app.js

data/
└── propertyinsurance.db
```

**Рішення щодо структури:** один TypeScript npm-пакет без окремого frontend build.
Express віддає статичні файли із `legacy-java/src/main/resources/public` за ними
самими адресами і шляхами. Нові TypeScript-файли не дублюють наявні статичні ресурси.

## Реалізаційні рішення

1. Створити або адаптувати контракт `PropertyPersistence` і єдину SQLite реалізацію.
2. Залишити предметну валідацію в `Property`; контролер і persistence не перетворюють
   предметні відмови на HTTP-коди.
3. Зосередити Express-код у `ExpressPropertyWebServer`, який оголошує маршрути,
   перетворює JSON і передає запити контролеру.
4. У `PropertyView` формувати статуси й JSON-відповіді; у моделі не використовувати
   HTTP-коди.
5. Використовувати постійний `data/propertyinsurance.db`, а у тестах передавати
   SQLite пам'ять; не читати й не копіювати Java-БД.
6. Зберегти статичну сторінку й її поведінку у Java-архіві; Express має обслуговувати
   `index.html`, `styles.css` і `app.js` із цього каталогу.
7. Документувати відповідність Java/TypeScript у README і оновити лише дозволені
   документи; `docs/crc.xlsx` і `docs/usecase.puml` лишити без змін.

## Етапи перевірки

1. Виконати `npm ci`, `npm test`, `npm run build`, `npm start`.
2. Перевірити GET `/`, всі три статичні файли й порт 8080.
3. Перевірити повний CRUD-контракт із порожньою БД, дублікатом, невалідними даними
   й відсутнім записом.
4. Перевірити усі сценарії Java-тестів і SQLite у пам'яті без створення файла БД.
5. Звірити незмінність `legacy-java/src/`, `legacy-java/pom.xml`,
   `docs/crc.xlsx` і `docs/usecase.puml`.
6. Перевірити `.gitignore`, README й `docs/crc.md`.

## Повторна перевірка конституції після проєктування

- Модель не залежить від Express і не повертає HTTP-коди.
- Контролер не містить SQL або Express.
- View не містить предметних правил.
- SQL зосереджено в SQLite-сервісі.
- Вебзалежність зосереджена в Express-адаптері.
- Статичні файли лишаються незмінними в Java-архіві.
- Нових сутностей або маршрутів окрім визначених артефактами не планується.
