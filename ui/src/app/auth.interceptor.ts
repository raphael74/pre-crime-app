import {HttpInterceptorFn} from '@angular/common/http';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
    if (req.url.startsWith('/api/')) {
        // The session id is kept in an HttpOnly cookie; the XSRF interceptor adds its header separately.
        return next(req.clone({withCredentials: true}));
    }

    return next(req);
};
