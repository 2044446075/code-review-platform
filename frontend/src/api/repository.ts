import { get, post } from './http'

export interface RepositoryItem {
  id: number
  name: string
  platform: string
  owner: string
  repoName: string
  repoUrl: string
  defaultBranch: string
  active: number
  lastSyncedAt?: string
}

export interface SyncTask {
  id: number
  repoId: number
  type: string
  status: string
  message?: string
  errorMsg?: string
}

export function listRepositories() {
  return get<RepositoryItem[]>('/api/repos')
}

export function createRepository(payload: {
  name: string
  repoUrl: string
  token?: string
  defaultBranch?: string
  platform?: string
}) {
  return post<RepositoryItem>('/api/repos', payload)
}

export function triggerSync(repoId: string | number, forceFull = false) {
  return post<SyncTask>(`/api/repos/${repoId}/sync?forceFull=${forceFull}`)
}

export function getTask(taskId: string | number) {
  return get<SyncTask>(`/api/tasks/${taskId}`)
}
