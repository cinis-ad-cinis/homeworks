package module1;

import java.util.Objects;

public class CustomHashMap<K, V> {
  private static final int DEFAULT_CAPACITY = 16;
  static final float DEFAULT_LOAD_FACTOR = 0.75f;
  private int size;
  private final float loadFactor;

  private static class Node<K, V> {
    final int hash;
    final K key;
    V value;
    Node<K,V> next;

    Node(int hash, K key, V value, Node<K,V> next) {
      this.hash = hash;
      this.key = key;
      this.value = value;
      this.next = next;
    }
  }

    private Node<K, V>[] buckets;

    public CustomHashMap() {
      this(DEFAULT_CAPACITY, DEFAULT_LOAD_FACTOR);
    }

    @SuppressWarnings("unchecked")
    public CustomHashMap(int capacity, float loadFactor) {
      this.buckets = new Node[capacity];
      this.loadFactor = loadFactor;
      this.size = 0;
    }

    public V put(K key, V value) {
      int hash = getHash(key);
      int index = getBucketIndex(hash, buckets.length);
      
      Node<K, V> currentNode = buckets[index];
      while (currentNode != null) {
        if (currentNode.hash == hash && Objects.equals(currentNode.key, key)) {
          V oldValue = currentNode.value;
          currentNode.value = value;
          return oldValue;
        }
        currentNode = currentNode.next;
      }

        addNode(hash, key, value, index);
        return null;
    }

    public V get(K key) {
      int hash = getHash(key);
      int index = getBucketIndex(hash, buckets.length);

      Node<K, V> currentNode = buckets[index];
      while (currentNode != null) {
        if (currentNode.hash == hash && Objects.equals(currentNode.key, key)) {
          return currentNode.value;
        }
        currentNode = currentNode.next;
      }
      return null;
    }

    public V remove(K key) {
      int hash = getHash(key);
      int index = getBucketIndex(hash, buckets.length);
      Node<K, V> currentNode = buckets[index];
      Node<K, V> prevNode = null;

      while (currentNode != null) {
        if (currentNode.hash == hash &&  Objects.equals(currentNode.key, key)) {
          if (prevNode == null) {
            buckets[index] = currentNode.next;
          } else {
            prevNode.next = currentNode.next;
          }
          size--;
          return currentNode.value;
        }

        prevNode = currentNode;
        currentNode = currentNode.next;
      }
      return null;
    }

    private int getHash(K key) {
      if (key == null) return 0;
      int h = key.hashCode();
      return h ^ (h >>> 16);
    }

    private int getBucketIndex(int hash, int capacity) {
      return (capacity - 1) & hash;
    }

    private void addNode(int hash, K key, V value, int index) {
      Node<K, V> newNode = new Node<>(hash, key, value, buckets[index]);
      buckets[index] = newNode;
      size++;
      
      if ((float) size / buckets.length > loadFactor) {
        resize();
      }
    }

    @SuppressWarnings("unchecked")
    private void resize() {
      Node<K, V>[] oldBuckets = buckets;
      int newCapacity = oldBuckets.length * 2;
      buckets = (Node<K, V>[]) new Node[newCapacity];

      for (Node<K, V> node : oldBuckets) {
        while (node != null) {
          Node<K, V> next = node.next;
          int newIndex = getBucketIndex(node.hash, newCapacity);
          node.next = buckets[newIndex];
          buckets[newIndex] = node;
          node = next;
        }
      }
    }
}