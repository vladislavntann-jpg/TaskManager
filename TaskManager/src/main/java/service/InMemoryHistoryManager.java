package service;

import entity.Task;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InMemoryHistoryManager implements HistoryManager {

    private Map<Long, Node> nodes = new HashMap<>();

    @Override
    public void addToHistory(Task task) {
        if (task == null) {
            return;
        }

        remove(task.getId());

        nodes.put(task.getId(), linkLast(task));
    }

    @Override
    public List<Task> getHistory() {
        Node node = head;
        List<Task> tasks = new ArrayList<>();
        while (node != null) {
            tasks.add(node.task);
            node = node.next;
        }
        return tasks;
    }

    @Override
    public void remove(long id) {
//        Node node = head;
//        while (node != null) {
//            if(node.task.getId().equals(id)) {
//            removeNode(node);
//            return;
//            }
//            node = node.next;
//        }
        Node node = nodes.remove(id);
        if(node != null){
            removeNode(node);
        }

    }

    private void removeNode(Node node) {
        if(node.prev == null){
            head = node.next;
        } else {
            node.prev.next = node.next;
        }
        if(node.next == null){
            tail = node.prev;
        } else {
            node.next.prev = node.prev;
        }





    }

    private static class Node {
        Node prev;
        Node next;
        Task task;

    }

    private Node head;
    private Node tail;

    private Node linkLast(Task task) {
        Node node = new Node();
        node.task = task;
        if (tail == null) {
            head = node;
        } else {
            tail.next = node;
            node.prev = tail;
        }
        tail = node;
        return node;

    }


}
