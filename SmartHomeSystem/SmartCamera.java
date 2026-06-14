/**
 * Represents a smart camera device.
 * Similar to the plug, calculating the storage used continuously was a
 * challenge.
 * We accurately track elapsed time between status updates to compute MB used.
 */
public class SmartCamera extends SmartDevice {
    private double mcp;
    private double totalStorageUsed;

    public SmartCamera(String name) {
        super(name);
        this.mcp = 0;
        this.totalStorageUsed = 0.0;
    }

    public SmartCamera(String name, boolean status) {
        super(name, status);
        this.mcp = 0;
        this.totalStorageUsed = 0.0;
    }

    public SmartCamera(String name, boolean status, double mcp) {
        super(name, status);
        this.mcp = mcp;
        this.totalStorageUsed = 0.0;
    }

    public double getMcp() {
        return mcp;
    }

    public void setMcp(double mcp) {
        this.mcp = mcp;
    }

    public double getTotalStorageUsed() {
        return totalStorageUsed;
    }

    public void setTotalStorageUsed(double totalStorageUsed) {
        this.totalStorageUsed = totalStorageUsed;
    }

    /**
     * Updates the total storage used by the camera.
     * It dynamically calculates the elapsed minutes since the last update
     * and multiplies it by the megabytes consumed per minute (mcp).
     */
    @Override
    public void updateStatus(java.time.LocalDateTime now) {
        if (status && lastUpdateTime != null) {
            long minutes = java.time.temporal.ChronoUnit.MINUTES.between(lastUpdateTime, now);
            totalStorageUsed += mcp * minutes;
        }
        lastUpdateTime = now;
    }

    /**
     * Creates a formatted string displaying the camera's current status and usage.
     */
    @Override
    public String toString() {
        return String.format(java.util.Locale.US,
                "Smart Camera %s is %s and used %.2f MB of storage so far (excluding present usage), and its time to switch its status is %s.",
                name, getStatusString(), totalStorageUsed, getSwitchTimeString());
    }
}
