public interface Inspectable {
    // Begin inspection: the facility becomes closed / unavailable
    void startInspection();
    // End inspection: the facility reopens
    void finishInspection();
    // Whether the facility is currently closed for inspection
    boolean isClosedForInspection();
    // Store the latest inspection result
    void recordInspectionResult(String result);
    // Return the latest inspection result
    String getLastInspectionResult();
}
