public class Show extends AbstractAttraction {
    public Show(String attractionId, String name, int maxVisitorsPerCycle) {
        super(attractionId, name, maxVisitorsPerCycle);
    }

    @Override
    public String getRunRejectReason() {
        // A show only requires an operator; it can run with an empty queue
        if (getOperator() == null) {
            return "Missing operator";
        }
        return null;
    }
}
