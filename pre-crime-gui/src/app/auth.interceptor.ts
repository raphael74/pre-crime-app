import {HttpErrorResponse, HttpInterceptorFn, HttpResponse} from '@angular/common/http';
import {inject} from '@angular/core';
import {tap} from 'rxjs';
import {CsrfTokenStore} from './csrf-token.store';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
    const csrfTokenStore = inject(CsrfTokenStore);

    if (!req.url.startsWith('/api/')) {
        return next(req);
    }

    const captureToken = (response: HttpResponse<unknown> | HttpErrorResponse) => {
        const token = response.headers.get('X-CSRF-TOKEN');
        if (token) {
            csrfTokenStore.setToken(token);
        }
    };

    // The session id is kept in an HttpOnly cookie; the XSRF interceptor adds its header separately.
    // The token is also set on error responses (e.g. the 401 from the initial session check).
    return next(req.clone({withCredentials: true})).pipe(
        tap({
            next: event => {
                if (event instanceof HttpResponse) {
                    captureToken(event);
                }
            },
            error: (error: unknown) => {
                if (error instanceof HttpErrorResponse) {
                    captureToken(error);
                }
            }
        })
    );
};
