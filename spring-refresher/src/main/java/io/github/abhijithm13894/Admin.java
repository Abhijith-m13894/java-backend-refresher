package io.github.abhijithm13894;

public class Admin implements UserRole {
    private int id;
    private String comments;

    public Admin(){
        this.id = 10;
        this.comments="I am an Admin user";
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    @Override
    public int retriveUserID() {
        return id;
    }

    @Override
    public String retriveComments() {
        return comments;
    }

    @Override
    public String toString() {
        return "Admin{" +
                "id=" + id +
                ", comments='" + comments + '\'' +
                '}';
    }
}
