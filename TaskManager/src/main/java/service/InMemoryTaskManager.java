package service;


import entity.EpicTask;
import entity.Subtask;
import entity.Task;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InMemoryTaskManager implements TaskManager {

    private Map<Long, Task> tasks = new HashMap<>();
    private Map<Long, Subtask> subTasks = new HashMap<>();
    private Map<Long, EpicTask> epicTasks = new HashMap<>();
    private HistoryManager historyManager = Managers.getDefaultHistory();

    @Override
    public EpicTask createEpicTask(String name, String description) {
        EpicTask epicTask = new EpicTask(name, description);
        epicTasks.put(epicTask.getId(), epicTask);
        return epicTask;


    }

    @Override
    public Task createTask(String name, String description) {
        Task task = new Task(name, description);
        tasks.put(task.getId(), task);
        return task;
    }

    @Override
    public Task createTask(Task task) {
        tasks.put(task.getId(), task);
        return task;
    }

    @Override
    public Subtask createSubtask(String name, String description, Long epicId) {
        EpicTask epicTask = epicTasks.get(epicId);
        if (epicTask == null) {
            return null;
        }

        Subtask subtask = new Subtask(name, description, epicId);
        subTasks.put(subtask.getId(), subtask);
        epicTask.add(subtask.getId());
        return subtask;

    }

    @Override
    public void deleteSubtask(long id) {

        Subtask subtask = subTasks.remove(id);
        if (subtask == null) {
            return;
        }
        EpicTask epicTask = epicTasks.get(subtask.getParentId());
        epicTask.removeSubtask(id);
        epicTask.updateEpicStatus(subTasks);
        historyManager.remove(id);
    }

    @Override
    public void deleteTask(Long id) {
        Task task = tasks.remove(id);
        if (task == null) {
            return;
        }
        historyManager.remove(id);
    }

    @Override
    public void deleteEpic(long id) {

        EpicTask epicTask = epicTasks.remove(id);
        if (epicTask == null) {
            return;
        }
        List<Long> subtaskIds = epicTask.getSubtasks();
        for (long subtaskId : subtaskIds) {
            historyManager.remove(subtaskId);
            subTasks.remove(subtaskId);
        }
        historyManager.remove(id);

    }

    @Override
    public void updateEpic(EpicTask epicTask) {
        EpicTask savedEpic = epicTasks.get(epicTask.getId());
        if (savedEpic == null) {
            return;
        }
        savedEpic.setName(epicTask.getName());
        savedEpic.setDescription(epicTask.getDescription());


    }

    @Override
    public void updateSubtask(Subtask subtask) {
        Subtask savedSubtask = subTasks.get(subtask.getId());
        if (savedSubtask == null || !savedSubtask.getParentId().equals(subtask.getParentId())) {
            return;
        }
        savedSubtask.setName(subtask.getName());
        savedSubtask.setDescription(subtask.getDescription());
        savedSubtask.setStatus(subtask.getStatus());
        epicTasks.get(savedSubtask.getParentId()).updateEpicStatus(subTasks);
    }


    @Override
    public void deleteAllSubtasks() {
        for (Subtask subtask : subTasks.values()) {
            historyManager.remove(subtask.getId());
        }
        subTasks.clear();
        for (EpicTask epicTask : epicTasks.values()) {
            epicTask.removeAllSubtasks();
            epicTask.updateEpicStatus(subTasks);
        }


    }

    @Override
    public void deleteAllEpicTasks() {
        for (Subtask subtask : subTasks.values()) {
            historyManager.remove(subtask.getId());
        }
        for (EpicTask epicTask : epicTasks.values()) {
            historyManager.remove(epicTask.getId());
        }
        epicTasks.clear();
        subTasks.clear();

    }


    @Override
    public Subtask getSubtask(long id) {
        Subtask subtask = subTasks.get(id);
        if (subtask == null) {
            return null;
        }
        historyManager.addToHistory(subtask);
        return subtask;
    }

    @Override
    public EpicTask getEpic(long id) {
        EpicTask epicTask = epicTasks.get(id);
        if (epicTask == null) {
            return null;
        }
        historyManager.addToHistory(epicTask);
        return epicTask;
    }

    @Override
    public List<Task> getHistory() {
        return historyManager.getHistory();
    }

    @Override
    public Task getTask(long id) {
        Task task = tasks.get(id);
        if (task == null) {
            return null;
        }
        historyManager.addToHistory(task);
        return task;
    }


}
