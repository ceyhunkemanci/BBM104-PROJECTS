/**
 * Represents a basic smart lamp device.
 * It holds kelvin and brightness values and handles correct string formatting.
 */
public class SmartLamp extends SmartDevice {
    private int kelvin;
    private int brightness;

    public SmartLamp(String name) {
        super(name);
        this.kelvin = 4000;
        this.brightness = 100;
    }

    public SmartLamp(String name, boolean status) {
        super(name, status);
        this.kelvin = 4000;
        this.brightness = 100;
    }

    public SmartLamp(String name, boolean status, int kelvin, int brightness) {
        super(name, status);
        this.kelvin = kelvin;
        this.brightness = brightness;
    }

    public int getKelvin() {
        return kelvin;
    }

    public void setKelvin(int kelvin) {
        this.kelvin = kelvin;
    }

    public int getBrightness() {
        return brightness;
    }

    public void setBrightness(int brightness) {
        this.brightness = brightness;
    }

    /**
     * Creates a formatted string displaying the lamp's current status, kelvin, and
     * brightness.
     */
    @Override
    public String toString() {
        return String.format(
                "Smart Lamp %s is %s and its kelvin value is %dK with %d%% brightness, and its time to switch its status is %s.",
                name, getStatusString(), kelvin, brightness, getSwitchTimeString());
    }
}
