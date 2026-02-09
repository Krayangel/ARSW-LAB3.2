package edu.eci.arsw.pc;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/** Intencionalmente incorrecta: usa busy-wait (alto CPU). */
public final class BusySpinQueue<T> {
  private final Deque<T> q = new ArrayDeque<>();
  private final int capacity;
  private final ReentrantLock lock = new ReentrantLock();
  private final Condition notFull = lock.newCondition();
  private final Condition notEmpty = lock.newCondition(); 


  public BusySpinQueue(int capacity) {
    this.capacity = capacity;
  }

  public void put(T item) throws InterruptedException {
        lock.lock();
        try {
            while (q.size() == capacity) {
                notFull.await(); // Espera bloqueante
            }
            q.addLast(item);
            notEmpty.signal(); // Notifica a consumidores
        } finally {
            lock.unlock();
        }
    }

  public T take() throws InterruptedException {
        lock.lock();
        try {
            while (q.isEmpty()) {
                notEmpty.await(); // Espera bloqueante
            }
            T v = q.removeFirst();
            notFull.signal(); // Notifica a productores
            return v;
        } finally {
            lock.unlock();
        }
    }

  public int size() {
    lock.lock();
    try{
      return q.size();
    } finally {
      lock.unlock();
    }
  }
}
