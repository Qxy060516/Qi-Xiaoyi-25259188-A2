import java.util.*;

public abstract class AbstractAttraction {
    private final String attractionId;
    private String name;
    private int maxVisitorsPerCycle;
    private Staff operator;
    private int cycleCount;

    // FIFO queue of visitors waiting for the next cycle
    protected Queue<Visitor> waitingQueue;
    // Visitors already served, kept in insertion order
    protected List<Visitor> servedHistory;

    public AbstractAttraction(String attractionId, String name, int maxVisitorsPerCycle) {
        this.attractionId = attractionId;
        this.name = name;
        this.maxVisitorsPerCycle = maxVisitorsPerCycle;
        this.cycleCount = 0;
        waitingQueue = new LinkedList<>();
        servedHistory = new ArrayList<>();
    }

    // Attach an operator; some attractions cannot run without one
    public void assignOperator(Staff op) {
        this.operator = op;
        System.out.println("[Attraction " + name + "] Operator assigned: " + op);
    }

    public void removeOperator() {
        System.out.println("[Attraction " + name + "] Operator removed: " + operator);
        this.operator = null;
    }

    public Staff getOperator() {
        return operator;
    }

    public void addVisitorToQueue(Visitor v) {
        // Enqueue at the tail (FIFO)
        waitingQueue.offer(v);
        System.out.println("[Waiting Queue][" + name + "] Visitor joined queue: " + v);
    }

    public Visitor getNextWaitingVisitor() {
        // Dequeue from the head; null means the queue was empty
        Visitor v = waitingQueue.poll();
        if (v != null) {
            System.out.println("[Waiting Queue][" + name + "] Took the next waiting visitor: " + v);
        }
        return v;
    }

    public void printWaitingQueue() {
        System.out.println("\n[" + name + "] Current waiting queue (" + waitingQueue.size() + " people):");
        for (Visitor v : waitingQueue) {
            System.out.println("   " + v);
        }
    }

    public void addToHistory(Visitor v) {
        // Append every served visitor to the history
        servedHistory.add(v);
        System.out.println("[Ride History][" + name + "] Recorded served visitor: " + v);
    }

    public boolean visitorInHistory(Visitor v) {
        return servedHistory.contains(v);
    }

    public int getHistoryCount() {
        return servedHistory.size();
    }

    public void printHistoryOrderByAge() {
        // Sort a copy so the stored history keeps its original order
        List<Visitor> copy = new ArrayList<>(servedHistory);
        Collections.sort(copy); // natural order defined by Visitor.compareTo (age)
        System.out.println("\n[" + name + "] Ride history [sorted by age]:");
        for (Visitor v : copy) {
            System.out.println(v);
        }
    }

    public void printHistoryOrderByNameThenFastPass() {
        List<Visitor> copy = new ArrayList<>(servedHistory);
        // Primary key: name; tie-breaker: fast-pass holders first (false < true)
        Collections.sort(copy, new Comparator<Visitor>() {
            @Override
            public int compare(Visitor v1, Visitor v2) {
                int nameCompare = v1.getName().compareTo(v2.getName());
                if (nameCompare != 0) {
                    return nameCompare;
                }
                return Boolean.compare(v1.isHasFastPass(), v2.isHasFastPass());
            }
        });
        System.out.println("\n[" + name + "] Ride history [sorted by name, then fast pass]:");
        for (Visitor v : copy) {
            System.out.println(v);
        }
    }

    // Return null if the attraction can run, otherwise the reason it cannot
    public abstract String getRunRejectReason();

    public void runCycle() {
        // Let subclasses veto this cycle (no operator, closed, empty queue...)
        String rejectMsg = getRunRejectReason();
        if (rejectMsg != null) {
            System.out.println("\n[" + name + "] Cannot run this cycle, reason: " + rejectMsg);
            return;
        }

        List<Visitor> batch = new ArrayList<>();
        // Serve at most "maxVisitorsPerCycle", and never more than the queue holds
        int takeAmount = Math.min(maxVisitorsPerCycle, waitingQueue.size());
        // Move the batch from the queue into the history
        for (int i = 0; i < takeAmount; i++) {
            Visitor v = getNextWaitingVisitor();
            if (v != null) {
                batch.add(v);
                addToHistory(v);
            }
        }
        cycleCount++;

        System.out.println("\n==== [" + name + "] One cycle completed ====");
        System.out.println("Visitors served this cycle: " + batch);
        System.out.println("Attraction total cycles: " + cycleCount);
    }

    public String getAttractionId() {
        return attractionId;
    }

    public String getName() {
        return name;
    }

    public int getCycleCount() {
        return cycleCount;
    }

    // Used when restoring a saved cycle count from file
    public void setCycleCount(int cycleCount) {
    this.cycleCount = cycleCount;
}

    public int getMaxVisitorsPerCycle() {
        return maxVisitorsPerCycle;
    }

    public Queue<Visitor> getWaitingQueue() {
        return waitingQueue;
    }

    public List<Visitor> getServedHistory() {
        return servedHistory;
    }

    @Override
    public String toString() {
        return "Attraction{id=" + attractionId + ", name='" + name + "', cyclesRun=" + cycleCount + "}";
    }
}
