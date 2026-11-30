package ru.vsu.uis.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Университет — корень модели.
 *
 * <p>Состоит из факультетов (композиция, {@code 1..*}), ведёт общий список сотрудников,
 * а также реестры проектов и учебных курсов. Число сотрудников — производный атрибут
 * {@code numberOfEmployees}.</p>
 */
public class University {

    private final String name;
    private final List<Faculty> faculties = new ArrayList<>();
    private final List<Employee> employees = new ArrayList<>();
    private final List<Project> projects = new ArrayList<>();
    private final List<Course> courses = new ArrayList<>();

    public University(String name) {
        this.name = Employee.requireText(name, "name");
    }

    public String getName() {
        return name;
    }

    /**
     * Добавить факультет (часть композиции: факультет не существует вне университета).
     */
    public Faculty addFaculty(String facultyName) {
        Faculty faculty = new Faculty(facultyName);
        faculties.add(faculty);
        return faculty;
    }

    public List<Faculty> getFaculties() {
        return Collections.unmodifiableList(faculties);
    }

    public Faculty findFaculty(String facultyName) {
        for (Faculty faculty : faculties) {
            if (faculty.getName().equalsIgnoreCase(facultyName)) {
                return faculty;
            }
        }
        return null;
    }

    /**
     * Принять сотрудника на работу (административный персонал и деканы учитываются напрямую).
     */
    public void addEmployee(Employee employee) {
        Objects.requireNonNull(employee, "employee");
        if (!employees.contains(employee)) {
            employees.add(employee);
        }
    }

    public List<Employee> getEmployees() {
        return Collections.unmodifiableList(employees);
    }

    public void addProject(Project project) {
        Objects.requireNonNull(project, "project");
        if (!projects.contains(project)) {
            projects.add(project);
        }
    }

    public List<Project> getProjects() {
        return Collections.unmodifiableList(projects);
    }

    public Project findProject(String projectName) {
        for (Project project : projects) {
            if (project.getName().equalsIgnoreCase(projectName)) {
                return project;
            }
        }
        return null;
    }

    public void addCourse(Course course) {
        Objects.requireNonNull(course, "course");
        if (!courses.contains(course)) {
            courses.add(course);
        }
    }

    public List<Course> getCourses() {
        return Collections.unmodifiableList(courses);
    }

    public Course findCourse(String number) {
        for (Course course : courses) {
            if (course.getNumber().equalsIgnoreCase(number)) {
                return course;
            }
        }
        return null;
    }

    /**
     * Производный атрибут: общее число сотрудников университета.
     * Учитываются явно принятые сотрудники, деканы и научные сотрудники кафедр.
     */
    public int getNumberOfEmployees() {
        Set<Employee> all = new LinkedHashSet<>(employees);
        for (Faculty faculty : faculties) {
            if (faculty.getDean() != null) {
                all.add(faculty.getDean());
            }
            for (Institute institute : faculty.getInstitutes()) {
                all.addAll(institute.getStaff());
            }
        }
        return all.size();
    }

    public Employee findEmployee(String socialSecurityNumber) {
        for (Employee employee : employees) {
            if (employee.getSocialSecurityNumber().equals(socialSecurityNumber)) {
                return employee;
            }
        }
        for (Faculty faculty : faculties) {
            if (faculty.getDean() != null
                    && faculty.getDean().getSocialSecurityNumber().equals(socialSecurityNumber)) {
                return faculty.getDean();
            }
            for (Institute institute : faculty.getInstitutes()) {
                for (ResearchStaff staff : institute.getStaff()) {
                    if (staff.getSocialSecurityNumber().equals(socialSecurityNumber)) {
                        return staff;
                    }
                }
            }
        }
        return null;
    }
}
