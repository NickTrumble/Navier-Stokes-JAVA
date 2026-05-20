import java.util.stream.IntStream;

public class Simulation {
    //MAC
    private float[] xVelocity;
    private float[] yVelocity;

    //cell centered
    private float[] pressure;
    private float[] pressureTemp;
    private float[] density;
    private float[] divergence;
    private float[] curl;

    private int[] walls;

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
                    density[j * width + i] = Math.min(1f, density[j * width + i] + amount);
                }
            }
        }
    }

    public void computeDivergence(){
        IntStream.range(1, width - 1).parallel().forEach(i -> {
            for (int j = 1; j < height - 1; j++){
                if (walls[j * width + i] == 1){
                    divergence[j * width + i] = 0;
                    pressure[j * width + i] = 0;
                    continue;
                }
                divergence[j * width + i] = xVelocity[j * width + i + 1] - xVelocity[j * width + i] +
                        yVelocity[(j + 1) * width + i] - yVelocity[j * width + i];

                pressure[j * width + i] = 0.0f;
            }
        });
//        for (int i = 1; i < width - 1; i++){
//            for (int j = 1; j < height - 1; j++){
//                if (walls[j * width + i] == 1){
//                    divergence[j * width + i] = 0;
//                    pressure[j * width + i] = 0;
//                    continue;
//                }
//                divergence[j * width + i] = xVelocity[j * width + i + 1] - xVelocity[j * width + i] +
//                        yVelocity[(j + 1) * width + i] - yVelocity[j * width + i];
//
//                pressure[j * width + i] = 0.0f;
//            }
//        }
    }

    public void solvePressure(){

        for (int iter = 0; iter < Config.MAX_ITERATIONS; iter++) {

            IntStream.range(1, width - 1).parallel().forEach(i ->{
                for (int j = 1; j < height - 1; j++) {
                    if (walls[j * width + i] == 1)
                        continue;

                    float s = 4f - (
                            walls[j * width + i + 1] +
                                    walls[j * width + i - 1] +
                                    walls[(j + 1) * width + i] +
                                    walls[(j - 1) * width + i]
                    );
                    if (s == 0)
                        continue;

                    pressureTemp[j * width + i] = (
                            (1 - walls[j * width + i + 1]) * pressure[j * width + i + 1] +
                                    (1 - walls[j * width + i - 1]) * pressure[j * width + i - 1] +
                                    (1 - walls[(j + 1) * width + i]) * pressure[(j + 1)* width + i] +
                                    (1 - walls[(j - 1) * width + i]) * pressure[(j - 1) * width + i] -
                                    divergence[j * width + i]
                    ) / s;
                }
            });

            float[] temp = pressure;
            pressure = pressureTemp;
            pressureTemp = temp;

        }
    }

    public void solveIncompressibility(){

        IntStream.range(1, width).parallel().forEach(i -> {
            for (int j = 1; j < height - 1; j++){
                if (walls[j * width + i] == 0f && walls[j * width + i - 1] == 0f)
                    xVelocity[j * width + i] -= pressure[j * width + i] - pressure[j * width + i - 1];
                else {
                    xVelocity[j * width + i] = 0f;
                }
            }
        });
//        for (int i = 1; i < width; i++){
//            for (int j = 1; j < height - 1; j++){
//                if (walls[j * width + i] == 0f && walls[j * width + i - 1] == 0f)
//                    xVelocity[j * width + i] -= pressure[j * width + i] - pressure[j * width + i - 1];
//                else {
//                    xVelocity[j * width + i] = 0f;
//                }
//            }
//        }

        IntStream.range(1, width).parallel().forEach(i -> {
            for (int j = 1; j < height; j++){
                if (walls[j * width + i] == 0f && walls[(j - 1) * width + i] == 0f)
                    yVelocity[j * width + i] -= pressure[j * width + i] - pressure[(j - 1) * width + i];
                else {
                    yVelocity[j * width + i] = 0f;
                }
            }
        });
//        for (int i = 1; i < width - 1; i++){
//            for (int j = 1; j < height; j++){
//                if (walls[j * width + i] == 0f && walls[(j - 1) * width + i] == 0f)
//                    yVelocity[j * width + i] -= pressure[j * width + i] - pressure[(j - 1) * width + i];
//                else {
//                    yVelocity[j * width + i] = 0f;
//                }
//            }
//        }

    }

    public void advectVelocity(float dt){
        float[] newX = new float[height * width + width + 1];
        float[] newY = new float[(height + 1) * width + width];

        //X U
        IntStream.range(1, width).parallel().forEach(i -> {
            for (int j = 1; j < height - 1; j ++){
                float x = i;
                float y = j + 0.5f;

                float u = interpolateU(x, y);
                float v = interpolateV(x, y);

                float prevX = x - u * dt;
                float prevY = y - v * dt;

                prevX = Math.max(1f, Math.min(width - 1f, prevX));
                prevY = Math.max(1.5f, Math.min(height - 1.5f, prevY));

                newX[j * width + i] = interpolateU(prevX, prevY);
            }
        });
//        for (int i = 1; i < width; i++){
//            for (int j = 1; j < height - 1; j ++){
//                float x = i;
//                float y = j + 0.5f;
//
//                float u = interpolateU(x, y);
//                float v = interpolateV(x, y);
//
//                float prevX = x - u * dt;
//                float prevY = y - v * dt;
//
//                prevX = Math.max(1f, Math.min(width - 1f, prevX));
//                prevY = Math.max(1.5f, Math.min(height - 1.5f, prevY));
//
//                newX[j * width + i] = interpolateU(prevX, prevY);
//            }
//        }

        //Y V
        IntStream.range(1, width - 1).parallel().forEach(i -> {
            for (int j = 1; j < height; j ++){
                float x = i + 0.5f;
                float y = j;

                float u = interpolateU(x, y);
                float v = interpolateV(x, y);
                float prevX = x - u * dt;
                float prevY = y - v * dt;

                prevX = Math.max(1.5f, Math.min(width - 1.5f, prevX));
                prevY = Math.max(1f, Math.min(height - 1f, prevY));

                newY[j * width + i] = interpolateV(prevX, prevY);
            }
        });
//        for (int i = 1; i < width - 1; i++){
//            for (int j = 1; j < height; j ++){
//                float x = i + 0.5f;
//                float y = j;
//
//                float u = interpolateU(x, y);
//                float v = interpolateV(x, y);
//                float prevX = x - u * dt;
//                float prevY = y - v * dt;
//
//                prevX = Math.max(1.5f, Math.min(width - 1.5f, prevX));
//                prevY = Math.max(1f, Math.min(height - 1f, prevY));
//
//                newY[j * width + i] = interpolateV(prevX, prevY);
//            }
//        }


        xVelocity = newX;
        yVelocity = newY;
    }

    public void advectDensity(float dt){
        float[] newDensity = new float[width * height];

        IntStream.range(1, width - 1).parallel().forEach(i -> {
            for (int j = 1; j < height - 1; j ++){
                float x = i + 0.5f;
                float y = j + 0.5f;

                float u = interpolateU(x, y);
                float v = interpolateV(x, y);
                float prevX = x - u * dt;
                float prevY = y - v * dt;

                prevX = Math.max(1.5f, Math.min(width - 1.5f, prevX));
                prevY = Math.max(1f, Math.min(height - 1f, prevY));

                newDensity[j * width + i] = interpolateDensity(prevX, prevY);
            }
        });
//        for (int i = 1; i < width - 1; i++){
//            for (int j = 1; j < height - 1; j ++){
//                float x = i + 0.5f;
//                float y = j + 0.5f;
//
//                float u = interpolateU(x, y);
//                float v = interpolateV(x, y);
//                float prevX = x - u * dt;
//                float prevY = y - v * dt;
//
//                prevX = Math.max(1.5f, Math.min(width - 1.5f, prevX));
//                prevY = Math.max(1f, Math.min(height - 1f, prevY));
//
//                newDensity[j * width + i] = interpolateDensity(prevX, prevY);
//            }
//        }
        density = newDensity;
    }

    public void computeCurl(){
        IntStream.range(1, width - 1).parallel().forEach(i -> {
            for (int j = 1; j < height - 4; j++){
                float dvdx = 0.5f * (sampleV(i + 1, j) - sampleV(i - 1, j));
                float dudy = 0.5f * (sampleU(i, j + 1) - sampleU(i, j - 1));

                curl[j * width + i] = dvdx - dudy;
            }
        });
//        for (int i = 1; i < width - 4; i ++){
//            for (int j = 1; j < height - 4; j++){
//                float dvdx = 0.5f * (sampleV(i + 1, j) - sampleV(i - 1, j));
//                float dudy = 0.5f * (sampleU(i, j + 1) - sampleU(i, j - 1));
//
//                curl[j * width + i] = dvdx - dudy;
//            }
//        }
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
                xVelocity[yi * width + xi],
                xVelocity[yi * width + xi + 1],
                xVelocity[(yi + 1) * width + xi],
                xVelocity[(yi + 1) * width + xi + 1],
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
                yVelocity[yi * width + xi],
                yVelocity[yi * width + xi + 1],
                yVelocity[(yi + 1) * width + xi],
                yVelocity[(yi + 1) * width + xi + 1],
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
                density[yi * width + xi],
                density[yi * width + xi + 1],
                density[(yi + 1) * width + xi],
                density[(yi + 1) * width + xi + 1],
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
                float mag = xVelocity[j * width + i] * xVelocity[j * width + i] + yVelocity[j * width + i] * yVelocity[j * width + i];
                if (max < mag)
                    max = mag;
                if (min > mag)
                    min = mag;
            }
        }
        return new float[] {min, max};
    }

    //for: U, V, DIV, P
    public float getMaxFromArray(float[] arr, int w, int h){
        float max = 0f;
        for (int i = 0; i < w; i++){
            for (int j = 0; j < h; j++){
                max = Math.max(max, arr[j * w + i]);
            }
        }
        return (float) (max);
    }
    public float getMinFromArray(float[] arr, int w, int h){
        float min = 1e10F;
        for (int i = 0; i < w; i++){
            for (int j = 0; j < h; j++){
                min = Math.min(min, arr[j * w + i]);
            }
        }
        return (float) (min);
    }

    public float sampleU(int i, int j){
        return 0.5f * (xVelocity[j * width + i] + xVelocity[j * width + i + 1]);
    }

    public float sampleV(int i, int j){
        return 0.5f * (yVelocity[j * width + i] + yVelocity[(j + 1) * width + i]);
    }

    public static float normalise(float a, float min, float max){
        if (min - max == 0)
            return 1f;
        return (a - min) / (max - min);
    }

    private void initialise(){
        xVelocity = new float[height * (width + 1)];
        yVelocity = new float[(height + 1) * width];
        pressure = new float[width * height];
        pressureTemp = new float[width * height];
        density = new float[width * height];

        divergence = new float[width * height];
        walls = Boundaries.createWalls(width, height);
        curl = new float[width * height];
    }

    //getters / setters
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public void updateWidth(int newWidth) { width = newWidth; }
    public void updateHeight(int newHeight) { height = newHeight; }
    public void reinitialiseWalls() { walls = new int[width * height]; }

    public float[] getXVelocity() {return xVelocity; }
    public float[] getYVelocity() {return yVelocity; }
    public float[] getPressure() {return pressure; }
    public float[] getDensity() {return density; }

    public float getX(int i, int j) { return xVelocity[j * width + i]; }
    public float getY(int i, int j) { return yVelocity[j * width + i]; }
    public float getP(int i, int j) { return pressure[j * width + i]; }

    public float[] getDivergence() { return divergence; }
    public int[] getWalls() { return walls; }
    public float[] getCurl() { return curl; }

    public boolean isWall(int x, int y) { return walls[y * width + x] == 1f; }
}
