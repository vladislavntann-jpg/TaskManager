package service;

import entity.Task;

import java.util.List;

public interface HistoryManager {
    void addToHistory(Task task);
    List<Task> getHistory();
    void remove(long id);
}
