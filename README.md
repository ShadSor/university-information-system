# Университетская информационная система

UML-модель и объектно-ориентированная реализация учебной системы **«Университетская
информационная система»** на Java 21: факультеты и кафедры, сотрудники (научные,
административные, деканы, преподаватели), проекты с часами участия и учебные курсы.

Лабораторная работа №10 «UML-моделирование» по дисциплине «Проектирование информационных
систем» (ВГУ, ФКН).

![Сборка проекта](docs/screenshots/build.png)

## Содержание

- [Модель](#модель)
- [Сравнение моделей](#сравнение-моделей)
- [Текстовый анализ](#текстовый-анализ)
- [Прецеденты и поведенческие диаграммы](#прецеденты-и-поведенческие-диаграммы)
- [Реализация](#реализация)
- [Сборка и запуск](#сборка-и-запуск)
- [Работа в IntelliJ IDEA](#работа-в-intellij-idea)
- [Структура проекта](#структура-проекта)
- [Инструменты моделирования](#инструменты-моделирования)

## Модель

Исходная диаграмма классов, построенная по текстовому анализу задания (шаги 1–4):

[![Исходная диаграмма классов](docs/diagrams/class-diagram-model.png)](docs/diagrams/class-diagram-model.svg)

После генерации кода и обратного инжиниринга (шаг 7) получена [диаграмма по коду](docs/diagrams/class-diagram-code.png):
она подробнее и показывает конструкторы и служебные методы, которые есть в реализации.

| Артефакт | Файлы |
|---|---|
| Исходная диаграмма классов (шаги 1–4) | [PNG](docs/diagrams/class-diagram-model.png) · [SVG](docs/diagrams/class-diagram-model.svg) · [PlantUML](docs/diagrams/class-diagram-model.puml) |
| Диаграмма классов после реинжиниринга (шаг 7) | [PNG](docs/diagrams/class-diagram-code.png) · [SVG](docs/diagrams/class-diagram-code.svg) · [PlantUML](docs/diagrams/class-diagram-code.puml) |
| Сравнение моделей | [docs/model-comparison.md](docs/model-comparison.md) |
| Диаграмма прецедентов | [PNG](docs/diagrams/use-case-diagram.png) · [SVG](docs/diagrams/use-case-diagram.svg) · [PlantUML](docs/diagrams/use-case-diagram.puml) |
| Диаграмма последовательностей (UC7) | [PNG](docs/diagrams/sequence-involve.png) · [SVG](docs/diagrams/sequence-involve.svg) · [PlantUML](docs/diagrams/sequence-involve.puml) |
| Диаграмма состояний (UC13) | [PNG](docs/diagrams/state-project.png) · [SVG](docs/diagrams/state-project.svg) · [PlantUML](docs/diagrams/state-project.puml) |
| Диаграмма активностей (UC6) | [PNG](docs/diagrams/activity-attach.png) · [SVG](docs/diagrams/activity-attach.svg) · [PlantUML](docs/diagrams/activity-attach.puml) |

Ключевые решения модели:

- **Обобщение**: `Employee` ← `ResearchStaff`, `AdministrativeStaff`, `Dean`;
  `ResearchStaff` ← `Lecturer`.
- **Композиция**: `University` ◆— `Faculty` ◆— `Institute` (части не существуют вне целого).
- **Ассоциации**: `Dean` — `Faculty` (руководит), `ResearchStaff` — `Institute`
  (прикреплён к `1..*` кафедрам), `Lecturer` — `Course` (ведёт).
- **Ассоциативный класс** `ProjectParticipation` хранит `hours` для пары
  «научный сотрудник — проект».
- **Агрегация**: `University` ◇— `Project`, `University` ◇— `Course` (реестры).
- Производный атрибут `University.numberOfEmployees` вычисляется по составу.

## Сравнение моделей

Исходная модель и модель, восстановленная по коду, совпадают по классам, атрибутам,
отношениям и кратностям. В диаграмме по коду дополнительно видны конструкторы,
геттеры/сеттеры и пакетные методы — это детали реализации, а не новые элементы модели.
Поэлементная таблица: [docs/model-comparison.md](docs/model-comparison.md).

## Текстовый анализ

Шаги 1–4 (классы, атрибуты, отношения, методы) — в [docs/analysis.md](docs/analysis.md).

Кратко: существительные разделены на классы (`University`, `Faculty`, `Institute`,
`Employee`, `ResearchStaff`, `AdministrativeStaff`, `Dean`, `Lecturer`, `Project`,
`ProjectParticipation`, `Course`) и атрибуты (`name`, `address`,
`socialSecurityNumber`, `email`, `researchArea`, `hours`, `startDate`, `endDate`,
`number`, `weeklyDuration`). Индикаторы обобщения из текста («существует различие
между научным и административным персоналом», «тогда они называются преподавателями»)
превращены в иерархию наследования.

## Прецеденты и поведенческие диаграммы

Диаграмма прецедентов описывает 13 прецедентов (UC1–UC13) и четырёх акторов:
администратор отдела кадров, декан, преподаватель, научный сотрудник.

| Прецедент | Поведенческая диаграмма |
|---|---|
| UC7 «Вовлечь сотрудника в проект» | последовательностей — [sequence-involve.puml](docs/diagrams/sequence-involve.puml) |
| UC13 «Управлять жизненным циклом проекта» | состояний — [state-project.puml](docs/diagrams/state-project.puml) |
| UC6 «Прикрепить научного сотрудника к кафедре» | активностей — [activity-attach.puml](docs/diagrams/activity-attach.puml) |

Все участники диаграммы последовательностей — объекты классов модели, все сообщения —
существующие методы (`UniversityService.involveInProject` → `University.findEmployee` →
`ResearchStaff.joinProject` → `Project.addParticipant` → конструктор
`ProjectParticipation` → `ResearchStaff.addParticipation`). Таблица трассировки
«сообщение → метод → класс»: [docs/use-cases.md](docs/use-cases.md).

## Реализация

- Java 21, Maven, без внешних runtime-зависимостей.
- `ru.vsu.uis.model` — 11 классов модели + перечисление `ProjectStatus`;
- `ru.vsu.uis.service.UniversityService` — контроллер прецедентов;
- `ru.vsu.uis.app` — консольное приложение (демо-сценарий и интерактивное меню);
- 8 модульных тестов JUnit 5 проверяют инварианты и сценарии.

![Выполнение программы](docs/screenshots/run.png)

Скриншоты сняты с консольного вывода сборки и запуска; текстовые логи —
[build-output.txt](docs/screenshots/build-output.txt) и
[run-output.txt](docs/screenshots/run-output.txt), рендер в PNG —
`tools/console_screenshot.py`.

## Сборка и запуск

Требования: JDK 21+, Maven 3.9+ (или только JDK для скриптов).

```powershell
mvn clean package
java -jar target/university-information-system.jar               # демонстрационный сценарий
java -jar target/university-information-system.jar --interactive  # интерактивное меню
```

Без Maven:

```powershell
.\scripts\build.cmd
.\scripts\run.cmd              # демо-сценарий
.\scripts\run.cmd -Interactive # меню
```
`*.cmd` — обёртки, запускающие те же сценарии PowerShell.

Тесты:

```powershell
mvn test
```

## Работа в IntelliJ IDEA

1. **File → Open** → выбрать папку проекта (или `pom.xml`) → **Open as Project**;
   Maven-проект импортируется автоматически.
2. **File → Project Structure → Project SDK** → JDK 21.
3. Готовая конфигурация запуска — `.run/UIS-demo.run.xml` («UIS — демо-сценарий»);
   для режима с вводом данных — `.run/UIS-menu.run.xml` («UIS — интерактивное меню»).
   Либо открыть `src/main/java/ru/vsu/uis/app/Main.java` и нажать **Run** — запустится
   демонстрационный сценарий.
4. Тесты — зелёные стрелки в `UniversityServiceTest` или панель **Maven → Lifecycle → test**.

## Структура проекта

```text
university-information-system/
├── pom.xml
├── README.md
├── docs/
│   ├── analysis.md              # шаги 1–4: классы, атрибуты, отношения, методы
│   ├── model-comparison.md      # сравнение исходной модели и реинжиниринга
│   ├── use-cases.md             # прецеденты, потоки, трассировка
│   ├── diagrams/                # PlantUML + PNG + SVG
│   └── screenshots/             # скриншоты сборки и выполнения + логи
├── src/main/java/ru/vsu/uis/
│   ├── model/                   # классы предметной области
│   ├── service/                 # UniversityService — контроллер прецедентов
│   └── app/                     # Main, DemoData
├── src/test/java/ru/vsu/uis/service/UniversityServiceTest.java
├── scripts/                     # build.ps1, run.ps1, render-diagrams.ps1
├── tools/console_screenshot.py  # рендер скриншотов из логов
└── .run/                        # конфигурации запуска IntelliJ IDEA (демо и меню)
```

## Инструменты моделирования

Модели хранятся в текстовом формате **PlantUML** (`docs/diagrams/*.puml`) и
перегенерируются одной командой, поэтому диаграммы версионируются вместе с кодом и не
расходятся с ним:

```powershell
.\scripts\render-diagrams.cmd -PlantUmlJar C:\path\to\plantuml.jar
```

Диаграмма классов построена по коду (обратный инжиниринг): состав классов, атрибутов,
методов и кратностей связей соответствует реализации. Собранные PNG и SVG уже лежат в
репозитории — PlantUML нужен только для повторной генерации.
