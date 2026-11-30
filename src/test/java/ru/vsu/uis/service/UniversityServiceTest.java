package ru.vsu.uis.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ru.vsu.uis.model.Course;
import ru.vsu.uis.model.Dean;
import ru.vsu.uis.model.Faculty;
import ru.vsu.uis.model.Institute;
import ru.vsu.uis.model.Lecturer;
import ru.vsu.uis.model.Project;
import ru.vsu.uis.model.ProjectStatus;
import ru.vsu.uis.model.ResearchStaff;
import ru.vsu.uis.model.University;

/**
 * Проверка сценариев использования и инвариантов модели.
 */
class UniversityServiceTest {

    private UniversityService service;
    private Faculty faculty;
    private Institute institute;
    private ResearchStaff ivanov;

    @BeforeEach
    void setUp() {
        University university = new University("Тестовый университет");
        service = new UniversityService(university);
        faculty = service.createFaculty("ФКН");
        institute = service.createInstitute("ФКН", "СП", "Воронеж, пл. Ленина, 1");
        ivanov = service.hireResearchStaff("001", "Иванов", "ivanov@test.ru",
                "компиляторы", "ФКН", "СП");
    }

    @Test
    @DisplayName("Научный сотрудник прикреплён к кафедре при приёме на работу")
    void researchStaffIsAttachedToInstitute() {
        assertEquals(1, ivanov.getInstitutes().size());
        assertSame(institute, ivanov.getInstitutes().get(0));
        assertEquals(1, institute.getStaff().size());
    }

    @Test
    @DisplayName("Прикрепление ко второй кафедре не дублирует связи")
    void attachToSecondInstitute() {
        Institute other = service.createInstitute("ФКН", "МО ЭВМ", "Воронеж, пл. Ленина, 2");
        service.attachStaffToInstitute("001", "ФКН", "МО ЭВМ");
        service.attachStaffToInstitute("001", "ФКН", "МО ЭВМ");
        assertEquals(2, ivanov.getInstitutes().size());
        assertEquals(1, other.getStaff().size());
    }

    @Test
    @DisplayName("Назначение декана связывает сотрудника и факультет в обе стороны")
    void deanIsLinkedWithFaculty() {
        Dean dean = new Dean("100", "Соколов", "sokolov@test.ru");
        service.getUniversity().addEmployee(dean);
        service.appointDean("100", "ФКН");
        assertSame(dean, faculty.getDean());
        assertSame(faculty, dean.getFaculty());
    }

    @Test
    @DisplayName("Участие в проекте создаёт ассоциативный класс с часами")
    void participationStoresHours() {
        Project project = service.createProject("Компилятор",
                LocalDate.of(2025, 2, 1), LocalDate.of(2025, 6, 30));
        service.involveInProject("001", "Компилятор", 120);

        assertEquals(120, project.getTotalHours());
        assertEquals(120, ivanov.getTotalHours());
        assertEquals(ProjectStatus.RECRUITING, project.getStatus());
        assertEquals(1, project.getParticipants().size());
    }

    @Test
    @DisplayName("Жизненный цикл проекта: набор участников → выполнение → завершение")
    void projectLifecycle() {
        Project project = service.createProject("Компилятор",
                LocalDate.of(2025, 2, 1), LocalDate.of(2025, 6, 30));
        assertThrows(IllegalStateException.class, project::start);

        service.involveInProject("001", "Компилятор", 80);
        project.start();
        assertEquals(ProjectStatus.ACTIVE, project.getStatus());
        project.suspend();
        assertEquals(ProjectStatus.SUSPENDED, project.getStatus());
        project.resume();
        project.finish();
        assertEquals(ProjectStatus.FINISHED, project.getStatus());
        assertThrows(IllegalStateException.class,
                () -> project.addParticipant(ivanov, 10));
    }

    @Test
    @DisplayName("Преподаватель ведёт курсы и имеет недельную нагрузку")
    void lecturerLoad() {
        Lecturer lecturer = new Lecturer("002", "Сидорова", "sidorova@test.ru",
                "машинное обучение", institute);
        Course first = service.createCourse("CS-101", "Java", 6);
        Course second = service.createCourse("DS-110", "Анализ данных", 4);
        service.assignLecturerToCourse("002", "CS-101");
        service.assignLecturerToCourse("002", "DS-110");

        assertEquals(10, service.getLecturerWeeklyLoad("002"));
        assertEquals(2, lecturer.getCourses().size());
        assertEquals(1, first.getLecturers().size());
        assertEquals(1, second.getLecturers().size());
        assertSame(lecturer, first.getLecturers().get(0));
    }

    @Test
    @DisplayName("Отчёт по кафедре содержит сотрудников, проекты и нагрузку")
    void instituteReport() {
        service.createProject("Компилятор", LocalDate.of(2025, 2, 1), LocalDate.of(2025, 6, 30));
        service.involveInProject("001", "Компилятор", 40);
        String report = service.buildInstituteReport("ФКН", "СП");

        assertTrue(report.contains("Кафедра: СП"));
        assertTrue(report.contains("Иванов"));
        assertNotNull(institute.getAddress());
    }

    @Test
    @DisplayName("Обращение к неизвестному сотруднику даёт понятную ошибку")
    void unknownEmployeeFails() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.buildStaffCard("999"));
        assertTrue(error.getMessage().contains("Сотрудник не найден"));
    }
}
