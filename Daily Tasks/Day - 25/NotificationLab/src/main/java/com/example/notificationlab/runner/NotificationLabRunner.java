
package com.example.notificationlab.runner;

import com.example.notificationlab.scope.PrototypeBean;
import com.example.notificationlab.scope.SingletonBean;
import com.example.notificationlab.service.NotificationService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class NotificationLabRunner implements CommandLineRunner {

    private final NotificationService notificationService;
    private final SingletonBean singletonBean;
    private final ObjectProvider<PrototypeBean> prototypeProvider;

    // Constructor injection
    public NotificationLabRunner(
            NotificationService notificationService,
            SingletonBean singletonBean,
            ObjectProvider<PrototypeBean> prototypeProvider) {

        this.notificationService = notificationService;
        this.singletonBean = singletonBean;
        this.prototypeProvider = prototypeProvider;
    }

    @Override
    public void run(String... args) {

        // =====================================
        // 1. NOTIFICATION DEMONSTRATION
        // =====================================

        System.out.println("\n========== NOTIFICATION LAB ==========");

        notificationService.sendNotifications();


        // =====================================
        // 2. SINGLETON SCOPE
        // =====================================

        System.out.println("\n========== SINGLETON SCOPE ==========");

        SingletonBean singleton1 = singletonBean;
        SingletonBean singleton2 = singletonBean;

        System.out.println(
                "Singleton Object 1: "
                        + System.identityHashCode(singleton1)
        );

        System.out.println(
                "Singleton Object 2: "
                        + System.identityHashCode(singleton2)
        );

        System.out.println(
                "Same Singleton Object: "
                        + (singleton1 == singleton2)
        );


        // =====================================
        // 3. PROTOTYPE SCOPE
        // =====================================

        System.out.println("\n========== PROTOTYPE SCOPE ==========");

        PrototypeBean prototype1 = prototypeProvider.getObject();
        PrototypeBean prototype2 = prototypeProvider.getObject();

        System.out.println(
                "Prototype Object 1: "
                        + System.identityHashCode(prototype1)
        );

        System.out.println(
                "Prototype Object 2: "
                        + System.identityHashCode(prototype2)
        );

        System.out.println(
                "Same Prototype Object: "
                        + (prototype1 == prototype2)
        );

        System.out.println("\n========== LAB COMPLETED ==========");
    }
}
