import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../auth/auth.service';
export const authGuard:CanActivateFn=()=>{const auth=inject(AuthService);return auth.isAuthenticated()?true:inject(Router).createUrlTree(['/login']);};
export const adminGuard:CanActivateFn=()=>{const auth=inject(AuthService);return auth.hasRole('ADMIN')?true:inject(Router).createUrlTree(['/dashboard']);};

export const operatorGuard:CanActivateFn=()=>{const auth=inject(AuthService);return auth.hasRole('ADMIN','OPERATOR')?true:inject(Router).createUrlTree(['/incidents']);};
