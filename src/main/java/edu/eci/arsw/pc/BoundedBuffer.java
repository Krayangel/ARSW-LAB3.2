package edu.eci.arsw.pc;

import java.util.ArrayDeque;
import java.util.Deque;

/** Implementación correcta con monitores: synchronized + wait/notifyAll. */
public final class BoundedBuffer<T> {
  private final Deque<T> q = new ArrayDeque<>();
  private final int capacity;

  public BoundedBuffer(int capacity) {
    if (capacity <= 0)
      throw new IllegalArgumentException("capacity must be > 0");
    this.capacity = capacity;
  }

  public void put(T item) throws InterruptedException {
    synchronized (this) {
        while (q.size() == capacity) {
            System.out.println("[PUT-BLOQUEADO] Buffer lleno (" + q.size() + "/" + capacity + 
                            "). Hilo: " + Thread.currentThread().getName());
            this.wait();  // Se bloquea sin consumir CPU
        }
        q.addLast(item);
        System.out.println("[PUT-OK] Item añadido. Tamaño: " + q.size() + "/" + capacity + 
                          " por " + Thread.currentThread().getName());
        this.notifyAll();
    }
}

public T take() throws InterruptedException {
    synchronized (this) {
        while (q.isEmpty()) {
            System.out.println("[TAKE-BLOQUEADO] Buffer vacío. Hilo: " + 
                            Thread.currentThread().getName());
            this.wait();
        }
        T v = q.removeFirst();
        System.out.println("[TAKE-OK] Item consumido. Tamaño: " + q.size() + "/" + capacity + 
                          " por " + Thread.currentThread().getName());
        this.notifyAll();
        return v;
    }
}

  public synchronized int size() {
    return q.size();
  }

  public int capacity() {
    return capacity;
  }
}
