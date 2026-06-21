package com.example.githubproxy;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public final class GitHubClient {

    private final RestClient restClient;

    public GitHubClient(@Value("${github.api.base-url}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public List<GitHubRepository> getRepositories(String username) {
        try {
            return restClient.get()
                    .uri("/users/{username}/repos", username)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
        } catch (HttpClientErrorException.NotFound e) {
            throw new UserNotFoundException();
        }
    }

    public List<GitHubBranch> getBranches(String owner, String repository) {
        return restClient.get()
                .uri("/repos/{owner}/{repository}/branches", owner, repository)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                });
    }
}