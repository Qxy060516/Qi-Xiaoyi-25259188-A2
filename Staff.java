public class Staff {
    private final String staffId;
    private String staffName;
    private int age;
    private String role;

    public Staff(String staffId, String staffName, int age, String role) {
        this.staffId = staffId;
        this.staffName = staffName;
        this.age = age;
        this.role = role;
    }

    public String getStaffId() {
        return staffId;
    }

    public String getStaffName() {
        return staffName;
    }

    public String getRole() {
        return role;
    }

    public void performInspection(Inspectable item, String inspectionResult) {
        System.out.println("\n[Staff " + staffName + "] Starting facility inspection");
        // Fixed inspection sequence: close the facility, record the result, reopen it
        item.startInspection();
        item.recordInspectionResult(inspectionResult);
        item.finishInspection();
        System.out.println("[Staff " + staffName + "] Facility inspection completed");
    }

    @Override
    public String toString() {
        return "Staff{id=" + staffId + ", name='" + staffName + "', age=" + age + ", role='" + role + "'}";
    }
}
