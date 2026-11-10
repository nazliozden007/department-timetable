public class Session {
    private char kind;
    private int hours;

    public Session(char kind, int hours) {
        this.kind = kind;
        this.hours = hours;
    }

    public char getKind() {
        return kind;
    }

    public int getHours() {
        return hours;
    }
}
