public class GUI {
    //enums
    public enum SystemPrint { MAX_DIV, MAX_MAG, MAX_U, MAX_V, MAX_P, MAX_DENS, NONE }
    public enum DisplayType { DIV, MAG, U_VEL, V_VEL, P, DENS }

    //enum variables
    private static SystemPrint systemPrint = SystemPrint.MAX_DIV;
    private static DisplayType displayType = DisplayType.U_VEL;

    private static int displayCount = 0;
    private static int printCount = 0;

    public static void nextDisplay(){
        displayCount = (displayCount + 1) % DisplayType.values().length;
        displayType = DisplayType.values()[displayCount];
    }
    public static void nextPrint(){
        printCount = (printCount + 1) % SystemPrint.values().length;
        systemPrint = SystemPrint.values()[printCount];
    }

    //setters
    public void updateDisplayType(DisplayType d){
        displayType = d;
    }
    public void updateSystemPrint(SystemPrint s){
        systemPrint = s;
    }

    //getters
    public static SystemPrint getSystemPrint() { return systemPrint; }
    public static DisplayType getDisplayType() { return displayType; }
}
