package ru.job4j.ood.isp.menu;

import java.util.Scanner;

/**
 * 6. Создайте простенький класс TodoApp. Этот класс будет представлять собой консольное приложение,
 * которое позволяет:
 * Добавить элемент в корень меню;
 * Добавить элемент к родительскому элементу;
 * Вызвать действие, привязанное к пункту меню (действие можно сделать константой,
 * например, ActionDelete DEFAULT_ACTION = () -> System.out.println("Some action")
 * и указывать при добавлении элемента в меню);
 * Вывести меню в консоль.
 */
public class TodoApp {

    public static final ActionDelegate STANDARD_ACTION = () -> System.out.println("Действие");
    private final SimpleMenu simpleMenu = new SimpleMenu();
    private final Printer menuPrinter;
    private final Scanner sc;

    public TodoApp(Scanner sc, Printer menuPrinter) {
        this.sc = sc;
        this.menuPrinter = menuPrinter;
    }

    protected void toDoAdd() {
        System.out.println("Введите название корневого пункта меню:");
        String parent = sc.nextLine();
        System.out.println("Укажите действие или введите 1 для выполнения стандартного действия:");
        String input = sc.nextLine();
        ActionDelegate action;
        if (input != null && input.trim().equals("1")) {
            action = STANDARD_ACTION;
        } else {
            action = () -> System.out.println(input);
        }
        simpleMenu.add(Menu.ROOT, parent, action);
        System.out.println("Пункт меню добавлен");
    }

    public void toDoAddChild() {
        System.out.println("Введите название пункта меню к которому желаете добавить подпункт:");
        String parent = sc.nextLine();
        System.out.println("Введите название подпункта меню:");
        String child = sc.nextLine();
        System.out.println("Укажите действие или введите 1 для выполнения стандартного действия:");
        String input = sc.nextLine();
        ActionDelegate action;
        if (input != null && input.trim().equals("1")) {
            action = STANDARD_ACTION;
        } else {
            action = () -> System.out.println(input);
        }
        if (simpleMenu.add(parent, child, action)) {
            System.out.println("Подпункт меню добавлен");
        } else {
            System.out.println("Родительский пункт не найден");
        }
    }

    public void action() {
        System.out.println("Введите название пункта меню:");
        String name = sc.nextLine();
        simpleMenu.select(name).ifPresentOrElse(item -> item.getActionDelegate().delegate(),
                () -> System.out.printf("Данного пункта не существует: %s %n", name)
        );
    }

    public void printAction() {
        menuPrinter.print(simpleMenu);
        System.out.println();
    }

    public void exit() {
        System.exit(0);
    }


    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            Printer menuPrinter = new Printer();
            TodoApp todoApp = new TodoApp(scanner, menuPrinter);
            SimpleMenu menu = new SimpleMenu();
            menu.add(Menu.ROOT, "Добавить элемент в корень меню", todoApp::toDoAdd);
            menu.add(Menu.ROOT, "Добавить элемент к родительскому элементу", todoApp::toDoAddChild);
            menu.add(Menu.ROOT, "Вызвать действие, привязанное к пункту меню", todoApp::action);
            menu.add(Menu.ROOT, "Вывести меню в консоль", todoApp::printAction);
            menu.add(Menu.ROOT, "Выйти", todoApp::exit);

            while (true) {
                menuPrinter.print(menu);
                System.out.println("Введите номер пункта: ");
                String input = scanner.nextLine();

                String result = switch (input) {
                    case "1" -> "Добавить элемент в корень меню";
                    case "2" -> "Добавить элемент к родительскому элементу";
                    case "3" -> "Вызвать действие, привязанное к пункту меню";
                    case "4" -> "Вывести меню в консоль";
                    case "5" -> "Выйти";
                    default -> "";
                };

                menu.select(result)
                        .ifPresentOrElse(
                                item -> item.getActionDelegate().delegate(),
                                () -> System.out.println("✗ Неверный ввод. Попробуйте снова.")
                        );
            }
        }
    }
}


