import {TestBed} from '@angular/core/testing';
import {AuthService} from './auth.service';
import {provideHttpClient} from '@angular/common/http';
import {HttpTestingController, provideHttpClientTesting} from '@angular/common/http/testing';

describe('AuthService', () => {
    let service: AuthService;
    let httpMock: HttpTestingController;

    beforeEach(() => {
        TestBed.configureTestingModule({
            providers: [AuthService, provideHttpClient(), provideHttpClientTesting()]
        });
        service = TestBed.inject(AuthService);
        httpMock = TestBed.inject(HttpTestingController);
    });

    afterEach(() => {
        httpMock.verify();
    });

    it('should be unauthenticated by default', () => {
        expect(service.isAuthenticated()).toBe(false);
    });

    it('should restore an existing session', () => {
        service.checkSession().subscribe(authenticated => expect(authenticated).toBe(true));

        const req = httpMock.expectOne('/api/user');
        expect(req.request.method).toBe('GET');
        expect(req.request.withCredentials).toBe(true);
        expect(req.request.headers.has('Authorization')).toBe(false);
        req.flush({username: 'precog'});

        expect(service.isAuthenticated()).toBe(true);
    });

    it('should stay unauthenticated when there is no session', () => {
        service.checkSession().subscribe(authenticated => expect(authenticated).toBe(false));

        const req = httpMock.expectOne('/api/user');
        req.error(new ErrorEvent('Unauthorized'), {status: 401});

        expect(service.isAuthenticated()).toBe(false);
    });

    it('should authenticate via form login without storing credentials', () => {
        service.login('admin', 'secret').subscribe(success => expect(success).toBe(true));

        const req = httpMock.expectOne('/api/login');
        expect(req.request.method).toBe('POST');
        expect(req.request.body).toBe('username=admin&password=secret');
        expect(req.request.headers.get('Content-Type')).toBe('application/x-www-form-urlencoded');
        expect(req.request.withCredentials).toBe(true);
        expect(req.request.headers.has('Authorization')).toBe(false);
        req.flush({});

        expect(service.isAuthenticated()).toBe(true);
    });

    it('should fail on login error', () => {
        service.login('admin', 'wrong').subscribe(success => expect(success).toBe(false));

        const req = httpMock.expectOne('/api/login');
        req.error(new ErrorEvent('Unauthorized'), {status: 401});

        expect(service.isAuthenticated()).toBe(false);
    });

    it('should unauthenticate on logout', () => {
        service.login('admin', 'secret').subscribe();
        httpMock.expectOne('/api/login').flush({});

        service.logout();
        const req = httpMock.expectOne('/api/logout');
        expect(req.request.method).toBe('POST');
        expect(req.request.withCredentials).toBe(true);
        req.flush({});

        expect(service.isAuthenticated()).toBe(false);
    });
});
