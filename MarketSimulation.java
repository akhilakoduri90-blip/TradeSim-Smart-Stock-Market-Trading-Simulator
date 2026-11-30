
import javax.swing.*;
import java.sql.*;

public class MarketSimulation {

    public static void simulate(JFrame parent) {

        String sql = "UPDATE stocks SET price = " +
            "GREATEST(0.01, ROUND(price * " +
            "(0.95 + RAND() * 0.10), 2))";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.executeUpdate();

            JOptionPane.showMessageDialog(parent,
                "Market prices updated successfully!");

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(parent, e.getMessage());
        }
    }
}
