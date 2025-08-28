import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.*;

public class Filter {

    private static String savePath = ".";
    private static String filenamePrefix = "";
    private static boolean sStat = false;
    private static boolean fStat = false;
    private static boolean addToFile = false;

    public static void main(String[] args) {
        boolean flag = true;
        while (flag) {
            System.out.println("Выберете действие:\n1. Отсортировать новые данные\n2. Завершить работу приложения\n");
            Scanner scanner = new Scanner(System.in);
            switch (scanner.nextLine()) {
                case "1":
                    System.out.println("""
                            Укажите имена файлов, данные из которых нужно отсортировать. Дополнительно:
                            1. С помощью опции -o можно задать путь для результатов;
                            2. С помощью опции -p можно задать префикс имен выходных файлов;
                            3. С помощью опций -s и -f можно вывести в консоль краткую и полную статистику по каждому типу данных;
                            4. С помощью опции -a можно задать режим добавления в существующий файл (по умолчанию файлы перезаписываются).
                            Пример in1.txt in2.txt -s -a -p sample-.
                            """);
                    List<String> filesToSort = checkCommand(inputCommand());
                    if (filesToSort.isEmpty()) {
                        System.out.println("Не указаны файлы для сортировки");
                        return;
                    } else {
                        writeToFile(readData(filesToSort));
                    }
                    break;
                case "2":
                    System.out.println("Приложение завершило работу.");
                    flag = false;
                    break;
                default:
                    System.out.println("Такого пункта меню не существует, выберете из предложенных\n");
                    break;
            }
        }
    }

    public static String[] inputCommand() {
        Scanner scanner = new Scanner(System.in);
        return scanner.nextLine().split(" ");
    }

