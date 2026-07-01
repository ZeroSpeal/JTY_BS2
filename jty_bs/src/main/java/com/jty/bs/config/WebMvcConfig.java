package com.jty.bs.config;

import com.jty.bs.security.JwtInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import javax.annotation.Resource;
import java.io.IOException;

/**
 * Spring MVC 配置：
 * - 全局 CORS（允许前端跨域请求）
 * - JWT 拦截器注册（所有 /api/** 接口，排除公开端点）
 * - SPA 路由回退（Vue Router 的客户端路由支持）
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Resource
    private JwtInterceptor jwtInterceptor;

    /** CORS — 开发环境宽松配置，生产环境可收紧 allowedOrigins */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    /** JWT 拦截器 — 拦截所有 /api/**，排除注册、登录、分享等公开路径 */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/user/register",
                        "/api/user/login",
                        "/api/share/**"
                );
    }

    /**
     * 静态资源处理 — SPA 路由回退
     * 所有非 /api/** 的请求，如果找不到对应的静态文件，返回 index.html，
     * 让 Vue Router 处理客户端路由（如 /login、/chat、/admin/dashboard）
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected org.springframework.core.io.Resource getResource(
                            String resourcePath,
                            org.springframework.core.io.Resource location) throws IOException {
                        // API 路径不拦截，交给 Controller 处理
                        if (resourcePath.startsWith("api/")) {
                            return null;
                        }
                        org.springframework.core.io.Resource requestedResource =
                                location.createRelative(resourcePath);
                        if (requestedResource.exists() && requestedResource.isReadable()) {
                            return requestedResource;
                        }
                        // SPA 回退：非 API、非静态资源路径统一返回 index.html
                        org.springframework.core.io.Resource fallback =
                                new ClassPathResource("/static/index.html");
                        if (fallback.exists()) {
                            return fallback;
                        }
                        return null;
                    }
                });
    }
}
