package com.example.githubproxy;

public record GitHubRepository(String name, boolean fork, Owner owner) {
    public record Owner(String login) {}
}
