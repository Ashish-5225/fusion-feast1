package com.fusionfeast.model;

import java.sql.Timestamp;

public class ContactMessage {
    private int       messageId;
    private String    name;
    private String    email;
    private String    subject;
    private String    message;
    private boolean   read;
    private Timestamp sentAt;

    public ContactMessage() {}

    public ContactMessage(String name, String email, String subject, String message) {
        this.name    = name;
        this.email   = email;
        this.subject = subject;
        this.message = message;
    }

    public int getMessageId()             { return messageId; }
    public void setMessageId(int v)       { this.messageId = v; }

    public String getName()               { return name; }
    public void setName(String v)         { this.name = v; }

    public String getEmail()              { return email; }
    public void setEmail(String v)        { this.email = v; }

    public String getSubject()            { return subject; }
    public void setSubject(String v)      { this.subject = v; }

    public String getMessage()            { return message; }
    public void setMessage(String v)      { this.message = v; }

    public boolean isRead()               { return read; }
    public void setRead(boolean v)        { this.read = v; }

    public Timestamp getSentAt()          { return sentAt; }
    public void setSentAt(Timestamp v)    { this.sentAt = v; }
}
