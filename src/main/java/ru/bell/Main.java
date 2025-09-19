package ru.bell;

public class Main {
    public static void main(String[] args) {
        LeasingManager manager = new LeasingManager();

        try {
            manager.startApplication();
        } finally {
            manager.shutdown();
        }

    }
}