package com.vodafone.department.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * The "ems.*" settings, held in Consul. When a value changes there, Spring Cloud sets it again on
 * this bean without a restart. That needs setters: a record would keep its first values.
 */
@Component
@ConfigurationProperties("ems")
public class EmsProperties {

    private String companyName;
    private String supportEmail;
    private Duration responseDelay = Duration.ZERO;

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getSupportEmail() { return supportEmail; }
    public void setSupportEmail(String supportEmail) { this.supportEmail = supportEmail; }
    public Duration getResponseDelay() { return responseDelay; }
    public void setResponseDelay(Duration responseDelay) { this.responseDelay = responseDelay; }
}
