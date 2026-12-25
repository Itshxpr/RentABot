import java.util.ArrayList;
import java.util.Scanner;

public class Menu {
    private Scanner scanner;
    private DockMap dockMap;
    private ArrayList<Rental> rentals;

    public Menu() {
        this.scanner = new Scanner(System.in);
        this.dockMap = new DockMap();
        this.rentals = new ArrayList<Rental>();
    }

    public void run() {
        loadFile();

        boolean running = true;
        while (running) {
            printMainMenu();
            String input = scanner.nextLine().trim();

            if ("1".equals(input)) {
                rentRobot();
            } else if ("2".equals(input)) {
                dockMap.display();
            } else if ("3".equals(input)) {
                running = false;
            } else {
                System.out.println("Invalid menu choice. Please enter 1, 2, or 3.");
            }
        }
    }

    private void printMainMenu() {
        System.out.println("\n--- RentABot Main Menu ---");
        System.out.println("1. Rent a robot");
        System.out.println("2. Display the current dock map");
        System.out.println("3. Exit");
        System.out.print("Enter choice: ");
    }

    private void loadFile() {
        System.out.print("Enter pre-booked rentals filename: ");
        String fileName = scanner.nextLine().trim();
        RentalFileLoader loader = new RentalFileLoader(dockMap);
        rentals.addAll(loader.load(fileName));
    }

    private void rentRobot() {
        int option = 0;
        while (true) {
            System.out.println("Select rental option:");
            System.out.println("1. Remote Assist ($10)");
            System.out.println("2. Helper Bot ($25)");
            System.out.println("3. Deluxe Bot ($40)");
            System.out.println("4. Personal Butler Bot ($60)");
            System.out.println("0. Return to main menu");
            System.out.print("Enter option (0-4): ");

            String raw = scanner.nextLine().trim();
            if ("0".equals(raw)) {
                return;
            }
            if ("1".equals(raw) || "2".equals(raw) || "3".equals(raw) || "4".equals(raw)) {
                option = Integer.parseInt(raw);
                break;
            }
            System.out.println("Invalid option. Please enter 0-4.");
        }

        dockMap.display();

        if (option == 4) {
            try {
                dockMap.checkButlerFree();
            } catch (DockUnavailableException e) {
                System.out.println(e.getMessage());
                return;
            }
        } else if (dockMap.isFull(option)) {
            String fullLabel = optionNameFor(option);
            System.out.println(fullLabel + " is full.");
            return;
        }

        String promptAddOnName = addOnNameFor(option);
        boolean addOn = askYesNo("Add " + promptAddOnName + "? (yes/no): ");

        Rental createdRental = null;

        if (option == 2 || option == 3) {
            String dock = askAndRentDock(option);
            if (dock == null) {
                System.out.println("Rental canceled.");
                return;
            }
            if (option == 2) {
                createdRental = new HelperBotRental(addOn, dock);
            } else {
                createdRental = new DeluxeBotRental(addOn, dock);
            }
        } else if (option == 1) {
            try {
                dockMap.addRemote();
            } catch (DockUnavailableException e) {
                System.out.println(e.getMessage());
                return;
            }
            createdRental = new RemoteAssistRental(addOn);
        } else if (option == 4) {
            try {
                dockMap.rentButler();
            } catch (DockUnavailableException e) {
                System.out.println(e.getMessage());
                return;
            }
            createdRental = new ButlerBotRental(addOn);
        }

        if (createdRental != null) {
            rentals.add(createdRental);
            showPrice(createdRental);
        }
    }

    private boolean askYesNo(String prompt) {
        while (true) {
            System.out.print(prompt);
            String ans = scanner.nextLine().trim().toLowerCase();
            if ("yes".equals(ans)) {
                return true;
            }
            if ("no".equals(ans)) {
                return false;
            }
            System.out.println("Invalid input. Please enter yes or no.");
        }
    }

    private String askAndRentDock(int option) {
        String allowedMsg = (option == 2) ? "row B (B1-B5)" : "row A or C (A1-A5 or C1-C5)";
        while (true) {
            System.out.print("Enter dock (" + allowedMsg + ", or 0 to cancel): ");
            String label = scanner.nextLine().trim().toUpperCase();
            if ("0".equals(label)) {
                return null;
            }
            if (!dockMap.isAllowedDockForOption(option, label)) {
                System.out.println("Invalid dock for selected option. Expected " + allowedMsg + ".");
                continue;
            }
            try {
                dockMap.rentDock(label);
                return label;
            } catch (DockUnavailableException e) {
                System.out.println(e.getMessage() + " Please choose another dock.");
            }
        }
    }

    private void showPrice(Rental r) {
        System.out.println("Rental price: $" + r.getBasePrice());
        System.out.println("Optional add-on charge: $" + r.getAddOnCharge());
        System.out.println("Robot Insurance Fee: $" + r.getInsuranceFee());
        System.out.println("Final price: $" + r.calculatePrice());
    }

    private String optionNameFor(int option) {
        if (option == 1) {
            return "Remote Assist";
        }
        if (option == 2) {
            return "Helper Bot";
        }
        if (option == 3) {
            return "Deluxe Bot";
        }
        return "Personal Butler Bot";
    }

    private String addOnNameFor(int option) {
        if (option == 1) {
            return "Encouraging words";
        }
        if (option == 2) {
            return "Second chore per day";
        }
        if (option == 3) {
            return "Extra battery pack";
        }
        return "British accent";
    }
}
