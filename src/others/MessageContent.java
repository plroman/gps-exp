package others;

public class MessageContent {
    private Object content;

    public MessageContent(Object content) {
        this.content = content;
    }

    public MessageContent() {
        this("");
    }

    public Object getContent() {
        return content;
    }

    public void setContent(Object content) {
        this.content = content;
    }

}
