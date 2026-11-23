package br.edu.springapiferramentas.dto;

public record LoginResponse(String accessToken, String tokenType, long expiresIn) {}