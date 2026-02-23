package com.example.securemessaging.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "messages")
public class Message {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String senderUsername;
    
    @Column(nullable = false)
    private String receiverUsername;
    
    @Column(columnDefinition = "TEXT", nullable = false)
    private String ciphertext; // Contains the encrypted AES key + AES encrypted payload
    
    @Column(nullable = false)
    private Instant timestamp;
    
    private boolean delivered;

    public Message() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getSenderUsername() { return senderUsername; }
    public void setSenderUsername(String senderUsername) { this.senderUsername = senderUsername; }
    
    public String getReceiverUsername() { return receiverUsername; }
    public void setReceiverUsername(String receiverUsername) { this.receiverUsername = receiverUsername; }
    
    public String getCiphertext() { return ciphertext; }
    public void setCiphertext(String ciphertext) { this.ciphertext = ciphertext; }
    
    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
    
    public boolean isDelivered() { return delivered; }
    public void setDelivered(boolean delivered) { this.delivered = delivered; }
}
