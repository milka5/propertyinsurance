# Specification Quality Checklist: Збереження даних через SQLite і Guice

**Purpose**: Перевірити повноту та якість специфікації перед плануванням
**Created**: 2026-12-14
**Feature**: [spec.md](../spec.md)

## Content Quality

- [ ] No implementation details (languages, frameworks, APIs)
- [x] Focused on user value and business needs
- [ ] Written for non-technical stakeholders
- [x] All mandatory sections completed

## Requirement Completeness

- [x] No [NEEDS CLARIFICATION] markers remain
- [x] Requirements are testable and unambiguous
- [x] Success criteria are measurable
- [ ] Success criteria are technology-agnostic (no implementation details)
- [x] All acceptance scenarios are defined
- [x] Edge cases are identified
- [x] Scope is clearly bounded
- [x] Dependencies and assumptions identified

## Feature Readiness

- [x] All functional requirements have clear acceptance criteria
- [x] User scenarios cover primary flows
- [x] Feature meets measurable outcomes defined in Success Criteria
- [ ] No implementation details leak into specification

## Notes

- Обраний об’єкт `Property` відповідає єдиному зв’язку агрегації на діаграмі; зв’язків композиції в ній немає.
- Пункти про відсутність технічних деталей не виконані навмисно: запит прямо визначає Maven, SQLite, Google Guice, UML-класи та розташування артефактів як обов’язкові умови реалізації (наприклад, FR-001, FR-004, FR-008, FR-010 та SC-001).
- Специфікація є технічною вимогою до прототипу, а не бізнес-описом для нетехнічної аудиторії. Для подальшого планування її вимоги треба зберегти, а не вилучати заради формальної відповідності цим пунктам checklist.

## Повний Reviewer Checklist

**Purpose**: Перевірити повноту, однозначність і узгодженість вимог задачі 003 для автора перед плануванням
**Created**: 2026-12-14
**Feature**: [spec.md](../spec.md)

## Requirement Completeness

- [ ] CHK001 Чи визначено вимоги до збереження всіх трьох атрибутів майна для кожного валідного об’єкта? [Completeness, Spec §FR-001]
- [ ] CHK002 Чи повністю описано правила створення, оновлення й пошуку записів майна за предметним контрактом? [Completeness, Spec §FR-003]
- [ ] CHK003 Чи охоплено вимоги до створення сховища та таблиці під час першого запуску? [Completeness, Spec §Edge Cases]
- [ ] CHK004 Чи визначено очікувану поведінку за відсутності збережених записів, зокрема для порожньої HTML-таблиці? [Completeness, Spec §Edge Cases]
- [ ] CHK005 Чи документовано вимоги до успішної та неуспішної генерації статичної сторінки? [Completeness, Spec §FR-006]
- [ ] CHK006 Чи охоплено вимоги до збереження наявних сценаріїв і консольних українських повідомлень? [Completeness, Spec §FR-007]
- [ ] CHK007 Чи повністю описано очікуваний стан README, Maven-команд і точного шляху до сторінки? [Completeness, Spec §FR-009]
- [ ] CHK008 Чи визначено вимоги до змісту обох UML-діаграм і повного шляху впровадження залежності? [Completeness, Spec §FR-010]

## Requirement Clarity

- [ ] CHK009 Чи однозначно визначено типи полів сховища та зв’язок ідентифікатора з унікальністю запису? [Clarity, Spec §FR-001]
- [ ] CHK010 Чи чітко розрізнено правила валідації опису й оголошеної вартості без припущень про додаткові обмеження? [Clarity, Spec §Assumptions]
- [ ] CHK011 Чи конкретизовано точний формат відображення значення REAL без довільного округлення? [Clarity, Spec §FR-001]
- [ ] CHK012 Чи однозначно визначено трактування сирого HTML-тексту в описі, включно з `<`, `>`, `&` і кавичками? [Clarity, Spec §FR-006]
- [ ] CHK013 Чи чітко описано український формат явного повідомлення про помилку БД? [Ambiguity, Gap]
- [ ] CHK014 Чи однозначно визначено, які саме наявні консольні повідомлення повинні лишитися незмінними? [Clarity, Spec §FR-007]
- [ ] CHK015 Чи вимоги до назви таблиці, заголовків і сортування сформульовані однозначно й узгоджено в усіх документах? [Clarity, Spec §FR-006]

