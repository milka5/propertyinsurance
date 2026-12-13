# Tasks: Імітаційний прототип страхування майна

**Input**: `specs/002-property-insurance-prototype/` та документація `docs/`
**Prerequisites**: [plan.md](plan.md), [spec.md](spec.md)

**Organization**: Завдання розміщені за фазами та сценаріями, щоб кожну історію можна перевірити окремо.

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Підготувати структуру виконуваного Java-проєкту.

- [X] T001 Створити кореневу структуру пакета `src/propertyinsurance/` для консольного застосунку.
- [X] T002 Додати точку входу `PropertyInsuranceApp.main()` у `src/propertyinsurance/PropertyInsuranceApp.java`.
- [X] T003 Описати каталогизацію вихідних класів у `README.md`.
- [X] T004 Перевірити, що проєкт не містить мережевого коду, БД або зовнішніх бібліотек.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Створити спільні предметні типи та контракт симуляції, без яких не працюють жодні сценарії.

**⚠️ CRITICAL**: Цю фазу потрібно завершити до історій користувача.

- [X] T005 Реалізувати сутність клієнта в `src/propertyinsurance/Customer.java`.
- [X] T006 Реалізувати сутність майна та перевірку `isValid()` у `src/propertyinsurance/Property.java`.
- [X] T007 Реалізувати абстрактну базу оцінки в `src/propertyinsurance/Assessment.java`.
- [X] T008 Реалізувати контракт консольної операції `OperationSimulator` у `src/propertyinsurance/OperationSimulator.java`.
- [X] T009 Реалізувати консольну симуляцію виплати в `src/propertyinsurance/ConsoleOperationSimulator.java`.

**Checkpoint**: Базові сутності та симулятор готові.

---

## Phase 3: User Story 1 - Реєстрація майна й оформлення договору (Priority: P1) 🎯 MVP

**Goal**: Пройти повний шлях від майна до активного поліса.

**Independent Test**: Запуск демо створює дійсний поліс і повертає його через `viewActivePolicies()`.

- [X] T010 [P] [US1] Реалізувати стан і методи подання/відхилення заявки в `src/propertyinsurance/InsuranceApplication.java`.
- [X] T011 [P] [US1] Реалізувати оцінку майна в `src/propertyinsurance/PropertyAssessment.java`.
- [X] T012 [P] [US1] Реалізувати створення оцінок майна й збитків у `src/propertyinsurance/PropertyExpert.java`.
- [X] T013 [P] [US1] Реалізувати життєві переходи полісів у `src/propertyinsurance/InsurancePolicy.java`.
- [X] T014 [US1] Передати `OperationSimulator` в конструктор `InsuranceAgent`, розрахувати тариф і створити поліс.
- [X] T015 [US1] Зв’язати створення заявки з клієнтом і майном у `src/propertyinsurance/Customer.java`.
- [X] T016 [US1] Додати дійсний і недійсний приклади майна до демо в `src/propertyinsurance/PropertyInsuranceApp.java`.
- [X] T017 [US1] Перевірити окремий демо-шлях User Story 1 компіляцією й запуском із кореня.

**Checkpoint**: Реєстрація майна й оформлення договору працюють незалежно.

---

## Phase 4: User Story 2 - Обробка страхового випадку (Priority: P1)

**Goal**: Оцінити збиток і нарахувати виплату або явно припинити обробку.

**Independent Test**: Додатний збиток породжує виплату і симуляцію; нульовий або від’ємний збиток — ні.

- [X] T018 [P] [US2] Реалізувати подання та стани страхової заяви в `src/propertyinsurance/Claim.java`.
- [X] T019 [P] [US2] Реалізувати оцінку збитку в `src/propertyinsurance/DamageAssessment.java`.
- [X] T020 [P] [US2] Реалізувати нарахування й консольну симуляцію виплати в `src/propertyinsurance/Payment.java`.
- [X] T021 [US2] Додати обробку активного й неактивного поліса в `src/propertyinsurance/InsuranceAgent.java`.
- [X] T022 [US2] Додати дійсний, нульовий і від’ємний приклади збитків до демо в `src/propertyinsurance/PropertyInsuranceApp.java`.
- [X] T023 [US2] Перевірити, що нульова або від’ємна оцінка не створює об’єкт виплати.
- [X] T024 [US2] Перевірити консольну симуляцію додатної виплати в українськомовному виводі.

**Checkpoint**: Обробка заяви доступна незалежно для активного й неактивного полісів.

---

