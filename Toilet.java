public class Toilet implements Inspectable {
    private final int toiletId;
    private String location;
    private boolean closedForInspection;
    private String lastInspectionResult;

    public Toilet(int toiletId, String location) {
        this.toiletId = toiletId;
        this.location = location;
        closedForInspection = false;
    }

    @Override
    public void startInspection() {
        // A restroom is closed to the public while it is inspected
        closedForInspection = true;
        System.out.println("[Restroom " + location + "] Inspection started, restroom closed");
    }

    @Override
    public void finishInspection() {
        // Reopen after inspection
        closedForInspection = false;
        System.out.println("[Restroom " + location + "] Inspection finished, reopened");
    }

    @Override
    public boolean isClosedForInspection() {
        return closedForInspection;
    }

    @Override
    public void recordInspectionResult(String result) {
        // Store the latest inspection result
        lastInspectionResult = result;
        System.out.println("[Restroom " + location + "] Inspection result: " + result);
    }

    @Override
    public String getLastInspectionResult() {
        return lastInspectionResult;
    }

    @Override
    public String toString() {
        return "Restroom{id=" + toiletId + ", location='" + location + "'}";
    }
}