    private static ArrayList<String> checkCommand(String[] args) {

        ArrayList<String> fileNames = new ArrayList<>();

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "-o":
                    if (i + 1 < args.length
                            && !Objects.equals(args[i + 1], "-p")
                            && !Objects.equals(args[i + 1], "-s")
                            && !Objects.equals(args[i + 1], "-f")
                            && !Objects.equals(args[i + 1], "-a")) {
                        savePath = args[++i];
                    } else {
                        System.err.println("Вы не указали путь. Файлы будут записаны в директорию по умолчанию");
                    }
                    break;
                case "-p":
                    if (i + 1 < args.length
                            && !Objects.equals(args[i + 1], "-o")
                            && !Objects.equals(args[i + 1], "-s")
                            && !Objects.equals(args[i + 1], "-f")
                            && !Objects.equals(args[i + 1], "-a")) {
                        filenamePrefix = args[++i];
                    } else {
                        System.err.println("Вы не указали префикс. Имя файла будет задано по умолчанию");
                    }
                    break;
                case "-s":
                    sStat = true;
                    break;
                case "-f":
                    fStat = true;
                    break;
                case "-a":
                    addToFile = true;
                    break;
                default:
                    fileNames.add(args[i]);
            }
        }
        return fileNames;
    }

    private static ArrayList<String> readData(List<String> files) {

        ArrayList<String> data = new ArrayList<>();

        for (String file : files) {
            String line;
            try (BufferedReader reader = Files.newBufferedReader(Paths.get(file))) {
                while ((line = reader .readLine()) != null) {
                    line = line.trim();
                    data.add(line);
                }
            } catch (IOException e) {
                System.err.println("Файл не найден!\n");
            }
        }
        return data;
    }

    private static BufferedWriter createFile(String filename) throws IOException {
        Path path = Paths.get(savePath, filenamePrefix + filename);
        if (addToFile) {
            return Files.newBufferedWriter(path,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND);
        } else {
            return Files.newBufferedWriter(path,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING);
        }
    }

    private static void writeToFile(ArrayList<String> data) {
        BufferedWriter dataInt = null;
        BufferedWriter dataFloat = null;
        BufferedWriter dataString = null;
        int countInt = 0;
        int countFloat = 0;
        int countStr = 0;
        ArrayList<String> intStat = new ArrayList<>();
        ArrayList<String> floatStat = new ArrayList<>();
        ArrayList<String> stringStat = new ArrayList<>();

        try {
            for (String datum : data) {
                if (isInteger(datum) || isLong(datum)) {
                    if (dataInt == null) {
                        dataInt = createFile("integers.txt");
                    }
                    dataInt.write(datum + "\n");
                    countInt++;
                    intStat.add(datum);
                } else if (isFloat(datum)) {
                    if (dataFloat == null) {
                        dataFloat = createFile("floats.txt");
                    }
                    dataFloat.write(datum + "\n");
                    countFloat++;
                    floatStat.add(datum);
                } else {
                    if (dataString == null) {
                        dataString = createFile("strings.txt");
                    }
                    dataString.write(datum + "\n");
                    countStr++;
                    stringStat.add(datum);
                }
            }

            if (sStat) {
                System.out.println("Краткая статистика: " + "\n" +
                        "Целые числа: " + countInt + "\n" +
                        "Вещественные числа: " + countFloat + "\n" +
                        "Строки: " + countStr + "\n");
            } else if (fStat) {
                System.out.println("Полная статистика: " + "\n");
                intStats(intStat);
                floatStats(floatStat);
                stringStats(stringStat);
            }
        } catch (IOException e) {
            System.err.println("Не удалось записать данные: " + e.getMessage());
        } finally {
            try {
                if (dataInt != null) {
                    dataInt.close();
                }
            } catch (IOException ignored) {}
            try {
                if (dataFloat != null) {
                    dataFloat.close();
                }
            } catch (IOException ignored) {}
            try {
                if (dataString != null) {
                    dataString.close();
                }
            } catch (IOException ignored) {}
        }
    }

    private static boolean isInteger(String str) {
        try {
            Integer.parseInt(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static boolean isLong(String str) {
        try {
            Long.parseLong(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static boolean isFloat(String str) {
        try {
            Float.parseFloat(str);
            return str.contains(".") || str.contains("e") || str.contains("E");
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static void intStats(ArrayList<String> list) {
        List<Long> longs = new ArrayList<>();
        for (String i : list) {
            longs.add(Long.parseLong(i));
        }
        int count = list.size();
        long min = Collections.min(longs);
        long max = Collections.max(longs);
        long sum = 0;
        for (Long i : longs) {
            sum += i;
        }
        System.out.println("Целые числа: ");
        System.out.println("Количество: " + count);
        System.out.println("Минимальное значение: " + min);
        System.out.println("Максимальное значение: " + max);
        System.out.println("Сумма: " + sum);
        System.out.println("Среднее: " + (sum / count) + "\n");
    }

    private static void floatStats(ArrayList<String> list) {
        List<Float> floats = new ArrayList<>();
        for (String i : list) {
            floats.add(Float.parseFloat(i));
        }
        int count = list.size();
        float min = Collections.min(floats);
        float max = Collections.max(floats);
        float sum = 0;
        for (float i : floats) {
            sum += i;
        }
        System.out.println("Вещественные числа: ");
        System.out.println("Количество: " + count);
        System.out.println("Минимальное значение: " + min);
        System.out.println("Максимальное значение: " + max);
        System.out.println("Сумма: " + sum);
        System.out.println("Среднее: " + (sum / count) + "\n");
    }

    private static void stringStats(ArrayList<String> list) {
        int count = list.size();
        int min = Integer.MAX_VALUE;
        int max = 0;
        for (String i : list) {
            int len = i.length();
            min = Math.min(min, len);
            max = Math.max(max, len);
        }
        System.out.println("Строки: ");
        System.out.println("Количество: " + count);
        System.out.println("Самая короткая строка: " + min + " символов");
        System.out.println("Самая длинная строка: " + max + " символов" + "\n");
    }
}