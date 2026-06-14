/**
 * Represents a smart lamp that can change colors.
 * It extends SmartLamp and adds functionality to switch between kelvin mode and
 * color mode.
 */
public class SmartColorLamp extends SmartLamp {
    private String colorCode;
    private boolean colorMode;

    public SmartColorLamp(String name) {
        super(name);
        this.colorCode = "000000";
        this.colorMode = false;
    }

    public SmartColorLamp(String name, boolean status) {
        super(name, status);
        this.colorCode = "000000";
        this.colorMode = false;
    }

    public SmartColorLamp(String name, boolean status, int kelvin, int brightness) {
        super(name, status, kelvin, brightness);
        this.colorCode = "000000";
        this.colorMode = false;
    }

    public SmartColorLamp(String name, boolean status, String colorCode, int brightness) {
        super(name, status, 4000, brightness);
        this.colorCode = colorCode;
        this.colorMode = true;
    }

    public String getColorCode() {
        return colorCode;
    }

    public void setColorCode(String colorCode) {
        this.colorCode = colorCode;
    }

    public boolean getColorMode() {
        return colorMode;
    }

    public void setColorMode(boolean colorMode) {
        this.colorMode = colorMode;
    }

    /**
     * Creates a formatted string displaying the color lamp's status and current
     * color values.
     */
    @Override
    public String toString() {
        String colorVal = colorMode ? String.format("0x%06X", Integer.decode(colorCode)) : getKelvin() + "K";
        return String.format(
                "Smart Color Lamp %s is %s and its color value is %s with %d%% brightness, and its time to switch its status is %s.",
                name, getStatusString(), colorVal, getBrightness(), getSwitchTimeString());
    }
}
