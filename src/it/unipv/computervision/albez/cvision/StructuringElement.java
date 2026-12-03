package it.unipv.computervision.albez.cvision;

public class StructuringElement {
    private final boolean[][] mask;
    private final int anchorY;
    private final int anchorX;
    private int currentImageX;
    private int currentImageY;

    // Costruttore con anchor point al centro per default

    public StructuringElement(boolean[][] mask, int anchorX, int anchorY) {
        this.mask = mask;
        this.anchorY = anchorY;
        this.anchorX = anchorX;
    }

    public boolean isActive(int x, int y) { return mask[y][x]; }

    public static StructuringElement croce() {
        return new StructuringElement(new boolean[][] {
                { false, true,  false },
                { true,  true,  true  },
                { false, true,  false }
        },1,1);
    }

    public static StructuringElement verticalLine(int height) {
        boolean[][] m = new boolean[height][1];
        for (int r = 0; r < height; r++) m[r][0] = true;
        return new StructuringElement(m,0,0);
    }

    public int getRelativeX(int x) {
         this.currentImageX = x;
        return x - anchorX;
    }
    public int getRelativeY(int y) {
        this.currentImageY = y;
        return y - anchorY;
    }
    public boolean isActiveAtRelative(int X, int Y) {
        var x = X + anchorX;
        var y = Y + anchorY;
        var xLocal = x-currentImageX;
        var yLocal = y-currentImageY;
        return mask[yLocal][xLocal];
    }

    public int getWidth() {
        return mask[0].length;
    }

    public int getHeight() {
        return mask.length;
    }

}