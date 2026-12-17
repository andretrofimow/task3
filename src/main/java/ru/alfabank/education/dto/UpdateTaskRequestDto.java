package ru.alfabank.education.dto;

public record UpdateTaskRequestDto(int id, String title, String description, String status) {
}
