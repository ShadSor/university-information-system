package ru.vsu.uis.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Кафедра: название и адрес. Принадлежит факультету (композиция), объединяет научных сотрудников.
 */
public class Institute {

    private final String name;
    private final String address;
    private final List<ResearchStaff> staff = new ArrayList<>();

    Institute(String name, String address) {
        this.name = Employee.requireText(name, "name");
        this.address = Employee.requireText(address, "address");
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public List<ResearchStaff> getStaff() {
        return Collections.unmodifiableList(staff);
    }

    /**
     * Прикрепить научного сотрудника к кафедре (служебный метод для обратной ссылки).
     */
    void addStaff(ResearchStaff researchStaff) {
        if (!staff.contains(researchStaff)) {
            staff.add(researchStaff);
            researchStaff.attachTo(this);
        }
    }

    public ResearchStaff findStaff(String socialSecurityNumber) {
        for (ResearchStaff researchStaff : staff) {
            if (researchStaff.getSocialSecurityNumber().equals(socialSecurityNumber)) {
                return researchStaff;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return "Кафедра «" + name + "», " + address;
    }
}
