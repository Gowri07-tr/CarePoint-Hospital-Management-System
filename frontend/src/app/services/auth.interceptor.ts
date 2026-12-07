import { HttpInterceptorFn } from '@angular/common/http';

export const authInterceptor: HttpInterceptorFn = (req, next) => {

    if (req.url.startsWith('https://carepoint-hospital-management-system-2u34.onrender.com')) {
        const clonedRequest = req.clone({
            withCredentials: true
        });

        return next(clonedRequest);
    }

    return next(req);
};