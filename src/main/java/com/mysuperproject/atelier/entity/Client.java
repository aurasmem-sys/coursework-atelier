package com.mysuperproject.atelier.entity;

public class Client {
    private Integer id;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String email;
    private String notes;

    public Client() {}

    public Client(Integer id, String firstName, String lastName, String phoneNumber, String email, String notes) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.notes = notes;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public static ClientBuilder builder() { return new ClientBuilder(); }

    public static class ClientBuilder {
        private Client client = new Client();
        public ClientBuilder id(Integer id) { client.setId(id); return this; }
        public ClientBuilder firstName(String firstName) { client.setFirstName(firstName); return this; }
        public ClientBuilder lastName(String lastName) { client.setLastName(lastName); return this; }
        public ClientBuilder phoneNumber(String phoneNumber) { client.setPhoneNumber(phoneNumber); return this; }
        public ClientBuilder email(String email) { client.setEmail(email); return this; }
        public ClientBuilder notes(String notes) { client.setNotes(notes); return this; }
        public Client build() { return client; }
    }
}
