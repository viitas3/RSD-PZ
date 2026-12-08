package com.ua.armstore.exception;

/** Відгук (документ MongoDB) за id не знайдено → 404 (GlobalExceptionHandler). */
public class ReviewNotFoundException extends RuntimeException {
    public ReviewNotFoundException(String id) {
        super("Відгук з id=" + id + " не знайдено");
    }
}