## Phase 5: User Story 3 - Перегляд і оновлення полісів (Priority: P2)

**Goal**: Переглядати лише активні поліси і змінювати статус лише допустимими переходами.

**Independent Test**: Активний поліс повертається списком і може перейти в Completed або Cancelled без повторного оновлення Completed.

- [X] T025 [P] [US3] Додати пошук активних полісів клієнта в `src/propertyinsurance/Customer.java`.
- [X] T026 [P] [US3] Заборонити оновлення завершеного або скасованого полісу в `src/propertyinsurance/InsurancePolicy.java`.
- [X] T027 [US3] Реалізувати делегування оновлення статусу в `src/propertyinsurance/InsuranceAgent.java`.
- [X] T028 [US3] Додати демонстрацію перегляду та оновлення статусу в `src/propertyinsurance/PropertyInsuranceApp.java`.
- [X] T029 [US3] Перевірити повернення лише поліса зі статусом `Active`.

**Checkpoint**: Перегляд і оновлення полісів перевірені незалежно.

---

## Phase N: Polish & Cross-Cutting Concerns

**Purpose**: Узгодити документацію, консольний запуск і всі вимоги.

- [X] T030 [P] Синхронізувати всі 13 класів із діаграмою `docs/class.mmd`.
- [X] T031 [P] Синхронізувати послідовності обох сценаріїв із `docs/sequence.mmd`.
- [X] T032 [P] Синхронізувати стани заявки, полісів, заяви та виплати з `docs/state.mmd`.
- [X] T033 [P] Синхронізувати актори й use-case у `docs/usecase.puml`.
- [X] T034 [P] Перевірити точну відповідність усіх карток у `docs/crc.xlsx` 13 класам.
- [X] T035 Оновити точні команди компіляції й запуску в `README.md`.
- [X] T036 Виконати компіляцію PowerShell-командою `javac -d out (Get-ChildItem -Recurse -Filter *.java).FullName`.
- [X] T037 Запустити прототип командою `java -cp out propertyinsurance.PropertyInsuranceApp`.
- [X] T038 Перевірити повний українськомовний демо-ланцюжок і відсутність сторонніх інтеграцій.
- [X] T039 Перевірити англомовні назви класів, методів, атрибутів і змінних у `src/propertyinsurance/`.

---

## Dependencies & Execution Order

### Phase Dependencies

- Setup (Phase 1) не має попередніх залежностей.
- Foundational (Phase 2) блокує всі три історії користувача.
- User Story 1 і User Story 2 залежать від Foundational.
- User Story 3 може виконуватися після Foundational і інтегрується з US1.
- Polish потребує завершення обраних історій.

### User Story Dependencies

- **User Story 1 (P1)**: Не залежить від US2 чи US3 після Foundation.
- **User Story 2 (P1)**: Використовує активний поліс, тому інтегрується з US1.
- **User Story 3 (P2)**: Використовує поліс із US1 і залишається окремо перевірною.

### Parallel Opportunities

- Завдання T005-T009 можуть виконуватися окремо після Setup.
- Моделі й оцінки US1 позначені [P] і мають різні файли.
- Класові сутності US2 позначені [P].
- Документаційні завдання T030-T035 можна виконувати паралельно після звірки коду.

---

## Parallel Example: User Story 1

```text
T010: InsuranceApplication.java
T011: PropertyAssessment.java
T012: PropertyExpert.java
T013: InsurancePolicy.java
T015: Customer.java
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Завершити Phase 1 і Phase 2.
2. Завершити Phase 3.
3. Перевірити окремо активний поліс та відхилення неповного майна.
4. Зупинити демонстрацію для прийняття MVP.

### Incremental Delivery

1. Setup + Foundation — спільна основа.
2. User Story 1 — оформлення договору.
3. User Story 2 — обробка страхового випадку.
4. User Story 3 — перегляд і оновлення статусів.
5. Polish — консольний запуск і узгодження діаграм.

## Phase 6: Convergence

- [X] T040 Заборонити створення й активацію поліса до стану `PremiumCalculated` per US1/AC2 (contradicts)
- [X] T041 Вимагати стану `ClaimSubmitted` перед оцінюванням і нарахуванням виплати per US2/AC1 (contradicts)
- [X] T042 Узгодити шлях оцінки майна в коді з взаємодією агент–експерт у `docs/sequence.mmd` per FR-016 (partial)
- [X] T043 Синхронізувати `docs/class.mmd` з публічними елементами коду, зокрема методами `Customer`, `Claim` і `Payment` per FR-019 (partial)
