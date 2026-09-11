export type UserRole = 'ADMIN' | 'OPERATOR' | 'VIEWER';
export interface User { id:number; username:string; email:string; firstName:string; lastName:string; role:UserRole; enabled:boolean; createdAt:string; updatedAt:string; }
