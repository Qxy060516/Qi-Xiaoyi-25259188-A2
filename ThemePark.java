import java.io.*;
import java.util.*;

public class ThemePark {
    // All attractions keyed by their id
    private final Map<String, AbstractAttraction> attractionMap;
    private int parkWideTotalServed;
    // Staff pool: look up staff objects by staffId on load, registered from main
    private final Map<String, Staff> staffPool;

    public ThemePark() {
        attractionMap = new HashMap<>();
        staffPool = new HashMap<>();
        parkWideTotalServed = 0;
    }

    // Pre-register all staff from outside, so operators can be restored on load
    public void registerStaffForRestore(Staff s) {
        staffPool.put(s.getStaffId(), s);
    }

    public void registerAttraction(AbstractAttraction att) {
        // Register under its id so it can be looked up later
        attractionMap.put(att.getAttractionId(), att);
        System.out.println("[Theme Park] Registered attraction: " + att);
    }

    public AbstractAttraction getAttractionById(String id) {
        AbstractAttraction a = attractionMap.get(id);
        System.out.println("[Theme Park] Looking up attraction by id=" + id + ", result: " + a);
        return a;
    }

    public void printEachAttractionServeCount() {
        // Report served count and cycle count for every registered attraction
        for (Map.Entry<String, AbstractAttraction> entry : attractionMap.entrySet()) {
            AbstractAttraction att = entry.getValue();
            System.out.println("[Park Statistics] " + att.getName()
                    + " total served = " + att.getServedHistory().size()
                    + ", total cycles = " + att.getCycleCount());
        }
    }

    public int getDistinctVisitorCountParkWide() {
        // A Set removes duplicates via Visitor.equals/hashCode (id-based), giving distinct visitors
        Set<Visitor> allUniqueVisitors = new HashSet<>();
        for (AbstractAttraction att : attractionMap.values()) {
            allUniqueVisitors.addAll(att.getServedHistory());
        }
        return allUniqueVisitors.size();
    }

    /**
     * Save: ATTR adds cycleCount + operatorStaffId
     */
    public boolean saveParkToFile(String filePath) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
            // Header marks the expected save-file format
            pw.println("PARK_SAVE_FILE");
            for (AbstractAttraction att : attractionMap.values()) {
                Staff op = att.getOperator();
                String opId = (op == null) ? "" : op.getStaffId();
                // ATTR;id;name;maxPerCycle;type;cycleCount;operatorId
                pw.println("ATTR;" + att.getAttractionId() + ";" + att.getName() + ";"
                        + att.getMaxVisitorsPerCycle() + ";"
                        + (att instanceof Ride ? "RIDE" : "SHOW") + ";"
                        + att.getCycleCount() + ";" + opId);

                // One "Q" line per visitor still waiting in the queue
                for (Visitor v : att.getWaitingQueue()) {
                    pw.println("Q;" + v.getId() + ";" + v.getName() + ";" + v.getAge() + ";" + v.isHasFastPass());
                }
                // One "H" line per visitor already served
                for (Visitor v : att.getServedHistory()) {
                    pw.println("H;" + v.getId() + ";" + v.getName() + ";" + v.getAge() + ";" + v.isHasFastPass());
                }
            }
            System.out.println("[✅Park Data Backup] Saved successfully, file path: " + filePath);
            return true;
        } catch (IOException e) {
            System.err.println("[❌Park Backup Error] Failed to save file: " + e.getMessage());
            return false;
        }
    }

    /**
     * Load: fault-tolerant, skip a single bad line; try-with-resources closes streams automatically;
     * restores cycles + operator
     */
    public boolean loadParkFromFile(String filePath) {
        File f = new File(filePath);
        if (!f.exists()) {
            System.err.println("[❌Park Restore Error] File does not exist: " + filePath);
            return false;
        }
        // Start from an empty park; "currentAtt" receives the Q/H lines that follow an ATTR line
        attractionMap.clear();
        AbstractAttraction currentAtt = null;
        int badLineCount = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                // Skip blank lines before parsing
                if (line.isBlank()) continue;
                String[] parts = line.split(";");
                try {
                    if (parts[0].equals("ATTR")) {
                        // ATTR;aid;name;max;type;cycle;opId
                        String aid = parts[1];
                        String name = parts[2];
                        int maxCycle = Integer.parseInt(parts[3]);
                        String type = parts[4];
                        int savedCycle = Integer.parseInt(parts[5]);
                        String opId = parts[6];

                        // Rebuild the concrete subclass from the saved type marker
                        AbstractAttraction newAtt;
                        if (type.equals("RIDE")) {
                            newAtt = new Ride(aid, name, maxCycle);
                        } else {
                            newAtt = new Show(aid, name, maxCycle);
                        }
                        // Reflection won't work, so we add setCycleCount to AbstractAttraction
                        newAtt.setCycleCount(savedCycle);
                        if (!opId.isBlank() && staffPool.containsKey(opId)) {
                            newAtt.assignOperator(staffPool.get(opId));
                        }
                        registerAttraction(newAtt);
                        currentAtt = newAtt;
                    } else if (parts[0].equals("Q") && currentAtt != null) {
                        int vid = Integer.parseInt(parts[1]);
                        String vname = parts[2];
                        int vage = Integer.parseInt(parts[3]);
                        boolean fp = Boolean.parseBoolean(parts[4]);
                        Visitor v = new Visitor(vid, vname, vage, fp);
                        currentAtt.addVisitorToQueue(v);
                    } else if (parts[0].equals("H") && currentAtt != null) {
                        int vid = Integer.parseInt(parts[1]);
                        String vname = parts[2];
                        int vage = Integer.parseInt(parts[3]);
                        boolean fp = Boolean.parseBoolean(parts[4]);
                        Visitor v = new Visitor(vid, vname, vage, fp);
                        currentAtt.addToHistory(v);
                    }
                // Malformed line: count it and continue with the next line
                } catch (NumberFormatException | ArrayIndexOutOfBoundsException ex) {
                    badLineCount++;
                    System.err.println("[⚠️Restore Warning] Corrupted line skipped >> " + line + " reason: " + ex.getMessage());
                }
            }
            System.out.println("[✅Park Data Restore] File read complete, total corrupted lines skipped: " + badLineCount);
            return true;
        } catch (IOException e) {
            System.err.println("[❌Park Restore Error] File IO exception: " + e.getMessage());
            return false;
        }
    }

    // synchronized: worker threads update the shared total safely
    public synchronized void addToParkWideTotal(int amount) {
        parkWideTotalServed += amount;
    }

    public synchronized int getParkWideTotalServed() {
        return parkWideTotalServed;
    }

    public void runAttractionsConcurrently() throws InterruptedException {
        // One thread per attraction, each running a single cycle
        List<Thread> threadList = new ArrayList<>();
        for (final AbstractAttraction att : attractionMap.values()) {
            Thread t = new Thread() {
                @Override
                public void run() {
                    att.runCycle();
                    addToParkWideTotal(att.getServedHistory().size());
                }
            };
            threadList.add(t);
            t.start();
        }
        // Wait for every thread to finish before reporting totals
        for (Thread t : threadList) {
            t.join();
        }
        System.out.println("\n[Concurrent Run] All attraction threads have finished");
    }
}
