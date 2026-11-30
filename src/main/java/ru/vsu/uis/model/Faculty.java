package ru.vsu.uis.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Факультет: название, декан и кафедры (композиция, {@code 1..*}).
 */
public class Faculty {

    private final String name;
    private Dean dean;
    private final List<Institute> institutes = new ArrayList<>();

    Faculty(String name) {
        this.name = Employee.requireText(name, "name");
    }

    public String getName() {
        return name;
    }

    public Dean getDean() {
        return dean;
    }

    /**
     * Назначить декана. Двусторонняя ссылка поддерживается согласованно.
     */
    public void setDean(Dean dean) {
        if (this.dean == dean) {
            return;
        }
        if (this.dean != null) {
            this.dean.assignFaculty(null);
        }
        this.dean = dean;
        if (dean != null) {
            dean.assignFaculty(this);
        }
    }

    /**
     * Открыть кафедру в составе факультета.
     */
    public Institute addInstitute(String instituteName, String address) {
        Institute institute = new Institute(instituteName, address);
        institutes.add(institute);
        return institute;
    }

    public List<Institute> getInstitutes() {
        return Collections.unmodifiableList(institutes);
    }

    public Institute findInstitute(String instituteName) {
        for (Institute institute : institutes) {
            if (institute.getName().equalsIgnoreCase(instituteName)) {
                return institute;
            }
        }
        return null;
    }

    /**
     * Число сотрудников факультета: декан и научные сотрудники всех кафедр
     * (без повторного учёта сотрудников, прикреплённых к нескольким кафедрам).
     */
    public int getEmployeeCount() {
        Set<Employee> employees = new LinkedHashSet<>();
        if (dean != null) {
            employees.add(dean);
        }
        for (Institute institute : institutes) {
            employees.addAll(institute.getStaff());
        }
        return employees.size();
    }

    @Override
    public String toString() {
        return "Факультет «" + name + "»";
    }
}
