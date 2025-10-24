import java.util.*;

public class Main {
    static Scanner scanner=new Scanner(System.in);
    static List<Task> taskList=new ArrayList<>();

    public static void main(String[] args) {
        taskList=FileManager.loadTasks();

        if (args.length==0) {
            showMenu();
        } else if (args[0].equalsIgnoreCase("add")&&args.length>=2) {
            //объединение всех аргументов в одну строку, начиная со второго, чтобы можно было добавлять задачи с пробелами
            StringBuilder taskText = new StringBuilder();
            for (int i=1; i<args.length; i++) {
                taskText.append(args[i]).append(" ");
            }

            Task newTask= new Task(taskText.toString().trim());
            taskList.add(newTask);
            FileManager.saveTasks(taskList);
            System.out.println("Задача добавлена через командную строку");
            printTasks();
        } else {
            System.out.println("Неизвестная команда");
        }
    }

    static void showMenu() {
        while (true) {
            System.out.println("\n\n МЕНЮ TO-DO LIST");
            System.out.println("1. Показать список задач");
            System.out.println("2. Добавить задачу");
            System.out.println("3. Отметить задачу как выполненную");
            System.out.println("4. Редактировать задачу");
            System.out.println("5. Удалить задачу");
            System.out.println("6. Сортировать по сроку выполнения");
            System.out.println("7. Поиск задач");
            System.out.println("0. Выход");

            System.out.print("Выберите пункт меню: ");
            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    printTasks();
                    break;
                case "2":
                    addTask();
                    break;
                case "3":
                    markAsDone();
                    break;
                case "4":
                    editTask();
                    break;
                case "5":
                    deleteTask();
                    break;
                case "6":
                    sortTasks();
                    break;
                case "7":
                    searchTasks();
                    break;
                case "0":
                    System.out.println("Программа завершена");
                    return;
                default:
                    System.out.println("Неверный ввод");
            }
        }
    }

    static void printTasks() {
        System.out.println("\n\t\t\t\t\tСписок задач:");
        if (taskList.isEmpty()) {
            System.out.println("Список задач пуст.");
        } else {
            //каждая задача выводится с номером, начиная с 1
            for (int i=0; i<taskList.size(); i++) {
                System.out.println(TaskUtils.formatTask(taskList.get(i),i+1));
            }
        }

    }

    static void addTask() {
        System.out.print("Введите текст задачи: ");
        String name= scanner.nextLine();
        String dueDate=inputDueDate();
        String priority=inputPriority();
        Task newTask=new Task(name,false,priority,dueDate);
        taskList.add(newTask);
        FileManager.saveTasks(taskList);
        System.out.println("\nЗадача добавлена");
    }

    static String inputDueDate() {
        while (true) {
            System.out.print("Введите срок выполнения или оставьте поле пустым: ");
            String dateInput=scanner.nextLine();

            if (dateInput.isEmpty()) {
                return "Нет срока";
            }

            if (TaskUtils.isValidDate(dateInput)) {
                return dateInput;
            } else {
                System.out.println("Неверный формат даты");
            }
        }
    }

    static String inputPriority() {
        while (true) {
            System.out.print("Выберите приоритет (1 - " + Constants.PRIORITIES[0] +
                    ", 2 - " + Constants.PRIORITIES[1] +
                    ", 3 - " + Constants.PRIORITIES[2] +
                    ") или 0 для пропуска: ");
            String choice = scanner.nextLine();

            if (choice.equals("0")) {
                return "Нет";
            }

            try {
                int index = Integer.parseInt(choice)-1;
                //проверка, попадает ли индекс в допустимые приоритеты
                if (index>=0&&index<Constants.PRIORITIES.length) {
                    return Constants.PRIORITIES[index];
                } else {
                    System.out.println("Некорректный номер приоритета.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Требуется ввести число");
            }
        }
    }

    static void markAsDone() {
        printTasks();
        if (taskList.isEmpty()) return;

        try {
            System.out.print("Введите номер выполненной задачи: ");
            int index=Integer.parseInt(scanner.nextLine())-1;

            //защита от выхода за границы списка
            if (index>=0 && index<taskList.size()) {
                taskList.get(index).setDone(true);
                FileManager.saveTasks(taskList);
                System.out.println("Задача отмечена как выполненная.");
                printTasks();
            } else {
                System.out.println("Задача не найдена.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Требуется ввести число");
        }
    }

    static void deleteTask() {
        printTasks();
        if (taskList.isEmpty()) return;

        try {
            System.out.print("Введите номер задачи для удаления: ");
            int index=Integer.parseInt(scanner.nextLine())-1;

            if (index>=0 && index<taskList.size()) {
                taskList.remove(index);
                FileManager.saveTasks(taskList);
                System.out.println("Задача удалена");
                printTasks();
            } else {
                System.out.println("Задача не найдена");
            }
        } catch (NumberFormatException e) {
            System.out.println("Требуется ввести число");
        }
    }

    static void editTask() {
        printTasks();
        if (taskList.isEmpty()) return;

        try {
            System.out.print("Введите номер задачи для редактирования: ");
            int index=Integer.parseInt(scanner.nextLine())-1;

            if (index>=0 && index<taskList.size()) {
                Task task = taskList.get(index);

                System.out.println("Текущий текст: " + task.getName());
                System.out.print("Введите новый текст (оставьте пустым для пропуска): ");
                String newText = scanner.nextLine();
                if (!newText.isEmpty()) {
                    task.setName(newText);
                }

                updateDueDate(task);
                updatePriority(task);

                FileManager.saveTasks(taskList);
                System.out.println("Задача обновлена.");
                printTasks();
            } else {
                System.out.println("Задача не найдена");
            }
        } catch (NumberFormatException e) {
            System.out.println("Требуется ввести число");
        }
    }

    static void updateDueDate(Task task) {
        System.out.println("Текущий срок: " + task.getDueDate());
        while (true) {
            System.out.print("Введите новый срок, 'нет' или оставьте пустым: ");
            String newDate=scanner.nextLine();

            if (newDate.isEmpty()) {
                break;
            } else if (newDate.equalsIgnoreCase("нет")) {
                task.setDueDate("Нет срока");
                break;
            } else if (TaskUtils.isValidDate(newDate)) {
                task.setDueDate(newDate);
                break;
            } else {
                System.out.println("Неверный формат даты");
            }
        }
    }

    static void updatePriority(Task task) {
        System.out.println("Текущий приоритет: " + task.getPriority());
        while (true) {
            System.out.print("Выберите новый приоритет (1-" + Constants.PRIORITIES[0] +
                    ", 2-" + Constants.PRIORITIES[1] +
                    ", 3-" + Constants.PRIORITIES[2] +
                    ") или 0 для пропуска: ");
            String choice = scanner.nextLine();

            if (choice.equals("0")) {
                break;
            }

            try {
                int idx = Integer.parseInt(choice)-1;
                if (idx>=0&&idx<Constants.PRIORITIES.length) {
                    task.setPriority(Constants.PRIORITIES[idx]);
                    break;
                } else {
                    System.out.println("Некорректный номер приоритета");
                }
            } catch (NumberFormatException e) {
                System.out.println("Требуется ввести число");
            }
        }
    }

    static void sortTasks() {
        if (taskList.isEmpty()) {
            System.out.println("Список задач пуст. Сортировка невозможна.");
            return;
        }
        //сортируем задачи по сроку выполнения, возвращается новый отсортированный список
        taskList = TaskUtils.sortByDueDate(taskList);
        FileManager.saveTasks(taskList);
        System.out.println("Задачи отсортированы по сроку выполнения.");
        printTasks();
    }

    static void searchTasks() {
        if (taskList.isEmpty()) {
            System.out.println("Список задач пуст. Поиск невозможен.");
            return;
        }

        System.out.println("\n--- Поиск задач ---");
        System.out.println("1. По тексту задачи");
        System.out.println("2. По приоритету");
        System.out.print("Выберите способ поиска: ");
        String choice = scanner.nextLine();

        List<Task> results = new ArrayList<>();

        if (choice.equals("1")) {
            System.out.print("Введите текст для поиска: ");
            String searchText = scanner.nextLine().toLowerCase();

            //поиск без учета регистра букв
            for (Task task : taskList) {
                if (task.getName().toLowerCase().contains(searchText)) {
                    results.add(task);
                }
            }
        } else if (choice.equals("2")) {
            String targetPriority = selectPriorityForSearch();
            if (targetPriority != null) {
                //получаем только те задачи, у которых приоритет совпадает с выбранным
                results = TaskUtils.getTasksByPriority(taskList,targetPriority);
            }
        } else {
            System.out.println("Некорректный выбор.");
            return;
        }

        if (results.isEmpty()) {
            System.out.println("По вашему запросу ничего не найдено.");
        } else {
            System.out.println("\n\t\t\t\t\tРезультаты поиска:");
            for (int i=0;i<results.size();i++) {
                System.out.println(TaskUtils.formatTask(results.get(i),i+1));
            }

        }
    }

    static String selectPriorityForSearch() {
        while (true) {
            System.out.println("Доступные приоритеты: 1-" + Constants.PRIORITIES[0] +
                    ", 2-" + Constants.PRIORITIES[1] +
                    ", 3-" + Constants.PRIORITIES[2]);
            System.out.print("Введите номер приоритета: ");
            String input = scanner.nextLine();

            try {
                int idx = Integer.parseInt(input)-1;
                if (idx>=0 && idx<Constants.PRIORITIES.length) {
                    return Constants.PRIORITIES[idx];
                } else {
                    System.out.println("Неверный номер приоритета");
                }
            } catch (NumberFormatException e) {
                System.out.println("Требуется ввести число");
            }
        }
    }
}