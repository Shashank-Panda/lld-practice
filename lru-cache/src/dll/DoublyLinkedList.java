package dll;

import dll.node.Node;
public class DoublyLinkedList<K, V> {
    private final Node<K, V> head;
    private final Node<K, V> tail;

    public DoublyLinkedList() {
        head = new Node<>(null, null, 0);
        tail = new Node<>(null, null, 0);
        head.next = tail;
        tail.prev = head;
    }
    
    public void addToFront(Node<K, V> node) {
        // if(node == null || node.prev == null || node.next == null) return;
        node.next = head.next;
        node.prev = head;
        head.next.prev = node;
        head.next = node;
    }

    public void remove(Node<K, V> node) {
        // if(node == null || node.prev == null || node.next == null) return;
        node.prev.next = node.next;
        node.next.prev = node.prev;
        node.prev = null;
        node.next = null;
    }

    public void moveToFront(Node<K, V> node) {
        if(node == null || node.prev == null || node.next == null) return;
        remove(node);
        addToFront(node);
    }

    boolean isEmpty() {
        return head.next == tail;
    }

    public Node<K, V> removeLRU() {
        if(isEmpty()) return null;
        Node<K, V> lruNode = tail.prev;
        remove(lruNode);
        return lruNode;
    }
}
