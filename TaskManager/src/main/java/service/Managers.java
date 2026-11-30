package service;

public final class Managers {

    private static TaskManager taskManager;
    private static HistoryManager historyManager;

    private Managers() {


    }

    public static TaskManager getDefault() {
//        if (taskManager == null) {
//            taskManager = new InMemoryTaskManager();
//        }
        return new InMemoryTaskManager();
    }

    public static HistoryManager getDefaultHistory() {
//        if (historyManager == null) {
//            historyManager = new InMemoryHistoryManager();
//        }
        return new InMemoryHistoryManager();
    }


}
