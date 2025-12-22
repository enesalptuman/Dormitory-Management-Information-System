package DormitorySystem;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class DatabaseConnection {

    // Veritabanı bağlantı bilgileri (Aynı kalacak)
    private static final String DB_URL = "jdbc:postgresql://localhost:5432/postgres";
    private static final String DB_USER = "postgres";
    private static final String DB_PASSWORD = "12345"; // Şifreni unutma!

    public static Connection connect() {
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        } catch (SQLException e) {
            System.out.println("Connection Failed: " + e.getMessage());
        }
        return conn;
    }

    // --- GÜNCELLENEN METOD ---
    // Artık boolean değil, String döndürüyor (Role)
    public static String validateLogin(String username, String password) {
        String userRole = null;

        // Sadece giriş doğrulamak yetmez, rolünü de çekmeliyiz
        String sql = "SELECT role FROM users WHERE username = ? AND password = ?";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);

            ResultSet rs = pstmt.executeQuery();

            // Eğer kayıt varsa, 'role' sütunundaki veriyi al
            if (rs.next()) {
                userRole = rs.getString("role");
            }

        } catch (SQLException e) {
            System.out.println("Login validation error: " + e.getMessage());
        }

        // Kullanıcı bulunursa "admin", "student" döner. Bulunamazsa null döner.
        return userRole;
    }

    // --- ÖĞRENCİ EKLEME (KAN GRUBU DAHİL) ---
// Parametrelerde roomNumber'ı String'den int'e çevirdik
    public static boolean addStudent(String username, String password, String fullName,
                                     String tcNo, String phone, int roomNumber, String bloodType) {
        Connection conn = connect();

        String sqlUser = "INSERT INTO users (username, password, role) VALUES (?, ?, 'student')";
        String sqlStudent = "INSERT INTO students (username, full_name, tc_no, phone_number, room_number, blood_type) VALUES (?, ?, ?, ?, ?, ?)";

        try {
            if (conn != null) {
                conn.setAutoCommit(false);

                try (PreparedStatement pstmtUser = conn.prepareStatement(sqlUser)) {
                    pstmtUser.setString(1, username);
                    pstmtUser.setString(2, password);
                    pstmtUser.executeUpdate();
                }

                try (PreparedStatement pstmtStudent = conn.prepareStatement(sqlStudent)) {
                    pstmtStudent.setString(1, username);
                    pstmtStudent.setString(2, fullName);
                    pstmtStudent.setString(3, tcNo);
                    pstmtStudent.setString(4, phone);
                    pstmtStudent.setInt(5, roomNumber);
                    pstmtStudent.setString(6, bloodType);
                    pstmtStudent.executeUpdate();
                }

                conn.commit();
                return true;
            }
        } catch (SQLException e) {
            if (conn != null) try { conn.rollback(); } catch (SQLException ex) {}
            // Hatayı konsola yazdıralım ki sebebini görelim (FK hatası mı yoksa başka bir şey mi)
            System.out.println("Add Student Error: " + e.getMessage());
            return false;
        } finally {
            try { if (conn != null) { conn.setAutoCommit(true); conn.close(); } } catch (SQLException e) {}
        }
        return false;
    }

    // --- ÖĞRENCİ GÜNCELLEME ---
