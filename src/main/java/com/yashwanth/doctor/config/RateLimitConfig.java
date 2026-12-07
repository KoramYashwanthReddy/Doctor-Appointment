package com.yashwanth.doctor.config;

import com.yashwanth.doctor.ratelimit.ApiRateLimitFilter;
import com.yashwanth.doctor.ratelimit.RateLimitProperties;
import com.yashwanth.doctor.ratelimit.RateLimitService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RateLimitConfig {

    @Bean
    public ApiRateLimitFilter apiRateLimitFilter(RateLimitService rateLimitService,
                                                 RateLimitProperties properties,
                                                 ObjectMapper objectMapper) {
        return new ApiRateLimitFilter(rateLimitService, properties, objectMapper);
    }

    @Bean
    public FilterRegistrationBean<ApiRateLimitFilter> apiRateLimitFilterRegistration(ApiRateLimitFilter filter) {
        FilterRegistrationBean<ApiRateLimitFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }
}
