import { HttpInterceptorFn } from '@angular/common/http';

export const authInterceptor: HttpInterceptorFn = (req, next) => {

    if (req.url.startsWith('')) {
        const clonedRequest = req.clone({
            withCredentials: true
        });

        return next(clonedRequest);
    }

    return next(req);
};