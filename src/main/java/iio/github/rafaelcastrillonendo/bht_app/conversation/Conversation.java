package iio.github.rafaelcastrillonendo.bht_app.conversation;

import java.time.Instant;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import iio.github.rafaelcastrillonendo.bht_app.message.Message;
import iio.github.rafaelcastrillonendo.bht_app.user.User;

@Entity
@Table(name = "conversations", uniqueConstraints = @UniqueConstraint(columnNames = {"user_low_id", "user_high_id"}))
public class Conversation {
    

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", length = 50)
    private String name;

    @Column(name = "is_group", nullable = false)
    private boolean isGroup;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id")
    private User admin;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "last_message_id")
    private Message lastMessage;

    @Column(name = "user_low_id")
    private Long userLowId;

    @Column(name = "user_high_id" )
    private Long userHighId;

    public Conversation() {
    }

    public Conversation(String name, boolean isGroup, User admin) {
        this.name = name;
        this.isGroup = isGroup;
        this.admin = admin;
    }

    /// This is for private chats
    public Conversation(String name, boolean isGroup, Long userLowId, Long userHighId) {
        this.name = name;
        this.isGroup = isGroup;
        this.userLowId = userLowId;
        this.userHighId = userHighId;
    }

    public Message getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(Message lastMessage) {
        this.lastMessage = lastMessage;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Long getUserLowId() {
        return userLowId;
    }

    public void setUserLowId(Long userLowId) {
        this.userLowId = userLowId;
    }

    public Long getUserHighId() {
        return userHighId;
    }

    public void setUserHighId(Long userHighId) {
        this.userHighId = userHighId;
    }

    public boolean isGroup() {
        return isGroup;
    }

    public User getAdmin() {
        return admin;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setGroup(boolean isGroup) {
        this.isGroup = isGroup;
    }

    public void setAdmin(User admin) {
        this.admin = admin;
    }

}
