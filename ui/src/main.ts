import {bootstrapApplication} from '@angular/platform-browser';
import {
    provideHttpClient,
    withFetch,
    withInterceptors,
    withXsrfConfiguration
} from '@angular/common/http';
import {inject, provideAppInitializer} from '@angular/core';
import {provideRouter} from '@angular/router';
import {firstValueFrom} from 'rxjs';
import {AppComponent} from './app/app.component';
import {routes} from './app/app.routes';
import {authInterceptor} from './app/auth.interceptor';
import {AuthService} from './app/auth.service';
import {provideApi} from './app/api';

bootstrapApplication(AppComponent, {
    providers: [
        provideHttpClient(
            withInterceptors([authInterceptor]),
            withXsrfConfiguration({cookieName: 'XSRF-TOKEN', headerName: 'X-XSRF-TOKEN'})
        ),
        provideRouter(routes),
        provideApi('/api'),
        // Checks the session and also makes Spring Security issue the XSRF cookie before the first login attempt.
        provideAppInitializer(() => firstValueFrom(inject(AuthService).checkSession()))
    ]
}).catch(err => console.error(err));
