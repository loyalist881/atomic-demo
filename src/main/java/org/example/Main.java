package org.example;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    public static AtomicInteger three = new AtomicInteger(0);
    public static AtomicInteger four = new AtomicInteger(0);
    public static AtomicInteger five = new AtomicInteger(0);

    public static void main(String[] args) throws InterruptedException {
        Random random = new Random();
        String[] texts = new String[100_000];
        for (int i = 0; i < texts.length; i++) {
            texts[i] = generateText(random, "abc", 3 + random.nextInt(3));
        }
        Thread thread1 = new Thread(() -> {
            for (String text : texts) {
                if (text.length() == 4 && isPalindrome(text)) {
                    four.getAndIncrement();
                }
            }
        });
        Thread thread2 = new Thread(() -> {
            for (String text : texts) {
                if (text.length() == 3 && isThree(text)) {
                    three.getAndIncrement();
                }
            }
        });
        Thread thread3 = new Thread(() -> {
            for (String text : texts) {
                if (text.length() == 5 && isSort(text)) {
                    five.getAndIncrement();
                }
            }
        });

        thread1.start();
        thread2.start();
        thread3.start();

        thread1.join();
        thread2.join();
        thread3.join();

        System.out.println(three);
        System.out.println(four);
        System.out.println(five);
    }

    public static String generateText(Random random, String letters, int length) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < length; i++) {
            text.append(letters.charAt(random.nextInt(letters.length())));
        }
        return text.toString();
    }

    public static boolean isPalindrome(String text) {
        if (text == null) {
            return false;
        }
        int left = 0;
        int right = text.length() - 1;
        while (left < right) {
            if (text.charAt(left) != text.charAt(right)) {
                return false;
            }
            left++;
            right--;
        }
        return true;
    }

    public static boolean isThree(String text) {
        if (text == null) {
            return false;
        }
        int i = 0;
        while (i < text.length() - 1) {
            if (text.charAt(i) != text.charAt(i + 1)) {
                return false;
            }
            i++;
        }
        return true;
    }

    public static boolean isSort(String text) {
        if (text == null) {
            return false;
        }
        int i = 0;
        boolean hasDifference = false;
        while (i < text.length() - 1) {
            if (text.charAt(i) > text.charAt(i + 1)) {
                return false;
            }
            if (text.charAt(i) != text.charAt(i + 1)) {
                hasDifference = true;
            }
            i++;
        }
        return hasDifference;
    }
}