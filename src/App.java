import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.animation.AnimationTimer;
import javafx.scene.input.*;

import java.util.concurrent.atomic.AtomicReference;

public class App extends Application {

    @Override
    public void start(Stage stage){
        int width = Config.SCREEN_WIDTH;
        int height = Config.SCREEN_HEIGHT;

        AtomicReference<Simulation> sim = new AtomicReference<>(new Simulation());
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

        //Boundaries.createInitialLaminar(sim.getXVelocity(), sim.getYVelocity());
        Boundaries.createWallFlow(sim.get().getXVelocity(), sim.get().getWalls());
        //Boundaries.randomiseVelocities(sim.getXVelocity(), sim.getYVelocity(), sim.getWalls());

        //create physical bodies
        Bodies.createCircle(new int[] {Config.WIDTH / 2, Config.HEIGHT / 2}, 5, sim.get().getWalls());

        //mouse inputs
        scene.addEventHandler(MouseEvent.MOUSE_DRAGGED, (click) -> {
            //convert from screen coordinates to graph coords
            int x = (int) (click.getX() * Config.WIDTH / Config.SCREEN_WIDTH);
            int y = (int) (click.getY() * Config.HEIGHT / Config.SCREEN_HEIGHT);

            if (click.isPrimaryButtonDown()){
                Bodies.createCircle(new int[] {x, y}, 3, sim.get().getWalls());
            }
            else if (click.isSecondaryButtonDown()){
                sim.get().addDensity(new int[] {x, y}, 3, 1f);
            }
        });

        //hotkeys
        scene.addEventHandler(KeyEvent.KEY_PRESSED, (key) -> {
            if (key.getCode() == KeyCode.S){
                GUI.nextPrint();
            }else if (key.getCode() == KeyCode.D){
                GUI.nextDisplay();
            } else if (key.getCode() == KeyCode.R){
                sim.set(new Simulation());
            } else if (key.getCode() == KeyCode.G){
                GUI.nextColourScheme();
            }
            stage.setTitle("Navier-Stokes Solver Sim - DisplayMode: " + GUI.getDisplayType() + " - PrintMode: " + GUI.getSystemPrint());
        });


        new AnimationTimer(){
            @Override
            public void handle(long now){
                sim.get().step(dt);
                renderer.render(sim.get());
                Boundaries.createWallFlow(sim.get().getXVelocity(), sim.get().getWalls());

                g2d.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
                g2d.drawImage(renderer.getImage(), 0, 0, width, height);
            }
        }.start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}