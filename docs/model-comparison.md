# Сравнение исходной модели и модели после реинжиниринга

Сравниваются две диаграммы классов:

| Роль | Файл | Когда построена |
|---|---|---|
| Исходная модель | [class-diagram-model.puml](diagrams/class-diagram-model.puml) | шаги 1–4, по текстовому анализу задания |
| Результат реинжиниринга | [class-diagram-code.puml](diagrams/class-diagram-code.puml) | шаг 7, по исходному коду `src/main/java` |

Сравнение выполнено поэлементно: классы → атрибуты → отношения и кратности → методы.
Дополнительно код собран и проверен тестами (`mvn test`, 8 тестов, все проходят).

## Классы

| Класс | Исходная модель | Код |
|---|---|---|
| `University` | есть | есть |
| `Faculty` | есть | есть |
| `Institute` | есть | есть |
| `Employee` (абстрактный) | есть | есть |
| `Dean` | есть | есть |
| `ResearchStaff` | есть | есть |
| `AdministrativeStaff` | есть | есть |
| `Lecturer` | есть | есть |
| `Project` | есть | есть |
| `ProjectParticipation` | есть | есть |
| `Course` | есть | есть |
| `ProjectStatus` (enum) | есть | есть |
| `UniversityService` | есть | есть |

**Итог:** 11 классов + перечисление + сервис — совпадают, лишних или недостающих классов нет.

## Атрибуты

| Класс | Атрибуты в исходной модели | Атрибуты в коде | Совпадение |
|---|---|---|---|
| `University` | `name`, `faculties`, `employees`, `projects`, `courses` | те же | да |
| `Faculty` | `name`, `dean`, `institutes` | те же | да |
| `Institute` | `name`, `address`, `staff` | те же | да |
| `Employee` | `socialSecurityNumber`, `name`, `email` | те же | да |
| `Dean` | `faculty` | `faculty` | да |
| `ResearchStaff` | `researchArea`, `institutes`, `participations` | те же | да |
| `AdministrativeStaff` | `position` | `position` | да |
| `Project` | `name`, `startDate`, `endDate`, `status`, `participations` | те же | да |
| `ProjectParticipation` | `staff`, `project`, `hours` | те же | да |
| `Course` | `number`, `name`, `weeklyDuration`, `lecturers` | те же | да |

Типы также совпадают: `String`, `int`, `LocalDate`, `List<...>`, `ProjectStatus`.

## Отношения и кратности

| Отношение | В исходной модели | В коде | Совпадение |
|---|---|---|---|
| `University` ◆— `Faculty` | композиция `1` — `1..*` | `List<Faculty>`, создание в `addFaculty` | да |
| `Faculty` ◆— `Institute` | композиция `1` — `1..*` | `List<Institute>`, создание в `addInstitute` | да |
| `Faculty` — `Dean` | ассоциация `0..1` — `1` | поле `dean` + `setDean` | да |
| `University` — `Employee` | ассоциация `1` — `0..*` | `List<Employee>` | да |
| `University` ◇— `Project` | агрегация `1` — `0..*` | `List<Project>` | да |
| `University` ◇— `Course` | агрегация `1` — `0..*` | `List<Course>` | да |
| `ResearchStaff` — `Institute` | ассоциация `*` — `1..*` | `List<Institute>` + `attachTo` | да |
| `Lecturer` — `Course` | ассоциация `*` — `*` | `List<Course>` + `List<Lecturer>` | да |
| `ResearchStaff` — `Project` | ассоциация `1` — `0..*` с ассоциативным классом | `List<ProjectParticipation>` | да |
| `ProjectParticipation` — `ResearchStaff`, `Project` | ассоциативный класс | поля `staff`, `project` | да |
| `Project` — `ProjectStatus` | зависимость | поле `status` | да |
| `Employee` ← `Dean`, `ResearchStaff`, `AdministrativeStaff` | обобщение | `extends Employee` | да |
| `ResearchStaff` ← `Lecturer` | обобщение | `extends ResearchStaff` | да |

**Итог:** все связи и кратности совпадают, новых отношений в коде не появилось.

## Методы

Бизнес-методы исходной модели присутствуют в коде и используются в сценариях:

`addFaculty`, `findFaculty`, `addInstitute`, `findInstitute`, `setDean`, `appointTo`,
`attachTo`, `joinProject`, `teachCourse`, `addParticipant`, `start`, `suspend`, `resume`,
`finish`, `getTotalHours`, `getWeeklyLoad`, `getNumberOfEmployees`, `findEmployee`,
а также методы прецедентов `UniversityService` (UC1–UC13).

В диаграмме по коду дополнительно показаны служебные элементы, которых нет в исходной
модели, потому что они появляются только при реализации:

- конструкторы классов (`University(name)`, `Project(...)`, `ResearchStaff(...)` и т.д.);
- геттеры и сеттеры (`getName`, `getInstitutes`, `setHours`, ...);
- пакетные методы поддержки двусторонних ссылок: `assignFaculty`, `addStaff`,
  `addParticipation`, `addLecturer`;
- переопределения `equals`, `hashCode`, `toString`.

Эти методы не меняют предметную модель: они обеспечивают инкапсуляцию и согласованность
ссылок. Ни один бизнес-метод из исходной модели не потерян, ни один новый бизнес-метод
не добавлен.

## Вывод

| Проверка | Результат |
|---|---|
| Классы | совпадают (11 + enum + сервис) |
| Атрибуты и типы | совпадают |
| Отношения и кратности | совпадают |
| Бизнес-методы | совпадают |
| Различия | только служебные методы реализации (конструкторы, геттеры/сеттеры, пакетные методы) |

Реинжиниринг подтверждает: код соответствует исходной модели. Расхождения в уровне
детализации объясняются тем, что на диаграмме по коду показаны все члены классов,
а исходная модель фиксирует предметную область без технических подробностей.
