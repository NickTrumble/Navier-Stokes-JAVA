public class Simulation {
    //MAC
    private float[][] xVelocity;
    private float[][] yVelocity;

    //cell centered
    private float[][] pressure;
    private float[][] density;
    private float[][] divergence;
    private float[][] curl;

    private int[][] walls;

    private int width;
    private int height;

    private final float g = 9.81f;

    public Simulation(){
        width = Config.WIDTH;
        height = Config.HEIGHT;

        initialise();
    }

    public void step(float dt){
        advectVelocity(dt);
        computeDivergence();
        solvePressure();
        solveIncompressibility();

        advectDensity(dt);
        computeCurl();
    }

    public void addDensity(int[] centre, int radius, float amount){
        int sx = Math.max(0, centre[0] - radius);
        int sy = Math.max(0, centre[1] - radius);
        int ex = Math.min(Config.WIDTH, centre[0] +  radius);
        int ey =  Math.min(Config.HEIGHT, centre[1] +  radius);
        for (int i = sx; i < ex; i++){
            for (int j = sy; j < ey; j++){
                if ((centre[0] - i) * (centre[0] - i) + (centre[1] - j) * (centre[1] - j)
                        < radius * radius){
                    density[i][j] = Math.min(1f, density[i][j] + amount);
                }
            }
        }
    }

    public void computeDivergence(){
        for (int i = 1; i < width - 1; i++){
            for (int j = 1; j < height - 1; j++){
                if (walls[i][j] == 1){
                    divergence[i][j] = 0;
                    pressure[i][j] = 0;
                    continue;
                }
                divergence[i][j] = xVelocity[i + 1][j] - xVelocity[i][j] +
                        yVelocity[i][j + 1] - yVelocity[i][j];

                pressure[i][j] = 0.0f;
            }
        }
    }

    public void solvePressure(){

        for (int iter = 0; iter < Config.MAX_ITERATIONS; iter++) {
            for (int i = 1; i < width - 1; i++) {
                for (int j = 1; j < height - 1; j++) {
                    if (walls[i][j] == 1)
                        continue;

                    float s = 4f - (
                            walls[i + 1][j] +
                            walls[i - 1][j] +
                            walls[i][j + 1] +
                            walls[i][j - 1]
                            );
                    if (s == 0)
                        continue;

                    pressure[i][j] = (
                            (1 - walls[i + 1][j]) * pressure[i + 1][j] +
                            (1 - walls[i - 1][j]) * pressure[i - 1][j] +
                            (1 - walls[i][j + 1]) * pressure[i][j + 1] +
                            (1 - walls[i][j - 1]) * pressure[i][j - 1] -
                            divergence[i][j]
                    ) / s;
                }
            }
        }
    }

    public void solveIncompressibility(){

        for (int i = 1; i < width; i++){
            for (int j = 1; j < height - 1; j++){
                if (walls[i][j] == 0f && walls[i - 1][j] == 0f)
                    xVelocity[i][j] -= pressure[i][j] - pressure[i - 1][j];
                else {
                    xVelocity[i][j] = 0f;
                }
            }
        }

        for (int i = 1; i < width - 1; i++){
            for (int j = 1; j < height; j++){
                if (walls[i][j] == 0f && walls[i][j - 1] == 0f)
                    yVelocity[i][j] -= pressure[i][j] - pressure[i][j - 1];
                else {
                    yVelocity[i][j] = 0f;
                }
            }
        }

    }

    public void advectVelocity(float dt){
        float[][] newX = new float[width + 1][height];
        float[][] newY = new float[width][height + 1];

        //X U
        for (int i = 1; i < width; i++){
            for (int j = 1; j < height - 1; j ++){
                float x = i;
                float y = j + 0.5f;

                float u = interpolateU(x, y);
                float v = interpolateV(x, y);

                float prevX = x - u * dt;
                float prevY = y - v * dt;

                prevX = Math.max(1f, Math.min(width - 1f, prevX));
                prevY = Math.max(1.5f, Math.min(height - 1.5f, prevY));

                newX[i][j] = interpolateU(prevX, prevY);
            }
        }

        //Y V
        for (int i = 1; i < width - 1; i++){
            for (int j = 1; j < height; j ++){
                float x = i + 0.5f;
                float y = j;

                float u = interpolateU(x, y);
                float v = interpolateV(x, y);
                float prevX = x - u * dt;
                float prevY = y - v * dt;

                prevX = Math.max(1.5f, Math.min(width - 1.5f, prevX));
                prevY = Math.max(1f, Math.min(height - 1f, prevY));

                newY[i][j] = interpolateV(prevX, prevY);
            }
        }


        xVelocity = newX;
        yVelocity = newY;
    }

    public void advectDensity(float dt){
        float[][] newDensity = new float[width][height];

        for (int i = 1; i < width - 1; i++){
            for (int j = 1; j < height - 1; j ++){
                float x = i + 0.5f;
                float y = j + 0.5f;

                float u = interpolateU(x, y);
                float v = interpolateV(x, y);
                float prevX = x - u * dt;
                float prevY = y - v * dt;

                prevX = Math.max(1.5f, Math.min(width - 1.5f, prevX));
                prevY = Math.max(1f, Math.min(height - 1f, prevY));

                newDensity[i][j] = interpolateDensity(prevX, prevY);
            }
        }
        density = newDensity;
    }

    public void computeCurl(){
        for (int i = 1; i < width - 4; i ++){
            for (int j = 1; j < height - 4; j++){
                float dvdx = 0.5f * (sampleV(i + 1, j) - sampleV(i - 1, j));
                float dudy = 0.5f * (sampleU(i, j + 1) - sampleU(i, j - 1));

                curl[i][j] = dvdx - dudy;
            }
        }
    }

    public void applyVorticeConfinement(float dt){

    }

    public float interpolateU(float prevX, float prevY){
        prevY = Math.max(0, Math.min(height - 1f, prevY - 0.5f));
        prevX = Math.max(0, Math.min(width - 1f, prevX));

        int xi = (int)(prevX);
        int yi = (int)(prevY);

        float xf = prevX - xi;
        float yf = prevY - yi;

        return lerp(
                xVelocity[xi][yi],
                xVelocity[xi + 1][yi],
                xVelocity[xi][yi + 1],
                xVelocity[xi + 1][yi + 1],
                xf,
                yf
            );
    }

    public float interpolateV(float prevX, float prevY){
        prevX = Math.max(0, Math.min(width - 1f, prevX - 0.5f));
        prevY = Math.max(0, Math.min(height - 1f, prevY));
        int xi = (int)(prevX);
        int yi = (int)(prevY);

        float xf = prevX - xi;
        float yf = prevY - yi;

        return lerp(
                yVelocity[xi][yi],
                yVelocity[xi + 1][yi],
                yVelocity[xi][yi + 1],
                yVelocity[xi + 1][yi + 1],
                xf,
                yf
            );
    }

    private float interpolateDensity(float prevX, float prevY){
        prevY = Math.max(0, Math.min(height - 1f, prevY - 0.5f));
        prevX = Math.max(0, Math.min(width - 1f, prevX));

        int xi = (int)(prevX);
        int yi = (int)(prevY);

        float xf = prevX - xi;
        float yf = prevY - yi;

        return lerp(
                density[xi][yi],
                density[xi + 1][yi],
                density[xi][yi + 1],
                density[xi + 1][yi + 1],
                xf,
                yf
        );
    }

    private float lerp(float a00, float a01, float a10, float a11, float xf, float yf){
        float a0 = a00 * (1 - xf) + a01 * xf;
        float a1 = a10 * (1 - xf) + a11 * xf;
        return a0 * (1 - yf) + a1 * yf;
    }

    public float[] getMinMaxMagnitude(){
        float max = 0;
        float min = 1e10F;
        for (int i = 0; i < width; i++){
            for(int j = 0; j < height; j++){
                float mag = xVelocity[i][j] * xVelocity[i][j] + yVelocity[i][j] * yVelocity[i][j];
                if (max < mag)
                    max = mag;
                if (min > mag)
                    min = mag;
            }
        }
        return new float[] {min, max};
    }

    //for: U, V, DIV, P
    public float getMaxFromArray(float[][] arr){
        float max = 0f;
        int w = arr.length; int h = arr[0].length;
        for (int i = 0; i < w; i++){
            for (int j = 0; j < h; j++){
                max = Math.max(max, arr[i][j]);
            }
        }
        return (float) (max);
    }
    public float getMinFromArray(float[][] arr){
        float min = 1e10F;
        int w = arr.length; int h = arr[0].length;
        for (int i = 0; i < w; i++){
            for (int j = 0; j < h; j++){
                min = Math.min(min, arr[i][j]);
            }
        }
        return (float) (min);
    }

    public float sampleU(int i, int j){
        return 0.5f * (xVelocity[i][j] + xVelocity[i + 1][j]);
    }

    public float sampleV(int i, int j){
        return 0.5f * (yVelocity[i][j] + yVelocity[i][j + 1]);
    }

    public static float normalise(float a, float min, float max){
        if (min - max == 0)
            return 1f;
        return (a - min) / (max - min);
    }

    private void initialise(){
        xVelocity = new float[width + 1][height];
        yVelocity = new float[width][height + 1];
        pressure = new float[width][height];
        density = new float[width][height];

        divergence = new float[width][height];
        walls = Boundaries.createWalls(width, height);
        curl = new float[width][height];
    }

    //getters / setters
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public void updateWidth(int newWidth) { width = newWidth; }
    public void updateHeight(int newHeight) { height = newHeight; }
    public void reinitialiseWalls() { walls = new int[width][height]; }

    public float[][] getXVelocity() {return xVelocity; }
    public float[][] getYVelocity() {return yVelocity; }
    public float[][] getPressure() {return pressure; }
    public float[][] getDensity() {return density; }

    public float[][] getDivergence() { return divergence; }
    public int[][] getWalls() { return walls; }
    public float[][] getCurl() { return curl; }

    public boolean isWall(int x, int y) { return walls[x][y] == 1f; }
}
