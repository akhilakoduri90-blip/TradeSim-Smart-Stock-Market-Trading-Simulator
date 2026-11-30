
import javax.swing.*;
import java.sql.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

public class Reports {

    public static void export(JFrame parent) {

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(
            new File("TradeSim_Report.csv"));

        if (chooser.showSaveDialog(parent)
                != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getPath() + ".csv");
        }

        if (file.exists() && JOptionPane.showConfirmDialog(
                parent, "Replace existing file?",
                "Confirm", JOptionPane.YES_NO_OPTION)
                != JOptionPane.YES_OPTION) {
            return;
        }

        try (Connection con = DatabaseConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(
                 "SELECT * FROM transactions ORDER BY id");
             BufferedWriter writer = new BufferedWriter(
                 new OutputStreamWriter(
                     new FileOutputStream(file),
                     StandardCharsets.UTF_8))) {

            writer.write(
                "ID,Symbol,Type,Quantity,Price,Total Amount,Date");
            writer.newLine();

            while (rs.next()) {

                writer.write(
                    rs.getInt("id") + "," +
                    rs.getString("symbol") + "," +
                    rs.getString("trade_type") + "," +
                    rs.getInt("quantity") + "," +
                    rs.getBigDecimal("price") + "," +
                    rs.getBigDecimal("total_amount") + "," +
                    rs.getTimestamp("trade_date"));

                writer.newLine();
            }

            JOptionPane.showMessageDialog(parent,
                "Report exported successfully!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(parent, e.getMessage());
        }
    }
}
