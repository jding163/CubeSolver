
public class Edge {
    private int piece;
    private int orientation;
    private String name;
    
    
    public Edge(int piece, int orientation) {
        setPiece(piece);
        this.orientation = orientation;
        
    }

    public String getName() {
        return name;
    }
    
    public int getPiece() {
        return piece;
    }

    public void setName(String name) {
        this.name = name;
    }
    
    public void setPiece(int piece) {
        this.piece = piece;
        switch (piece) {
            case 0:
                setName("ur");
                break;
            case 1:
                setName("uf");
                break;
            case 2:
                setName("ul");
                break;
            case 3:
                setName("ub");
                break;
            case 4:
                setName("dr");
                break;
            case 5:
                setName("df");
                break;
            case 6:
                setName("dl");
                break;
            case 7:
                setName("db");
                break;
            case 8:
                setName("fr");
                break;
            case 9:
                setName("fl");
                break;
            case 10:
                setName("bl");
                break;
            case 11:
                setName("br");
                break;
        }
        
    }

    public void addOrientation(int i) {
        orientation += i;
        orientation %= 2;
    }

    public int getOrientation(){
        return orientation;
    }
    
    public void setOrientation(int i) {
        orientation = i;
    }
    
    public void copy(Edge toCopy) {
        setPiece(toCopy.getPiece());
        setOrientation(toCopy.getOrientation());
    }
    
    public boolean equals(Edge other) {
        return (piece==other.piece && orientation==other.orientation);
    }
}
