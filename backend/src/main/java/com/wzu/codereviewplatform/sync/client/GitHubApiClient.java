package com.wzu.codereviewplatform.sync.client;

import com.wzu.codereviewplatform.common.BusinessException;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
public class GitHubApiClient {

    private static final ParameterizedTypeReference<List<Map<String, Object>>> LIST_OF_MAP =
            new ParameterizedTypeReference<>() {};

    private final RestClient restClient;

    public GitHubApiClient() {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.github.com")
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github+json")
                .build();
    }

    public void verifyRepository(String owner, String repo, String token) {
        try {
            restClient.get()
                    .uri("/repos/{owner}/{repo}", owner, repo)
                    .headers(headers -> applyToken(headers, token))
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception ex) {
            throw new BusinessException("GitHub 仓库访问验证失败，请检查仓库地址或 Token：" + ex.getMessage());
        }
    }

    public List<Map<String, Object>> listPullRequests(String owner, String repo, String token) {
        return restClient.get()
                .uri("/repos/{owner}/{repo}/pulls?state=all&per_page=100", owner, repo)
                .headers(headers -> applyToken(headers, token))
                .retrieve()
                .body(LIST_OF_MAP);
    }

    public List<Map<String, Object>> listReviews(String owner, String repo, Integer pullNumber, String token) {
        return restClient.get()
                .uri("/repos/{owner}/{repo}/pulls/{pullNumber}/reviews?per_page=100", owner, repo, pullNumber)
                .headers(headers -> applyToken(headers, token))
                .retrieve()
                .body(LIST_OF_MAP);
    }

    private void applyToken(HttpHeaders headers, String token) {
        if (StringUtils.hasText(token)) {
            headers.setBearerAuth(token);
        }
    }
}
