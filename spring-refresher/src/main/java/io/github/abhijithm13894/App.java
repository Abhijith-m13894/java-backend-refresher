
package io.github.abhijithm13894;

import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class App {

    public static void main(String[] args) {

        ApplicationContext context =
                new ClassPathXmlApplicationContext("spring.xml");

        // ======================================
        // 1. GET BEAN USING ID
        // ======================================

        User user1 = (User) context.getBean("user");

        // Returns the bean registered with ID "user".
        // Type casting is required because this overload
        // returns Object.


        // ======================================
        // 2. GET BEAN USING CLASS TYPE
        // ======================================

        User user2 = context.getBean(User.class);

        // Returns a bean of type User.
        // No explicit type casting required.
        // Works when there is a unique matching bean.


        // ======================================
        // 3. GET BEAN USING ID AND CLASS TYPE
        // ======================================

        User user3 = context.getBean("user", User.class);

        // Identifies the bean by ID and specifies
        // the expected return type.
        // No explicit casting required.


        // ======================================
        // 4. GET IMPLEMENTATION USING INTERFACE TYPE
        // ======================================

        UserRole admin = context.getBean("admin", UserRole.class);

        // Retrieves the Admin bean using its ID.
        // The variable is declared using the interface type.


        // ======================================
        // 5. PRINT DETAILS
        // ======================================

        System.out.println(user1);

        System.out.println(admin.retriveUserID());
        System.out.println(admin.retriveComments());

    }
}
