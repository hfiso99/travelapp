package com.hafsa.applicationdevoyage.models;

public class ChatMessage {

    public enum Role { USER, ASSISTANT, SYSTEM }

    private String  content;
    private Role    role;
    private boolean isLoading;

    public ChatMessage(String content, Role role) {
        this.content   = content;
        this.role      = role;
        this.isLoading = false;
    }

    public static ChatMessage loadingPlaceholder() {
        ChatMessage msg = new ChatMessage("", Role.ASSISTANT);
        msg.isLoading = true;
        return msg;
    }

    public String  getContent()  { return content; }
    public Role    getRole()     { return role; }
    public boolean isLoading()   { return isLoading; }

    public void setContent(String content)  { this.content = content; }
    public void setLoading(boolean loading) { this.isLoading = loading; }

    public String getRoleString() {
        switch (role) {
            case USER:      return "user";
            case ASSISTANT: return "assistant";
            default:        return "system";
        }
    }
}