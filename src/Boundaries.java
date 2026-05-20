import java.util.Random;
import java.util.stream.IntStream;

public class Boundaries {

    public static int[] createWalls(int w, int h){
        int[] walls = new int[w * h];
        for (int i = 0; i < w; i++){
            walls[i] = 1;
            walls[(h - 1) * w + i] = 1;
        }
        for (int j = 0; j < h; j++){
            walls[j * w] = 1;//inlet wall
            walls[j * w + w - 1] = 0; //outlet wall
        }
        return walls;
    }


    public static void createInitialLaminar(float[] u, float[] v, int[] walls){
        for (int i = 1; i < Config.WIDTH - 1; i++){
            for (int j = 1; j< Config.HEIGHT - 1; j++){
                if (walls[j * Config.WIDTH + i] == 1)
                    continue;
                u[j * Config.WIDTH + i] = 1;
                v[j * Config.WIDTH + i] = 0;
            }
        }
    }

    public static void createWallFlow(float[] u, float[] v, int[] walls){
        for (int i = 0; i < Config.HEIGHT; i++){
            if (walls[i * Config.WIDTH + 1] == 1)
                continue;
            u[i * Config.WIDTH + 1] = 50;
            v[i * Config.WIDTH + 1] = 0.01f * (float)Math.sin(i * 0.2 + 0.0003);
        }
    }

    public static boolean isInlet(int i){
        return i == 1;
    }

    public static void removeCircle(int[] centre, int radius, int[] walls){
        int sx = Math.max(0, centre[0] - radius);
        int sy = Math.max(0, centre[1] - radius);
        int ex = Math.min(Config.WIDTH, centre[0] +  radius);
        int ey =  Math.min(Config.HEIGHT, centre[1] +  radius);
        for (int i = sx; i < ex; i++){
            for (int j = sy; j < ey; j++){
                if ((centre[0] - i) * (centre[0] - i) + (centre[1] - j) * (centre[1] - j)
                        < radius * radius && (i > 0 && i < Config.WIDTH - 1) && j > 0){
                    walls[j * Config.WIDTH + i] = 0;
                }
            }
        }
    }

    public static void applyBoundaryConditions(float[] u, float[] v, int[] walls){
        //u = (width + 1, height)
        //v = (width, height + 1)
        int width = Config.WIDTH;
        int height = Config.HEIGHT;

        int uWidth = width;

        //U
        //inlet walls(left)
        for (int i = 0; i < height; i++){
            u[i * uWidth] = 0f;
        }

        //outlet walls(right)
        for (int i = 0; i < height; i++){
            u[i * uWidth + width] = u[i * uWidth + width - 1];
        }

        //other walls (top and bottom)
        for (int i = 0; i < width; i++){
            u[i] = 0f; // top
            u[(height - 1) * uWidth + i] = 0f; //bottom
        }

        //V
        //left/right
        for (int j = 0; j < height + 1; j++){
            v[j * width] = 0f;
            v[j * width + width - 1] = 0f;
        }

        //top/bottom
        for (int j = 0; j < width; j++){
            v[j] = 0f;
            v[height * (width) + j] = 0f;
        }

        IntStream.range(0, width).parallel().forEach(i -> {
            for (int j = 0; j < height; j++){
                if (walls[j * width + i] == 1){
                    u[j * width + i] = 0f;

                    v[j * width + i] = 0f;
                }
            }
        });


    }
}
