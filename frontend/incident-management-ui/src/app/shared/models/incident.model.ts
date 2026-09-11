export type IncidentStatus = 'OPEN'|'ASSIGNED'|'IN_PROGRESS'|'WAITING'|'RESOLVED'|'CLOSED';
export type IncidentPriority = 'LOW'|'MEDIUM'|'HIGH'|'CRITICAL';
export interface UserSummary { id:number; username:string; firstName:string; lastName:string; }
export interface Incident { id:number; title:string; description:string; status:IncidentStatus; priority:IncidentPriority; category:string; assignedTo:UserSummary|null; createdBy:UserSummary; createdAt:string; updatedAt:string; assignedAt:string|null; resolvedAt:string|null; closedAt:string|null; slaDeadline:string; slaViolated:boolean; resolution:string|null; version:number; }
export interface IncidentPage { content:Incident[]; totalElements:number; totalPages:number; size:number; number:number; first:boolean; last:boolean; }
export interface IncidentStatistics { total:number; open:number; assigned:number; inProgress:number; waiting:number; resolved:number; closed:number; slaViolated:number; critical:number; }
export interface Comment { id:number; author:UserSummary; content:string; createdAt:string; }
export interface HistoryEntry { id:number; action:string; oldValue:string|null; newValue:string|null; performedBy:UserSummary; timestamp:string; }
