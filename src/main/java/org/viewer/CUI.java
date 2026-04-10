package org.viewer;

import org.logger.MissionsLogger;
import org.parsers.Parser;
import org.model.Mission;
import org.model.Sorcerer;
import org.model.Technique;
import org.parsers.MissionParserFactory;
import org.source.FileDataSource;
import org.source.MissionDataSource;
import org.viewer.printer.*;

import java.io.File;
import java.util.List;
import java.util.Scanner;

public class CUI {
    private static final Scanner scanner = new Scanner(System.in);
    private static final MissionsLogger logger = new MissionsLogger();
    private static MissionPrinter printer = new BasicMissionPrinter();
    private static final MissionParserFactory parserFactory = new MissionParserFactory();

    public void show_interface() {
        while (true) {
            System.out.println("\nЛОКАЛЬНЫЙ АНАЛИЗАТОР МИССИЙ МАГОВ");
            System.out.println("1. Посмотреть логи миссий");
            System.out.println("2. Добавить новую миссию");
            System.out.println("3. Выбрать формат вывода миссий");
            System.out.println("4. Выйти из программы");
            System.out.print("Выберите нужное: ");

            String a = scanner.nextLine();
            switch (a) {
                case "1":
                    List<Mission> missions = logger.getLogs();
                    if (missions.isEmpty()) {System.out.println("Лог файл еще не создан или пуст.");}
                    else {
                        System.out.println("ИСТОРИЯ МИССИЙ");
                        for (Mission m: missions) {
                            printMission(m);
                        }
                    }
                    break;
                case "2":
                    System.out.print("Введите путь к файлу миссии: ");
                    String path = scanner.nextLine();
                    MissionDataSource source = new FileDataSource(new File(path));
                    if (source.isValid()) {
                        try {
                            Parser<Mission> parser = parserFactory.get_parser(source);
                            Mission mission = parser.parse(source);
                            System.out.println("\nИсточник успешно обработан:");
                            printMission(mission);
                            logger.writeLog(mission);
                        } catch (Exception e) {
                            System.err.println("Ошибка при обработке источника: " + e.getMessage());
                            e.printStackTrace();
                        }
                    } else {
                        System.out.println("Ошибка: Источник недоступен.\n");
                    }
                    break;
                case "3":
                    System.out.println("\nНастройка формата вывода:");
                    System.out.println("1. Базовая инфо (ID, локация, результат)");
                    System.out.println("2. Basic 2. База + маги + проклятие");
                    System.out.println("3. Detailed. Basic 2 + дата, урон, техники, комментарий");
                    System.out.println("4. Экстра информация. Detailed + дополнительная информация");
                    boolean f = true;
                    while (f) {
                        System.out.print("Выберите нужное: ");
                        String choice = scanner.nextLine();
                        switch (choice) {
                            case "1":
                                printer = new BasicMissionPrinter();
                                f = false;
                                break;
                            case "2":
                                printer = new BasicMissionDecorator(new BasicMissionPrinter());
                                f = false;
                                break;
                            case "3":
                                printer = new DetailedMissionDecorator(new BasicMissionDecorator(
                                    new BasicMissionPrinter()));
                                f = false;
                                break;
                            case "4":
                                printer = new ExtraFieldsMissionDecorator(
                                    new DetailedMissionDecorator(
                                            new BasicMissionDecorator(
                                                    new BasicMissionPrinter())));
                                f = false;
                                break;
                            default:
                                System.out.println("Неверный ввод, попробуйте снова.");
                        }
                    }
                    System.out.println("Формат вывода изменен.");
                    break;
                case "4":
                    System.out.println("До свидания!");
                    scanner.close();
                    return;
                default:
                    System.out.println("Неверный ввод, попробуйте снова.\n");
            }
        }
    }

    public static void printMission(Mission mission) {
        System.out.println("-----------------------------------------------");
        System.out.println(printer.formalize(mission));
        System.out.println("-----------------------------------------------");
    }

    public void add_parser(Parser<Mission> p) {
        parserFactory.register_parser(p);
    }
}