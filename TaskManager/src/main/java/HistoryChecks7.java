import java.util.List;
import entity.Task;
import entity.TaskStatus;
import service.Managers;
import service.TaskManager;

/**
 * Проверки истории без повторов, этап 3 ТЗ. Положи файл рядом с Main и запусти.
 * Поправь только метод task: создай задачу так, как это делается в твоём трекере.
 * Последняя строка вывода — «OK N из 7», её пришли вместе со ссылкой на коммит.
 */
public class HistoryChecks7 {
    private static int passed;
    private static int total;




    static Task task(String name) {
        return new Task(name, "", TaskStatus.NEW);
    }

    public static void main(String[] args) {
        TaskManager manager = Managers.getDefault();
        Task move = manager.createTask(task("Переезд"));
        Task call = manager.createTask(task("Звонок"));
        Task repair = manager.createTask(task("Ремонт"));

        manager.getTask(move.getId());
        manager.getTask(call.getId());
        manager.getTask(move.getId());
        List<Task> history = manager.getHistory();
        check("повторов нет", history.size() == 2);
        check("повторный просмотр переезжает в конец",
                history.size() == 2 && history.get(0).getId() == call.getId() && history.get(1).getId() == move.getId());

        manager.getTask(repair.getId());
        manager.deleteTask(call.getId());
        history = manager.getHistory();
        check("удалённой задачи в истории нет", history.stream().noneMatch(t -> t.getId() == call.getId()));
        check("остальные на месте", history.size() == 2);

        TaskManager big = Managers.getDefault();
        for (int i = 0; i < 12; i++) {
            Task created = big.createTask(task("Задача " + i));
            big.getTask(created.getId());
        }
        check("лимита в десять записей больше нет", big.getHistory().size() == 12);

        big.getTask(999);
        check("задача, которой нет, в историю не попадает", big.getHistory().size() == 12);

        big.getHistory().clear();
        check("getHistory отдаёт копию", big.getHistory().size() == 12);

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
