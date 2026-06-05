import { get } from './http'

export interface TrendPoint {
  label: string
  value: number
}

export interface OverviewData {
  totalCommits: number
  totalPullRequests: number
  totalRisks: number
  activeContributors: number
  commitTrend: TrendPoint[]
  activeHours: TrendPoint[]
}

export interface ContributorItem {
  author: string
  commitCount: number
  additions: number
  deletions: number
  activeDays: number
  reviewCount: number
}

export interface HotspotItem {
  module: string
  commitCount: number
  additions: number
  deletions: number
}

export interface RiskItem {
  id: number
  targetType: string
  targetId: string
  riskType: string
  score: number
  level: string
  reason: string
  createdAt?: string
}

export interface ReviewItem {
  reviewer: string
  reviewCount: number
  participatedPullRequests: number
  commentCount: number
}

export function getOverview(repoId: string | number) {
  return get<OverviewData>(`/api/repos/${repoId}/overview`)
}

export function getContributors(repoId: string | number) {
  return get<ContributorItem[]>(`/api/repos/${repoId}/contributors`)
}

export function getHotspots(repoId: string | number) {
  return get<HotspotItem[]>(`/api/repos/${repoId}/hotspots`)
}

export function getRisks(repoId: string | number) {
  return get<RiskItem[]>(`/api/repos/${repoId}/risks`)
}

export function getReviews(repoId: string | number) {
  return get<ReviewItem[]>(`/api/repos/${repoId}/reviews`)
}