## Consistency

- [ ] CHK016 Чи узгоджено назви полів майна та типи сховища між специфікацією, моделлю даних і планом? [Consistency, Spec §FR-001]
- [ ] CHK017 Чи узгоджено правила UPSERT і збереження лише валідного майна в усіх розділах вимог? [Consistency, Spec §FR-001]
- [ ] CHK018 Чи узгоджено роль предметного контракту та єдиного SQL-сервісу в специфікації, плані й контракті? [Consistency, Spec §FR-003]
- [ ] CHK019 Чи узгоджено спосіб впровадження залежності в майно та межі використання Guice? [Consistency, Spec §FR-004]
- [ ] CHK020 Чи узгоджено опис повторного запуску, збереження попередніх записів і оновлення за ідентифікатором? [Consistency, Edge Case]
- [ ] CHK021 Чи узгоджено вимоги до сирого HTML-тексту і порожнього стану сторінки у всіх джерелах? [Consistency, Spec §FR-006]

## Acceptance Criteria Quality

- [ ] CHK022 Чи є вимога до створення артефактів `target/propertyinsurance.db` і `target/propertyinsurance.html` конкретною й перевірною? [Measurability, Spec §Success Criteria]
- [ ] CHK023 Чи сформульовано перевірне очікування щодо збереження та відновлення даних після повторного запуску? [Acceptance Criteria, SC-004]
- [ ] CHK024 Чи вимога до незмінності сценаріїв і українських повідомлень допускає об’єктивну перевірку повного набору? [Acceptance Criteria, SC-005]
- [ ] CHK025 Чи вимоги до збірки й запуску через Maven є перевірними з кореня репозиторію без IDE? [Measurability, SC-001]
- [ ] CHK026 Чи критерій завершення генерації HTML відрізняє успішне читання записів від помилки БД? [Acceptance Criteria, Spec §Edge Cases]

## Scenario and Edge Case Coverage

- [ ] CHK027 Чи описано вимоги до основного сценарію створення валідного майна, збереження й перегляду? [Coverage, Spec §US1]
- [ ] CHK028 Чи описано вимоги до повторного сценарію з тим самим ідентифікатором і відсутності дублікатів? [Coverage, Spec §Edge Cases]
- [ ] CHK029 Чи описано вимоги для невалідного майна як окремий відхилений сценарій? [Coverage, Spec §Edge Cases]
- [ ] CHK030 Чи охоплено відмову збереження або читання БД з вимогами до явного припинення й повідомлення? [Coverage, Exception Flow]
- [ ] CHK031 Чи охоплено відмову генерації HTML як наслідок неуспішної операції БД? [Coverage, Recovery]
- [ ] CHK032 Чи описано поведінку таблиці за порожнього набору без неправдивого повідомлення про помилку? [Coverage, Spec §Edge Cases]
- [ ] CHK033 Чи охоплено порядок рядків майна за зростанням ідентифікатора як вимогу до результату читання? [Coverage, Spec §FR-006]

## Dependencies, Assumptions, and Ambiguities

- [ ] CHK034 Чи підтверджено припущення про локальне сховище без зовнішнього сервера або мережі? [Assumption, Spec §Assumptions]
- [ ] CHK035 Чи документовано межу використання Guice лише для залежності збереження майна? [Dependency, Spec §FR-004]
- [ ] CHK036 Чи зафіксовано вибір конструктора як єдиного способу впровадження залежності в майно, чи це припущення потребує уточнення? [Ambiguity, Spec §FR-005]
- [ ] CHK037 Чи визначено очікування щодо одноразового JDBC-з’єднання й його життєвого циклу в модулі? [Dependency, Gap]
- [ ] CHK038 Чи зазначено залежність успішної генерації сторінки від успішного читання записів? [Dependency, Spec §FR-006]
- [ ] CHK039 Чи вирішено, чи валідність майна перевіряється до виклику предметного контракту у всіх сценаріях? [Conflict, Spec §FR-001]
- [ ] CHK040 Чи однозначно зафіковано межу змін у поточних сценаріях і заборону зміни їхніх повідомлень? [Boundary, Spec §FR-007]
