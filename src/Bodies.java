public class Bodies {
    public static void createCircle(int[] centre, int radius, int[] walls){
        int sx = Math.max(0, centre[0] - radius);
        int sy = Math.max(0, centre[1] - radius);
        int ex = Math.min(Config.WIDTH, centre[0] +  radius);
        int ey =  Math.min(Config.HEIGHT, centre[1] +  radius);
        for (int i = sx; i < ex; i++){
            for (int j = sy; j < ey; j++){
                if ((centre[0] - i) * (centre[0] - i) + (centre[1] - j) * (centre[1] - j)
                        < radius * radius){
                    walls[j * Config.WIDTH + i] = 1;
                }
            }
        }
    }
}
