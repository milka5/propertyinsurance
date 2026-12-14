# Модель даних міграції

## Property

Єдина предметна сутність.

**Поля**

- `id`: рядок, trim до непорожнього значення.
- `description`: рядок, trim до непорожнього значення.
- `declaredValue`: скінченне число більше нуля.

**Правила**

- Тримування `id` і `description` перед предметною перевіркою й збереженням.
- `declaredValue` не може бути NaN або Infinity і має бути > 0.
- Невалідна модель не змінює сховище.
- Оновлення змінює лише `description` і `declaredValue`; `id` маршруту є цільовим.

**Джерело переходу**

Модель і правила мають відповідати `specs/004-propertyinsurance-mvc/spec.md`,
а не розширюватися новими сутностями.

## PropertyRecord

Стабільний тип-представлення рядка сховища з полями `id`, `description` і
`declaredValue`. Не має предметної логіки чи HTTP-кодів.

## Persistence

`PropertyPersistence` є абстракцією з операціями пошуку всіх записів, створення,
оновлення й видалення.

- SQL належить лише `SqlitePropertyPersistence`.
- `findAll` сортує за `id ASC`.
- Порожня таблиця повертає порожній масив.
- `create` не використовує UPSERT і розрізняє дубліката.
- `update` і `delete` розрізняють успіх і відсутній рядок.
- `:memory:` використовувати лише в Vitest; робочий шлях ін’єктується окремо.

## Storage

- Робочий файл: `data/propertyinsurance.db`.
- Каталог `data/` має бути в `.gitignore`.
- Таблиця та схеми створюються локально для міграції; дані Java БД не копіюються.

## Java-сценарії страхування

Наявні сутності й переходи `InsuranceApplication`, `InsurancePolicy`, `Claim`,
`Payment`, `Customer`, `Assessment`, `PropertyAssessment`, `DamageAssessment`,
`InsuranceAgent` і симулятори лишаються зафіксованими в існуючих тестах.
Цей план не додає нових таблиць або нових сутностей.
