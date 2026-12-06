import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class AssignmentTwo {
    private static ThemePark park;
    private static Scanner scanner;
    private static Staff mike;
    private static Staff lisa;
    private static Visitor lucy;
    private static Visitor mark;
    private static Visitor tom;
    private static Ride rollerCoaster;
    private static Show parade;
    private static Toilet mainToilet;

    public static void main(String[] args) throws InterruptedException {
        scanner = new Scanner(System.in);
        park = new ThemePark();
        // Create the shared staff / visitor / attraction objects used by both modes
        initBaseObjects();

        // Main menu loop: 1 = run demo parts, 2 = interactive mode, 0 = exit
        boolean mainLoop = true;
        while (mainLoop) {
            System.out.println("\n==================== Theme Park Main Menu ====================");
            System.out.println("1 -> Run Part1 ~ Part8 demo");
            System.out.println("2 -> Enter interactive mode");
            System.out.println("0 -> Exit program");
            System.out.print("Please enter your choice: ");
            String input = scanner.nextLine().trim();
            switch (input) {
                case "1":
                    runOriginalPart1ToPart8();
                    break;
                case "2":
                    interactiveConsoleMode();
                    break;
                case "0":
                    mainLoop = false;
                    System.out.println("Program terminated, exiting.");
                    break;
                default:
                    System.out.println("Invalid input, please enter 0 / 1 / 2");
            }
        }
        scanner.close();
    }

    private static void initBaseObjects() {
        mike = new Staff("001", "Mike", 30, "Ride Operator");
        lisa = new Staff("002", "Lisa", 26, "Parade Host");
        lucy = new Visitor(1, "Lucy", 18, true);
        mark = new Visitor(2, "Mark", 22, false);
        tom = new Visitor(3, "Tom", 12, false);

        rollerCoaster = new Ride("01", "Roller Coaster", 2);
        parade = new Show("02", "Parade", 4);
        mainToilet = new Toilet(03, "Main Plaza Restroom");

    }

    private static void runOriginalPart1ToPart8() throws InterruptedException {
        Staff mike = new Staff("001", "Mike", 30, "Ride Operator");
        Staff lisa = new Staff("002", "Lisa", 26, "Parade Host");
        Visitor lucy = new Visitor(1, "Lucy", 18, true);
        Visitor mark = new Visitor(2, "Mark", 22, false);
        Visitor tom = new Visitor(3, "Tom", 12, false);
        System.out.println(lisa);
        System.out.println(lucy);
        System.out.println(mark);
        System.out.println(tom);
        List<Visitor> visitorList = new ArrayList<>();
        visitorList.add(lucy);
        visitorList.add(mark);
        visitorList.add(tom);
        // Part 1: sort visitors by age using Comparable
        Collections.sort(visitorList);
        System.out.println("Visitors sorted by age:");
        for (Visitor v : visitorList) {
            System.out.println(v);
        }
        System.out.println("\n========== Part 2: Attractions and Inspectable Facilities ==========");
        Ride rollerCoaster = new Ride("01", "Roller Coaster", 2);
        Show parade = new Show("02", "Parade", 4);
        Toilet mainToilet = new Toilet(03, "Main Plaza Restroom");
        // Part 2: attach operators, then have staff inspect inspectable facilities
        rollerCoaster.assignOperator(mike);
        parade.assignOperator(lisa);
        mike.performInspection(rollerCoaster, "All mechanical parts are normal");
        mike.performInspection(mainToilet, "Restroom facilities have been cleaned");
        System.out.println("\n========== Part 3: Waiting Queue ==========");
        // Part 3: visitors join the queue, then the head of the queue is served
        rollerCoaster.addVisitorToQueue(lucy);
        rollerCoaster.addVisitorToQueue(mark);
        rollerCoaster.addVisitorToQueue(tom);
        rollerCoaster.printWaitingQueue();
        rollerCoaster.getNextWaitingVisitor();
        rollerCoaster.printWaitingQueue();
        System.out.println("\n========== Part 4: Ride History ==========");
        // Part 4: record served visitors, then inspect / sort the history
        rollerCoaster.addToHistory(lucy);
        rollerCoaster.addToHistory(mark);
        rollerCoaster.addToHistory(tom);
        System.out.println("Does the record contain visitor Lucy? " + rollerCoaster.visitorInHistory(lucy));
        System.out.println("Total number of history records: " + rollerCoaster.getHistoryCount());
        rollerCoaster.printHistoryOrderByAge();
        rollerCoaster.printHistoryOrderByNameThenFastPass();
        System.out.println("\n========== Part 5: Run Attraction Cycles ==========");
        // Part 5: reset state, then run several cycles (including rejection cases)
        rollerCoaster.getWaitingQueue().clear();
        rollerCoaster.getServedHistory().clear();
        parade.getWaitingQueue().clear();
        parade.getServedHistory().clear();
        rollerCoaster.addVisitorToQueue(lucy);
        rollerCoaster.addVisitorToQueue(mark);
        rollerCoaster.addVisitorToQueue(tom);
        System.out.println("[Roller Coaster Queue Before Run]");
        rollerCoaster.printWaitingQueue();
        rollerCoaster.runCycle();
        rollerCoaster.runCycle();
        rollerCoaster.runCycle();
        System.out.println("Roller Coaster current total cycles: " + rollerCoaster.getCycleCount());
        System.out.println("\n>>> Parade: queue is empty, still executing one cycle:");
        parade.runCycle();
        System.out.println("Parade current total cycles: " + parade.getCycleCount());
        System.out.println("\n>>> Triggering Roller Coaster inspection state:");
        rollerCoaster.startInspection();
        rollerCoaster.runCycle();
        rollerCoaster.finishInspection();
        System.out.println("\n[Queue and History After Run]");
        rollerCoaster.printWaitingQueue();
        rollerCoaster.printHistoryOrderByAge();
        System.out.println("\n========== Part 6: Park-Wide Management ==========");
        // Part 6: park-wide lookup and aggregate statistics
        ThemePark park = new ThemePark();
        park.registerAttraction(rollerCoaster);
        park.registerAttraction(parade);
        AbstractAttraction found = park.getAttractionById("01");
        System.out.println("Found attraction: " + found);
        park.printEachAttractionServeCount();
        int distinctVisitors = park.getDistinctVisitorCountParkWide();
        System.out.println("Total distinct visitors park-wide = " + distinctVisitors);
        System.out.println("\n========== Part 7: Data Backup and File Restore (New Validation + Exception Tests) ==========");
        // Part 7: save to file, restore into a fresh park, then exercise error paths
        String saveFile = "park_save.csv";
        park.registerStaffForRestore(mike);
        park.registerStaffForRestore(lisa);
        boolean saveOk = park.saveParkToFile(saveFile);
        System.out.println("Save result: " + (saveOk ? "Success" : "Failure"));
        ThemePark restoredPark = new ThemePark();
        restoredPark.registerStaffForRestore(mike);
        restoredPark.registerStaffForRestore(lisa);
        boolean loadOk = restoredPark.loadParkFromFile(saveFile);
        System.out.println("Load result: " + (loadOk ? "Success" : "Failure"));
        System.out.println("\n---------- Verify Restored Park ----------");
        AbstractAttraction restoredCoaster = restoredPark.getAttractionById("01");
        AbstractAttraction restoredParade = restoredPark.getAttractionById("02");
        if (restoredCoaster != null) {
            System.out.println("Roller Coaster restore verification:");
            System.out.println("  Operator: " + restoredCoaster.getOperator());
            System.out.println("  Queue size: " + restoredCoaster.getWaitingQueue().size());
            System.out.println("  History size: " + restoredCoaster.getServedHistory().size());
            System.out.println("  Total cycles: " + restoredCoaster.getCycleCount());
        }
        if (restoredParade != null) {
            System.out.println("Parade restore verification:");
            System.out.println("  Operator: " + restoredParade.getOperator());
            System.out.println("  Queue size: " + restoredParade.getWaitingQueue().size());
            System.out.println("  History size: " + restoredParade.getServedHistory().size());
            System.out.println("  Total cycles: " + restoredParade.getCycleCount());
        }
        System.out.println("\n---------- Test: Load nonexistent file ----------");
        ThemePark testMissing = new ThemePark();
        testMissing.loadParkFromFile("no_such_file.csv");
        System.out.println("\n---------- Test: Load corrupted file broken.csv ----------");
        ThemePark testBroken = new ThemePark();
        testBroken.registerStaffForRestore(mike);
        testBroken.registerStaffForRestore(lisa);
        testBroken.loadParkFromFile("broken.csv");
        System.out.println("\n========== Part 8: Run Multiple Attractions Concurrently ==========");
        // Part 8: run multiple attractions concurrently on separate threads
        rollerCoaster.addVisitorToQueue(lucy);
        parade.addVisitorToQueue(mark);
        park.runAttractionsConcurrently();
        System.out.println("Park-wide total served visitors (thread-safe statistics): " + park.getParkWideTotalServed());
    }

    private static void interactiveConsoleMode() {
        // Separate park instance so interactive mode does not disturb the demo state
        ThemePark interactivePark = new ThemePark();
        interactivePark.registerAttraction(rollerCoaster);
        interactivePark.registerAttraction(parade);
        interactivePark.registerStaffForRestore(mike);
        interactivePark.registerStaffForRestore(lisa);

        List<Visitor> interactiveVisitors = new ArrayList<>();
        interactiveVisitors.add(lucy);
        interactiveVisitors.add(mark);
        interactiveVisitors.add(tom);

        boolean interLoop = true;
        while (interLoop) {
            System.out.println("\n-------- Interactive Operation Menu --------");
            System.out.println("1. View staff & visitor information");
            System.out.println("2. Add a new visitor");
            System.out.println("3. Staff performs facility inspection (Ride / Toilet)");
            System.out.println("4. Add a visitor to an attraction waiting queue");
            System.out.println("5. View current waiting queue of an attraction");
            System.out.println("6. Run one cycle of an attraction");
            System.out.println("7. View total cycles of an attraction");
            System.out.println("8. Save park data backup to file");
            System.out.println("9. Return to main menu");
            System.out.print("Please enter option number: ");
            String opt = scanner.nextLine().trim();
            switch (opt) {
                case "1":
                    printPeopleInfo(interactiveVisitors);
                    break;
                case "2":
                    addNewVisitor(interactiveVisitors);
                    break;
                case "3":
                    runInspection();
                    break;
                case "4":
                    addVisitorToAttractionQueue(interactivePark, interactiveVisitors);
                    break;
                case "5":
                    printAttractionQueue(interactivePark);
                    break;
                case "6":
                    runSingleCycle(interactivePark);
                    break;
                case "7":
                    printCycleCount(interactivePark);
                    break;
                case "8":
                    boolean ok = interactivePark.saveParkToFile("park_save.csv");
                    System.out.println(ok ? "✅ File backup succeeded: park_save.csv" : "❌ Backup failed");
                    break;
                case "9":
                    interLoop = false;
                    System.out.println("Exiting interactive mode, returning to main menu");
                    break;
                default:
                    System.out.println("Invalid option, please enter 1-9");
            }
        }
    }

    private static void printPeopleInfo(List<Visitor> visitorList) {
        System.out.println("\n-----Staff-----");
        System.out.println(mike);
        System.out.println(lisa);
        System.out.println("\n-----Visitor List-----");
        for (Visitor v : visitorList) {
            System.out.println(v);
        }
    }

    private static void addNewVisitor(List<Visitor> visitorList) {
        try {
            // Read numeric fields with parsing; any bad number jumps to the catch block
            System.out.print("Enter visitor id (int): ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Enter visitor name: ");
            String name = scanner.nextLine().trim();
            System.out.print("Enter visitor age (int): ");
            int age = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Has fast pass true/false: ");
            boolean fp = Boolean.parseBoolean(scanner.nextLine().trim());
            Visitor newV = new Visitor(id, name, age, fp);
            visitorList.add(newV);
            System.out.println("✅ Added successfully: " + newV);
            System.out.println("\n-----Current Visitor List-----");
            for (Visitor v : visitorList) {
                System.out.println(v);
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid number format!");
        }
    }

    private static void runInspection() {
        System.out.print("Enter inspecting staff ID (001/002): ");
        String sid = scanner.nextLine().trim();
        System.out.print("Enter facility ID (01 Roller Coaster / 02 Parade / 03 Main Plaza Restroom): ");
        String fid = scanner.nextLine().trim();

        // Resolve the staff by id
        Staff worker = null;
        if ("001".equals(sid)) worker = mike;
        if ("002".equals(sid)) worker = lisa;
        if (worker == null) {
            System.out.println("❌ Staff not found");
            return;
        }

        // Only Ride and Toilet are Inspectable; a Show is intentionally rejected
        Inspectable target = null;
        if ("01".equals(fid)) target = rollerCoaster;
        if ("03".equals(fid)) target = mainToilet;
        if (target == null) {
            System.out.println("❌ This ID is not an inspectable facility (Parade Show is not inspectable)");
            return;
        }

        worker.performInspection(target, "Done");
    }

    private static void addVisitorToAttractionQueue(ThemePark park, List<Visitor> visitorList) {
        System.out.print("Attraction ID (01 = Roller Coaster, 02 = Parade): ");
        String aid = scanner.nextLine().trim();
        System.out.print("Visitor ID: ");
        int vid;
        try {
            vid = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("❌ ID must be a number");
            return;
        }
        AbstractAttraction att = park.getAttractionById(aid);
        if (att == null) {
            System.out.println("❌ Attraction not found");
            return;
        }
        // Find the visitor object with the given id
        Visitor foundV = null;
        for (Visitor v : visitorList) {
            if (v.getId() == vid) {
                foundV = v;
                break;
            }
        }
        if (foundV == null) {
            System.out.println("❌ Visitor not found");
            return;
        }
        att.addVisitorToQueue(foundV);
        System.out.println("✅ Visitor successfully added to waiting queue");
    }

    private static void printAttractionQueue(ThemePark park) {
        System.out.print("Attraction ID (01/02): ");
        String aid = scanner.nextLine().trim();
        AbstractAttraction att = park.getAttractionById(aid);
        if (att == null) {
            System.out.println("❌ Attraction not found");
            return;
        }
        att.printWaitingQueue();
    }

    private static void runSingleCycle(ThemePark park) {
        System.out.print("Attraction ID (01/02): ");
        String aid = scanner.nextLine().trim();
        AbstractAttraction att = park.getAttractionById(aid);
        if (att == null) {
            System.out.println("❌ Attraction not found");
            return;
        }
        att.runCycle();
        System.out.println("✅ One runCycle call completed");
    }

    private static void printCycleCount(ThemePark park) {
        System.out.print("Attraction ID (01/02): ");
        String aid = scanner.nextLine().trim();
        AbstractAttraction att = park.getAttractionById(aid);
        if (att == null) {
            System.out.println("❌ Attraction not found");
            return;
        }
        System.out.println("Attraction total cycles = " + att.getCycleCount());
    }
}
