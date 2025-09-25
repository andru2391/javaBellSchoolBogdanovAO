package ru.bell.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LogUtil {
    // Логгер для ошибок приложения
    public static final Logger ERROR_LOGGER = LoggerFactory.getLogger("ru.bell.errors");

    // Логгер для ввода пользователя
    public static final Logger USER_INPUT_LOGGER = LoggerFactory.getLogger("ru.bell.userinput");

}
