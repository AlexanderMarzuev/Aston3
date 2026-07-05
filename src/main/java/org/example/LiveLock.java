package org.example;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class LiveLock {

    private Lock lock1 = new ReentrantLock(true);
    private Lock lock2 = new ReentrantLock(true);

    public static void main(String[] args) {
        LiveLock liveLock = new LiveLock();
        new Thread(liveLock::operation1,"T1").start();
        new Thread(liveLock::operation2,"T2").start();
    }


    public void operation1() {
        while (true) {

                try {
                    lock1.tryLock(1000, TimeUnit.MILLISECONDS);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                System.out.println("Получен запрос на блокировку 1, пытаюсь получить запрос на блокировку 2");
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                if (lock2.tryLock()) {
                    System.out.println("Запрошена блокировка для 2");
                } else {
                    System.out.println("не удается получить блокировку 2, снимаю блокировку 1");
                    lock1.unlock();
                    continue;
                }
                System.out.println("выполнение 2");
                break;
            }
        }

    public void operation2() {
        while (true) {

            try {
                lock2.tryLock(1000, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            System.out.println("Получен запрос на блокировку 2, пытаюсь получить запрос на блокировку 1");
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            if (lock1.tryLock()) {
                System.out.println("Запрошена блокировка для 1");
            } else {
                System.out.println("не удается получить блокировку 1, снимаю блокировку 2");
                lock2.unlock();
                continue;
            }
            System.out.println("выполнение 1");
            break;
        }
        lock1.unlock();
        lock2.unlock();
    }
    }

