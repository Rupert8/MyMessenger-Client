package ua.rupert.messenger.dto;

public record RegistrationDto(
        String username,
        String firstName,
        String lastName,
        String password
) {}
