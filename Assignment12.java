                // Day-12 Assignment Questions
import java.util.LinkedList;

/* 1. Write a Java program to demonstrate multi-threading by extending the Thread class.
--->Create a class MyThread that extends Thread.
--->Override the run() method to display the thread name and a message five times with a delay of 500 milliseconds
between prints.
--->In the main() method, create two objects of MyThread and start them.
--->Each thread prints its message independently, showing concurrent execution.  */


class MyThread extends Thread {
    public MyThread(String name) {
        super(name); 
    }

    @Override
    public void run() {
        for (int i = 1; i <= 5; i++) {
            System.out.println(getName() + " - Message " + i);
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                System.out.println(getName() + " interrupted");
            }
        }
    }
}
class ThreadMain {
    public static void main(String[] args) {
        MyThread t1 = new MyThread("Thread-1");
        MyThread t2 = new MyThread("Thread-2");
        t1.start(); 
        t2.start(); 
    }
}

/*   OUTPUT

Thread-1 - Message 1
Thread-2 - Message 1
Thread-2 - Message 2
Thread-1 - Message 2
Thread-2 - Message 3
Thread-1 - Message 3
Thread-2 - Message 4
Thread-1 - Message 4
Thread-1 - Message 5
Thread-2 - Message 5   */


/* 2. Write a Java program to create a thread using the Runnable interface.
--->Create a class TaskRunner that implements Runnable.
--->Inside the run() method, print the current thread name and a task-specific message 10 times with a delay of 1000ms.
--->In the main() method, create two Thread objects passing different TaskRunner instances and start both threads.
--->The console should reflect the concurrent execution of both tasks. */

class TaskRunner implements Runnable {
    private String taskName;

    public TaskRunner(String taskName) {
        this.taskName = taskName;
    }

    @Override
    public void run() {
        for (int i = 1; i <= 10; i++) {
            System.out.println(Thread.currentThread().getName() +
                    " - " + taskName + " - Step " + i);
            try {
                Thread.sleep(1000); // 1000ms = 1 second delay
            } catch (InterruptedException e) {
                System.out.println(Thread.currentThread().getName() + " interrupted");
            }
        }
    }
}

class TaskRunnerMain {
    public static void main(String[] args) {
        TaskRunner task1 = new TaskRunner("Downloading File");
        TaskRunner task2 = new TaskRunner("Processing Data");
        Thread t1 = new Thread(task1, "Worker-1");
        Thread t2 = new Thread(task2, "Worker-2");
        t1.start();
        t2.start();
    }
}

/*   OUTPUT

Worker-2 - Processing Data - Step 1
Worker-1 - Downloading File - Step 1
Worker-2 - Processing Data - Step 2
Worker-1 - Downloading File - Step 2
Worker-2 - Processing Data - Step 3
Worker-1 - Downloading File - Step 3
Worker-2 - Processing Data - Step 4
Worker-1 - Downloading File - Step 4
Worker-1 - Downloading File - Step 5
Worker-2 - Processing Data - Step 5
Worker-1 - Downloading File - Step 6
Worker-2 - Processing Data - Step 6
Worker-1 - Downloading File - Step 7
Worker-2 - Processing Data - Step 7
Worker-1 - Downloading File - Step 8
Worker-2 - Processing Data - Step 8
Worker-2 - Processing Data - Step 9
Worker-1 - Downloading File - Step 9
Worker-2 - Processing Data - Step 10
Worker-1 - Downloading File - Step 10     */

/* 3. Write a Java program where one thread prints only even numbers and another prints only odd numbers from 1 to 20.
Synchronize the threads so that they print alternately (i.e., 1 2 3 4 ...).*/

class NumberPrinter {
    private int number = 1;
    private final int maxNum = 20;
    public synchronized void printOdd() {
        while (number <= maxNum) {
            if (number % 2 == 0) { 
                try { wait(); } catch (InterruptedException e) {}
            } else {
                System.out.println(Thread.currentThread().getName() + " - " + number);
                number++;
                notify();
            }
        }
    }

    public synchronized void printEven() {
        while (number <= maxNum) {
            if (number % 2 != 0) { 
                try { wait(); } catch (InterruptedException e) {}
            } else {
                System.out.println(Thread.currentThread().getName() + " - " + number);
                number++;
                notify(); 
            }
        }
    }
}

class NumPrintMain {
    public static void main(String[] args) {
        NumberPrinter printer = new NumberPrinter();
        Thread oddThread = new Thread(() -> printer.printOdd(), "Odd-Thread");
        Thread evenThread = new Thread(() -> printer.printEven(), "Even-Thread");
        oddThread.start();
        evenThread.start();
    }
}

/* OUTPUT

Odd-Thread - 1
Even-Thread - 2
Odd-Thread - 3
Even-Thread - 4
Odd-Thread - 5
Even-Thread - 6
Odd-Thread - 7
Even-Thread - 8
Odd-Thread - 9
Even-Thread - 10
Odd-Thread - 11
Even-Thread - 12
Odd-Thread - 13
Even-Thread - 14
Odd-Thread - 15
Even-Thread - 16
Odd-Thread - 17
Even-Thread - 18
Odd-Thread - 19
Even-Thread - 20  */

