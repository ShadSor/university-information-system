package ru.vsu.uis.service;

import java.time.LocalDate;
import java.util.List;

import ru.vsu.uis.model.AdministrativeStaff;
import ru.vsu.uis.model.Course;
import ru.vsu.uis.model.Dean;
import ru.vsu.uis.model.Employee;
import ru.vsu.uis.model.Faculty;
import ru.vsu.uis.model.Institute;
import ru.vsu.uis.model.Lecturer;
import ru.vsu.uis.model.Project;
import ru.vsu.uis.model.ProjectParticipation;
import ru.vsu.uis.model.ResearchStaff;
import ru.vsu.uis.model.University;

/**
 * Сервисный слой (контроллер прецедентов): реализует сценарии использования
 * «Университетской информационной системы» поверх объектной модели.
 *
 * <p>Все методы сервиса присутствуют на диаграмме классов, а вызовы из диаграммы
 * последовательностей (docs/diagrams/sequence-involve.puml) соответствуют этим методам.</p>
 */
public class UniversityService {

    private final University university;

    public UniversityService(University university) {
        this.university = university;
    }

    public University getUniversity() {
        return university;
    }

    // ------------------------------------------------------- ведение справочников

    public Faculty createFaculty(String facultyName) {
        return university.addFaculty(facultyName);
    }

    public Institute createInstitute(String facultyName, String instituteName, String address) {
        return findFaculty(facultyName).addInstitute(instituteName, address);
    }

    public Course createCourse(String number, String name, int weeklyDuration) {
        Course course = new Course(number, name, weeklyDuration);
        university.addCourse(course);
        return course;
    }

    public Project createProject(String name, LocalDate startDate, LocalDate endDate) {
        Project project = new Project(name, startDate, endDate);
        university.addProject(project);
        return project;
    }

    /**
     * Принять научного сотрудника на кафедру (он сразу прикреплён к ней).
     */
    public ResearchStaff hireResearchStaff(String socialSecurityNumber, String name, String email,
                                           String researchArea, String facultyName,
                                           String instituteName) {
        Institute institute = findInstitute(facultyName, instituteName);
        return new ResearchStaff(socialSecurityNumber, name, email, researchArea, institute);
    }

    /**
     * Принять административного сотрудника.
     */
    public AdministrativeStaff hireAdministrativeStaff(String socialSecurityNumber, String name,
                                                       String email, String position) {
        AdministrativeStaff staff = new AdministrativeStaff(socialSecurityNumber, name, email, position);
        university.addEmployee(staff);
        return staff;
    }

    // ------------------------------------------------------------------ поиск

    public Faculty findFaculty(String facultyName) {
        Faculty faculty = university.findFaculty(facultyName);
        if (faculty == null) {
            throw new IllegalArgumentException("Факультет не найден: " + facultyName);
        }
        return faculty;
    }

    public Institute findInstitute(String facultyName, String instituteName) {
        Institute institute = findFaculty(facultyName).findInstitute(instituteName);
        if (institute == null) {
            throw new IllegalArgumentException("Кафедра не найдена: " + instituteName);
        }
        return institute;
    }

    public Employee findEmployee(String socialSecurityNumber) {
        Employee employee = university.findEmployee(socialSecurityNumber);
        if (employee == null) {
            throw new IllegalArgumentException("Сотрудник не найден: " + socialSecurityNumber);
        }
        return employee;
    }

    public ResearchStaff findResearchStaff(String socialSecurityNumber) {
        Employee employee = findEmployee(socialSecurityNumber);
        if (!(employee instanceof ResearchStaff staff)) {
            throw new IllegalArgumentException("Сотрудник не является научным сотрудником: "
                    + socialSecurityNumber);
        }
        return staff;
    }

    public Project findProject(String projectName) {
        Project project = university.findProject(projectName);
        if (project == null) {
            throw new IllegalArgumentException("Проект не найден: " + projectName);
        }
        return project;
    }

    public Course findCourse(String number) {
        Course course = university.findCourse(number);
        if (course == null) {
            throw new IllegalArgumentException("Курс не найден: " + number);
        }
        return course;
    }

    public List<Project> getProjects() {
        return university.getProjects();
    }

    public List<Course> getCourses() {
        return university.getCourses();
    }

    // -------------------------------------------------------------- прецеденты

