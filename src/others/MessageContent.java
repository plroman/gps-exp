package others;

public class MessageContent {
    private String content;

    public MessageContent(String content) {
        this.content = content;
    }

    public MessageContent() {
        this("");
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

}
