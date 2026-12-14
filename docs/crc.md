# CRC-картки

| Клас / контракт | Відповідальність | Співпраця |
|---|---|---|
| `Assessment` | Зберігає ідентифікатор та суму абстрактної оцінки | `PropertyAssessment`, `DamageAssessment` |
| `PropertyAssessment` | Оцінює вартість валідного `Property` | `Property`, `Assessment` |
| `DamageAssessment` | Оцінює суму збитку за `Claim` | `Claim`, `Assessment` |
| `Property` | Нормалізує й перевіряє атрибути майна; делегує збереження | `PropertyPersistence`, `PropertyRecord` |
| `PropertyRecord` | Представляє незмінний запис майна для читання | `PropertyPersistence`, `PropertyController`, `PropertyView` |
| `PropertyPersistence` | Визначає контракт читання, створення, оновлення та видалення | `Property`, `PropertyController`, `SqlitePropertyPersistence` |
| `SqlitePropertyPersistence` | Виконує всі SQL-операції над таблицею `properties` у локальній SQLite | `PropertyPersistence`, `Property`, `PropertyRecord` |
| `PersistenceModule` | Реєструє шлях до локальної БД і SQLite-реалізацію в `tsyringe` | `SqlitePropertyPersistence`, контейнер залежностей |
| `PropertyController` | Перевіряє запит, координує persistence та повертає предметний результат | `Property`, `PropertyPersistence`, `ExpressPropertyWebServer` |
| `PropertyView` | Перетворює результат контролера на HTTP-код і тіло відповіді | `PropertyController`, Express-адаптер |
| `WebServer` | Визначає операції життєвого циклу сервера | `ExpressPropertyWebServer`, `PropertyInsuranceApp` |
| `ExpressPropertyWebServer` | Реєструє наявні маршрути, розбирає JSON і віддає незмінені статичні файли | `WebServer`, `PropertyController`, `PropertyView` |
| `WebServerModule` | Реєструє контролер, вигляд і сервер в `tsyringe` | `PropertyController`, `PropertyView`, `ExpressPropertyWebServer` |
| `PropertyInsuranceApp` | Є композиційним коренем та запускає вебсервер; зберігає демонстраційний сценарій | `PersistenceModule`, `WebServerModule`, `WebServer`, доменні класи |
| `HtmlPropertyPageGenerator` | Формує HTML-таблицю записів майна | `PropertyRecord` |
| `Customer` | Створює заявки й страхові заяви та переглядає активні поліси | `Property`, `InsuranceApplication`, `Claim`, `InsurancePolicy` |
| `InsuranceApplication` | Керує життєвим циклом заявки на страхування майна | `Customer`, `Property`, `InsuranceAgent` |
| `InsuranceAgent` | Розраховує тариф, створює поліс і координує виплату | `InsuranceApplication`, `InsurancePolicy`, `Claim`, `Payment`, `OperationSimulator`, `PropertyExpert` |
| `InsurancePolicy` | Керує активацією та допустимими переходами статусу поліса | `Customer`, `InsuranceApplication`, `Claim`, `InsuranceAgent` |
| `Claim` | Зберігає суму збитку та керує станами страхової заяви | `InsurancePolicy`, `DamageAssessment`, `Payment`, `Customer` |
| `Payment` | Зберігає суму, статус і зв'язок із заявою та полісом | `Claim`, `InsurancePolicy`, `OperationSimulator` |
| `PropertyExpert` | Виконує оцінювання майна та збитків | `Property`, `Claim`, `PropertyAssessment`, `DamageAssessment` |
| `OperationSimulator` | Визначає контракт симуляції зовнішньої операції | `InsuranceAgent`, `ConsoleOperationSimulator`, `Payment` |
| `ConsoleOperationSimulator` | Імітує проведення виплати лише консольним повідомленням | `OperationSimulator`, `Payment` |

Технологічна відповідність: Guice → `tsyringe`, Javalin → Express, JDBC →
`better-sqlite3`. Обов'язки, доменні учасники та API не розширювалися.
Java-оригінал збережений у `legacy-java/`; `docs/crc.xlsx` і
`docs/usecase.puml` залишені без змін.
