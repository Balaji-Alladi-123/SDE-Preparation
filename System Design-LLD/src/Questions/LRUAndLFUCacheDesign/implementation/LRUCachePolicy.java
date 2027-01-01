package Questions.LRUAndLFUCacheDesign.implementation;

import Questions.LRUAndLFUCacheDesign.EvictionPolicy;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class LRUCachePolicy<K> implements EvictionPolicy<K> {

    private final Map<K, Node<K>> map =new ConcurrentHashMap<>();

    private final Node<K> head = new Node<>(null);
    private final Node<K> tail = new Node<>(null);

    public LRUCachePolicy() {
        head.next = tail;
        tail.prev = head;
    }

    public void onInsert(K key) {
        Node<K> node = new Node<>(key);
        map.put(key,node);
        addInfront(node);
    }

    @Override
   public  void onAccess(K key) {
        Node<K> node = map.get(key);
        if(node == null) return;
        removeNode(node);
        addInfront(node);
   }

   public void onRemove(K key) {
       Node<K> node = map.get(key);
       if(node == null) return;
       map.remove(key);
       removeNode(node);
   }

  public  K evictKey() {
      if (map.isEmpty()) {
          return null;
      }
        Node<K> lruNode = tail.prev;
      removeNode(lruNode);
      map.remove(lruNode.key);
      return lruNode.key;
    }

    public void addInfront(Node<K> node) {
        node.next = head.next;
        node.prev = head;

        head.next.prev = node;
        head.next = node;
    }

    public void removeNode(Node<K> node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

}
