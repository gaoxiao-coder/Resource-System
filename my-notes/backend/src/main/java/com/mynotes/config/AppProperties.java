package com.mynotes.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 应用自定义配置。
 */
@Data
@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private Storage storage = new Storage();
    private Security security = new Security();
    private Crawl crawl = new Crawl();

    @Data
    public static class Storage {
        private String root;
        private String type = "local";
    }

    @Data
    public static class Security {
        private String jwtSecret;
        private int jwtExpireHours = 168;
    }

    @Data
    public static class Crawl {
        private int connectTimeoutMs = 10000;
        private int readTimeoutMs = 20000;
        private String userAgent;
    }
}
