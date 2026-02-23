package com.example.securemessaging.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class User {
    
    @Id
    private String username;
    
    @Column(columnDefinition = "TEXT", nullable = false)
    private String publicKey;

    public User() {}
    
    public User(String username, String publicKey) {
        this.username = username;
        this.publicKey = publicKey;
    }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getPublicKey() { return publicKey; }
    public void setPublicKey(String publicKey) { this.publicKey = publicKey; }
}
