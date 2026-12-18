import lombok.Data;

import javax.swing.text.html.Option;
import java.util.Optional;

public class HashMap<K, V>{

    private static final int INITIAL_SIZE = 1 << 4;
    private static final int MAX_CAPACITY = 1 << 30;
    Entry[] hashTable;

    @Data
    static class Entry<K, V> {
        K key;
        V value;
        Entry<K,V> next;

        Entry(K k, V v) {
            key = k; value = v;
        }
    }

    HashMap() {
        hashTable = new Entry[INITIAL_SIZE];
    }

    HashMap(int capacity) {
        int tableSize = getRightSize(capacity);
        hashTable = new Entry[tableSize];
    }

    final int getRightSize(int cap) {
        int n = cap - 1;
        n |= n >>> 1;
        n |= n >>> 2;
        n |= n >>> 4;
        n |= n >>> 8;
        n |= n >>> 16;
        if (n < 0) return 1;
        if (n >= MAX_CAPACITY) return MAX_CAPACITY;
        return n + 1;
    }

    public void put(K key, V value) {
        int hashCode = key.hashCode() % hashTable.length;
        Entry node = hashTable[hashCode];

        if (node == null) {
            Entry newNode = new Entry(key, value);
            hashTable[hashCode] = newNode;
        } else {
            Entry prev = node;
            while (node != null) {
                if (node.key == key) {
                    node.value = value;
                    return;
                }
                prev = node;
                node = node.next;
            }
            prev.next = new Entry(key, value);
        }
    }

    public V get(K key) {
      int hashCode = key.hashCode() % hashTable.length;
      Entry node = hashTable[hashCode];

      while (node != null) {
          if (node.key == key) return (V) node.value;
          node = node.next;
      }

      return null;
    }

    void main() {
        HashMap<Integer, String> map = new HashMap<>(7);
        map.put(5, "five");
        map.put(5, "fiveAgain");
        map.put(6, "diffKeySameHashCode");

        String value = map.get(6);
        System.out.println(value);

        java.util.HashMap
    }
}
