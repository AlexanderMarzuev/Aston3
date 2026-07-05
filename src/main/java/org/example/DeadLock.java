package org.example;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class DeadLock {

    private Lock lock1 = new ReentrantLock(true);
    private Lock lock2 = new ReentrantLock(true);

    public static void main(String[] args) {
        DeadLock liveLock = new DeadLock();
        new Thread(liveLock::operation1, "T1").start();
        new Thread(liveLock::operation2, "T2").start();
    }

    public void operation1() {
        lock1.lock();
        System.out.println("получен 1, ожидающий получения 2.");
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        lock2.lock();
        System.out.println("получен 2");

        System.out.println("выполнение первой операции");

        lock2.unlock();
        lock1.unlock();
    }

    public void operation2(){
        lock2.lock();
        System.out.println("получен 2, ожидающий получения 1.");
        try{
            Thread.sleep(50);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        lock1.lock();
        System.out.println("получен 1");

        System.out.println("выполнение первой операции");

        lock1.unlock();
        lock2.unlock();
    }
}

