package com.jty.bs.security.annotation;

import java.lang.annotation.*;

/**
 * Marker annotation indicating a controller method requires login.
 * Currently enforced globally by JwtInterceptor; this annotation
 * serves as documentation and can be used for finer-grained AOP checks.
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireLogin {
}
