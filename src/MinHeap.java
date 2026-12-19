import java.util.Arrays;
import java.util.NoSuchElementException;

@SuppressWarnings("unchecked")
public class MinHeap<T extends Comparable<T>> {
    private static final int INITIAL_CAPACITY = 4;

    private Object[] elements;
    private int size;

    public MinHeap() {
        this.elements = new Object[INITIAL_CAPACITY];
        this.size = 0;
    }

    public void insert(T item) {
        if (size == elements.length) {
            elements = Arrays.copyOf(elements, elements.length * 2);
        }
        elements[size] = item;
        siftUp(size);
        size++;
    }

    public T removeMin() {
        if (isEmpty()) {
            throw new NoSuchElementException("Heap is empty");
        }
        T min = (T) elements[0];
        size--;
        if (size > 0) {
            elements[0] = elements[size];
            elements[size] = null;
            siftDown(0);
        } else {
            elements[0] = null;
        }
        return min;
    }

    public T peek() {
        if (isEmpty()) {
            throw new NoSuchElementException("Heap is empty");
        }
        return (T) elements[0];
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    private void siftUp(int index) {
        while (index > 0) {
            int parentIndex = (index - 1) / 2;
            T current = (T) elements[index];
            T parent = (T) elements[parentIndex];
            if (current.compareTo(parent) < 0) {
                elements[index] = parent;
                elements[parentIndex] = current;
                index = parentIndex;
            } else {
                break;
            }
        }
    }

    private void siftDown(int index) {
        while (true) {
            int left = 2 * index + 1;
            int right = 2 * index + 2;
            int smallest = index;

            if (left < size && ((T) elements[left]).compareTo((T) elements[smallest]) < 0) {
                smallest = left;
            }
            if (right < size && ((T) elements[right]).compareTo((T) elements[smallest]) < 0) {
                smallest = right;
            }

            if (smallest != index) {
                Object temp = elements[index];
                elements[index] = elements[smallest];
                elements[smallest] = temp;
                index = smallest;
            } else {
                break;
            }
        }
    }
}