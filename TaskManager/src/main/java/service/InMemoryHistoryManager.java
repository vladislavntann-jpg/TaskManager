package service;

import entity.Task;

import java.util.ArrayList;
import java.util.List;

public class InMemoryHistoryManager implements HistoryManager {

    private List<Task> taskHistory = new ArrayList();
//    private final static int LIMIT = 10;

    @Override
    public void addToHistory(Task task) {
        if (task == null) {
            return;
        }
//        if (taskHistory.size() == LIMIT) {
//            taskHistory.remove(0);
//        }
        if (taskHistory.contains(task)){
            taskHistory.remove(task);
        }

        taskHistory.add(task);
    }

    @Override
    public List<Task> getHistory() {

        return new ArrayList<>(taskHistory);
    }


}
