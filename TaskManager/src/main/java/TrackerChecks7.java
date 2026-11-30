import entity.Task;
import entity.TaskStatus;
import service.Managers;
import service.TaskManager;

import java.util.List;

/**
 * Проверки истории просмотров для шага проекта. Положи файл рядом с Main и запусти.
 * Поправь только метод task: создай задачу так, как это делается в твоём трекере.
 * Последняя строка вывода — «OK N из M», её пришли вместе со ссылкой на коммит.
 */
public class TrackerChecks7 {
    private static int passed;
    private static int total;

    static Task task(String name) {
        return new Task(name, "", TaskStatus.NEW);
    }

    public static void main(String[] args) {
        TaskManager manager = Managers.getDefault();
        check("новая история пустая", manager.getHistory().isEmpty());

        Task first = manager.createTask("Переезд", "" );
        Task second = manager.createTask("Звонок", "");
        manager.getTask(first.getId());
        manager.getTask(second.getId());
        manager.getTask(first.getId());
        List<Task> history = manager.getHistory();
        check("три просмотра, повторы остаются", history.size() == 3);
        check("история идёт от старых к новым",
                history.size() == 3 && history.get(0).getId() == first.getId()
                        && history.get(1).getId() == second.getId());

        manager.getTask(999);
        check("задача, которой нет, в историю не попадает", manager.getHistory().size() == 3);

        for (int i = 0; i < 12; i++) {
            manager.getTask(second.getId());
        }
        history = manager.getHistory();
        check("в истории не больше десяти записей", history.size() == 10);
        check("старые просмотры ушли первыми",
                history.stream().allMatch(t -> t.getId() == second.getId()));

        manager.getHistory().clear();
        check("getHistory отдаёт копию", manager.getHistory().size() == 10);

        TaskManager other = Managers.getDefault();
        check("у нового менеджера своя история", other.getHistory().isEmpty());

        System.out.println("OK " + passed + " из " + total);
    }

    private static void check(String name, boolean ok) {
        total++;
        if (ok) {
            passed++;
        } else {
            System.out.println("НЕ ПРОШЛО: " + name);
        }
    }
}
