public class Ride extends AbstractAttraction implements Inspectable {
    private boolean closedForInspection;
    private String lastInspectionResult;

    public Ride(String attractionId, String name, int maxVisitorsPerCycle) {
        super(attractionId, name, maxVisitorsPerCycle);
        closedForInspection = false;
    }

    @Override
    public String getRunRejectReason() {
        // A ride needs an operator, must be open, and must have someone waiting
        if (getOperator() == null) {
            return "Missing operator";
        }
        if (isClosedForInspection()) {
            return "Attraction is closed for inspection";
        }
        if (getWaitingQueue().isEmpty()) {
            return "Waiting queue is empty, no visitors";
        }
        return null;
    }

    @Override
    public void startInspection() {
        // Close the ride while it is being inspected
        closedForInspection = true;
        System.out.println("[Ride " + getName() + "] Safety inspection started, facility closed and unavailable");
    }

    @Override
    public void finishInspection() {
        // Reopen the ride after inspection
        closedForInspection = false;
        System.out.println("[Ride " + getName() + "] Safety inspection finished, facility reopened");
    }

    @Override
    public boolean isClosedForInspection() {
        return closedForInspection;
    }

    @Override
    public void recordInspectionResult(String result) {
        // Keep the latest inspection result
        lastInspectionResult = result;
        System.out.println("[Ride " + getName() + "] Inspection result saved: " + result);
    }

    @Override
    public String getLastInspectionResult() {
        return lastInspectionResult;
    }
}
