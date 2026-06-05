import { get, post } from './http'

export interface ReportItem {
  id: number
  repoId: number
  reportType: string
  periodStart: string
  periodEnd: string
  inputJson: string
  outputMarkdown: string
  createdAt: string
}

export function generateWeeklyReport(repoId: string | number, periodStart: string, periodEnd: string) {
  return post<ReportItem>(`/api/repos/${repoId}/reports/weekly`, { periodStart, periodEnd })
}

export function listReports(repoId: string | number) {
  return get<ReportItem[]>(`/api/repos/${repoId}/reports`)
}
