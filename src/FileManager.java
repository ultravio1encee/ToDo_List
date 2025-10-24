import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileManager {
    private static final String TASK_FILE="tasks.json";

    public static List<Task> loadTasks() {
        File file=new File(TASK_FILE);
        if (!file.exists()) {
            List<Task> initial = new ArrayList<>();
            initial.add(new Task("Сделать домашнее задание", false, "Высокий", "26.10.2025"));
            initial.add(new Task("Убраться", false, "Средний", "23.10.2025"));
            initial.add(new Task("Сходить на пробежку", true, "Низкий", "13.10.2025"));
            initial.add(new Task("Дочитать книгу", false, "Средний", "Нет срока"));
            saveTasks(initial);
            return initial;
        }

        List<Task> tasks=new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            StringBuilder content = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line);
            }
            tasks=parseTasks(content.toString());
        } catch (IOException e) {
            System.out.println("Ошибка загрузки задач: " + e.getMessage());
        }
        return tasks;
    }

    public static void saveTasks(List<Task> tasks) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(TASK_FILE))) {
            writer.println("[");
            for (int i=0; i<tasks.size(); i++) {
                Task t = tasks.get(i);
                writer.println("  {");
                writer.println("    \"Задача\": \"" + escape(t.getName()) + "\",");
                writer.println("    \"Статус\": " + t.getStatus() + ",");
                writer.println("    \"Приоритет\": \"" + t.getPriority() + "\",");
                writer.println("    \"Срок выполнения\": \"" + t.getDueDate() + "\"");
                if (i==tasks.size() - 1) {
                    writer.println("  }");
                } else {
                    writer.println("  },");
                }
            }
            writer.println("]");
        } catch (IOException e) {
            System.out.println("Ошибка сохранения задач: " + e.getMessage());
        }
    }

    private static List<Task> parseTasks(String json) {
        List<Task> tasks =new ArrayList<>();
        if (json.trim().isEmpty() || !json.startsWith("[")) return tasks;

        String clean=json.substring(1, json.length()-1).trim();
        if (clean.isEmpty()) return tasks;

        String[] entries = clean.split("\\},\\s*\\{");
        for (String entry : entries) {
            Task t=parseTask(entry);
            if (t!=null) tasks.add(t);
        }
        return tasks;
    }

    private static Task parseTask(String raw) {
        try {
            String name=extract(raw, "Задача");
            String status=extract(raw, "Статус");
            String priority=extract(raw, "Приоритет");
            String due=extract(raw, "Срок выполнения");

            boolean done="true".equalsIgnoreCase(status.trim());
            return new Task(name, done, priority, due);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static String extract(String src, String key) {
        String pattern = "\"" + key + "\":";
        int start=src.indexOf(pattern);
        if (start==-1) return "";

        start+=pattern.length();
        while (start <src.length() && Character.isWhitespace(src.charAt(start))) start++;

        boolean isString=src.charAt(start) == '"';
        int end;
        if (isString) {
            start++;
            end=src.indexOf('"', start);
            if (end==-1) end=src.length();
        } else {
            end=src.indexOf(',', start);
            if (end==-1) end = src.indexOf('}', start);
            if (end==-1) end = src.length();
        }

        return src.substring(start, end);
    }

    private static String escape(String s) {
        return s.replace("\"", "\\\"");
    }
}