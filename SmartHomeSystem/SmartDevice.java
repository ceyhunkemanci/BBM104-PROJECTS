import java.time.LocalDateTime;

/**
 * Abstract base class representing a generic smart device in the system.
 * It implements Comparable to allow sorting devices by their switch times.
 * A challenge was to ensure devices with null switch times are sorted to the
 * end.
 */
public abstract class SmartDevice implements Comparable<SmartDevice> {

    protected String name;
    protected boolean status;
    protected LocalDateTime switchTime;
    protected LocalDateTime lastUpdateTime;

    public SmartDevice(String name) {
        this.name = name;
        this.status = false;
        this.switchTime = null;
        this.lastUpdateTime = SmartHomeSystem.getCurrentTime();
    }

    public SmartDevice(String name, boolean status) {
        this.name = name;
        this.status = status;
        this.switchTime = null;
        this.lastUpdateTime = SmartHomeSystem.getCurrentTime();
    }

    public void turnOn() {
        this.status = true;
    }

    public void turnOff() {
        this.status = false;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean getStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public LocalDateTime getSwitchTime() {
        return switchTime;
    }

    public void setSwitchTime(LocalDateTime switchTime) {
        this.switchTime = switchTime;
    }

    /**
     * Compares this device with another based on their switch times.
     * The tricky part is handling null times; devices with null switch times
     * are always sorted to the end of the list.
     */
    @Override
    public int compareTo(SmartDevice o) {
        if (this.switchTime == null && o.switchTime == null) {
            return 0;
        }
        if (this.switchTime == null) {
            return 1;
        }
        if (o.switchTime == null) {
            return -1;
        }
        return this.switchTime.compareTo(o.switchTime);
    }

    /**
     * Formats the switch time as a string.
     * If the switch time is null, it returns "null".
     */
    public String getSwitchTimeString() {
        if (switchTime == null)
            return "null";
        return switchTime.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd_HH:mm:ss"));
    }

    /**
     * Returns "on" if the device is currently active, or "off" if it is not.
     */
    public String getStatusString() {
        return status ? "on" : "off";
    }

    /**
     * Abstract method to update the device status and calculate usage over time.
     */
    public void updateStatus(LocalDateTime now) {
    }
}
