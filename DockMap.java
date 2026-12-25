public class DockMap {
    private static final int ROWS = 3;
    private static final int COLS = 5;
    private static final int MAX_REMOTE = 100;

    // Row 0 = C, Row 1 = B, Row 2 = A
    private boolean[][] docks;
    private boolean butlerRented;
    private int remoteCount;

    public DockMap() {
        this.docks = new boolean[ROWS][COLS];
        this.butlerRented = false;
        this.remoteCount = 0;
    }

    public boolean isValidDock(String label) {
        if (label == null) {
            return false;
        }
        String clean = label.trim().toUpperCase();
        if (clean.length() != 2) {
            return false;
        }
        char row = clean.charAt(0);
        char col = clean.charAt(1);
        return (row == 'A' || row == 'B' || row == 'C') && (col >= '1' && col <= '5');
    }

    public boolean isAllowedDockForOption(int option, String label) {
        if (!isValidDock(label)) {
            return false;
        }
        char row = label.trim().toUpperCase().charAt(0);
        if (option == 2) {
            return row == 'B';
        }
        if (option == 3) {
            return row == 'A' || row == 'C';
        }
        return false;
    }

    private int rowIndex(char row) {
        if (row == 'C') {
            return 0;
        }
        if (row == 'B') {
            return 1;
        }
        return 2;
    }

    public void rentDock(String label) throws DockUnavailableException {
        if (!isValidDock(label)) {
            throw new IllegalArgumentException("Invalid dock label: " + label);
        }
        String clean = label.trim().toUpperCase();
        int r = rowIndex(clean.charAt(0));
        int c = clean.charAt(1) - '1';
        if (docks[r][c]) {
            throw new DockUnavailableException("Dock " + clean + " is already rented.");
        }
        docks[r][c] = true;
    }

    public void checkButlerFree() throws DockUnavailableException {
        if (butlerRented) {
            throw new DockUnavailableException("Personal Butler Bot is already rented.");
        }
    }

    public void rentButler() throws DockUnavailableException {
        checkButlerFree();
        butlerRented = true;
    }

    public void addRemote() throws DockUnavailableException {
        if (remoteCount >= MAX_REMOTE) {
            throw new DockUnavailableException("Remote Assist is full (" + MAX_REMOTE + "/" + MAX_REMOTE + ").");
        }
        remoteCount++;
    }

    public boolean isFull(int option) {
        if (option == 1) {
            return remoteCount >= MAX_REMOTE;
        }
        if (option == 2) {
            for (int c = 0; c < COLS; c++) {
                if (!docks[1][c]) {
                    return false;
                }
            }
            return true;
        }
        if (option == 3) {
            for (int c = 0; c < COLS; c++) {
                if (!docks[0][c] || !docks[2][c]) {
                    return false;
                }
            }
            return true;
        }
        if (option == 4) {
            return butlerRented;
        }
        return false;
    }

    public void display() {
        System.out.println(formatRow(0, 'C', false));
        System.out.println(formatRow(1, 'B', true));
        System.out.println(formatRow(2, 'A', false));
        System.out.println("Remote Assist rentals:");
        System.out.println(remoteCount + " / " + MAX_REMOTE);
    }

    private String formatRow(int rowIdx, char rowChar, boolean includeButler) {
        StringBuilder sb = new StringBuilder();
        if (includeButler) {
            sb.append(butlerRented ? "[X]" : "[P]").append(" ");
        } else {
            sb.append("    ");
        }
        for (int c = 0; c < COLS; c++) {
            if (docks[rowIdx][c]) {
                sb.append("[XX]");
            } else {
                sb.append("[").append(rowChar).append(c + 1).append("]");
            }
            if (c < COLS - 1) {
                sb.append(" ");
            }
        }
        return sb.toString();
    }
}
