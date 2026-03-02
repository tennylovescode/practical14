import java.util.*;

public class practical14 {

    // ===============================
    // GLOBAL SETTINGS
    // ===============================
    static final int N = 1 << 20;   // 1,048,576
    static final int REPETITIONS = 30;
    static String[] keys = new String[N];

    // ===============================
    // OPEN HASH (LINEAR PROBING)
    // ===============================
    static class OpenHash {

        static class Entry {
            String key;
            String value;
            boolean deleted;

            Entry(String k, String v) {
                key = k;
                value = v;
                deleted = false;
            }
        }

        private Entry[] table;
        private int m;
        private int size;

        OpenHash(int m) {
            this.m = m;
            table = new Entry[m + 1];   // index 1..m
            size = 0;
        }

        private int hash(String key) {
            int h = Math.abs(key.hashCode());
            return (h % m) + 1;
        }

        public boolean isFull() {
            return size == m;
        }

        public void insert(String key, String value) {
            if (isFull()) return;

            int i = hash(key);
            int start = i;

            while (table[i] != null && !table[i].deleted) {
                if (table[i].key.equals(key)) {
                    table[i].value = value;
                    return;
                }
                i = (i % m) + 1;
                if (i == start) return;
            }

            table[i] = new Entry(key, value);
            size++;
        }

        public String lookup(String key) {
            int i = hash(key);
            int start = i;

            while (table[i] != null) {
                if (!table[i].deleted && table[i].key.equals(key)) {
                    return table[i].value;
                }
                i = (i % m) + 1;
                if (i == start) break;
            }
            return null;
        }
    }

    // ===============================
    // CHAINED HASH
    // ===============================
    static class ChainedHash {

        static class Node {
            String key;
            String value;
            Node next;

            Node(String k, String v) {
                key = k;
                value = v;
            }
        }

        private Node[] table;
        private int m;

        ChainedHash(int m) {
            this.m = m;
            table = new Node[m + 1];
        }

        private int hash(String key) {
            int h = Math.abs(key.hashCode());
            return (h % m) + 1;
        }

        public void insert(String key, String value) {
            int i = hash(key);
            Node head = table[i];

            if (head == null) {
                table[i] = new Node(key, value);
                return;
            }

            Node current = head;
            while (current != null) {
                if (current.key.equals(key)) {
                    current.value = value;
                    return;
                }
                if (current.next == null) break;
                current = current.next;
            }

            current.next = new Node(key, value);
        }

        public String lookup(String key) {
            int i = hash(key);
            Node current = table[i];

            while (current != null) {
                if (current.key.equals(key)) {
                    return current.value;
                }
                current = current.next;
            }
            return null;
        }
    }

    // ===============================
    // MAIN PROGRAM
    // ===============================
    public static void main(String[] args) {

        generateData();

        double[] alphas = {0.75, 0.80, 0.85, 0.90, 0.95};

        System.out.println("Average Lookup Times (seconds)");
        System.out.println("-------------------------------------------------");
        System.out.printf("%-10s %-15s %-15s%n", "Alpha", "OpenHash", "ChainedHash");

        for (double alpha : alphas) {

            int entries = (int)(alpha * 1_000_000);
            int m = (int)(entries / alpha);

            double openTime = timeOpenHash(entries, m);
            double chainedTime = timeChainedHash(entries, m);

            System.out.printf("%-10.2f %-15.6f %-15.6f%n",
                    alpha, openTime, chainedTime);
        }
    }

    // ===============================
    // DATA GENERATION
    // ===============================
    private static void generateData() {
        for (int i = 0; i < N; i++) {
            keys[i] = String.valueOf(i + 1);
        }

        List<String> list = Arrays.asList(keys);
        Collections.shuffle(list);
        list.toArray(keys);
    }

    // ===============================
    // TIMING METHODS
    // ===============================
    private static double timeOpenHash(int entries, int m) {

        long totalTime = 0;

        for (int r = 0; r < REPETITIONS; r++) {

            OpenHash table = new OpenHash(m);

            for (int i = 0; i < entries; i++) {
                table.insert(keys[i], keys[i]);
            }

            long start = System.currentTimeMillis();

            for (int i = 0; i < entries; i++) {
                table.lookup(keys[i]);
            }

            long end = System.currentTimeMillis();
            totalTime += (end - start);
        }

        return (totalTime / 1000.0) / REPETITIONS;
    }

    private static double timeChainedHash(int entries, int m) {

        long totalTime = 0;

        for (int r = 0; r < REPETITIONS; r++) {

            ChainedHash table = new ChainedHash(m);

            for (int i = 0; i < entries; i++) {
                table.insert(keys[i], keys[i]);
            }

            long start = System.currentTimeMillis();

            for (int i = 0; i < entries; i++) {
                table.lookup(keys[i]);
            }

            long end = System.currentTimeMillis();
            totalTime += (end - start);
        }

        return (totalTime / 1000.0) / REPETITIONS;
    }
}