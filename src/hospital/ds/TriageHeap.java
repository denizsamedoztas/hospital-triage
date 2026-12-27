package hospital.ds;

import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * OWN IMPLEMENTATION (not taken from algs4): a minimum priority queue stored in a binary heap.
 *
 * The heap is kept in heap[1..n]. The parent of position k is k/2 and its children are 2k and 2k+1.
 * Heap order: no item is smaller than its parent, so the smallest item is always heap[1].
 *
 * insert and delMin take O(log n), min takes O(1), and the memory use is O(n).
 */
public class TriageHeap<Key> implements Iterable<Key> {
    private final Comparator<Key> order;
    private Key[] heap;
    private int n;          // number of items

    @SuppressWarnings("unchecked")
    public TriageHeap(Comparator<Key> order) {
        this.order = order;
        this.heap = (Key[]) new Object[8];
    }

    public boolean isEmpty() { return n == 0; }

    public int size() { return n; }

    /** Adds an item at the end of the heap and moves it up to its place. */
    public void insert(Key item) {
        if (item == null) throw new IllegalArgumentException("Cannot insert null");
        if (n == heap.length - 1) resize(2 * heap.length);
        heap[++n] = item;
        swim(n);
    }

    /** Returns the smallest item without removing it. */
    public Key min() {
        if (isEmpty()) throw new NoSuchElementException("The heap is empty");
        return heap[1];
    }

    /** Removes and returns the smallest item. */
    public Key delMin() {
        if (isEmpty()) throw new NoSuchElementException("The heap is empty");
        Key min = heap[1];
        exch(1, n);
        heap[n] = null;     // do not keep a reference to the removed item
        n--;
        sink(1);
        if (heap.length > 8 && n == (heap.length - 1) / 4) resize(heap.length / 2);
        return min;
    }

    // move heap[k] up while it is smaller than its parent
    private void swim(int k) {
        while (k > 1 && less(k, k / 2)) {
            exch(k, k / 2);
            k = k / 2;
        }
    }

    // move heap[k] down while it is bigger than its smaller child
    private void sink(int k) {
        while (2 * k <= n) {
            int child = 2 * k;
            if (child < n && less(child + 1, child)) child++;   // pick the smaller child
            if (!less(child, k)) break;
            exch(k, child);
            k = child;
        }
    }

    private boolean less(int i, int j) {
        return order.compare(heap[i], heap[j]) < 0;
    }

    private void exch(int i, int j) {
        Key swap = heap[i];
        heap[i] = heap[j];
        heap[j] = swap;
    }

    @SuppressWarnings("unchecked")
    private void resize(int capacity) {
        Key[] bigger = (Key[]) new Object[capacity];
        for (int i = 1; i <= n; i++) bigger[i] = heap[i];
        heap = bigger;
    }

    /** Iterates in priority order. It works on a copy, so the heap itself is not changed. */
    @Override
    public Iterator<Key> iterator() {
        final TriageHeap<Key> copy = new TriageHeap<Key>(order);
        for (int i = 1; i <= n; i++) copy.insert(heap[i]);
        return new Iterator<Key>() {
            public boolean hasNext() { return !copy.isEmpty(); }
            public Key next()        { return copy.delMin(); }
            public void remove()     { throw new UnsupportedOperationException(); }
        };
    }
}
