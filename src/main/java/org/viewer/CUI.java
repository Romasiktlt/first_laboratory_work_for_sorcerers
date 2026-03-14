package org.viewer;

import org.logger.MissionsLogger;
import org.parsers.Parser;
import org.model.Mission;
import org.model.Sorcerer;
import org.model.Technique;
import org.parsers.MissionParserFactory;

import java.io.File;
import java.util.List;
import java.util.Scanner;

public class CUI {
    private static final Scanner scanner = new Scanner(System.in);
    private static final MissionsLogger logger = new MissionsLogger();

    public static void show_interface() {
        while (true) {
            System.out.println("ЛОКАЛЬНЫЙ АНАЛИЗАТОР МИССИЙ МАГОВ");
            System.out.println("1. Посмотреть логи миссий");
            System.out.println("2. Добавить новую миссию");
            System.out.println("3. Выйти из программы");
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
                    File file = new File(path);
                    if (file.exists() && file.isFile()) {
                        try {
                            Parser<Mission> parser = MissionParserFactory.get_parser(file);
                            Mission mission = parser.parse(file);
                            System.out.println("\nФайл успешно обработан:");
                            printMission(mission);
                            logger.writeLog(mission);
                        } catch (Exception e) {
                            System.err.println("Ошибка при обработке файла: " + e.getMessage());
                            e.printStackTrace();
                        }
                    } else {
                        System.out.println("Ошибка: Файл не найден по указанному пути.\n");
                    }
                    break;
                case "3":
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
        System.out.println("ID миссии: " + mission.getMissionId());
        System.out.println("Дата: " + mission.getDate());
        System.out.println("Локация: " + mission.getLocation());
        System.out.println("Итог: " + mission.getOutcome());
        System.out.println("Ущерб: " + mission.getDamageCost());
        System.out.println("Название проклятия: " + mission.getCurse().getName() +
                ". Его уровень опасности: " + mission.getCurse().getThreatLevel());
        System.out.println("Маги: ");
        for (Sorcerer s: mission.getSorcerers()) {
            System.out.println(s.getName() + ". Его ранг: " + s.getRank());
        }
        System.out.println("Техники: ");
        for (Technique t: mission.getTechniques()) {
            System.out.println("Техника под названием \"" + t.getName() +
                    "\", типа \"" + t.getType() + "\" владельца " + t.getOwner() +
                    " с уроном " + t.getDamage());
        }
        System.out.println("Комментарий к миссии: " + mission.getComment());
        System.out.println("-----------------------------------------------");
    }
}