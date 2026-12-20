package io.github.abhijithm13894;

public class Viewer implements UserRole {
    private int id;
    private String comments;

    public Viewer(){
        this.id = 20;
        this.comments = "I am a viewer";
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
}
