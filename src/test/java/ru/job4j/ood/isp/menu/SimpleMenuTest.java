package ru.job4j.ood.isp.menu;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

import static org.assertj.core.api.Assertions.*;

public class SimpleMenuTest {

    private ByteArrayOutputStream outputStreamCaptor;
    private PrintStream originalOut;
    private final String lineSeparator = System.lineSeparator();
    Printer printer = new Printer();

    @BeforeEach
    void setUp() {
        originalOut = System.out;
        outputStreamCaptor = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outputStreamCaptor));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    public static final ActionDelegate STUB_ACTION = System.out::println;

    @Test
    void whenAddRootMenuItemSuccess() {

        String simulatedInput = "Настройки" + lineSeparator + "1" + lineSeparator;
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));
        Scanner scanner = new Scanner(System.in);
        TodoApp todoApp = new TodoApp(scanner, printer);
        todoApp.toDoAdd();

        String expectedOutput = "Введите название корневого пункта меню:" + lineSeparator
                + "Укажите действие или введите 1 для выполнения стандартного действия:" + lineSeparator
                       + "Пункт меню добавлен" + lineSeparator
        ;

        assertThat(outputStreamCaptor.toString())
                .isEqualTo(expectedOutput);
    }

    @Test
    void whenAddChildMenuItemToExistingParentSuccess() {
        String simulatedInput = "Файл" + lineSeparator + "1" + lineSeparator + "Файл" + lineSeparator + "Сохранить" + lineSeparator
                + "1" + lineSeparator;
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));

        Scanner scanner = new Scanner(System.in);
        TodoApp todoApp = new TodoApp(scanner, printer);
        todoApp.toDoAdd();
        outputStreamCaptor.reset();

        todoApp.toDoAddChild();

        String expectedOutput =
                "Введите название пункта меню к которому желаете добавить подпункт:" + lineSeparator +
                        "Введите название подпункта меню:" + lineSeparator
                        + "Укажите действие или введите 1 для выполнения стандартного действия:" + lineSeparator
                        + "Подпункт меню добавлен" + lineSeparator;

        assertThat(outputStreamCaptor.toString())
                .isEqualTo(expectedOutput);
    }


    @Test
    void whenAddChildMenuItemToNonExistentParentFails() {
        String simulatedInput = "НесуществующийРодитель" + lineSeparator + "Дочерний" + lineSeparator
                + "1" + lineSeparator;
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));

        Scanner scanner = new Scanner(System.in);
        TodoApp todoApp = new TodoApp(scanner, printer);

        todoApp.toDoAddChild();

        String expectedOutput = "Введите название пункта меню к которому желаете добавить подпункт:" + lineSeparator +
                        "Введите название подпункта меню:" + lineSeparator
                + "Укажите действие или введите 1 для выполнения стандартного действия:" + lineSeparator
                       + "Родительский пункт не найден" + lineSeparator;

        assertThat(outputStreamCaptor.toString())
                .isEqualTo(expectedOutput);
    }

    @Test
    void whenExecuteActionForExistingMenuItem() {
        String simulatedInput = "Печать" + lineSeparator + "Привет" + lineSeparator + "Печать" + lineSeparator ;
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));

        Scanner scanner = new Scanner(System.in);
        TodoApp todoApp = new TodoApp(scanner, printer);

        todoApp.toDoAdd();
        outputStreamCaptor.reset();

        todoApp.action();

        String expectedOutput = "Введите название пункта меню:" + lineSeparator
               + "Привет" + lineSeparator;

        assertThat (outputStreamCaptor.toString())
                .isEqualTo(expectedOutput);
    }

    @Test
    void whenExecuteActionForNonExistentMenuItemShowsError() {
        String simulatedInput = "НесуществующийПункт" + lineSeparator;
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));

        Scanner scanner = new Scanner(System.in);
        TodoApp todoApp = new TodoApp(scanner, printer);

        todoApp.action();

        String expectedOutput = "Введите название пункта меню:" + lineSeparator +
                        "Данного пункта не существует: НесуществующийПункт " + lineSeparator;

        assertThat (outputStreamCaptor.toString())
                .isEqualTo(expectedOutput);
    }

    @Test
    void whenPrintMenuToConsole() {
        String simulatedInput = "Пункт 1" + System.lineSeparator() + "1" + System.lineSeparator() + "Пункт 2"
                 + System.lineSeparator() + "1" +  System.lineSeparator()  + "Пункт 1"
                + System.lineSeparator() + "Пункт 1.1" + System.lineSeparator()+ "1"  + System.lineSeparator() + "Пункт 1.1" + System.lineSeparator()
                + "Пункт 1.1.1" + System.lineSeparator()+ "1"  + System.lineSeparator();
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));
        Scanner scanner = new Scanner(System.in);
        TodoApp todoApp = new TodoApp(scanner, printer);

        todoApp.toDoAdd();
        todoApp.toDoAdd();
        todoApp.toDoAddChild();
        todoApp.toDoAddChild();

        outputStreamCaptor.reset();
        todoApp.printAction();

        String output = outputStreamCaptor.toString();

        assertThat(output).contains("Пункт 1");
        assertThat(output).contains("Пункт 2");
        assertThat(output).contains("Пункт 1.1");
        assertThat(output).contains("Пункт 1.1.1");
    }

    @Test
    void whenStandardActionDelegateWorksCorrectly() {
            TodoApp.STANDARD_ACTION.delegate();
            String output =outputStreamCaptor.toString();
            assertThat(output).contains("Действие");
    }

    @Test
    public void whenAddThenReturnSame() {
        Menu menu = new SimpleMenu();
        menu.add(Menu.ROOT, "Сходить в магазин", STUB_ACTION);
        menu.add(Menu.ROOT, "Покормить собаку", STUB_ACTION);
        menu.add("Сходить в магазин", "Купить продукты", STUB_ACTION);
        menu.add("Купить продукты", "Купить хлеб", STUB_ACTION);
        menu.add("Купить продукты", "Купить молоко", STUB_ACTION);
        assertThat(new Menu.MenuItemInfo("Сходить в магазин",
                List.of("Купить продукты"), STUB_ACTION, "1."))
                .isEqualTo(menu.select("Сходить в магазин").get());
        assertThat(new Menu.MenuItemInfo(
                "Купить продукты",
                List.of("Купить хлеб", "Купить молоко"), STUB_ACTION, " 1.1."))
                .isEqualTo(menu.select("Купить продукты").get());
        assertThat(new Menu.MenuItemInfo(
                "Покормить собаку", List.of(), STUB_ACTION, "2."))
                .isEqualTo(menu.select("Покормить собаку").get());
        menu.forEach(i -> System.out.println(i.getNumber() + i.getName()));
    }


}