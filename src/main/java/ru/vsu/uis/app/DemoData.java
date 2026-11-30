package ru.vsu.uis.app;

import java.time.LocalDate;

import ru.vsu.uis.model.AdministrativeStaff;
import ru.vsu.uis.model.Dean;
import ru.vsu.uis.model.Faculty;
import ru.vsu.uis.model.Institute;
import ru.vsu.uis.model.Lecturer;
import ru.vsu.uis.model.Project;
import ru.vsu.uis.model.ResearchStaff;
import ru.vsu.uis.model.University;
import ru.vsu.uis.service.UniversityService;

/**
 * Демонстрационные данные и сценарий выполнения для отчёта/скриншота.
 */
public final class DemoData {

    private DemoData() {
    }

    public static UniversityService build() {
        University university = new University("Воронежский государственный университет");
        UniversityService service = new UniversityService(university);

        // --- справочник факультетов и кафедр -------------------------------------
        Faculty fkn = service.createFaculty("Факультет компьютерных наук");
        service.createFaculty("Факультет прикладной математики и механики");

        Institute sp = service.createInstitute(fkn.getName(),
                "Кафедра системного программирования",
                "Воронеж, Университетская пл., 1, к. 316");
        Institute mo = service.createInstitute(fkn.getName(),
                "Кафедра математического обеспечения ЭВМ",
                "Воронеж, Университетская пл., 1, к. 220");
        service.createInstitute("Факультет прикладной математики и механики",
                "Кафедра механики",
                "Воронеж, Университетская пл., 1, к. 410");

        // --- сотрудники ----------------------------------------------------------
        Dean dean = new Dean("101-001-001", "Соколов Андрей Петрович", "sokolov@vsu.ru");
        service.getUniversity().addEmployee(dean);
        dean.appointTo(fkn);

        AdministrativeStaff hr = service.hireAdministrativeStaff("102-002-002",
                "Петрова Ольга Николаевна", "petrova@vsu.ru", "специалист по кадрам");
        service.hireAdministrativeStaff("103-003-003",
                "Морозов Дмитрий Викторович", "morozov@vsu.ru", "инженер-программист");

        ResearchStaff ivanov = service.hireResearchStaff("201-101-101",
                "Иванов Иван Иванович", "ivanov@vsu.ru",
                "компиляторы и статический анализ", fkn.getName(), sp.getName());
        Lecturer sidorova = new Lecturer("202-102-102",
                "Сидорова Анна Сергеевна", "sidorova@vsu.ru",
                "машинное обучение", sp);
        ResearchStaff kuznetsov = service.hireResearchStaff("203-103-103",
                "Кузнецов Пётр Олегович", "kuznetsov@vsu.ru",
                "распределённые системы", fkn.getName(), sp.getName());

        // Прецедент «Прикрепить научного сотрудника к кафедре»: вторая кафедра
        kuznetsov.attachTo(mo);

        // --- проекты и курсы -----------------------------------------------------
        Project compiler = service.createProject("Разработка компилятора учебного языка",
                LocalDate.of(2025, 2, 1), LocalDate.of(2025, 6, 30));
        Project analytics = service.createProject("Анализ данных в образовании",
                LocalDate.of(2025, 3, 15), LocalDate.of(2025, 12, 15));

        service.createCourse("CS-101", "Программирование на Java", 6);
        service.createCourse("CS-205", "Компиляторы", 4);
        service.createCourse("DS-110", "Введение в анализ данных", 4);

        // Прецедент «Вовлечь сотрудника в проект»
        service.involveInProject(ivanov.getSocialSecurityNumber(), compiler.getName(), 120);
        service.involveInProject(kuznetsov.getSocialSecurityNumber(), compiler.getName(), 80);
        service.involveInProject(sidorova.getSocialSecurityNumber(), analytics.getName(), 60);

        // Прецедент «Назначить преподавателя на курс»
        service.assignLecturerToCourse(sidorova.getSocialSecurityNumber(), "CS-101");
        service.assignLecturerToCourse(sidorova.getSocialSecurityNumber(), "DS-110");

        // Жизненный цикл проектов (диаграмма состояний)
        compiler.start();
        analytics.start();
        analytics.suspend();
        analytics.resume();
        compiler.finish();

        // сотрудник отдела кадров остаётся доступен для интерактивного режима
        university.addEmployee(hr);
        return service;
    }
}
