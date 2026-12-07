package iio.github.rafaelcastrillonendo.bht_app.message;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;

import iio.github.rafaelcastrillonendo.bht_app.conversation.Conversation;
import iio.github.rafaelcastrillonendo.bht_app.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "messages")
public class Message implements Comparable<Message> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conversation_id", nullable = false)
    private Conversation conversation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "content", columnDefinition = "TEXT", nullable = false)
    private String content;

    @CreationTimestamp
    @Column(name = "sent_at", nullable = false, updatable = false)
    private Instant sentAt;

    public Message() {
    }

    public Message(Conversation conversation, User user, String content) {
        this.conversation = conversation;
        this.user = user;
        this.content = content;
    }

    public Conversation getConversation() {
        return conversation;
    }

    public void setConversation(Conversation conversation) {
        this.conversation = conversation;
    }

    public Long getId(){
        return id;
    }

    public Instant getSentAt(){
        return sentAt;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    @Override
    public int compareTo(Message m) {
        if(this.sentAt.isBefore(m.getSentAt())){
            return -1;
        }else if(this.sentAt.isAfter(m.getSentAt())){
            return 1;
        }else{
            return this.id.compareTo(m.getId());
        }
    }
}