// --- ÖĞRENCİ GÜNCELLEME (DÜZELTİLMİŞ) ---
    // Parametrelerde roomNumber artık 'int'
    public static boolean updateStudent(String username, String fullName, String tcNo,
                                        String phone, int roomNumber, String bloodType) {

        String sql = "UPDATE students SET full_name=?, tc_no=?, phone_number=?, room_number=?, blood_type=? WHERE username=?";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, fullName);
            pstmt.setString(2, tcNo);
            pstmt.setString(3, phone);
            pstmt.setInt(4, roomNumber); // <-- DİKKAT: Artık setInt kullanıyoruz!
            pstmt.setString(5, bloodType);
            pstmt.setString(6, username);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Update Student Error: " + e.getMessage());
            return false;
        }
    }

    // --- GÜNCELLENMİŞ: TÜM ÖĞRENCİLERİ GETİR (Admin Listesi İçin) ---
    public static ArrayList<Student> getAllStudents() {
        ArrayList<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Student(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("full_name"),
                        rs.getString("tc_no"),
                        rs.getString("phone_number"),
                        rs.getInt("room_number"),
                        rs.getString("blood_type"),        // Yeni alan
                        rs.getInt("remaining_leave_days")  // Yeni alan
                ));
            }
        } catch (SQLException e) {
            System.out.println("Get Students Error: " + e.getMessage());
        }
        return list;
    }

    // --- ÖĞRENCİ DETAYINI GETİR (Profil Sayfası İçin) ---
    public static Student getStudentByUsername(String username) {
        String sql = "SELECT * FROM students WHERE username = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new Student(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("full_name"),
                        rs.getString("tc_no"),
                        rs.getString("phone_number"),
                        rs.getInt("room_number"),
                        rs.getString("blood_type"),
                        rs.getInt("remaining_leave_days")
                );
            }
        } catch (SQLException e) {
            System.out.println("Get Student Error: " + e.getMessage());
        }
        return null;
    }


