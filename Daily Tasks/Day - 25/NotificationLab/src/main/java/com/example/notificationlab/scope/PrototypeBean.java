
package com.example.notificationlab.scope;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class PrototypeBean {

    public PrototypeBean() {
        System.out.println("PrototypeBean constructor called");
    }

    @PostConstruct
    public void init() {
        System.out.println("PrototypeBean initialized");
    }

    @PreDestroy
    public void destroy() {
        System.out.println("PrototypeBean destroyed");
    }
}
