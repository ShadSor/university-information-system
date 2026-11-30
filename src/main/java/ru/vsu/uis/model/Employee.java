package ru.vsu.uis.model;

import java.util.Objects;

/**
 * Сотрудник университета — корень иерархии персонала.
 *
 * <p>Атрибуты по модели: социальный код ({@code socialSecurityNumber}), имя ({@code name}),
 * электронный адрес ({@code email}).</p>
 */
public abstract class Employee {

    private final String socialSecurityNumber;
    private String name;
    private String email;

    protected Employee(String socialSecurityNumber, String name, String email) {
        this.socialSecurityNumber = requireText(socialSecurityNumber, "socialSecurityNumber");
        this.name = requireText(name, "name");
        this.email = requireText(email, "email");
    }

    public String getSocialSecurityNumber() {
        return socialSecurityNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = requireText(name, "name");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = requireText(email, "email");
    }

    /**
     * Роль сотрудника в предметной области (декан, научный сотрудник, преподаватель, администратор).
     */
    public abstract String getRole();

    /**
     * Короткая карточка сотрудника для отчётов и консольного вывода.
     */
    public String getCard() {
        return String.format("%s: %s | SSN %s | %s", getRole(), name, socialSecurityNumber, email);
    }

    @Override
    public String toString() {
        return getCard();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Employee employee)) {
            return false;
        }
        return socialSecurityNumber.equals(employee.socialSecurityNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(socialSecurityNumber);
    }

    static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Поле '" + field + "' не может быть пустым");
        }
        return value.trim();
    }
}
