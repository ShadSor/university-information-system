package ru.vsu.uis.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Научный сотрудник.
 *
 * <p>Прикреплён по крайней мере к одной кафедре ({@code 1..*} со стороны
 * {@link Institute}), имеет область исследований ({@code researchArea}) и может участвовать
 * в проектах ({@link ProjectParticipation}) с указанием числа часов.</p>
 */
public class ResearchStaff extends Employee {

    private final String researchArea;
    private final List<Institute> institutes = new ArrayList<>();
    private final List<ProjectParticipation> participations = new ArrayList<>();

    /**
     * @param institute кафедра, к которой сотрудник прикрепляется при создании
     *                  (инвариант «не менее одной кафедры»)
     */
    public ResearchStaff(String socialSecurityNumber, String name, String email,
                         String researchArea, Institute institute) {
        super(socialSecurityNumber, name, email);
        this.researchArea = requireText(researchArea, "researchArea");
        attachTo(Objects.requireNonNull(institute, "institute"));
    }

    public String getResearchArea() {
        return researchArea;
    }

    /**
     * Прикрепить сотрудника к кафедре (идемпотентно).
     */
    public final void attachTo(Institute institute) {
        Objects.requireNonNull(institute, "institute");
        if (institutes.contains(institute)) {
            return;
        }
        institutes.add(institute);
        institute.addStaff(this);
    }

    public List<Institute> getInstitutes() {
        return Collections.unmodifiableList(institutes);
    }

    /**
     * Вовлечь сотрудника в проект с указанием количества часов.
     *
     * @return созданная связь «участие в проекте» (ассоциативный класс)
     */
    public ProjectParticipation joinProject(Project project, int hours) {
        Objects.requireNonNull(project, "project");
        return project.addParticipant(this, hours);
    }

    public List<ProjectParticipation> getParticipations() {
        return Collections.unmodifiableList(participations);
    }

    /**
     * Суммарная загрузка сотрудника по всем проектам, часов.
     */
    public int getTotalHours() {
        int total = 0;
        for (ProjectParticipation participation : participations) {
            total += participation.getHours();
        }
        return total;
    }

    /**
     * Служебный метод: вызывается только {@link Project#addParticipant}.
     */
    void addParticipation(ProjectParticipation participation) {
        participations.add(participation);
    }

    @Override
    public String getRole() {
        return "Научный сотрудник";
    }

    @Override
    public String getCard() {
        return super.getCard() + " | области: " + researchArea;
    }
}
