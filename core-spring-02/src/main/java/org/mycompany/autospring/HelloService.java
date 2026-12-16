package org.mycompany.autospring;

import org.springframework.stereotype.Service;

// Found by @ComponentScan; bean name defaults to "helloService".
@Service
public class HelloService {

    public String sayHello() {
        return "Hello from component scan";
    }
}
