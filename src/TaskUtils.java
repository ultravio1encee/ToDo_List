import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
public class TaskUtils {
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd.MM.yyyy");
    public static boolean isValidDate(String date) {
        if ("Нет срока".equals(date)) {
            return true;
        }
        try {
            DATE_FORMAT.parse(date);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    public static String formatTask(Task task, int index) {
        String mark=task.getStatus() ? "[x]" : "[ ]";
        return index + ". " + mark + " " + task.getName() +
                " | Срок: " + task.getDueDate() +
                " | Приоритет: " + task.getPriority();
    }

    public static List<Task> getTasksByPriority(List<Task> list, String priority) {
        List<Task> result= new ArrayList<>();
        for (Task t : list) {
            if (priority.equals(t.getPriority())) {
                result.add(t);
            }
        }
        return result;
    }

    public static List<Task> sortByDueDate(List<Task> tasks) {
        List<Task> copy= new ArrayList<>(tasks);
        copy.sort((a, b) -> {
            String d1 = a.getDueDate();
            String d2 = b.getDueDate();

            if ("Нет срока".equals(d1) && "Нет срока".equals(d2)) return 0;
            if ("Нет срока".equals(d1)) return 1;
            if ("Нет срока".equals(d2)) return -1;

            try {
                Date date1=DATE_FORMAT.parse(d1);
                Date date2=DATE_FORMAT.parse(d2);
                return date1.compareTo(date2);
            } catch (ParseException e) {
                return 0;
            }
        });
        return copy;
    }
}