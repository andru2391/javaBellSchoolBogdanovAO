package ru.bell.utils;

import java.util.Scanner;

public class InputLogger {
    private final Scanner scanner;

    public InputLogger() {
        this.scanner = new Scanner(System.in);
    }

    public String nextLine() {
        String input = scanner.nextLine();
        // Логируем ввод пользователя
        LogUtil.USER_INPUT_LOGGER.info("User input: {}", input);
        return input;
    }

    public int nextInt() {
        int input = scanner.nextInt();
        scanner.nextLine(); // очистка буфера
        LogUtil.USER_INPUT_LOGGER.info("User input (int): {}", input);
        return input;
    }

    public double nextDouble() {
        double input = scanner.nextDouble();
        scanner.nextLine(); // очистка буфера
        LogUtil.USER_INPUT_LOGGER.info("User input (double): {}", input);
        return input;
    }

    public void close() {
        scanner.close();
    }
}