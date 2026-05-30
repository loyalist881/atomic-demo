package org.example;

import java.util.Random;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

public class Main {
    public static BlockingQueue<String> a = new ArrayBlockingQueue<>(100);
    public static BlockingQueue<String> b = new ArrayBlockingQueue<>(100);
    public static BlockingQueue<String> c = new ArrayBlockingQueue<>(100);

    public static volatile boolean isGenerationFinished = false;

    public static void main(String[] args) throws InterruptedException {
        Thread textGenerator = new Thread(() -> {
            Random random = new Random();
            for (int i = 0; i < 10_000; i++) {
                String text = generateText("abc", 100_000);
                try {
                    a.put(text);
                    b.put(text);
                    c.put(text);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
            isGenerationFinished = true;
        });

        Thread threadA = new Thread(() -> findMaxCharCount(a, 'a'));
        Thread threadB = new Thread(() -> findMaxCharCount(b, 'b'));
        Thread threadC = new Thread(() -> findMaxCharCount(c, 'c'));

        textGenerator.start();
        threadA.start();
        threadB.start();
        threadC.start();

        textGenerator.join();
        threadA.join();
        threadB.join();
        threadC.join();
    }

    public static String generateText(String letters, int length) {
        Random random = new Random();
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < length; i++) {
            text.append(letters.charAt(random.nextInt(letters.length())));
        }
        return text.toString();
    }

    public static void findMaxCharCount(BlockingQueue<String> queue, char targetChar) {
        int maxCount = 0;
        String maxText = "";

        while (!isGenerationFinished || !queue.isEmpty()) {
            try {
                String text = queue.poll(100, TimeUnit.MILLISECONDS);

                if (text != null) {
                    int currentCount = countChar(text, targetChar);
                    if (currentCount > maxCount) {
                        maxCount = currentCount;
                        maxText = text;
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        System.out.println("Максимальное количество символов " + targetChar + ": " + maxCount);

        if (!maxText.isEmpty()) {
            int subLength = Math.min(100, maxText.length());
            System.out.println("Текст (первые 100 символов): " + maxText.substring(0, subLength) + "...\n");
        } else {
            System.out.println("Текст не найден.\n");
        }
    }

    public static int countChar(String text, char targetChar) {
        int count = 0;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == targetChar) {
                count++;
            }
        }
        return count;
    }
}