// --- ARIZA BİLDİRİMİ OLUŞTUR (GÜNCELLENMİŞ) ---
    public static boolean createFaultRequest(String username, String description) {
        // 1. Önce öğrencinin oda numarasını bulmalıyız
        Student s = getStudentByUsername(username);

        // Öğrenci yoksa veya odası yoksa (0 ise) işlem yapma
        if (s == null || s.getRoomNumber() == 0) return false;

        String sql = "INSERT INTO faults (room_number, description, reported_by) VALUES (?, ?, ?)";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // DİKKAT: Artık setInt kullanıyoruz
            pstmt.setInt(1, s.getRoomNumber());
            pstmt.setString(2, description);
            pstmt.setString(3, username);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Fault Report Error: " + e.getMessage());
            return false;
        }
    }

    // --- PERSONEL PROFİLİNİ GETİR ---
    public static Staff getStaffByUsername(String username) {
        String sql = "SELECT * FROM staff WHERE username = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Staff(
                        rs.getString("username"),
                        rs.getString("full_name"),
                        rs.getString("position"),
                        rs.getDouble("salary"),
                        rs.getString("shift_start"),
                        rs.getString("shift_end")
                        // Not: Staff modeline remainingLeaveDays eklemedik henüz, o yüzden çekmiyoruz.
                        // İstersen Staff sınıfına da ekleyebilirsin.
                );
            }
        } catch (SQLException e) {}
        return null;
    }

    // --- BEKLEYEN ARIZALARI GETİR (Personel Görecek) ---
    // Bu metod için basit bir "Fault" (Arıza) sınıfına ihtiyacımız olacak.
    // Şimdilik String listesi olarak döndürelim, daha pratik.
    public static ArrayList<String> getPendingFaults() {
        ArrayList<String> list = new ArrayList<>();
        // Sadece 'Pending' (Bekleyen) arızaları getir
        String sql = "SELECT id, room_number, description, reported_by FROM faults WHERE status = 'Pending'";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                // Listede şöyle görünecek: "ID: 5 | Room: 101 | Musluk Damlatıyor (Ali)"
                String format = "ID: " + rs.getInt("id") + " | Room: " + rs.getString("room_number") +
                        " | " + rs.getString("description") + " (" + rs.getString("reported_by") + ")";
                list.add(format);
            }
        } catch (SQLException e) {}
        return list;
    }

    // --- ARIZAYI 'FIXED' (ONARILDI) YAP ---
    public static boolean fixFault(int faultId) {
        String sql = "UPDATE faults SET status = 'Fixed' WHERE id = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, faultId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    // --- GÜNCELLENMİŞ İZİN TALEBİ (HEM ÖĞRENCİ HEM PERSONEL İÇİN) ---
    public static String requestLeave(String username, java.time.LocalDate start, java.time.LocalDate end) {
        Connection conn = connect();
        long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(start, end);
        int daysRequested = (int) daysBetween;

        if (daysRequested <= 0) return "Error: Invalid dates!";

        try {
            conn.setAutoCommit(false);

            // Önce Öğrenci tablosunda dene
            String sqlCheckStudent = "SELECT remaining_leave_days FROM students WHERE username = ?";
            PreparedStatement pstmtCheckS = conn.prepareStatement(sqlCheckStudent);
            pstmtCheckS.setString(1, username);
            ResultSet rsS = pstmtCheckS.executeQuery();

            String tableName = "";
            int remaining = 0;

            if (rsS.next()) {
                tableName = "students";
                remaining = rsS.getInt("remaining_leave_days");
            } else {
                // Öğrenci değilse Personel tablosuna bak
                String sqlCheckStaff = "SELECT remaining_leave_days FROM staff WHERE username = ?";
                PreparedStatement pstmtCheckSt = conn.prepareStatement(sqlCheckStaff);
                pstmtCheckSt.setString(1, username);
                ResultSet rsSt = pstmtCheckSt.executeQuery();

                if (rsSt.next()) {
                    tableName = "staff";
                    remaining = rsSt.getInt("remaining_leave_days");
                } else {
                    return "User not found in Student or Staff tables!";
                }
            }

            if (daysRequested > remaining) {
                return "Rejected: Not enough leave days! (Remaining: " + remaining + ")";
            }

            // Kaydı oluştur
            String sqlInsert = "INSERT INTO leave_requests (username, start_date, end_date, days_used) VALUES (?, ?, ?, ?)";
            PreparedStatement pstmtInsert = conn.prepareStatement(sqlInsert);
            pstmtInsert.setString(1, username);
            pstmtInsert.setObject(2, start);
            pstmtInsert.setObject(3, end);
            pstmtInsert.setInt(4, daysRequested);
            pstmtInsert.executeUpdate();

            // İlgili tablodan (students veya staff) günü düş
            String sqlUpdate = "UPDATE " + tableName + " SET remaining_leave_days = remaining_leave_days - ? WHERE username = ?";
            PreparedStatement pstmtUpdate = conn.prepareStatement(sqlUpdate);
            pstmtUpdate.setInt(1, daysRequested);
            pstmtUpdate.setString(2, username);
            pstmtUpdate.executeUpdate();

            conn.commit();
            return "Success: Leave Approved (" + daysRequested + " days).";

        } catch (SQLException e) {
            if (conn != null) try { conn.rollback(); } catch (SQLException ex) {}
            return "Error: " + e.getMessage();
        } finally {
            try { if (conn != null) conn.close(); } catch (SQLException e) {}
        }
    }

    // --- ÖĞRENCİ SİLME METODU ---
    public static boolean deleteStudent(String username) {
        // Not: Veritabanını kurarken 'ON DELETE CASCADE' eklemiştik.
        // Bu sayede 'users' tablosundan silince, 'students' tablosundan da otomatik silinecek!
        String sql = "DELETE FROM users WHERE username = ?";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            int rowsAffected = pstmt.executeUpdate();

            return rowsAffected > 0; // Silindiyse true döner

        } catch (SQLException e) {
            System.out.println("Delete Error: " + e.getMessage());
            return false;
        }
    }

    // --- PERSONEL EKLEME (TRANSACTION İLE) ---
    public static boolean addStaff(String username, String password, String fullName,
                                   String position, double salary, String shiftStart, String shiftEnd) {
        Connection conn = connect();

        String sqlUser = "INSERT INTO users (username, password, role) VALUES (?, ?, 'staff')";
        String sqlStaff = "INSERT INTO staff (username, full_name, position, salary, shift_start, shift_end) VALUES (?, ?, ?, ?, ?, ?)";

        try {
            if (conn != null) {
                conn.setAutoCommit(false); // Transaction Başlat

                // 1. Kullanıcıyı Ekle
                try (PreparedStatement pstmtUser = conn.prepareStatement(sqlUser)) {
                    pstmtUser.setString(1, username);
                    pstmtUser.setString(2, password);
                    pstmtUser.executeUpdate();
                }

                // 2. Personeli Ekle
                try (PreparedStatement pstmtStaff = conn.prepareStatement(sqlStaff)) {
                    pstmtStaff.setString(1, username);
                    pstmtStaff.setString(2, fullName);
                    pstmtStaff.setString(3, position);
                    pstmtStaff.setDouble(4, salary);
                    pstmtStaff.setString(5, shiftStart);
                    pstmtStaff.setString(6, shiftEnd);
                    pstmtStaff.executeUpdate();
                }

                conn.commit(); // Onayla
                return true;
            }
        } catch (SQLException e) {
            System.out.println("Add Staff Error: " + e.getMessage());
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            return false;
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) { e.printStackTrace(); }
        }
        return false;
    }

    // --- PERSONEL GÜNCELLEME ---
    public static boolean updateStaff(String username, String fullName, String position,
                                      double salary, String shiftStart, String shiftEnd) {
        String sql = "UPDATE staff SET full_name=?, position=?, salary=?, shift_start=?, shift_end=? WHERE username=?";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, fullName);
            pstmt.setString(2, position);
            pstmt.setDouble(3, salary);
            pstmt.setString(4, shiftStart);
            pstmt.setString(5, shiftEnd);
            pstmt.setString(6, username);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            return false;
        }
    }

    // --- TÜM PERSONELİ GETİR ---
    public static ArrayList<Staff> getAllStaff() {
        ArrayList<Staff> list = new ArrayList<>();
        String sql = "SELECT * FROM staff"; // Basitçe staff tablosundan çekiyoruz

        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Staff(
                        rs.getString("username"),
                        rs.getString("full_name"),
                        rs.getString("position"),
                        rs.getDouble("salary"),
                        rs.getString("shift_start"),
                        rs.getString("shift_end")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Get Staff Error: " + e.getMessage());
        }
        return list;
    }

    // --- PERSONEL SİLME ---
    public static boolean deleteStaff(String username) {
        // Cascade sayesinde users tablosundan silmek yeterli
        String sql = "DELETE FROM users WHERE username = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    // --- MENÜYÜ GETİR ---
    public static ArrayList<CafeteriaMenu> getAllMenus() {
        ArrayList<CafeteriaMenu> list = new ArrayList<>();
        // Gün sırasına göre getirmek için basit bir ORDER BY kullanabiliriz
        String sql = "SELECT * FROM cafeteria_menu";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new CafeteriaMenu(
                        rs.getString("day_name"),
                        rs.getString("menu_items")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Get Menu Error: " + e.getMessage());
        }
        return list;
    }

    // --- MENÜ KAYDET (GÜNCELLEME MANTIĞIYLA) ---
    public static boolean saveMenu(String day, String items) {
        Connection conn = connect();
        String sqlDelete = "DELETE FROM cafeteria_menu WHERE day_name = ?";
        String sqlInsert = "INSERT INTO cafeteria_menu (day_name, menu_items) VALUES (?, ?)";

        try {
            if (conn != null) {
                conn.setAutoCommit(false); // Transaction Başlat

                // 1. Önce o güne ait eski menüyü sil (Varsa)
                try (PreparedStatement pstmtDel = conn.prepareStatement(sqlDelete)) {
                    pstmtDel.setString(1, day);
                    pstmtDel.executeUpdate();
                }

                // 2. Yeni menüyü ekle
                try (PreparedStatement pstmtIn = conn.prepareStatement(sqlInsert)) {
                    pstmtIn.setString(1, day);
                    pstmtIn.setString(2, items);
                    pstmtIn.executeUpdate();
                }

                conn.commit(); // Onayla
                return true;
            }
        } catch (SQLException e) {
            if (conn != null) try { conn.rollback(); } catch (SQLException ex) {}
            return false;
        } finally {
            try { if (conn != null) { conn.setAutoCommit(true); conn.close(); } } catch (SQLException e) {}
        }
        return false;
    }

    // --- MENÜ SİL (Opsiyonel) ---
    public static boolean deleteMenu(String day) {
        String sql = "DELETE FROM cafeteria_menu WHERE day_name = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, day);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }
}