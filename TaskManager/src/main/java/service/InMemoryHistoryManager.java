package service;

import entity.Task;

import java.util.ArrayList;
import java.util.List;

public class InMemoryHistoryManager implements HistoryManager {

    private List<Task> taskHistory = new ArrayList();

    @Override
    public void addToHistory(Task task) {
        if (task == null) {
            return;
        }

        remove(task.getId());

        taskHistory.add(task);
    }

    @Override
    public List<Task> getHistory() {

        return new ArrayList<>(taskHistory);
    }

    @Override
    public void remove(long id) {
        for(int i = 0; i < taskHistory.size(); i++){
            if(taskHistory.get(i).getId() == id){
                taskHistory.remove(i);
                return;
            }
        }
    }
}
