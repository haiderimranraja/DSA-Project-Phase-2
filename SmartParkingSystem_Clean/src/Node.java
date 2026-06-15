public class Node {

    public enum Type {
        ENTRANCE, INTERSECTION, SLOT
    }

    private String id;
    private Type type;
    private int x;
    private int y;

    public Node(String id, Type type, int x, int y) {
        this.id = id;
        this.type = type;
        this.x = x;
        this.y = y;
    }

    public String getId() {
        return id;
    }

    public Type getType() {
        return type;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    @Override
    public String toString() {
        return id;
    }
}
