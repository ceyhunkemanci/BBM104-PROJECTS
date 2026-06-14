import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Main class for the Smart Home System simulator.
 * It reads commands from an input file, manages all devices, and prints the
 * output.
 */
public class SmartHomeSystem {
    private List<SmartDevice> devices;
    private static LocalDateTime currentTime;
    private List<String> outputLines;
    private DateTimeFormatter formatter;

    public SmartHomeSystem() {
        this.devices = new ArrayList<>();
        this.outputLines = new ArrayList<>();
        this.formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH:mm:ss");
    }

    public static void main(String[] args) {
        if (args.length < 2)
            return;
        SmartHomeSystem system = new SmartHomeSystem();
        system.file_reader(args[0]);
        system.file_writer(args[1]);
    }

    /**
     * Reads the input file line by line and passes each command to be processed.
     * It also checks if the first command is SetInitialTime.
     */
    public void file_reader(String inputFileName) {
        try (BufferedReader br = new BufferedReader(new FileReader(inputFileName))) {
            String line;
            boolean lastCommandWasZReport = false;
            boolean isFirstCommand = true;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty())
                    continue;
                String command = line.split("\t")[0];
                if (isFirstCommand) {
                    if (!command.equals("SetInitialTime")) {
                        outputLines.add("COMMAND: " + line);
                        outputLines
                                .add("ERROR: First command must be set initial time! Program is going to terminate!");
                        break;
                    } else {
                        outputLines.add("COMMAND: " + line);
                        try {
                            setInitialTime(line.split("\t"));
                        } catch (java.time.format.DateTimeParseException e) {
                            outputLines
                                    .add("ERROR: Format of the initial date is wrong! Program is going to terminate!");
                            break;
                        } catch (Exception e) {
                            outputLines.add(
                                    "ERROR: First command must be set initial time! Program is going to terminate!");
                            break;
                        }
                        isFirstCommand = false;
                        continue;
                    }
                }

                try {
                    process_command(line);
                } catch (Exception e) {
                    outputLines.add("ERROR: Erroneous command!");
                }
                lastCommandWasZReport = command.equals("ZReport");
            }
            if (currentTime != null && !lastCommandWasZReport) {
                zReportFinal();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Prints the final ZReport automatically at the end if the last command wasn't
     * a ZReport.
     */
    private void zReportFinal() {
        sortDevices();
        outputLines.add("ZReport:");
        outputLines.add("Time is:\t" + formatter.format(currentTime));
        for (SmartDevice device : devices) {
            outputLines.add(device.toString());
        }
    }

    /**
     * Writes all the collected output lines into the specified output file.
     */
    public void file_writer(String outputFileName) {
        try (java.io.PrintWriter pw = new java.io.PrintWriter(outputFileName)) {
            for (String line : outputLines) {
                pw.println(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Processes a single command line by splitting its arguments.
     * It uses a switch statement to call the appropriate method for each command.
     */
    public void process_command(String commandLine) {
        outputLines.add("COMMAND: " + commandLine);
        String[] parts = commandLine.split("\t");
        String command = parts[0];

        try {
            if (currentTime == null && !command.equals("SetInitialTime")) {
                throw new ErroneousCommandException("");
            }

            switch (command) {
                case "SetInitialTime":
                    setInitialTime(parts);
                    break;
                case "SetTime":
                    setTime(parts);
                    break;
                case "SkipMinutes":
                    skipMinutes(parts);
                    break;
                case "Nop":
                    nop(parts);
                    break;
                case "Add":
                    addDevice(parts);
                    break;
                case "Remove":
                    removeDevice(parts);
                    break;
                case "SetSwitchTime":
                    setSwitchTime(parts);
                    break;
                case "Switch":
                    switchDevice(parts);
                    break;
                case "ChangeName":
                    changeName(parts);
                    break;
                case "PlugIn":
                    plugIn(parts);
                    break;
                case "PlugOut":
                    plugOut(parts);
                    break;
                case "SetKelvin":
                    setKelvin(parts);
                    break;
                case "SetBrightness":
                    setBrightness(parts);
                    break;
                case "SetColorCode":
                    setColorCode(parts);
                    break;
                case "SetWhite":
                    setWhite(parts);
                    break;
                case "SetColor":
                    setColor(parts);
                    break;
                case "ZReport":
                    zReport(parts);
                    break;
                default:
                    throw new ErroneousCommandException("");
            }
            sortDevices();
        } catch (Exception e) {
            outputLines.add("ERROR: Erroneous command!");
        }
    }

    /**
     * Checks if a device with the given name already exists in the system.
     */
    private void checkNameConflict(String name) {
        if (findDevice(name) != null) {
            outputLines.add("ERROR: There is already a smart device with same name!");
            throw new RuntimeException("handled");
        }
    }

    /**
     * Helper method that finds a device by its name.
     * If the device is not found, it throws an error and prints a message.
     */
    private SmartDevice getDeviceOrError(String name) {
        SmartDevice d = findDevice(name);
        if (d == null) {
            outputLines.add("ERROR: There is not such a device!");
            throw new RuntimeException("handled");
        }
        return d;
    }

    /**
     * Sets the initial time of the smart home system.
     * This must be the very first command executed.
     */
    public void setInitialTime(String[] parts) throws Exception {
        if (parts.length != 2)
            throw new ErroneousCommandException("");
        if (currentTime != null)
            throw new ErroneousCommandException("");
        currentTime = LocalDateTime.parse(parts[1], formatter);
        outputLines.add("SUCCESS: Time has been set to " + parts[1] + "!");
    }

    /**
     * Skips time to a specific target time.
     * It triggers any scheduled events that fall between the current time and the
     * target time.
     */
    public void setTime(String[] parts) throws Exception {
        if (parts.length != 2)
            throw new ErroneousCommandException("");
        LocalDateTime newTime;
        try {
            newTime = LocalDateTime.parse(parts[1], formatter);
        } catch (Exception e) {
            outputLines.add("ERROR: Time format is not correct!");
            return;
        }
        if (newTime.isBefore(currentTime)) {
            outputLines.add("ERROR: Time cannot be reversed!");
            return;
        }
        if (newTime.equals(currentTime)) {
            outputLines.add("ERROR: There is nothing to change!");
            return;
        }
        advanceTime(newTime);
    }

    /**
     * Advances the system time by a given number of minutes.
     */
    public void skipMinutes(String[] parts) throws Exception {
        if (parts.length != 2)
            throw new ErroneousCommandException("");
        int min = Integer.parseInt(parts[1]);
        if (min < 0) {
            outputLines.add("ERROR: Time cannot be reversed!");
            return;
        }
        if (min == 0) {
            outputLines.add("ERROR: There is nothing to skip!");
            return;
        }
        advanceTime(currentTime.plusMinutes(min));
    }

    /**
     * Skips time to the nearest future switch event.
     * It finds the first device with a non-null switch time (since devices are
     * sorted)
     * and advances the system time to that specific moment.
     */
    public void nop(String[] parts) throws Exception {
        if (parts.length != 1)
            throw new ErroneousCommandException("");
        sortDevices();
        SmartDevice first = null;
        for (SmartDevice d : devices) {
            if (d.getSwitchTime() != null) {
                first = d;
                break;
            }
        }
        if (first == null) {
            outputLines.add("ERROR: There is nothing to switch!");
            return;
        }
        advanceTime(first.getSwitchTime());
    }

    /**
     * Advances the system time to the target time and triggers any scheduled
     * events.
     * A challenging part of this project was handling simultaneous events
     * accurately.
     * This method sorts devices and triggers them sequentially. Java's stable
     * sorting
     * ensures that if devices have the same switch time, their original order is
     * kept.
     */
    private void advanceTime(LocalDateTime newTime) {
        while (true) {
            sortDevices();
            LocalDateTime eventTime = null;
            for (SmartDevice d : devices) {
                if (d.getSwitchTime() != null && !d.getSwitchTime().isAfter(newTime)) {
                    eventTime = d.getSwitchTime();
                    break;
                }
            }
            if (eventTime == null)
                break;

            currentTime = eventTime;

            for (SmartDevice d : devices) {
                if (d.getSwitchTime() != null && d.getSwitchTime().equals(eventTime)) {
                    d.updateStatus(currentTime);
                    d.setStatus(!d.getStatus());
                    d.setSwitchTime(null);
                    d.updateStatus(currentTime);
                }
            }
        }
        currentTime = newTime;
    }

    /**
     * Creates and adds a new smart device to the system.
     * It checks for name conflicts and instantiates the correct object type.
     */
    public void addDevice(String[] parts) throws Exception {
        if (parts.length < 3)
            throw new ErroneousCommandException("");
        String type = parts[1];
        String name = parts[2];

        try {

        } catch (RuntimeException e) {
            return;
        }

        switch (type) {
            case "SmartPlug":
                if (parts.length < 3 || parts.length > 5)
                    throw new ErroneousCommandException("");
                try {
                    checkNameConflict(name);
                } catch (RuntimeException e) {
                    return;
                }
                if (parts.length == 3) {
                    devices.add(new SmartPlug(name));
                } else if (parts.length == 4) {
                    devices.add(new SmartPlug(name, parseStatus(parts[3])));
                } else if (parts.length == 5) {
                    double amp = Double.parseDouble(parts[4]);
                    if (amp <= 0) {
                        outputLines.add("ERROR: Ampere value must be a positive number!");
                        return;
                    }
                    SmartPlug plug = new SmartPlug(name, parseStatus(parts[3]));
                    plug.setAmpere((int) amp);
                    plug.setPluggedIn(true);
                    devices.add(plug);
                }
                break;
            case "SmartCamera":
                if (parts.length < 4 || parts.length > 5)
                    throw new ErroneousCommandException("");
                try {
                    checkNameConflict(name);
                } catch (RuntimeException e) {
                    return;
                }
                double mcp = Double.parseDouble(parts[3]);
                if (mcp <= 0) {
                    outputLines.add("ERROR: Megabyte value must be a positive number!");
                    return;
                }
                if (parts.length == 4) {
                    devices.add(new SmartCamera(name, false, mcp));
                } else if (parts.length == 5) {
                    devices.add(new SmartCamera(name, parseStatus(parts[4]), mcp));
                }
                break;
            case "SmartLamp":
                if (parts.length < 3 || parts.length == 5 || parts.length > 6)
                    throw new ErroneousCommandException("");
                try {
                    checkNameConflict(name);
                } catch (RuntimeException e) {
                    return;
                }
                if (parts.length == 3) {
                    devices.add(new SmartLamp(name));
                } else if (parts.length == 4) {
                    devices.add(new SmartLamp(name, parseStatus(parts[3])));
                } else if (parts.length == 6) {
                    int k = Integer.parseInt(parts[4]);
                    int b = Integer.parseInt(parts[5]);
                    if (k < 2000 || k > 6500) {
                        outputLines.add("ERROR: Kelvin value must be in range of 2000K-6500K!");
                        return;
                    }
                    if (b < 0 || b > 100) {
                        outputLines.add("ERROR: Brightness must be in range of 0%-100%!");
                        return;
                    }
                    devices.add(new SmartLamp(name, parseStatus(parts[3]), k, b));
                }
                break;
            case "SmartColorLamp":
                if (parts.length < 3 || parts.length == 5 || parts.length > 6)
                    throw new ErroneousCommandException("");
                try {
                    checkNameConflict(name);
                } catch (RuntimeException e) {
                    return;
                }
                if (parts.length == 3) {
                    devices.add(new SmartColorLamp(name));
                } else if (parts.length == 4) {
                    devices.add(new SmartColorLamp(name, parseStatus(parts[3])));
                } else if (parts.length == 6) {
                    boolean status = parseStatus(parts[3]);
                    int b = Integer.parseInt(parts[5]);
                    if (b < 0 || b > 100) {
                        outputLines.add("ERROR: Brightness must be in range of 0%-100%!");
                        return;
                    }

                    if (parts[4].startsWith("0x")) {
                        int c = Integer.decode(parts[4]);
                        if (c < 0 || c > 0xFFFFFF) {
                            outputLines.add("ERROR: Color code value must be in range of 0x0-0xFFFFFF!");
                            return;
                        }
                        devices.add(new SmartColorLamp(name, status, parts[4], b));
                    } else {
                        int k = Integer.parseInt(parts[4]);
                        if (k < 2000 || k > 6500) {
                            outputLines.add("ERROR: Kelvin value must be in range of 2000K-6500K!");
                            return;
                        }
                        devices.add(new SmartColorLamp(name, status, k, b));
                    }
                }
                break;
            default:
                throw new ErroneousCommandException("");
        }
    }

    /**
     * Helper method to convert the status string (On/Off) to a boolean.
     */
    private boolean parseStatus(String s) throws ErroneousCommandException {
        if (s.equals("On"))
            return true;
        if (s.equals("Off"))
            return false;
        throw new ErroneousCommandException("");
    }

    /**
     * Removes an existing smart device from the system completely.
     */
    public void removeDevice(String[] parts) throws Exception {
        if (parts.length != 2)
            throw new ErroneousCommandException("");
        SmartDevice device;
        try {
            device = getDeviceOrError(parts[1]);
        } catch (RuntimeException e) {
            return;
        }

        device.updateStatus(currentTime);
        device.setStatus(false);
        devices.remove(device);
        outputLines.add("SUCCESS: Information about removed smart device is as follows:");
        outputLines.add(device.toString());
    }

    /**
     * Sets a switch time for a device to change its status in the future.
     * Another challenge was when the given switch time is exactly the current time.
     * If the times are equal, the device must immediately switch its status.
     */
    public void setSwitchTime(String[] parts) throws Exception {
        if (parts.length != 3)
            throw new ErroneousCommandException("");
        SmartDevice device;
        try {
            device = getDeviceOrError(parts[1]);
        } catch (RuntimeException e) {
            return;
        }

        LocalDateTime st = LocalDateTime.parse(parts[2], formatter);
        if (st.isBefore(currentTime)) {
            outputLines.add("ERROR: Switch time cannot be in the past!");
            return;
        }
        device.setSwitchTime(st);
        sortDevices();
        if (st.equals(currentTime)) {
            device.updateStatus(currentTime);
            device.setStatus(!device.getStatus());
            device.setSwitchTime(null);
            device.updateStatus(currentTime);
        }
    }

    /**
     * Switches the status of a specific device on or off.
     */
    public void switchDevice(String[] parts) throws Exception {
        if (parts.length != 3)
            throw new ErroneousCommandException("");
        SmartDevice device;
        try {
            device = getDeviceOrError(parts[1]);
        } catch (RuntimeException e) {
            return;
        }

        boolean target = parseStatus(parts[2]);
        if (device.getStatus() == target) {
            outputLines.add("ERROR: This device is already switched " + (target ? "on!" : "off!"));
            return;
        }
        device.updateStatus(currentTime);
        device.setStatus(target);
    }

    /**
     * Changes the name of an existing device to a new name.
     */
    public void changeName(String[] parts) throws Exception {
        if (parts.length != 3)
            throw new ErroneousCommandException("");
        if (parts[1].equals(parts[2])) {
            outputLines.add("ERROR: Both of the names are the same, nothing changed!");
            return;
        }
        SmartDevice device;
        try {
            device = getDeviceOrError(parts[1]);
        } catch (RuntimeException e) {
            return;
        }

        try {
            checkNameConflict(parts[2]);
        } catch (RuntimeException e) {
            return;
        }

        device.setName(parts[2]);
    }

    /**
     * Plugs an item into a smart plug, allowing it to start consuming energy.
     */
    public void plugIn(String[] parts) throws Exception {
        if (parts.length != 3)
            throw new ErroneousCommandException("");
        SmartDevice d;
        try {
            d = getDeviceOrError(parts[1]);
        } catch (RuntimeException e) {
            return;
        }
        if (!(d instanceof SmartPlug)) {
            outputLines.add("ERROR: This device is not a smart plug!");
            return;
        }
        SmartPlug plug = (SmartPlug) d;
        int amp = Integer.parseInt(parts[2]);
        if (amp <= 0) {
            outputLines.add("ERROR: Ampere value must be a positive number!");
            return;
        }
        if (plug.isPluggedIn()) {
            outputLines.add("ERROR: There is already an item plugged in to that plug!");
            return;
        }
        plug.updateStatus(currentTime);
        plug.setAmpere(amp);
        plug.setPluggedIn(true);
    }

    /**
     * Unplugs an item from a smart plug, stopping its energy consumption.
     */
    public void plugOut(String[] parts) throws Exception {
        if (parts.length != 2)
            throw new ErroneousCommandException("");
        SmartDevice d;
        try {
            d = getDeviceOrError(parts[1]);
        } catch (RuntimeException e) {
            return;
        }
        if (!(d instanceof SmartPlug)) {
            outputLines.add("ERROR: This device is not a smart plug!");
            return;
        }
        SmartPlug plug = (SmartPlug) d;
        if (!plug.isPluggedIn()) {
            outputLines.add("ERROR: This plug has no item to plug out from that plug!");
            return;
        }
        plug.updateStatus(currentTime);
        plug.setPluggedIn(false);
    }

    /**
     * Sets the kelvin value of a smart lamp.
     */
    public void setKelvin(String[] parts) throws Exception {
        if (parts.length != 3)
            throw new ErroneousCommandException("");
        SmartDevice d;
        try {
            d = getDeviceOrError(parts[1]);
        } catch (RuntimeException e) {
            return;
        }
        if (!(d instanceof SmartLamp)) {
            outputLines.add("ERROR: This device is not a smart lamp!");
            return;
        }
        int k = Integer.parseInt(parts[2]);
        if (k < 2000 || k > 6500) {
            outputLines.add("ERROR: Kelvin value must be in range of 2000K-6500K!");
            return;
        }
        SmartLamp lamp = (SmartLamp) d;
        lamp.setKelvin(k);
        if (lamp instanceof SmartColorLamp) {
            ((SmartColorLamp) lamp).setColorMode(false);
        }
    }

    /**
     * Sets the brightness level of a smart lamp.
     */
    public void setBrightness(String[] parts) throws Exception {
        if (parts.length != 3)
            throw new ErroneousCommandException("");
        SmartDevice d;
        try {
            d = getDeviceOrError(parts[1]);
        } catch (RuntimeException e) {
            return;
        }
        if (!(d instanceof SmartLamp)) {
            outputLines.add("ERROR: This device is not a smart lamp!");
            return;
        }
        int b = Integer.parseInt(parts[2]);
        if (b < 0 || b > 100) {
            outputLines.add("ERROR: Brightness must be in range of 0%-100%!");
            return;
        }
        SmartLamp lamp = (SmartLamp) d;
        lamp.setBrightness(b);
    }

    /**
     * Sets the color code of a smart color lamp, switching it to color mode.
     */
    public void setColorCode(String[] parts) throws Exception {
        if (parts.length != 3)
            throw new ErroneousCommandException("");
        SmartDevice d;
        try {
            d = getDeviceOrError(parts[1]);
        } catch (RuntimeException e) {
            return;
        }
        if (!(d instanceof SmartColorLamp)) {
            outputLines.add("ERROR: This device is not a smart color lamp!");
            return;
        }
        if (!parts[2].startsWith("0x"))
            throw new ErroneousCommandException("");
        int c = Integer.decode(parts[2]);
        if (c < 0 || c > 0xFFFFFF) {
            outputLines.add("ERROR: Color code value must be in range of 0x0-0xFFFFFF!");
            return;
        }
        SmartColorLamp lamp = (SmartColorLamp) d;
        lamp.setColorCode(parts[2]);
        lamp.setColorMode(true);
    }

    /**
     * Sets both the kelvin and brightness of a smart lamp at the same time.
     * For a color lamp, this switches it back to white (kelvin) mode.
     */
    public void setWhite(String[] parts) throws Exception {
        if (parts.length != 4)
            throw new ErroneousCommandException("");
        SmartDevice d;
        try {
            d = getDeviceOrError(parts[1]);
        } catch (RuntimeException e) {
            return;
        }
        if (!(d instanceof SmartLamp)) {
            outputLines.add("ERROR: This device is not a smart lamp!");
            return;
        }
        int k = Integer.parseInt(parts[2]);
        int b = Integer.parseInt(parts[3]);
        if (k < 2000 || k > 6500) {
            outputLines.add("ERROR: Kelvin value must be in range of 2000K-6500K!");
            return;
        }
        if (b < 0 || b > 100) {
            outputLines.add("ERROR: Brightness must be in range of 0%-100%!");
            return;
        }
        SmartLamp lamp = (SmartLamp) d;
        lamp.setKelvin(k);
        lamp.setBrightness(b);
        if (lamp instanceof SmartColorLamp) {
            ((SmartColorLamp) lamp).setColorMode(false);
        }
    }

    /**
     * Sets both the color code and brightness of a smart color lamp at the same
     * time.
     */
    public void setColor(String[] parts) throws Exception {
        if (parts.length != 4)
            throw new ErroneousCommandException("");
        SmartDevice d;
        try {
            d = getDeviceOrError(parts[1]);
        } catch (RuntimeException e) {
            return;
        }
        if (!(d instanceof SmartColorLamp)) {
            outputLines.add("ERROR: This device is not a smart color lamp!");
            return;
        }
        if (!parts[2].startsWith("0x"))
            throw new ErroneousCommandException("");
        int c = Integer.decode(parts[2]);
        int b = Integer.parseInt(parts[3]);
        if (c < 0 || c > 0xFFFFFF) {
            outputLines.add("ERROR: Color code value must be in range of 0x0-0xFFFFFF!");
            return;
        }
        if (b < 0 || b > 100) {
            outputLines.add("ERROR: Brightness must be in range of 0%-100%!");
            return;
        }
        SmartColorLamp lamp = (SmartColorLamp) d;
        lamp.setColorCode(parts[2]);
        lamp.setBrightness(b);
        lamp.setColorMode(true);
    }

    /**
     * Prints a report showing the current time and the status of all devices.
     */
    public void zReport(String[] parts) throws Exception {
        if (parts.length != 1)
            throw new ErroneousCommandException("");
        sortDevices();
        outputLines.add("Time is:\t" + formatter.format(currentTime));
        for (SmartDevice device : devices) {
            outputLines.add(device.toString());
        }
    }

    public SmartDevice findDevice(String name) {
        for (SmartDevice device : devices) {
            if (device.getName().equals(name)) {
                return device;
            }
        }
        return null;
    }

    /**
     * Sorts the devices in the system based on their switch times.
     * Devices with null switch times go to the end.
     */
    public void sortDevices() {
        devices.sort(null);
    }

    public static LocalDateTime getCurrentTime() {
        return currentTime;
    }
}

class ErroneousCommandException extends Exception {
    public ErroneousCommandException(String message) {
        super(message);
    }
}
