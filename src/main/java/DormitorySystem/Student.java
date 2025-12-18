package DormitorySystem;

public class Student {
    private int id;
    private String username;
    private String name;
    private String tcNo;
    private String phone;
    private int roomNumber;

    // YENİ EKLENEN ALANLAR
    private String bloodType;
    private int remainingLeaveDays;

    // Güncellenmiş Constructor (Yapıcı Metod)
    public Student(int id, String username, String name, String tcNo, String phone,
                   int roomNumber, String bloodType, int remainingLeaveDays) {
        this.id = id;
        this.username = username;
        this.name = name;
        this.tcNo = tcNo;
        this.phone = phone;
        this.roomNumber = roomNumber;
        this.bloodType = bloodType;
        this.remainingLeaveDays = remainingLeaveDays;
    }

    // Getter Metodları
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getName() { return name; }
    public String getTcNo() { return tcNo; }
    public String getPhone() { return phone; }
    public int getRoomNumber() { return roomNumber; }
    public String getBloodType() { return bloodType; }          // Yeni
    public int getRemainingLeaveDays() { return remainingLeaveDays; } // Yeni
}