/*4.Create a Java program with a shared counter. Spawn 3 threads, where each thread increments the counter 1000 times.
Use synchronization to avoid race conditions and display the final value.  */

class Counter {
    private int count = 0;
    public synchronized void increment() {
        count++;
    }
    public int getValue() {
        return count;
    }
}

class CounterMain {
    public static void main(String[] args) {
        Counter counter = new Counter();
        Runnable task = () -> {
            for (int i = 0; i < 1000; i++) {
                counter.increment();
            }
        };
        Thread t1 = new Thread(task, "Thread-1");
        Thread t2 = new Thread(task, "Thread-2");
        Thread t3 = new Thread(task, "Thread-3");
        t1.start();
        t2.start();
        t3.start();
        try {
            t1.join();
            t2.join();
            t3.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        System.out.println("Final Counter Value: " + counter.getValue());
    }
}

/* OUTPUT
Final Counter Value: 3000
*/

/* 5.Implement a basic producer-consumer problem using wait() and notify().
--->Producer thread should add items to a shared buffer.
--->Consumer thread should remove items.
Ensure the buffer size is limited to 5 items.. Use Threads to implement the ATM, where you create threads to check the
PIN, another thread to perform the cash withdrawal, another one to check the balance amount and print the receipt.
*/
/*Implement a basic producer-consumer problem using wait() and notify().
--->Producer thread should add items to a shared buffer.
--->Consumer thread should remove items.
Ensure the buffer size is limited to 5 items*/

class Buffer {
    private final LinkedList<Integer> list = new LinkedList<>();
    private final int capacity = 5;
    public synchronized void produce(int value) throws InterruptedException {
        while (list.size() == capacity) {
            wait(); 
        }
        list.add(value);
        System.out.println("Produced: " + value);
        notifyAll(); 
    }

    public synchronized void consume() throws InterruptedException {
        while (list.isEmpty()) {
            wait(); 
        }
        int value = list.removeFirst();
        System.out.println("Consumed: " + value);
        notifyAll(); 
	}
}

class ProducerConsumerMain{
    public static void main(String[] args) {
        Buffer buffer = new Buffer();
        Thread producer = new Thread(() -> {
            int value = 1;
            try {
                for(int i=0; i<10; i++){
                    buffer.produce(value++);
                    Thread.sleep(500);
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });
        Thread consumer = new Thread(() -> {
            try {
                for(int i=0; i<10; i++){
                    buffer.consume();
                    Thread.sleep(800);
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });
        producer.start();
        consumer.start();
    }
}

/*  OUTPUT

Produced: 1
Consumed: 1
Produced: 2
Consumed: 2
Produced: 3
Produced: 4
Consumed: 3
Produced: 5
Consumed: 4
Produced: 6
Produced: 7
Consumed: 5
Produced: 8
Consumed: 6
Produced: 9
Produced: 10
Consumed: 7
Consumed: 8
Consumed: 9
Consumed: 10    */

/* Use Threads to implement the ATM, where you create threads to check the
PIN, another thread to perform the cash withdrawal, another one to check the balance amount and print the receipt.*/

class ATM {
    private double balance = 5000;

    public void checkPin() {
        System.out.println("Checking PIN...");
        try { Thread.sleep(1000); } catch (InterruptedException e) {}
        System.out.println("PIN Verified!");
    }

    public void withdraw(double amount) {
        System.out.println("Withdrawing amount: " + amount);
        try { Thread.sleep(1000); } catch (InterruptedException e) {}
        balance -= amount;
        System.out.println("Amount withdrawn successfully!");
    }

    public void checkBalance() {
        System.out.println("Checking balance...");
        try { Thread.sleep(1000); } catch (InterruptedException e) {}
        System.out.println("Remaining Balance: " + balance);
    }

    public void printReceipt() {
        System.out.println("Printing receipt...");
        try { Thread.sleep(1000); } catch (InterruptedException e) {}
        System.out.println("Receipt Printed. Thank you!");
    }
}

class ATMThreadMain{
    public static void main(String[] args) throws InterruptedException {
        ATM atm = new ATM();
        Thread pinThread = new Thread(() -> atm.checkPin());
        Thread withdrawThread = new Thread(() -> atm.withdraw(1500));
        Thread balanceThread = new Thread(() -> atm.checkBalance());
        Thread receiptThread = new Thread(() -> atm.printReceipt());
        pinThread.start();
        pinThread.join();  
        withdrawThread.start();
        withdrawThread.join(); 
        balanceThread.start();
        balanceThread.join(); 
        receiptThread.start();
        receiptThread.join(); 
    }
}

/*   OUTPUT
Checking PIN...
PIN Verified!
Withdrawing amount: 1500.0
Amount withdrawn successfully!
Checking balance...
Remaining Balance: 3500.0
Printing receipt...
Receipt Printed. Thank you!   */