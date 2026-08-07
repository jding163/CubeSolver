package rubik;

public class Corner {
    private int piece;
    private int orientation;
    private String name;

    public Corner(int piece, int orientation) {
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
                setName("ufr");
                break;
            case 1:
                setName("ufl");
                break;
            case 2:
                setName("ubl");
                break;
            case 3:
                setName("ubr");
                break;
            case 4:
                setName("dfr");
                break;
            case 5:
                setName("dfl");
                break;
            case 6:
                setName("dbl");
                break;
            case 7:
                setName("dbr");
                break;
        }
    }

    public void addOrientation(int i) {
        orientation += i;
        orientation %= 3;
    }

    public int getOrientation(){
        return orientation;
    }
    
    public void setOrientation(int i) {
        orientation = i;
    }
    
    public void copy(Corner toCopy) {
        setPiece(toCopy.getPiece());
        setOrientation(toCopy.getOrientation());
    }
    
    public boolean equals(Corner other) {
        return (piece==other.piece && orientation==other.orientation);
    }
}