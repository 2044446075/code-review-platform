package com.wzu.codereviewplatform.analysis.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wzu.codereviewplatform.analysis.dto.ContributorResponse;
import com.wzu.codereviewplatform.analysis.dto.HotspotResponse;
import com.wzu.codereviewplatform.analysis.dto.OverviewResponse;
import com.wzu.codereviewplatform.analysis.dto.ReviewSummaryResponse;
import com.wzu.codereviewplatform.analysis.dto.TrendPoint;
import com.wzu.codereviewplatform.risk.entity.RiskEventEntity;
import com.wzu.codereviewplatform.risk.mapper.RiskEventMapper;
import com.wzu.codereviewplatform.sync.entity.CommitFileEntity;
import com.wzu.codereviewplatform.sync.entity.CommitRecordEntity;
import com.wzu.codereviewplatform.sync.entity.PullRequestEntity;
import com.wzu.codereviewplatform.sync.entity.ReviewRecordEntity;
import com.wzu.codereviewplatform.sync.mapper.CommitFileMapper;
import com.wzu.codereviewplatform.sync.mapper.CommitRecordMapper;
import com.wzu.codereviewplatform.sync.mapper.PullRequestMapper;
import com.wzu.codereviewplatform.sync.mapper.ReviewRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalysisService {

    private final CommitRecordMapper commitRecordMapper;
    private final CommitFileMapper commitFileMapper;
    private final PullRequestMapper pullRequestMapper;
    private final ReviewRecordMapper reviewRecordMapper;
    private final RiskEventMapper riskEventMapper;

    public OverviewResponse getOverview(Long repoId) {
        List<CommitRecordEntity> commits = commitRecordMapper.selectList(new LambdaQueryWrapper<CommitRecordEntity>()
                .eq(CommitRecordEntity::getRepoId, repoId));
        List<PullRequestEntity> pulls = pullRequestMapper.selectList(new LambdaQueryWrapper<PullRequestEntity>()
                .eq(PullRequestEntity::getRepoId, repoId));
        List<RiskEventEntity> risks = riskEventMapper.selectList(new LambdaQueryWrapper<RiskEventEntity>()
                .eq(RiskEventEntity::getRepoId, repoId));

        Map<LocalDate, Long> trendMap = commits.stream()
                .collect(Collectors.groupingBy(commit -> commit.getAuthoredAt().toLocalDate(), TreeMap::new, Collectors.counting()));
        List<TrendPoint> trend = trendMap.entrySet().stream()
                .map(entry -> new TrendPoint(entry.getKey().toString(), entry.getValue()))
                .toList();

        Map<Integer, Long> hourMap = commits.stream()
                .collect(Collectors.groupingBy(commit -> commit.getAuthoredAt().getHour(), TreeMap::new, Collectors.counting()));
        List<TrendPoint> activeHours = hourMap.entrySet().stream()
                .map(entry -> new TrendPoint(entry.getKey() + ":00", entry.getValue()))
                .toList();

        long contributors = commits.stream()
                .map(CommitRecordEntity::getAuthorEmail)
                .filter(email -> email != null && !email.isBlank())
                .distinct()
                .count();

        return new OverviewResponse(commits.size(), pulls.size(), risks.size(), contributors, trend, activeHours);
    }

    public List<ContributorResponse> getContributors(Long repoId) {
        List<CommitRecordEntity> commits = commitRecordMapper.selectList(new LambdaQueryWrapper<CommitRecordEntity>()
                .eq(CommitRecordEntity::getRepoId, repoId));
        Map<String, Long> reviewCount = reviewRecordMapper.selectList(new LambdaQueryWrapper<ReviewRecordEntity>()
                        .eq(ReviewRecordEntity::getRepoId, repoId))
                .stream()
                .collect(Collectors.groupingBy(ReviewRecordEntity::getReviewer, Collectors.counting()));

        return commits.stream()
                .collect(Collectors.groupingBy(CommitRecordEntity::getAuthorName))
                .entrySet()
                .stream()
                .map(entry -> {
                    List<CommitRecordEntity> values = entry.getValue();
                    int additions = values.stream().mapToInt(CommitRecordEntity::getAdditions).sum();
                    int deletions = values.stream().mapToInt(CommitRecordEntity::getDeletions).sum();
                    long activeDays = values.stream().map(value -> value.getAuthoredAt().toLocalDate()).distinct().count();
                    return new ContributorResponse(
                            entry.getKey(),
                            values.size(),
                            additions,
                            deletions,
                            activeDays,
                            reviewCount.getOrDefault(entry.getKey(), 0L)
                    );
                })
                .sorted(Comparator.comparingLong(ContributorResponse::commitCount).reversed())
                .toList();
    }

    public List<HotspotResponse> getHotspots(Long repoId) {
        List<CommitFileEntity> files = commitFileMapper.selectList(new LambdaQueryWrapper<CommitFileEntity>()
                .eq(CommitFileEntity::getRepoId, repoId));
        return files.stream()
                .collect(Collectors.groupingBy(CommitFileEntity::getDirPath))
                .entrySet()
                .stream()
                .map(entry -> new HotspotResponse(
                        entry.getKey(),
                        entry.getValue().size(),
                        entry.getValue().stream().mapToInt(CommitFileEntity::getAdditions).sum(),
                        entry.getValue().stream().mapToInt(CommitFileEntity::getDeletions).sum()
                ))
                .sorted(Comparator.comparingLong(HotspotResponse::commitCount).reversed())
                .toList();
    }

    public List<ReviewSummaryResponse> getReviews(Long repoId) {
        List<ReviewRecordEntity> reviews = reviewRecordMapper.selectList(new LambdaQueryWrapper<ReviewRecordEntity>()
                .eq(ReviewRecordEntity::getRepoId, repoId));
        return reviews.stream()
                .collect(Collectors.groupingBy(ReviewRecordEntity::getReviewer))
                .entrySet()
                .stream()
                .map(entry -> {
                    Set<Integer> pullRequests = entry.getValue().stream().map(ReviewRecordEntity::getPrNumber).collect(Collectors.toSet());
                    int commentCount = entry.getValue().stream().mapToInt(ReviewRecordEntity::getCommentCount).sum();
                    return new ReviewSummaryResponse(entry.getKey(), entry.getValue().size(), pullRequests.size(), commentCount);
                })
                .sorted(Comparator.comparingLong(ReviewSummaryResponse::reviewCount).reversed())
                .toList();
    }
}
