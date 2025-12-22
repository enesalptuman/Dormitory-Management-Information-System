package DormitorySystem;

public class CafeteriaMenu {
    private String day;
    private String menuItems;

    public CafeteriaMenu(String day, String menuItems) {
        this.day = day;
        this.menuItems = menuItems;
    }

    public String getDay() { return day; }
    public String getMenuItems() { return menuItems; }
}