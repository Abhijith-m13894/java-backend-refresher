package io.github.abhijithm13894;

public class User {

    private String name;
    private UserRole userRole;

    public User() {

    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void printUser(){
        System.out.println("I am the user");
    }

    public UserRole getUserRole() {
        return userRole;
    }

    public void setUserRole(UserRole userRole) {
        this.userRole = userRole;
    }

    @Override
    public String toString() {
        return "User{" +
                "name='" + name + '\'' +
                ", userRole=" + userRole.toString() +
                '}';
    }
}
