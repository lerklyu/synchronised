package ru.netology;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class Main {

    public static final Map<Integer, Integer> sizeToFreq = new HashMap<>();

    public static void main(String[] args) {

        for (int i = 0; i < 1000; i++) {
            new Thread(() -> {
                String route = generateRoute("RLRFR", 100);
                char[] routeToChars = route.toCharArray();
                int numberRepetitions = calculateCountRepetitions(routeToChars);
                int counterFrequency = calculateFrequencyRepetitions(routeToChars);
                synchronized (sizeToFreq) {
                    sizeToFreq.put(numberRepetitions, counterFrequency);
                    sizeToFreq.notify();
                }
            }).start();
        }

        new Thread(()->{
            while (!Thread.interrupted()) {
            synchronized (sizeToFreq){
                try {
                    sizeToFreq.wait();
                    Map.Entry<Integer, Integer> maxEntry = null;
                    for (Map.Entry<Integer, Integer> entry : sizeToFreq.entrySet()) {
                        if (maxEntry == null || entry.getValue() > maxEntry.getValue()) {
                            maxEntry = entry;
                        }
                    }
                    if (maxEntry != null) {
                        System.out.println("Самое частое количество повторений " + maxEntry.getKey() + " (встретилось " + maxEntry.getValue() + " раз)");
                    }
                    System.out.println("Другие размеры:");
                    for (Map.Entry<Integer, Integer> entry : sizeToFreq.entrySet()) {
                        System.out.println("-" + entry.getKey() + " (" + entry.getValue() + " раз)");
                    }
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }}
        }).start();
    }

    public static String generateRoute(String letters, int length) {
        Random random = new Random();
        StringBuilder route = new StringBuilder();
        for (int i = 0; i < length; i++) {
            route.append(letters.charAt(random.nextInt(letters.length())));
        }
        return route.toString();
    }

    public static int calculateFrequencyRepetitions(char[] routeToChars) {
        int counterFrequency = 1;
        int counterMax = 1;
        for (int i = routeToChars.length - 1; i > 0; i--) {
            if (routeToChars[i] == routeToChars[i - 1]) {
                counterFrequency++;
                if (counterFrequency > counterMax) {
                    counterMax += counterFrequency;
                }
            } else {
                counterFrequency = 0;
            }
        }
        return counterMax;
    }

    public static int calculateCountRepetitions(char[] routeToChars) {
        int numberRepetitions = 0;
        for (char routeToChar : routeToChars) {
            if (routeToChar == 'R') {
                numberRepetitions++;
            }
        }
        return numberRepetitions;
    }
}
