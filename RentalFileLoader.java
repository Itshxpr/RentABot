import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class RentalFileLoader {
    private DockMap dockMap;
    private int accepted;
    private int skipped;

    public RentalFileLoader(DockMap dockMap) {
        this.dockMap = dockMap;
        this.accepted = 0;
        this.skipped = 0;
    }

    public int getAccepted() {
        return accepted;
    }

    public int getSkipped() {
        return skipped;
    }

    public List<Rental> load(String fileName) {
        List<Rental> loaded = new ArrayList<Rental>();
        accepted = 0;
        skipped = 0;

        String cleanName = (fileName == null) ? "" : fileName.trim();
        BufferedReader reader = null;

        try {
            reader = new BufferedReader(new FileReader(cleanName));
            String line;
            int lineNumber = 0;

            while (true) {
                try {
                    line = reader.readLine();
                } catch (IOException e) {
                    System.out.println("Error reading file partway through: " + e.getMessage());
                    break;
                }

                if (line == null) {
                    break;
                }

                lineNumber++;
                if (line.trim().isEmpty()) {
                    skipped++;
                    System.out.println("Line " + lineNumber + " skipped: blank line.");
                    continue;
                }

                try {
                    Rental rental = createRental(line);
                    loaded.add(rental);
                    accepted++;
                } catch (InvalidTierException e) {
                    skipped++;
                    System.out.println("Line " + lineNumber + " skipped: " + e.getMessage());
                } catch (DockUnavailableException e) {
                    skipped++;
                    System.out.println("Line " + lineNumber + " skipped: " + e.getMessage());
                } catch (IllegalArgumentException e) {
                    skipped++;
                    System.out.println("Line " + lineNumber + " skipped: " + e.getMessage());
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("File not found (" + cleanName + "). Starting with no pre-booked rentals.");
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException ignored) {
                }
            }
        }

        System.out.println("Loaded rentals summary: " + accepted + " accepted, " + skipped + " skipped.");
        return loaded;
    }

    private Rental createRental(String line) throws InvalidTierException, DockUnavailableException {
        String[] parts = line.split(",", -1);
        if (parts.length != 3) {
            throw new IllegalArgumentException("Expected 3 comma-separated fields, found " + parts.length + ".");
        }

        String tier = parts[0].trim().toUpperCase();
        String addOnStr = parts[1].trim().toLowerCase();
        String dockField = parts[2].trim().toUpperCase();

        if (tier.isEmpty() || addOnStr.isEmpty() || dockField.isEmpty()) {
            throw new IllegalArgumentException("Record contains an empty field.");
        }

        boolean addOn;
        if ("yes".equals(addOnStr)) {
            addOn = true;
        } else if ("no".equals(addOnStr)) {
            addOn = false;
        } else {
            throw new IllegalArgumentException("Invalid add-on value: " + parts[1].trim());
        }

        if ("REMOTE".equals(tier)) {
            if (!"-".equals(dockField)) {
                throw new IllegalArgumentException("REMOTE rental must use '-' for dock.");
            }
            dockMap.addRemote();
            return new RemoteAssistRental(addOn);
        }

        if ("HELPER".equals(tier)) {
            if (!dockMap.isAllowedDockForOption(2, dockField)) {
                throw new IllegalArgumentException("HELPER dock must be in row B (B1-B5), got: " + parts[2].trim());
            }
            dockMap.rentDock(dockField);
            return new HelperBotRental(addOn, dockField);
        }

        if ("DELUXE".equals(tier)) {
            if (!dockMap.isAllowedDockForOption(3, dockField)) {
                throw new IllegalArgumentException("DELUXE dock must be in row A or C, got: " + parts[2].trim());
            }
            dockMap.rentDock(dockField);
            return new DeluxeBotRental(addOn, dockField);
        }

        if ("BUTLER".equals(tier)) {
            if (!"-".equals(dockField)) {
                throw new IllegalArgumentException("BUTLER rental must use '-' for dock.");
            }
            dockMap.rentButler();
            return new ButlerBotRental(addOn);
        }

        throw new InvalidTierException("Unsupported tier: " + parts[0].trim());
    }
}
