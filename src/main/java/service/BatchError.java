package service;

public record BatchError(int index, String field, String message) { }