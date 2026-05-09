import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class TextAnalyzer {

    public static final BlockingQueue<String> queueA = new ArrayBlockingQueue<>(100);
    public static final BlockingQueue<String> queueB = new ArrayBlockingQueue<>(100);
    static final BlockingQueue<String> queueC = new ArrayBlockingQueue<>(100);
    public static String maxAString = "";
    static int maxACount = 0;
    static String maxBString = "";
    static int maxBCount = 0;
    static String maxCString = "";
    static int maxCCount = 0;

    public static void main(String[] args) throws InterruptedException {
        List<Thread> threads = new ArrayList<>();

        Thread generatorThread = new Thread(() -> {
            Random random = new Random();
            for (int i = 0; i < 10_000; i++) {
                String text = generateText("abc", 100_000);

                try {
                    queueA.put(text);
                    queueB.put(text);
                    queueC.put(text);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        });

        Thread analyzerAThread = new Thread(() -> {
            try {
                while (true) {
                    String text = queueA.take();
                    int count = countChar(text, 'a');

                    // Обновляем максимум, если нашли больше 'a'
                    synchronized (TextAnalyzer.class) {
                        if (count > maxACount) {
                            maxACount = count;
                            maxAString = text;
                        }
                    }
                }
            } catch (InterruptedException e) {
            }
        });

        Thread analyzerBThread = new Thread(() -> {
            try {
                while (true) {
                    String text = queueB.take();
                    int count = countChar(text, 'b');
                    synchronized (TextAnalyzer.class) {
                        if (count > maxBCount) {
                            maxBCount = count;
                            maxBString = text;
                        }
                    }
                }
            } catch (InterruptedException e) {

            }
        });

        Thread analyzerCThread = new Thread(() -> {
            try {
                while (true) {
                    String text = queueC.take();
                    int count = countChar(text, 'c');
                    synchronized (TextAnalyzer.class) {
                        if (count > maxCCount) {
                            maxCCount = count;
                            maxCString = text;
                        }
                    }
                }
            } catch (InterruptedException e) {
            }
        });

        threads.add(generatorThread);
        threads.add(analyzerAThread);
        threads.add(analyzerBThread);
        threads.add(analyzerCThread);

        for (Thread thread : threads) {
            thread.start();
        }

        generatorThread.join();
        analyzerAThread.interrupt();
        analyzerBThread.interrupt();
        analyzerCThread.interrupt();

        for (int i = 1; i < threads.size(); i++) {
            threads.get(i).join();
        }

        System.out.println("Строка с максимальным количеством 'a':");
        System.out.println("Количество: " + maxACount);
        System.out.println("Первые 50 символов: " + maxAString.substring(0, 50) + "...");

        System.out.println("\nСтрока с максимальным количеством 'b':");
        System.out.println("Количество: " + maxBCount);
        System.out.println("Первые 50 символов: " + maxBString.substring(0, 50) + "...");

        System.out.println("\nСтрока с максимальным количеством 'c':");
        System.out.println("Количество: " + maxCCount);
        System.out.println("Первые 50 символов: " + maxCString.substring(0, 50) + "...");
    }

    public static String generateText(String letters, int length) {
        Random random = new Random();
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < length; i++) {
            text.append(letters.charAt(random.nextInt(letters.length())));
        }
        return text.toString();
    }

    private static int countChar(String text, char target) {
        int count = 0;
        for (char c : text.toCharArray()) {
            if (c == target) {
                count++;
            }
        }
        return count;
    }
}