import {inject, Service, signal} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {catchError, map, Observable, of, tap} from 'rxjs';
import {UserResponse} from './api';

@Service()
export class AuthService {
    private http = inject(HttpClient);

    private _isAuthenticated = signal<boolean>(false);
    isAuthenticated = this._isAuthenticated.asReadonly();

    checkSession(): Observable<boolean> {
        return this.http.get<UserResponse>('/api/user', {withCredentials: true}).pipe(
            tap(() => this._isAuthenticated.set(true)),
            map(() => true),
            catchError(() => {
                this._isAuthenticated.set(false);
                return of(false);
            })
        );
    }

    login(username: string, password: string): Observable<boolean> {
        const body = new URLSearchParams({username, password}).toString();

        return this.http.post('/api/login', body, {
            headers: {'Content-Type': 'application/x-www-form-urlencoded'},
            withCredentials: true
        }).pipe(
            tap(() => this._isAuthenticated.set(true)),
            map(() => true),
            catchError(() => {
                this._isAuthenticated.set(false);
                return of(false);
            })
        );
    }

    logout(): void {
        this.http.post('/api/logout', {}, {withCredentials: true}).subscribe({
            complete: () => this._isAuthenticated.set(false),
            error: () => this._isAuthenticated.set(false)
        });
    }
}
