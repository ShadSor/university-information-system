package ru.vsu.uis.app;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;

import ru.vsu.uis.model.Course;
import ru.vsu.uis.model.Employee;
import ru.vsu.uis.model.Faculty;
import ru.vsu.uis.model.Institute;
import ru.vsu.uis.model.Lecturer;
import ru.vsu.uis.model.Project;
import ru.vsu.uis.model.ProjectParticipation;
import ru.vsu.uis.model.ResearchStaff;
import ru.vsu.uis.model.University;
import ru.vsu.uis.service.UniversityService;

/**
 * Консольное приложение «Университетская информационная система».
 *
 * <p>Запуск демонстрационного сценария (для скриншота отчёта):
 * {@code java -jar target/university-information-system.jar --demo}.<br>
 * Без аргументов открывается интерактивное меню.</p>
 */
public final class Main {

    private static final int WIDTH = 84;

    private Main() {
    }

    public static void main(String[] args) {
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true,
                StandardCharsets.UTF_8));

        UniversityService service = DemoData.build();
        printHeader(service.getUniversity());

        if (args.length > 0 && "--demo".equalsIgnoreCase(args[0])) {
            printDemo(service);
            return;
        }
        runInteractive(service);
    }

    // ------------------------------------------------------------------ вывод

    private static void printHeader(University university) {
        StringBuilder out = new StringBuilder();
        out.append("=".repeat(WIDTH)).append('\n');
        out.append(center("УНИВЕРСИТЕТСКАЯ ИНФОРМАЦИОННАЯ СИСТЕМА")).append('\n');
        out.append(center(university.getName())).append('\n');
        out.append("-".repeat(WIDTH)).append('\n');
        out.append(center("Java " + System.getProperty("java.version")
                + " · Maven · консольный сценарий")).append('\n');
        out.append("=".repeat(WIDTH)).append('\n');
        System.out.print(out);
    }

    private static void printDemo(UniversityService service) {
        printCatalogue(service.getUniversity());
        printEmployees(service);
        printProjects(service);
        printCourses(service);
        printUseCaseInvolve(service);
        printUseCaseAttach(service);
        printReport(service);
        printStaffCard(service);

        System.out.println();
        System.out.println("=".repeat(WIDTH));
        System.out.println(center("Демонстрационный сценарий выполнен успешно"));
        System.out.println("=".repeat(WIDTH));
    }

    private static void printCatalogue(University university) {
        section("1. СПРАВОЧНИК ФАКУЛЬТЕТОВ И КАФЕДР");
        for (Faculty faculty : university.getFaculties()) {
            System.out.printf("Факультет «%s» (сотрудников: %d)%n",
                    faculty.getName(), faculty.getEmployeeCount());
            for (Institute institute : faculty.getInstitutes()) {
                System.out.printf("   • %s — %s (научных сотрудников: %d)%n",
                        institute.getName(), institute.getAddress(), institute.getStaff().size());
            }
        }
        System.out.printf("Всего сотрудников в университете: %d%n", university.getNumberOfEmployees());
    }

    private static void printEmployees(UniversityService service) {
        section("2. СОТРУДНИКИ");
        for (Employee employee : allEmployees(service)) {
            System.out.println("   " + employee.getCard());
        }
    }

    private static void printProjects(UniversityService service) {
        section("3. ПРОЕКТЫ");
        for (Project project : service.getProjects()) {
            System.out.printf("   «%s»: %s — %s, статус «%s», участников: %d, трудоёмкость: %d ч%n",
                    project.getName(), project.getStartDate(), project.getEndDate(),
                    project.getStatus(), project.getParticipants().size(), project.getTotalHours());
            for (ProjectParticipation participation : project.getParticipations()) {
                System.out.printf("      - %s: %d ч%n",
                        participation.getStaff().getName(), participation.getHours());
            }
        }
    }

    private static void printCourses(UniversityService service) {
        section("4. УЧЕБНЫЕ КУРСЫ");
        for (Course course : service.getCourses()) {
            StringBuilder lecturers = new StringBuilder();
            for (Lecturer lecturer : course.getLecturers()) {
                if (lecturers.length() > 0) {
                    lecturers.append(", ");
                }
                lecturers.append(lecturer.getName());
            }
            System.out.printf("   %s — преподаватели: %s%n", course,
                    lecturers.length() == 0 ? "не назначены" : lecturers);
        }
    }

    private static void printUseCaseInvolve(UniversityService service) {
        section("5. ПРЕЦЕДЕНТ «ВОВЛЕЧЬ СОТРУДНИКА В ПРОЕКТ»");
        ProjectParticipation participation = service.involveInProject(
                "203-103-103", "Анализ данных в образовании", 40);
        System.out.printf("   Создана связь участия: %s%n", participation);
        System.out.printf("   Итоговая трудоёмкость проекта «%s»: %d ч%n",
                participation.getProject().getName(), participation.getProject().getTotalHours());
    }

    private static void printUseCaseAttach(UniversityService service) {
        section("6. ПРЕЦЕДЕНТ «ПРИКРЕПИТЬ СОТРУДНИКА К КАФЕДРЕ»");
        service.attachStaffToInstitute("201-101-101", "Факультет компьютерных наук",
                "Кафедра математического обеспечения ЭВМ");
        ResearchStaff ivanov = service.findResearchStaff("201-101-101");
        System.out.printf("   %s прикреплён к кафедрам:%n", ivanov.getName());
        for (Institute institute : ivanov.getInstitutes()) {
            System.out.printf("      • %s%n", institute.getName());
        }
    }

    private static void printReport(UniversityService service) {
        section("7. ОТЧЁТ ПО КАФЕДРЕ");
        String report = service.buildInstituteReport("Факультет компьютерных наук",
                "Кафедра системного программирования");
        for (String line : report.split("\n")) {
            System.out.println("   " + line);
        }
    }

    private static void printStaffCard(UniversityService service) {
        section("8. СВЕДЕНИЯ О СОТРУДНИКЕ");
        for (String line : service.buildStaffCard("202-102-102").split("\n")) {
            System.out.println("   " + line);
        }
    }

    // ------------------------------------------------------------ интерактив

    private static void runInteractive(UniversityService service) {
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        while (true) {
            System.out.println("-".repeat(WIDTH));
            System.out.println("Меню: 1 — сведения о сотруднике, 2 — отчёт по кафедре,"
                    + " 3 — нагрузка преподавателя,");
            System.out.println("      4 — проекты и курсы, 5 — прикрепить сотрудника к кафедре,"
                    + " 0 — выход");
            System.out.print("Выбор: ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> {
                        System.out.print("Социальный код: ");
                        System.out.println(service.buildStaffCard(scanner.nextLine().trim()));
                    }
                    case "2" -> {
                        System.out.print("Факультет: ");
                        String faculty = scanner.nextLine().trim();
                        System.out.print("Кафедра: ");
                        System.out.print(service.buildInstituteReport(faculty, scanner.nextLine().trim()));
                    }
                    case "3" -> {
                        System.out.print("Социальный код преподавателя: ");
                        System.out.printf("Нагрузка: %d ч/нед%n",
                                service.getLecturerWeeklyLoad(scanner.nextLine().trim()));
                    }
                    case "4" -> {
                        printProjects(service);
                        printCourses(service);
                    }
                    case "5" -> {
                        System.out.print("Социальный код: ");
                        String ssn = scanner.nextLine().trim();
                        System.out.print("Факультет: ");
                        String faculty = scanner.nextLine().trim();
                        System.out.print("Кафедра: ");
                        service.attachStaffToInstitute(ssn, faculty, scanner.nextLine().trim());
                        System.out.println("Сотрудник прикреплён к кафедре.");
                    }
                    case "0" -> {
                        System.out.println("Завершение работы.");
                        return;
                    }
                    default -> System.out.println("Неизвестная команда: " + choice);
                }
            } catch (RuntimeException error) {
                System.out.println("Ошибка: " + error.getMessage());
            }
        }
    }

    // ------------------------------------------------------------- утилиты

    private static List<Employee> allEmployees(UniversityService service) {
        University university = service.getUniversity();
        List<Employee> employees = new java.util.ArrayList<>(university.getEmployees());
        for (Faculty faculty : university.getFaculties()) {
            if (faculty.getDean() != null && !employees.contains(faculty.getDean())) {
                employees.add(faculty.getDean());
            }
            for (Institute institute : faculty.getInstitutes()) {
                for (ResearchStaff staff : institute.getStaff()) {
                    if (!employees.contains(staff)) {
                        employees.add(staff);
                    }
                }
            }
        }
        return employees;
    }

    private static void section(String title) {
        System.out.println();
        int dot = title.indexOf('.');
        if (dot > 0) {
            System.out.println("[" + title.substring(0, dot) + "] "
                    + title.substring(dot + 1).trim());
        } else {
            System.out.println("[" + title + "]");
        }
    }

    private static String center(String text) {
        int padding = Math.max(0, (WIDTH - text.length()) / 2);
        return " ".repeat(padding) + text;
    }
}