    /**
     * Прецедент «Прикрепить научного сотрудника к кафедре».
     */
    public void attachStaffToInstitute(String socialSecurityNumber, String facultyName,
                                       String instituteName) {
        ResearchStaff staff = findResearchStaff(socialSecurityNumber);
        Institute institute = findInstitute(facultyName, instituteName);
        staff.attachTo(institute);
    }

    /**
     * Прецедент «Назначить декана».
     */
    public void appointDean(String socialSecurityNumber, String facultyName) {
        Employee employee = findEmployee(socialSecurityNumber);
        if (!(employee instanceof Dean dean)) {
            throw new IllegalStateException("Сотрудник не является деканом: " + employee.getName());
        }
        Faculty faculty = findFaculty(facultyName);
        dean.appointTo(faculty);
    }

    /**
     * Прецедент «Вовлечь сотрудника в проект».
     */
    public ProjectParticipation involveInProject(String socialSecurityNumber, String projectName,
                                                 int hours) {
        ResearchStaff staff = findResearchStaff(socialSecurityNumber);
        Project project = findProject(projectName);
        return staff.joinProject(project, hours);
    }

    /**
     * Прецедент «Назначить преподавателя на курс».
     */
    public void assignLecturerToCourse(String socialSecurityNumber, String courseNumber) {
        Employee employee = findEmployee(socialSecurityNumber);
        if (!(employee instanceof Lecturer lecturer)) {
            throw new IllegalStateException("Сотрудник не является преподавателем: " + employee.getName());
        }
        lecturer.teachCourse(findCourse(courseNumber));
    }

    public int getLecturerWeeklyLoad(String socialSecurityNumber) {
        Employee employee = findEmployee(socialSecurityNumber);
        if (!(employee instanceof Lecturer lecturer)) {
            throw new IllegalStateException("Сотрудник не является преподавателем: " + employee.getName());
        }
        return lecturer.getWeeklyLoad();
    }

    /**
     * Прецедент «Сформировать отчёт по кафедре».
     */
    public String buildInstituteReport(String facultyName, String instituteName) {
        Faculty faculty = findFaculty(facultyName);
        Institute institute = findInstitute(facultyName, instituteName);
        StringBuilder report = new StringBuilder();
        report.append("Кафедра: ").append(institute.getName()).append('\n');
        report.append("Факультет: ").append(faculty.getName()).append('\n');
        report.append("Адрес: ").append(institute.getAddress()).append('\n');
        report.append("Декан: ")
                .append(faculty.getDean() == null ? "не назначен" : faculty.getDean().getName())
                .append('\n');
        report.append("Сотрудников на кафедре: ").append(institute.getStaff().size()).append('\n');
        for (ResearchStaff staff : institute.getStaff()) {
            report.append("  - ").append(staff.getCard())
                    .append("; проектов: ").append(staff.getParticipations().size())
                    .append(", часов: ").append(staff.getTotalHours());
            if (staff instanceof Lecturer lecturer) {
                report.append(", курсов: ").append(lecturer.getCourses().size())
                        .append(", нагрузка: ").append(lecturer.getWeeklyLoad()).append(" ч/нед");
            }
            report.append('\n');
        }
        return report.toString();
    }

    /**
     * Прецедент «Получить сведения о сотруднике».
     */
    public String buildStaffCard(String socialSecurityNumber) {
        Employee employee = findEmployee(socialSecurityNumber);
        StringBuilder card = new StringBuilder(employee.getCard());
        if (employee instanceof ResearchStaff staff) {
            card.append("\n  кафедры: ");
            for (int i = 0; i < staff.getInstitutes().size(); i++) {
                if (i > 0) {
                    card.append("; ");
                }
                card.append(staff.getInstitutes().get(i).getName());
            }
            card.append("\n  проекты:");
            if (staff.getParticipations().isEmpty()) {
                card.append(" нет");
            }
            for (ProjectParticipation participation : staff.getParticipations()) {
                card.append("\n    - ").append(participation.getProject().getName())
                        .append(", ").append(participation.getHours()).append(" ч");
            }
            if (employee instanceof Lecturer lecturer) {
                card.append("\n  курсы:");
                for (Course course : lecturer.getCourses()) {
                    card.append("\n    - ").append(course);
                }
                card.append("\n  учебная нагрузка: ").append(lecturer.getWeeklyLoad()).append(" ч/нед");
            }
        }
        return card.toString();
    }
}
