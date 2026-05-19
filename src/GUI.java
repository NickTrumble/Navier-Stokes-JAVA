public class GUI {
    //enums
    public enum SystemPrint { MAX_DIV, MAX_MAG, MAX_U, MAX_V, MAX_P, MAX_DENS, MAX_CURL, NONE }
    public enum DisplayType { DIV, MAG, U_VEL, V_VEL, P, DENS , CURL }

    public enum ColourScheme { GREY, COLOUR }

    //enum variables
    private static SystemPrint systemPrint = SystemPrint.MAX_DIV;
    private static DisplayType displayType = DisplayType.U_VEL;
    private static ColourScheme colourScheme = ColourScheme.COLOUR;

    public static void nextDisplay(){
        int displayCount = (displayType.ordinal() + 1) % DisplayType.values().length;
        displayType = DisplayType.values()[displayCount];
    }
    public static void nextPrint(){
        int printCount = (systemPrint.ordinal() + 1) % SystemPrint.values().length;
        systemPrint = SystemPrint.values()[printCount];
    }

    public static void nextColourScheme(){
        int count = (colourScheme.ordinal() + 1 ) % ColourScheme.values().length;
        colourScheme = ColourScheme.values()[count];
    }

    //setters
    public void updateDisplayType(DisplayType d){
        displayType = d;
    }
    public void updateSystemPrint(SystemPrint s){
        systemPrint = s;
    }

    //getters
    public static ColourScheme getColourScheme() { return colourScheme; }
    public static SystemPrint getSystemPrint() { return systemPrint; }
    public static DisplayType getDisplayType() { return displayType; }
}
