package ru.vsu.uis.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Преподаватель — научный сотрудник, ведущий учебные курсы.
 *
 * <p>Обобщение {@link ResearchStaff}; связь с {@link Course} — ассоциация «ведёт» *:*.</p>
 */
public class Lecturer extends ResearchStaff {

    private final List<Course> courses = new ArrayList<>();

    public Lecturer(String socialSecurityNumber, String name, String email,
                    String researchArea, Institute institute) {
        super(socialSecurityNumber, name, email, researchArea, institute);
    }

    /**
     * Назначить преподавателя на курс (идемпотентно).
     */
    public void teachCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Не указан курс");
        }
        if (courses.contains(course)) {
            return;
        }
        courses.add(course);
        course.addLecturer(this);
    }

    public List<Course> getCourses() {
        return Collections.unmodifiableList(courses);
    }

    /**
     * Учебная нагрузка — сумма часов в неделю по всем курсам.
     */
    public int getWeeklyLoad() {
        int load = 0;
        for (Course course : courses) {
            load += course.getWeeklyDuration();
        }
        return load;
    }

    @Override
    public String getRole() {
        return "Преподаватель";
    }
}
