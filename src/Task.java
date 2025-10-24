public class Task {
    private String name;
    private boolean status;
    private String priority;
    private String dueDate;

    public Task(String name) {
        this.name=name;
        this.status=false;
        this.priority="Нет";
        this.dueDate="Нет срока";
    }

    public Task(String name, boolean status, String priority, String dueDate) {
        this.name=name;
        this.status=status;
        this.priority=priority;
        this.dueDate=dueDate;
    }

    public String getName() {
        return name;
    }

    public boolean getStatus() {
        return status;
    }

    public String getPriority() {
        return priority;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDone(boolean done) {
        this.status = done;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    @Override
    public String toString() {
        String mark = status ? "[x]" : "[ ]";
        return mark + " " + name + " | Срок: " + dueDate + " | Приоритет: " + priority;
    }
}