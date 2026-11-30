package ru.vsu.uis.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Проект: название, даты начала и окончания, участники с часами загрузки.
 *
 * <p>Жизненный цикл: {@link ProjectStatus#CREATED} → {@link ProjectStatus#RECRUITING}
 * → {@link ProjectStatus#ACTIVE} ⇄ {@link ProjectStatus#SUSPENDED} → {@link ProjectStatus#FINISHED}
 * (см. диаграмму состояний docs/diagrams/state-project.puml).</p>
 */
public class Project {

    private final String name;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private ProjectStatus status = ProjectStatus.CREATED;
    private final List<ProjectParticipation> participations = new ArrayList<>();

    public Project(String name, LocalDate startDate, LocalDate endDate) {
        this.name = Employee.requireText(name, "name");
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Даты проекта обязательны");
        }
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Дата окончания не может быть раньше даты начала");
        }
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public String getName() {
        return name;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    /**
     * Вовлечь сотрудника в проект. Создаёт ассоциативный класс {@link ProjectParticipation}.
     * Разрешено в состояниях «Создан» и «Набор участников»; переводит проект в «Набор участников».
     */
    public ProjectParticipation addParticipant(ResearchStaff staff, int hours) {
        if (status == ProjectStatus.FINISHED) {
            throw new IllegalStateException("Нельзя добавить участника в завершённый проект");
        }
        if (hours <= 0) {
            throw new IllegalArgumentException("Количество часов должно быть положительным");
        }
        if (staff == null) {
            throw new IllegalArgumentException("Не указан сотрудник");
        }
        ProjectParticipation participation = new ProjectParticipation(staff, this, hours);
        participations.add(participation);
        staff.addParticipation(participation);
        if (status == ProjectStatus.CREATED) {
            status = ProjectStatus.RECRUITING;
        }
        return participation;
    }

    /**
     * Запустить проект: не менее одного участника, состояние «Набор участников».
     */
    public void start() {
        if (status != ProjectStatus.RECRUITING) {
            throw new IllegalStateException("Запустить можно только проект в состоянии «Набор участников»");
        }
        if (participations.isEmpty()) {
            throw new IllegalStateException("В проекте нет участников");
        }
        status = ProjectStatus.ACTIVE;
    }

    /**
     * Приостановить выполняющийся проект.
     */
    public void suspend() {
        if (status != ProjectStatus.ACTIVE) {
            throw new IllegalStateException("Приостановить можно только выполняющийся проект");
        }
        status = ProjectStatus.SUSPENDED;
    }

    /**
     * Возобновить приостановленный проект.
     */
    public void resume() {
        if (status != ProjectStatus.SUSPENDED) {
            throw new IllegalStateException("Возобновить можно только приостановленный проект");
        }
        status = ProjectStatus.ACTIVE;
    }

    /**
     * Завершить проект.
     */
    public void finish() {
        if (status != ProjectStatus.ACTIVE && status != ProjectStatus.SUSPENDED) {
            throw new IllegalStateException("Завершить можно только выполняющийся или приостановленный проект");
        }
        status = ProjectStatus.FINISHED;
    }

    public List<ProjectParticipation> getParticipations() {
        return Collections.unmodifiableList(participations);
    }

    /**
     * Участники проекта (производный список по ассоциативному классу).
     */
    public List<ResearchStaff> getParticipants() {
        List<ResearchStaff> staff = new ArrayList<>();
        for (ProjectParticipation participation : participations) {
            staff.add(participation.getStaff());
        }
        return staff;
    }

    /**
     * Суммарная трудоёмкость проекта, часов.
     */
    public int getTotalHours() {
        int total = 0;
        for (ProjectParticipation participation : participations) {
            total += participation.getHours();
        }
        return total;
    }

    @Override
    public String toString() {
        return "Проект «" + name + "» (" + startDate + "–" + endDate + ", " + status + ")";
    }
}
