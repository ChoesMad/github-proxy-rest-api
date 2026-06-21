package com.example.githubproxy;

public record GitHubBranch(String name, Commit commit) {
    public record Commit(String sha) {}
}
