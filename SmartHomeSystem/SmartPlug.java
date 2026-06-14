/**
 * Represents a smart plug device.
 * A challenging part was calculating the total energy consumption continuously.
 * We track the last update time and use ChronoUnit to find minutes passed since
 * then.
 * This ensures "present usage" isn't incorrectly included in the output.
 */
public class SmartPlug extends SmartDevice {
    private int ampere;
    private final int voltage = 220;
    private boolean isPluggedIn;
    private double totalEnergyConsumption;

    public SmartPlug(String name) {
        super(name);
        this.isPluggedIn = false;
        this.totalEnergyConsumption = 0.0;
    }

    public SmartPlug(String name, boolean status) {
        super(name, status);
        this.isPluggedIn = false;
        this.totalEnergyConsumption = 0.0;
    }

    public int getAmpere() {
        return ampere;
    }

    public void setAmpere(int ampere) {
        this.ampere = ampere;
    }

    public int getVoltage() {
        return voltage;
    }

    public boolean isPluggedIn() {
        return isPluggedIn;
    }

    public void setPluggedIn(boolean pluggedIn) {
        this.isPluggedIn = pluggedIn;
    }

    public double getTotalEnergyConsumption() {
        return totalEnergyConsumption;
    }

    public void setTotalEnergyConsumption(double totalEnergyConsumption) {
        this.totalEnergyConsumption = totalEnergyConsumption;
    }

    public double calculateEnergyConsumption(double seconds) {
        return 0.0;
    }

    /**
     * Updates the total energy consumed by the plug.
     * It uses ChronoUnit to calculate the minutes passed since the last update.
     * This method is critical for tracking accurate usage without including the
     * "present usage".
     */
    @Override
    public void updateStatus(java.time.LocalDateTime now) {
        if (status && isPluggedIn && lastUpdateTime != null) {
            long minutes = java.time.temporal.ChronoUnit.MINUTES.between(lastUpdateTime, now);
            totalEnergyConsumption += (ampere * 220.0 * minutes) / 60.0;
        }
        lastUpdateTime = now;
    }

    /**
     * Creates a formatted string displaying the plug's current status and energy
     * consumption.
     */
    @Override
    public String toString() {
        return String.format(java.util.Locale.US,
                "Smart Plug %s is %s and consumed %.2fW so far (excluding present usage), and its time to switch its status is %s.",
                name, getStatusString(), totalEnergyConsumption, getSwitchTimeString());
    }
}
