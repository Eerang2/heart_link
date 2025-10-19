package heart_link.infrastructure.config;

import heart_link.presentation.interceptor.TokenRedirectInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final TokenRedirectInterceptor tokenRedirectInterceptor;
    private InterceptorRegistry registry;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(tokenRedirectInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/api/**",           // ✅ API는 제외
                        "/static/**",
                        "/assets/**",
                        "/favicon.ico"
                );
    }
    @Autowired
    public WebConfig(TokenRedirectInterceptor tokenRedirectInterceptor) {
        this.tokenRedirectInterceptor = tokenRedirectInterceptor;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/image/member/profile/**")
                .addResourceLocations("file:" + System.getProperty("user.dir") + "/uploads/profile/");

        // 커뮤니티 이미지 경로
        registry.addResourceHandler("/uploads/community/**")
                .addResourceLocations("file:" + System.getProperty("user.dir") + "/uploads/community/");
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("http://localhost:8080")
                .allowedMethods("GET", "POST", "PUT", "DELETE")
                .allowedHeaders("*");
    }


    // 여기 추가: 정적 리소스 매핑
//    @Override
//    public void addResourceHandlers(ResourceHandlerRegistry registry) {
//        // 브라우저 요청 URL: http://localhost:8080/image/member/profile/파일명
//        // 실제 저장된 물리적 경로: C:/upload/profile/
//        registry.addResourceHandler("/image/member/profile/**")
//                .addResourceLocations("file:///C:/upload/profile/");
//    }
}
