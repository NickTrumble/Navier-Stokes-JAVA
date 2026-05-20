import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.animation.AnimationTimer;
import javafx.scene.input.*;

public class App extends Application {

    @Override
    public void start(Stage stage){
        int width = Config.SCREEN_WIDTH;
        int height = Config.SCREEN_HEIGHT;

        int[] lastCentre = new int[] {0, 0};
        int radius = 25;

        Simulation sim = new Simulation();
        Renderer renderer = new Renderer();

        //option 2
        Canvas canvas = new Canvas(width, height);
        GraphicsContext g2d = canvas.getGraphicsContext2D();
        g2d.setImageSmoothing(false);

        Scene scene = new Scene(
                new Pane(canvas),
                width,
                height
        );

        stage.setScene(scene);
        stage.setTitle("Navier-Stokes Solver Sim - DisplayMode: " + GUI.getDisplayType() + " - PrintMode: " + GUI.getSystemPrint());
        stage.show();

        float dt = 1/60f;

        Boundaries.createWallFlow(sim.getXVelocity(), sim.getYVelocity(), sim.getWalls());

        //mouse inputs
        scene.addEventHandler(MouseEvent.MOUSE_DRAGGED, (click) -> {
            //convert from screen coordinates to graph coords
            int x = (int) (click.getX() * Config.WIDTH / Config.SCREEN_WIDTH);
            int y = (int) (click.getY() * Config.HEIGHT / Config.SCREEN_HEIGHT);

            if (click.isPrimaryButtonDown()){
                Boundaries.removeCircle(lastCentre, radius, sim.getWalls());
                Bodies.createCircle(new int[] {x, y}, radius, sim.getWalls());
                lastCentre[0] = x;
                lastCentre[1] = y;
            }
            else if (click.isSecondaryButtonDown()){
                sim.addDensity(new int[] {x, y}, 3, 1f);
            }
        });

        scene.addEventHandler(MouseEvent.MOUSE_PRESSED, (click) -> {

            if (click.isMiddleButtonDown()){
                int x = (int) (click.getX() * Config.WIDTH / Config.SCREEN_WIDTH);
                int y = (int) (click.getY() * Config.HEIGHT / Config.SCREEN_HEIGHT);

                openPopup(x, y, sim);
            }

        });

        //hotkeys
        scene.addEventHandler(KeyEvent.KEY_PRESSED, (key) -> {
            if (key.getCode() == KeyCode.S){
                GUI.nextPrint();
            }else if (key.getCode() == KeyCode.D){
                GUI.nextDisplay();
            } else if (key.getCode() == KeyCode.R){
                sim.reinitialiseWalls();
            } else if (key.getCode() == KeyCode.G){
                GUI.nextColourScheme();
            } else if (key.getCode() == KeyCode.F){
                Boundaries.createInitialLaminar(sim.getXVelocity(), sim.getYVelocity(), sim.getWalls());
            }
            stage.setTitle("Navier-Stokes Solver Sim - DisplayMode: " + GUI.getDisplayType() + " - PrintMode: " + GUI.getSystemPrint());
        });


        new AnimationTimer(){
            @Override
            public void handle(long now){
                Boundaries.createWallFlow(sim.getXVelocity(), sim.getYVelocity(), sim.getWalls());
                sim.step(dt);
                renderer.render(sim);


                g2d.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
                g2d.drawImage(renderer.getImage(), 0, 0, width, height);
            }
        }.start();
    }

    public void openPopup(int x, int y, Simulation sim){
        Stage noti = new Stage();
        VBox vbox = new VBox(10, new Label(sim.getDivergence()[y * Config.WIDTH + x] + ""));
        vbox.setAlignment(Pos.CENTER);
        noti.setScene(new Scene(vbox, 200, 100));
        noti.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}