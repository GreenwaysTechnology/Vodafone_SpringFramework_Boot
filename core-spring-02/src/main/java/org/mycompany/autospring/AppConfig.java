package org.mycompany.autospring;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

// No @Bean methods here: Spring scans the package below and registers
// every class annotated with @Component / @Service / @Repository / @Controller.
// XML equivalent:
//    <context:component-scan base-package="org.mycompany.autospring"/>
@Configuration
@ComponentScan("org.mycompany.autospring")
public class AppConfig {

}
