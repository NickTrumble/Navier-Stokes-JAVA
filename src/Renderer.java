import javafx.scene.image.PixelFormat;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

import java.util.stream.IntStream;

public class Renderer {
    private Colourmap cmap = new Colourmap(new Color[]{
            Color.DARKBLUE,
            Color.CYAN,
            Color.YELLOW,
            Color.RED
    });

    private WritableImage image;
    private PixelWriter writer;

    private int[] pixels;

    private int width;
    private int height;

    public Renderer(){
        width = Config.WIDTH;
        height = Config.HEIGHT;

        image = new WritableImage(width, height);
        writer = image.getPixelWriter();
    }

    public void printDetails(Simulation sim){
        float max = 0f;
        switch (GUI.getSystemPrint()){
            case MAX_P:
                max = sim.getMaxFromArray(sim.getPressure(), Config.WIDTH, Config.HEIGHT);
                break;
            case MAX_U:
                max = sim.getMaxFromArray(sim.getXVelocity(), Config.WIDTH + 1, Config.HEIGHT);
                break;
            case MAX_V:
                max = sim.getMaxFromArray(sim.getYVelocity(), Config.WIDTH, Config.HEIGHT + 1);
                break;
            case MAX_DIV:
                max = sim.getMaxFromArray(sim.getDivergence(), Config.WIDTH, Config.HEIGHT);
                break;
            case MAX_MAG:
                max = sim.getMinMaxMagnitude()[1];
                break;
            case MAX_DENS:
                max = sim.getMaxFromArray(sim.getDensity(), Config.WIDTH, Config.HEIGHT);
                break;
            case MAX_CURL:
                max = sim.getMaxFromArray(sim.getCurl(), Config.WIDTH, Config.HEIGHT);
                break;
            case NONE:
                return;
            default:
                System.out.println("System print error: " + GUI.getSystemPrint());
        }
        System.out.println(max);
    }

    public void render(Simulation sim){
        switch (GUI.getDisplayType()){
            case MAG:
                renderMagnitude(sim);
                break;
            case V_VEL:
                renderArray(sim.getYVelocity(), sim);
                break;
            case U_VEL:
                renderArray(sim.getXVelocity(), sim);
                break;
            case P:
                renderArray(sim.getPressure(), sim);
                break;
            case DIV:
                renderArray(sim.getDivergence(), sim);
                break;
            case DENS:
                renderArray(sim.getDensity(), sim);
                break;
            case CURL:
                renderArray(sim.getCurl(), sim);
                break;
            default:
                System.out.println("Display type error: " + GUI.getDisplayType());
        }
        printDetails(sim);
        renderPixels();
    }

    public void renderMagnitude(Simulation sim){
        pixels = new int[width * height];

        float[] u = sim.getXVelocity();
        float[] v = sim.getYVelocity();

        float[] minmax = sim.getMinMaxMagnitude();
        float minMag = minmax[0];
        float maxMag = minmax[1];
        IntStream.range(0, width).parallel().forEach(i ->{
            for (int j = 0; j< height; j++){
                int index = j * width + i;

                if (sim.isWall(i, j)){
                    pixels[index] = 0xFF0B0B0B;//0xAARRGGBB
                    continue;
                }
                float mag = u[j * width + i] * u[j * width + i] + v[j * width + i] * v[j * width + i];
                float norm = Simulation.normalise(mag, minMag, maxMag);


                if (GUI.getColourScheme() == GUI.ColourScheme.COLOUR){
                    int colour = cmap.sampleColour(norm);
                    pixels[index] = colour;
                }
                else {
                    int grey = (int)(127 * norm + 127);
                    pixels[index] =
                            (255 << 24) |
                                    (grey << 16) |
                                    (grey << 8) |
                                    grey;
                }

            }
        });
//        for (int i = 0; i < width; i++){
//            for (int j = 0; j< height; j++){
//                int index = j * width + i;
//
//                if (sim.isWall(i, j)){
//                    pixels[index] = 0xFF0B0B0B;//0xAARRGGBB
//                    continue;
//                }
//                float mag = u[j * width + i] * u[j * width + i] + v[j * width + i] * v[j * width + i];
//                float norm = Simulation.normalise(mag, minMag, maxMag);
//
//
//                if (GUI.getColourScheme() == GUI.ColourScheme.COLOUR){
//                    int colour = cmap.sampleColour(norm);
//                    pixels[index] = colour;
//                }
//                else {
//                    int grey = (int)(127 * norm + 127);
//                    pixels[index] =
//                            (255 << 24) |
//                                    (grey << 16) |
//                                    (grey << 8) |
//                                    grey;
//                }
//
//            }
//        }
    }

    public void renderArray(float[]arr, Simulation sim){
        pixels = new int[width * height];
        float max = sim.getMaxFromArray(arr, width, height);
        float min = sim.getMinFromArray(arr, width, height);
        IntStream.range(0, width).parallel().forEach(i -> {
            for (int j = 0; j < height; j++){
                int index = j * width + i;

                if (sim.isWall(i, j)){
                    pixels[index] = 0xFF2B2B2B;//0xAARRGGBB
                    continue;
                }

                float a = arr[j * width + i];
                if (GUI.getDisplayType() == GUI.DisplayType.U_VEL){
                    a = sim.sampleU(i, j);
                }
                else if (GUI.getDisplayType() == GUI.DisplayType.V_VEL){
                    a = sim.sampleV(i, j);
                }

                float norm = Simulation.normalise(a, min, max);
                if (norm < 0)
                    System.out.println(norm + " i:" + i + " j:" + j);

                if (GUI.getColourScheme() == GUI.ColourScheme.COLOUR){
                    int colour = cmap.sampleColour(norm);
                    pixels[index] = colour;
                }
                else {
                    int grey = (int)(127 * norm + 127);
                    pixels[index] =
                            (255 << 24) |
                                    (grey << 16) |
                                    (grey << 8) |
                                    grey;
                }
            }
        });
//        for (int i = 0; i < width; i++){
//            for (int j = 0; j < height; j++){
//                int index = j * width + i;
//
//                if (sim.isWall(i, j)){
//                    pixels[index] = 0xFF2B2B2B;//0xAARRGGBB
//                    continue;
//                }
//
//                float a = arr[j * width + i];
//                if (GUI.getDisplayType() == GUI.DisplayType.U_VEL){
//                    a = sim.sampleU(i, j);
//                }
//                else if (GUI.getDisplayType() == GUI.DisplayType.V_VEL){
//                    a = sim.sampleV(i, j);
//                }
//
//                float norm = Simulation.normalise(a, min, max);
//                if (norm < 0)
//                    System.out.println(norm + " i:" + i + " j:" + j);
//
//                if (GUI.getColourScheme() == GUI.ColourScheme.COLOUR){
//                    int colour = cmap.sampleColour(norm);
//                    pixels[index] = colour;
//                }
//                else {
//                    int grey = (int)(127 * norm + 127);
//                    pixels[index] =
//                            (255 << 24) |
//                                    (grey << 16) |
//                                    (grey << 8) |
//                                    grey;
//                }
//            }
//        }

    }

    public void renderPixels(){
        writer.setPixels(
                0,
                0,
                width,
                height,
                PixelFormat.getIntArgbInstance(),
                pixels,
                0,
                width
        );
    }


    public WritableImage getImage(){
        return image;
    }
}
