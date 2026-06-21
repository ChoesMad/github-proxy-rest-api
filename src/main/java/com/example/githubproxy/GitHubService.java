package com.example.githubproxy;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GitHubService {
    private final GitHubClient gitHubClient;

    public GitHubService(GitHubClient gitHubClient) {this.gitHubClient = gitHubClient; }

    public List<RepositoryResponse> getUserRepositories(String username) {
        return gitHubClient.getRepositories(username).stream()
                .filter(repository -> !repository.fork())
                .map(this::toRepositoryResponse)
                .toList();
    }

    private RepositoryResponse toRepositoryResponse(GitHubRepository repository) {
        List<BranchResponse> branches = gitHubClient
                .getBranches(repository.owner().login(), repository.name()).stream()
                .map(branch -> new BranchResponse(branch.name(), branch.commit().sha()))
                .toList();

        return new RepositoryResponse(repository.name(), repository.owner().login(), branches);
    }
}
