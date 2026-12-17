import {HttpInterceptorFn, HttpResponse} from '@angular/common/http';
import {inject} from '@angular/core';
import {tap} from 'rxjs';
import {CsrfTokenStore} from './csrf-token.store';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
    const csrfTokenStore = inject(CsrfTokenStore);

    if (!req.url.startsWith('/api/')) {
        return next(req);
    }

    // The session id is kept in an HttpOnly cookie; the XSRF interceptor adds its header separately.
    return next(req.clone({withCredentials: true})).pipe(
        tap(event => {
            if (event instanceof HttpResponse) {
                const token = event.headers.get('X-CSRF-TOKEN');
                if (token) {
                    csrfTokenStore.setToken(token);
                }
            }
        })
    );
};
