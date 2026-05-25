package com.mysuperproject.atelier.entity;

public class User {
    private Integer id;
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String role; // ADMIN, RECEPTIONIST, MASTER
    private boolean isEmailVerified;

    public User() {}

    public User(Integer id, String firstName, String lastName, String email, String password, String role, boolean isEmailVerified) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.role = role;
        this.isEmailVerified = isEmailVerified;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public boolean isEmailVerified() { return isEmailVerified; }
    public void setEmailVerified(boolean emailVerified) { isEmailVerified = emailVerified; }

    public static UserBuilder builder() { return new UserBuilder(); }

    public static class UserBuilder {
        private User user = new User();
        public UserBuilder id(Integer id) { user.setId(id); return this; }
        public UserBuilder firstName(String firstName) { user.setFirstName(firstName); return this; }
        public UserBuilder lastName(String lastName) { user.setLastName(lastName); return this; }
        public UserBuilder email(String email) { user.setEmail(email); return this; }
        public UserBuilder password(String password) { user.setPassword(password); return this; }
        public UserBuilder role(String role) { user.setRole(role); return this; }
        public UserBuilder isEmailVerified(boolean isEmailVerified) { user.setEmailVerified(isEmailVerified); return this; }
        public User build() { return user; }
    }
}
