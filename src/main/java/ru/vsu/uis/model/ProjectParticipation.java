package ru.vsu.uis.model;

/**
 * Ассоциативный класс «участие в проекте»: связывает научного сотрудника и проект
 * и хранит количество часов.
 */
public class ProjectParticipation {

    private final ResearchStaff staff;
    private final Project project;
    private int hours;

    ProjectParticipation(ResearchStaff staff, Project project, int hours) {
        this.staff = staff;
        this.project = project;
        this.hours = hours;
    }

    public ResearchStaff getStaff() {
        return staff;
    }

    public Project getProject() {
        return project;
    }

    public int getHours() {
        return hours;
    }

    public void setHours(int hours) {
        if (hours <= 0) {
            throw new IllegalArgumentException("Количество часов должно быть положительным");
        }
        this.hours = hours;
    }

    @Override
    public String toString() {
        return staff.getName() + " → «" + project.getName() + "»: " + hours + " ч";
    }
}
