import {HttpXsrfTokenExtractor} from '@angular/common/http';
import {Service} from '@angular/core';

/** Holds the CSRF token exposed by the backend response header for Angular's XSRF interceptor. */
@Service()
export class CsrfTokenStore extends HttpXsrfTokenExtractor {
    private token: string | null = null;

    setToken(token: string): void {
        this.token = token;
    }

    override getToken(): string | null {
        return this.token;
    }
}
