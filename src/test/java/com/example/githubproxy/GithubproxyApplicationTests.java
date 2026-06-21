package com.example.githubproxy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.wiremock.spring.EnableWireMock;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@EnableWireMock
@TestPropertySource(properties = "github.api.base-url=${wiremock.server.baseUrl}")
class GitHubControllerIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void returnsNonForkRepositoriesWithBranches() throws Exception {
		stubFor(get(urlEqualTo("/users/ChoesMad/repos"))
				.willReturn(aResponse()
						.withHeader("Content-Type", "application/json")
						.withBody("""
                                [
                                  {"name": "example-repo", "fork": false, "owner": {"login": "ChoesMad"}},
                                  {"name": "forked-repo", "fork": true, "owner": {"login": "ChoesMad"}}
                                ]
                                """)));

		stubFor(get(urlEqualTo("/repos/ChoesMad/example-repo/branches"))
				.willReturn(aResponse()
						.withHeader("Content-Type", "application/json")
						.withBody("""
                                [
                                  {"name": "main", "commit": {"sha": "abc123"}},
                                  {"name": "develop", "commit": {"sha": "def456"}}
                                ]
                                """)));

		mockMvc.perform(MockMvcRequestBuilders.get("/api/ChoesMad/repositories"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].repositoryName").value("example-repo"))
				.andExpect(jsonPath("$[0].ownerLogin").value("ChoesMad"))
				.andExpect(jsonPath("$[0].branches.length()").value(2))
				.andExpect(jsonPath("$[0].branches[0].name").value("main"))
				.andExpect(jsonPath("$[0].branches[0].lastCommitSha").value("abc123"))
				.andExpect(jsonPath("$[0].branches[1].name").value("develop"))
				.andExpect(jsonPath("$[0].branches[1].lastCommitSha").value("def456"));
	}

	@Test
	void returnsNotFoundForUnknownUser() throws Exception {
		stubFor(get(urlEqualTo("/api/UnknownUser/repos"))
				.willReturn(aResponse()
						.withStatus(404)
						.withHeader("Content-Type", "application/json")
						.withBody("""
                                {"message": "Not Found"}
                                """)));

		mockMvc.perform(MockMvcRequestBuilders.get("/api/UnknownUser/repositories"))
				.andExpect(status().isNotFound())
				.andExpect(content().json("""
                        {"status": 404, "message": "User not found"}
                        """));
	}
}