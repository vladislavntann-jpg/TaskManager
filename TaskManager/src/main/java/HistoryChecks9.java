import entity.Task;
import service.Managers;
import service.TaskManager;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Проверки истории на своём связном списке, этап 3 ТЗ. Положи файл рядом с Main и запусти.
 * Файл написан под твой трекер: пакеты entity и service, createTask(имя, описание). Менять его не нужно.
 * Последняя строка вывода — «OK N из 9».
 */
public class HistoryChecks9 {
    private static final int VIEWS = 60_000;
    private static final long LIMIT_MS = 1_000;

    private static int passed;
    private static int total;

    public static void main(String[] args) {
        TaskManager manager = Managers.getDefault();
        Task move = manager.createTask("Переезд", "");
        Task call = manager.createTask("Звонок", "");
        Task repair = manager.createTask("Ремонт", "");

        manager.getTask(move.getId());
        manager.getTask(call.getId());
        manager.getTask(repair.getId());
        check("порядок просмотров: от старых к новым",
                ids(manager).equals(List.of(move.getId(), call.getId(), repair.getId())));

        manager.getTask(call.getId());
        check("повтор из середины переезжает в конец",
                ids(manager).equals(List.of(move.getId(), repair.getId(), call.getId())));

        manager.getTask(move.getId());
        check("повтор первой записи переезжает в конец",
                ids(manager).equals(List.of(repair.getId(), call.getId(), move.getId())));

        manager.getTask(move.getId());
        check("повтор последней записи остаётся в конце",
                ids(manager).equals(List.of(repair.getId(), call.getId(), move.getId())));

        manager.deleteTask(call.getId());
        manager.deleteTask(repair.getId());
        check("удаление из середины и из начала", ids(manager).equals(List.of(move.getId())));

        manager.deleteTask(move.getId());
        check("история пустая, когда удалили последнюю задачу", manager.getHistory().isEmpty());

        Task trip = manager.createTask("Отпуск", "");
        manager.getTask(trip.getId());
        check("в пустую историю запись добавляется снова", ids(manager).equals(List.of(trip.getId())));

        check("в InMemoryHistoryManager нет поля-списка, есть карта id -> звено", ownList());
        check(VIEWS + " повторных просмотров быстрее секунды", fast());

        System.out.println("OK " + passed + " из " + total);
    }

    private static List<Long> ids(TaskManager manager) {
        return manager.getHistory().stream().map(Task::getId).toList();
    }

    private static boolean ownList() {
        try {
            boolean map = false;
            for (Field field : Class.forName("service.InMemoryHistoryManager").getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (Collection.class.isAssignableFrom(field.getType())) {
                    System.out.println("  поле " + field.getName() + " — коллекция: история должна жить в звеньях");
                    return false;
                }
                map = map || Map.class.isAssignableFrom(field.getType());
            }
            if (!map) {
                System.out.println("  нет карты id -> звено: remove ищет звено перебором");
            }
            return map;
        } catch (ClassNotFoundException e) {
            System.out.println("  нет класса service.InMemoryHistoryManager");
            return false;
        }
    }

    private static boolean fast() {
        TaskManager big = Managers.getDefault();
        long[] ids = new long[VIEWS];
        long start = System.nanoTime();
        for (int i = 0; i < VIEWS; i++) {
            ids[i] = big.createTask("Задача " + i, "").getId();
            big.getTask(ids[i]);
        }
        for (int i = VIEWS - 1; i >= 0; i--) {
            big.getTask(ids[i]);
        }
        long ms = (System.nanoTime() - start) / 1_000_000;
        System.out.println("  " + VIEWS + " задач, каждую посмотрели дважды: " + ms + " мс");
        return ms < LIMIT_MS && big.getHistory().size() == VIEWS;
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
