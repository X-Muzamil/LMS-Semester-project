    package lms.ds;

    import lms.model.Student;

    public class HashTable {

        private static class Entry {
            int key;
            Student value;
            Entry next;

            Entry(int key, Student value) {
                this.key = key;
                this.value = value;
                this.next = null;
            }
        }

        private Entry[] buckets;
        private int size;

        public HashTable(int capacity) {
            if (capacity < 1) {
                capacity = 16;
            }
            buckets = new Entry[capacity];
            size = 0;
        }

        private int indexFor(int key) {
            int index = key % buckets.length;
            if (index < 0) {
                index = index + buckets.length;
            }
            return index;
        }

        public void put(int key, Student value) {
            int index = indexFor(key);
            Entry current = buckets[index];
            while (current != null) {
                if (current.key == key) {
                    current.value = value;
                    return;
                }
                current = current.next;
            }
            Entry entry = new Entry(key, value);
            entry.next = buckets[index];
            buckets[index] = entry;
            size++;
        }

        public Student get(int key) {
            Entry current = buckets[indexFor(key)];
            while (current != null) {
                if (current.key == key) {
                    return current.value;
                }
                current = current.next;
            }
            return null;
        }

        public boolean remove(int key) {
            int index = indexFor(key);
            Entry current = buckets[index];
            Entry previous = null;
            while (current != null) {
                if (current.key == key) {
                    if (previous == null) {
                        buckets[index] = current.next;
                    } else {
                        previous.next = current.next;
                    }
                    size--;
                    return true;
                }
                previous = current;
                current = current.next;
            }
            return false;
        }

        public boolean containsKey(int key) {
            return get(key) != null;
        }

        public int size() {
            return size;
        }
    }
