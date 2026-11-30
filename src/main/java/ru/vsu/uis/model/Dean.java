package ru.vsu.uis.model;

/**
 * Декан — сотрудник университета, возглавляющий факультет.
 *
 * <p>Между {@link Dean} и {@link Faculty} — ассоциация «руководит» (1 декан — 1 факультет,
 * факультет имеет не более одного декана). Ссылки с двух сторон поддерживаются согласованно.</p>
 */
public class Dean extends Employee {

    private Faculty faculty;

    public Dean(String socialSecurityNumber, String name, String email) {
        super(socialSecurityNumber, name, email);
    }

    /**
     * Назначить декана руководителем факультета.
     */
    public void appointTo(Faculty faculty) {
        if (faculty == null) {
            throw new IllegalArgumentException("Не указан факультет");
        }
        faculty.setDean(this);
    }

    public Faculty getFaculty() {
        return faculty;
    }

    /**
     * Служебный метод: вызывается только {@link Faculty#setDean(Dean)}, чтобы ссылки не разъехались.
     */
    void assignFaculty(Faculty faculty) {
        this.faculty = faculty;
    }

    @Override
    public String getRole() {
        return "Декан";
    }

    @Override
    public String getCard() {
        String facultyName = faculty == null ? "факультет не назначен" : faculty.getName();
        return super.getCard() + " | " + facultyName;
    }
}
