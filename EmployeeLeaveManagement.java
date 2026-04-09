import java.sql.*;
import java.util.Scanner;

public class EmployeeLeaveManagement {

    static final int MAX_LEAVE = 5;
    static final int MAX_DEPT_LEAVE = 3;

    public static void main(String[] args) {

        try {
            Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/companydb",
                    "root",
                    "Harshitha@387");

            Scanner sc = new Scanner(System.in);

            while (true) {

                System.out.println("\n1. Apply Leave");
                System.out.println("2. Month End Process");
                System.out.println("3. Exit");
                System.out.print("Enter choice: ");
                int ch = sc.nextInt();

                if (ch == 1) {

                    System.out.print("Enter Employee ID: ");
                    int id = sc.nextInt();

                    System.out.print("Enter Leave Days: ");
                    int leaveDays = sc.nextInt();

                    applyLeave(con, id, leaveDays);

                } else if (ch == 2) {

                    monthEndProcess(con);

                } else {
                    break;
                }
            }

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void applyLeave(Connection con, int id, int leaveDays) throws Exception {

        PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM employees WHERE id=?");
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();

        if (!rs.next()) {
            System.out.println("Employee Not Found");
            return;
        }

        String dept = rs.getString("department");
        int currentLeave = rs.getInt("leave_taken");
        double salary = rs.getDouble("monthly_salary");
        String email = rs.getString("email");
        String name = rs.getString("name");

        PreparedStatement leaveStmt = con.prepareStatement(
                "SELECT COUNT(*) FROM employees WHERE department=? AND leave_taken > 0");
        leaveStmt.setString(1, dept);
        ResultSet leaveRs = leaveStmt.executeQuery();
        leaveRs.next();
        int onLeave = leaveRs.getInt(1);

        System.out.println("Department: " + dept);
        System.out.println("Employees currently on leave: " + onLeave);

        if (currentLeave == 0 && onLeave >= MAX_DEPT_LEAVE) {
            System.out.println("Leave Rejected");
            System.out.println("Only 3 employees per department allowed leave");
            System.out.println("Please meet HR");
            return;
        }

        int newLeave = currentLeave + leaveDays;

        if (newLeave > MAX_LEAVE) {

            int extraLeaves = newLeave - MAX_LEAVE;
            double perDaySalary = salary / 30;
            double extraDeduction = extraLeaves * perDaySalary;

            System.out.println("Leave limit exceeded");
            System.out.println("Extra Leaves: " + extraLeaves);
            System.out.println("Extra Deduction Amount: " + extraDeduction);
            System.out.println("This amount will be cut from salary");
        }

        PreparedStatement update = con.prepareStatement(
                "UPDATE employees SET leave_taken=? WHERE id=?");
        update.setInt(1, newLeave);
        update.setInt(2, id);
        update.executeUpdate();

        System.out.println("Leave Applied Successfully");
    }

    static void monthEndProcess(Connection con) throws Exception {

        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery("SELECT * FROM employees");

        while (rs.next()) {

            int id = rs.getInt("id");
            int leave = rs.getInt("leave_taken");
            double salary = rs.getDouble("monthly_salary");
            String email = rs.getString("email");
            String name = rs.getString("name");

            double perDaySalary = salary / 30;
            double deduction = leave * perDaySalary;
            double finalSalary = salary - deduction;

            System.out.println("\nSending Email to: " + email);
            System.out.println("Dear " + name + ",");
            System.out.println("Total Leaves Taken: " + leave);
            System.out.println("Salary Deducted: " + deduction);
            System.out.println("Final Salary Credited: " + finalSalary);

            PreparedStatement update = con.prepareStatement(
                    "UPDATE employees SET leave_taken=0 WHERE id=?");
            update.setInt(1, id);
            update.executeUpdate();
        }

        System.out.println("\nMonth End Completed Successfully");
    }
}