package com.example.githubproxy;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public final class GitHubController {
    private final GitHubService gitHubService;

    public GitHubController(GitHubService gitHubService) {this.gitHubService = gitHubService; }

    @GetMapping("/api/{username}/repositories")
    public List<RepositoryResponse> getUserRepositories(@PathVariable String username) {
        return gitHubService.getUserRepositories(username);
    }
}
