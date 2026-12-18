package com.vodafone.department.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * The "ems.*" settings, held in Consul. When a value changes there, Spring Cloud sets it again on
 * this bean without a restart. That needs setters: a record would keep its first values.
 */
@Component
@ConfigurationProperties("ems")
public class EmsProperties {

    private String companyName;
    private String supportEmail;

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getSupportEmail() { return supportEmail; }
    public void setSupportEmail(String supportEmail) { this.supportEmail = supportEmail; }
}
