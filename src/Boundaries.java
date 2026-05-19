import java.util.Random;

public class Boundaries {

    public static int[][] createWalls(int w, int h){
        int[][] walls = new int[w][h];
        for (int i = 0; i < w; i++){
            walls[i][0] = 1;
            walls[i][h - 1] = 1;
        }
        for (int j = 0; j < h; j++){
            walls[0][j] = 1;//inlet wall
            walls[w - 1][j] = 0; //outlet wall
        }
        return walls;
    }

    public static void resetBoundaries(float[][] u, float[][] v){
        int w0 = u.length; int h0 = u[0].length;
        int w1 = v.length; int h1 = v[0].length;

        for (int i = 0; i < w1; i++){
            v[i][0] = 0;
            v[i][h1 - 1] = 0;
        }
        for (int i = 0; i < w0; i++){
            u[i][0] = 0;
            u[i][h0 - 1] = 0;
        }
        for (int j = 0; j < h0; j++){
            u[0][j] = 0;
            u[w0 - 1][j] = u[w0 -2][j];//outlet wall
        }
        for (int j = 0; j < h1; j++){
            v[0][j] = 0;
            v[w1 - 1][j] = v[w1 - 2][j];//outlet wall
        }
    }

    public static void createInitialLaminar(float[][] u, float[][] v, int[][] walls){
        for (int i = 1; i < Config.WIDTH - 1; i++){
            for (int j = 1; j< Config.HEIGHT - 1; j++){
                if (walls[i][j] == 1)
                    continue;
                u[i][j] = 1;
                v[i][j] = 0;
            }
        }
    }

    public static void createWallFlow(float[][] u, float[][] v, int[][] walls){
        for (int i = 1; i < Config.HEIGHT - 1; i++){
            if (walls[1][i] == 1)
                continue;
            u[1][i] = 15;
            v[1][i] = 0.01f * (float)Math.sin(i * 0.2 + 0.0003);
        }
    }

    public static void randomiseVelocities(float[][] u, float[][] v, int[][] walls){
        Random rnd = new Random();
        for (int i = 1; i < Config.WIDTH; i++){
            for (int j = 1; j < Config.HEIGHT; j++){
                if (walls[i][j] == 1)
                    continue;
                u[i][j] = rnd.nextFloat();
                v[i][j] = rnd.nextFloat();
            }
        }
    }

    public static void removeCircle(int[] centre, int radius, int[][] walls){
        int sx = Math.max(0, centre[0] - radius);
        int sy = Math.max(0, centre[1] - radius);
        int ex = Math.min(Config.WIDTH, centre[0] +  radius);
        int ey =  Math.min(Config.HEIGHT, centre[1] +  radius);
        for (int i = sx; i < ex; i++){
            for (int j = sy; j < ey; j++){
                if ((centre[0] - i) * (centre[0] - i) + (centre[1] - j) * (centre[1] - j)
                        < radius * radius){
                    walls[i][j] = 0;
                }
            }
        }
    }
}
