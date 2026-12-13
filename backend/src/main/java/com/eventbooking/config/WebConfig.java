package com.eventbooking.config;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.web.config.PageableHandlerMethodArgumentResolverCustomizer;
@Configuration public class WebConfig {
 @org.springframework.context.annotation.Bean PageableHandlerMethodArgumentResolverCustomizer pageSizeLimit(){return resolver->resolver.setMaxPageSize(100);}
}
