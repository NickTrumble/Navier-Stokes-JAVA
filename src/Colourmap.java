import javafx.scene.paint.Color;

public class Colourmap {
    Color[] colours;

    public Colourmap(Color[] colours){
        this.colours = colours;
    }

    public int sampleColour(float n){
        n = clamp(n, 0f, 1f);//1
        n *= (colours.length - 1);// * 4-1 = 3

        int i0 = (int)Math.floor(n);
        int i1 = Math.min(i0 + 1, colours.length - 1);

        float f = n - i0;
        Color c0 = colours[i0];
        Color c1 = colours[i1];

        int r = (int)(255 * lerp(
                (float)c0.getRed(),
                (float)c1.getRed(),
                f
        ));
        int g = (int)(255 * lerp(
                (float)c0.getGreen(),
                (float)c1.getGreen(),
                f
        ));
        int b = (int)(255 * lerp(
                (float)c0.getBlue(),
                (float)c1.getBlue(),
                f
        ));

        return  (255 << 24) | //A
                (r << 16) | //R
                (g << 8) | //G
                b; //B
    }

    public float lerp(float a, float b, float t){
        return a * (1 - t) + b * t;
    }

    public float clamp(float a, float min, float max){
        return Math.max(min, Math.min(max, a));
    }
}
