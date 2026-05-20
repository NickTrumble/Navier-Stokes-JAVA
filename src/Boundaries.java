import java.util.Random;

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

    public static void resetBoundaries(float[] u, float[] v){
        int w0 = Config.WIDTH + 1; int h0 = Config.HEIGHT;
        int w1 = Config.WIDTH; int h1 = Config.HEIGHT + 1;

        for (int i = 0; i < w1; i++){
            v[i] = 0;
            v[(h1 - 1) * Config.WIDTH + i] = 0;
        }
        for (int i = 0; i < w0; i++){
            u[i] = 0;
            u[(h0 - 1) * Config.WIDTH + i] = 0;
        }
        for (int j = 0; j < h0; j++){
            u[j * Config.WIDTH] = 0;
            u[j * Config.WIDTH + w0 - 1] = u[j * Config.WIDTH + w0 - 2];//outlet wall
        }
        for (int j = 0; j < h1; j++){
            v[j * Config.WIDTH] = 0;
            v[j * Config.WIDTH + w1 - 1] = v[j * Config.WIDTH + w1 - 2];//outlet wall
        }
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
        for (int i = 1; i < Config.HEIGHT - 1; i++){
            if (walls[i * Config.WIDTH + 1] == 1)
                continue;
            u[i * Config.WIDTH + 1] = 15;
            v[i * Config.WIDTH + 1] = 0.01f * (float)Math.sin(i * 0.2 + 0.0003);
        }
    }

    public static void randomiseVelocities(float[] u, float[] v, int[] walls){
        Random rnd = new Random();
        for (int i = 1; i < Config.WIDTH; i++){
            for (int j = 1; j < Config.HEIGHT; j++){
                if (walls[j * Config.WIDTH + 1] == 1)
                    continue;
                u[j * Config.WIDTH + i] = rnd.nextFloat();
                v[j * Config.WIDTH + i] = rnd.nextFloat();
            }
        }
    }

    public static void removeCircle(int[] centre, int radius, int[] walls){
        int sx = Math.max(0, centre[0] - radius);
        int sy = Math.max(0, centre[1] - radius);
        int ex = Math.min(Config.WIDTH, centre[0] +  radius);
        int ey =  Math.min(Config.HEIGHT, centre[1] +  radius);
        for (int i = sx; i < ex; i++){
            for (int j = sy; j < ey; j++){
                if ((centre[0] - i) * (centre[0] - i) + (centre[1] - j) * (centre[1] - j)
                        < radius * radius){
                    walls[j * Config.WIDTH + i] = 0;
                }
            }
        }
    }
}
