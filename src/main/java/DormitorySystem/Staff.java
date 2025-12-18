package DormitorySystem;

public class Staff {
    private String username;
    private String fullName;
    private String position;
    private double salary;
    private String shiftStart;
    private String shiftEnd;

    public Staff(String username, String fullName, String position, double salary, String shiftStart, String shiftEnd) {
        this.username = username;
        this.fullName = fullName;
        this.position = position;
        this.salary = salary;
        this.shiftStart = shiftStart;
        this.shiftEnd = shiftEnd;
    }

    // Getter Metodları
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public String getPosition() { return position; }
    public double getSalary() { return salary; }
    public String getShiftStart() { return shiftStart; }
    public String getShiftEnd() { return shiftEnd; }
}