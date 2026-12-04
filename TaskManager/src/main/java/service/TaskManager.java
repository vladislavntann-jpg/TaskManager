package service;

import entity.EpicTask;
import entity.Subtask;
import entity.Task;

import java.util.List;

public interface TaskManager {

    Task createTask(String name, String description);
    Task createTask(Task task);
    EpicTask createEpicTask(String name, String description);
    Subtask createSubtask(String name, String description, Long epicId);
    void deleteSubtask(long id);
    void deleteEpic(long id);
    void updateEpic(EpicTask epicTask);
    void updateSubtask(Subtask subtask);
    void deleteAllSubtasks();
    void deleteAllEpicTasks();
    List<Task> getHistory();

    Subtask getSubtask(long id);
    EpicTask getEpic(long id);
    Task getTask(long id);

    void deleteTask(Long id);
}
