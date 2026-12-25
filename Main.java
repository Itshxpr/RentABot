/*
 * Phase 1 to Phase 2 design adjustments:
 * - Consolidated option availability/full checks cleanly in DockMap while keeping
 *   checkButlerFree() throwing DockUnavailableException for Option 4.
 * - Ensured all classes and methods follow Java 11 rules with no package statement.
 */
public class Main {
    public static void main(String[] args) {
        Menu menu = new Menu();
        menu.run();
    }
}
