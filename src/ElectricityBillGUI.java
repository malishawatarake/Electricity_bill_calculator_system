import com.formdev.flatlaf.FlatDarkLaf;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class ElectricityBillGUI extends JFrame implements ActionListener {

    private JTextField txtId, txtName, txtAddress, txtUnits;
    private JComboBox<String> cmbType;
    private JTextArea txtResult;
    private JTable table;
    private DefaultTableModel model;

    private JButton btnAdd, btnUpdate, btnDelete, btnClear;

    class BackgroundPanel extends JPanel {
        private Image image;

        public BackgroundPanel(String path) {
            image = new ImageIcon(path).getImage();
            setLayout(new BorderLayout());
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
        }
    }

    public ElectricityBillGUI() {

        setTitle("Electricity Bill Management System");
        setSize(1100, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // 🌟 Background Panel
        BackgroundPanel mainPanel = new BackgroundPanel("D:\\java\\coursework\\src\\andrey-metelev-qpAOxji4dAo-unsplash.jpg");
        mainPanel.setLayout(new BorderLayout(20,20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        setContentPane(mainPanel);

        JLabel lblTitle = new JLabel("Electricity Bill Management System", JLabel.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(new Color(11, 10, 10));
        mainPanel.add(lblTitle, BorderLayout.NORTH);

        // ===== FORM PANEL =====
        JPanel formPanel = new JPanel(new GridLayout(6,2,12,12));
        formPanel.setBorder(BorderFactory.createTitledBorder("Customer Details"));

        // glass style panel
        formPanel.setBackground(new Color(0,0,0,170));
        formPanel.setOpaque(true);

        addLabelAndField(formPanel,"Customer ID:", txtId = disabled());
        addLabelAndField(formPanel,"Name:", txtName = new JTextField());
        addLabelAndField(formPanel,"Address:", txtAddress = new JTextField());
        addLabelAndField(formPanel,"Units:", txtUnits = new JTextField());
        addLabelAndField(formPanel,"Type:", cmbType = new JComboBox<>(new String[]{"Domestic","Commercial"}));

        mainPanel.add(formPanel, BorderLayout.WEST);

        // ===== TABLE =====
        model = new DefaultTableModel(
                new String[]{"ID","Name","Address","Type","Units","Total"},0);

        table = new JTable(model);
        table.setRowHeight(30);
        table.setSelectionBackground(new Color(0,180,150));
        table.setSelectionForeground(Color.white);

        table.setDefaultRenderer(Object.class,new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable table,Object value,
                                                           boolean isSelected,boolean hasFocus,
                                                           int row,int col){

                Component c = super.getTableCellRendererComponent(
                        table,value,isSelected,hasFocus,row,col);

                if(!isSelected){
                    c.setBackground(row%2==0 ? new Color(45,45,45,220) : new Color(60,60,60,220));
                    c.setForeground(Color.white);
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // ===== BUTTON PANEL =====
        JPanel btnPanel = new JPanel(new GridLayout(5,1,10,15));
        btnPanel.setBackground(new Color(0,0,0,170));
        btnPanel.setOpaque(true);

        btnAdd = coloredBtn("Calculate & Save", new Color(0,100,120));
        btnUpdate = coloredBtn("Update", new Color(255,170,0));
        btnDelete = coloredBtn("Delete", new Color(255,80,80));
        btnClear = coloredBtn("Clear", new Color(120,120,120));
        JButton btnRefresh = coloredBtn("Refresh Table", new Color(100,100,200));

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);
        btnPanel.add(btnRefresh);

        btnRefresh.addActionListener(e -> loadData());

        mainPanel.add(btnPanel, BorderLayout.EAST);

        // ===== RESULT AREA =====
        txtResult = new JTextArea(6,20);
        txtResult.setEditable(false);
        txtResult.setFont(new Font("Consolas",Font.PLAIN,13));
        txtResult.setOpaque(false);
        txtResult.setForeground(Color.white);

        mainPanel.add(new JScrollPane(txtResult), BorderLayout.SOUTH);

        // ===== TABLE CLICK =====
        table.addMouseListener(new MouseAdapter(){
            public void mouseClicked(MouseEvent e){

                int row = table.getSelectedRow();
                if(row>=0){

                    txtId.setText(model.getValueAt(row,0).toString());
                    txtName.setText(model.getValueAt(row,1).toString());
                    txtAddress.setText(model.getValueAt(row,2).toString());
                    txtUnits.setText(model.getValueAt(row,4).toString());
                    cmbType.setSelectedItem(model.getValueAt(row,3));
                }
            }
        });

        btnAdd.addActionListener(this);
        btnUpdate.addActionListener(this);
        btnDelete.addActionListener(this);
        btnClear.addActionListener(this);

        loadData();
        setVisible(true);
    }

    // ────────────────────────────────────────────────
    //      Billing Logic (now consistent with DomesticBilling)
    // ────────────────────────────────────────────────

    private BillingType getBillingType(String type) {
        if ("Domestic".equals(type)) {
            return new DomesticBilling();
        } else {
            return new CommercialBilling();
        }
    }

    private double calculateBaseCharge(String type, int units) {
        return getBillingType(type).calculateCharge(units);
    }

    private double calculateTax(String type, int units) {
        return calculateBaseCharge(type, units) * 0.05;
    }

    private double calculateTotal(String type, int units) {
        double base = calculateBaseCharge(type, units);
        double tax = calculateTax(type, units);
        return base + tax;
    }

    private void showBillPreview(String id, String name, String address, String type, int units, double total) {
        double base = calculateBaseCharge(type, units);
        double tax = calculateTax(type, units);

        String preview =
                "Customer ID    : " + id +
                        "\nName           : " + name +
                        "\nAddress        : " + address +
                        "\nType           : " + type +
                        "\nUnits Consumed : " + units +
                        "\nBase Charge    : Rs " + String.format("%.2f", base) +
                        "\nTax (5%)       : Rs " + String.format("%.2f", tax) +
                        "\n──────────────────────────────" +
                        "\nTotal Amount   : Rs " + String.format("%.2f", total);

        txtResult.setText(preview);
    }

    // ────────────────────────────────────────────────
    //      Action Handler
    // ────────────────────────────────────────────────

    @Override
    public void actionPerformed(ActionEvent e) {
        try (Connection con = DBConnection.getConnection()) {

            if (e.getSource() == btnClear) {
                clearForm();
                return;
            }
            // Add this after btnClear = ...


            String id = txtId.getText().trim();
            String name = txtName.getText().trim();
            String address = txtAddress.getText().trim();
            String unitsText = txtUnits.getText().trim();
            String type = cmbType.getSelectedItem().toString();

            // Validation
            if (name.isEmpty() || address.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name and Address cannot be empty");
                return;
            }
            if (unitsText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Units cannot be empty");
                return;
            }

            int units;
            try {
                units = Integer.parseInt(unitsText);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Units must be a valid number");
                return;
            }
            if (units <= 0) {
                JOptionPane.showMessageDialog(this, "Units must be greater than 0");
                return;
            }

            double total = calculateTotal(type, units);

            // ADD
            if (e.getSource() == btnAdd) {
                String newId = generateNextId(con);

                String sql = "INSERT INTO bills (customer_id, name, address, type, units, total) VALUES (?,?,?,?,?,?)";
                PreparedStatement pst = con.prepareStatement(sql);
                pst.setString(1, newId);
                pst.setString(2, name);
                pst.setString(3, address);
                pst.setString(4, type);
                pst.setInt(5, units);
                pst.setDouble(6, total);
                pst.executeUpdate();

                showBillPreview(newId, name, address, type, units, total);
                JOptionPane.showMessageDialog(this, "Bill saved successfully (ID: " + newId + ")");

                // ⭐ CREATE PDF
                BillPDF.create(newId, name, address, type, units, total);
            }

            // UPDATE
            else if (e.getSource() == btnUpdate) {
                if (id.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please select a record to update");
                    return;
                }

                String sql = "UPDATE bills SET name=?, address=?, type=?, units=?, total=? WHERE customer_id=?";
                PreparedStatement pst = con.prepareStatement(sql);
                pst.setString(1, name);
                pst.setString(2, address);
                pst.setString(3, type);
                pst.setInt(4, units);
                pst.setDouble(5, total);
                pst.setString(6, id);
                int rows = pst.executeUpdate();

                if (rows > 0) {
                    showBillPreview(id, name, address, type, units, total);
                    JOptionPane.showMessageDialog(this, "Bill updated successfully");
                } else {
                    JOptionPane.showMessageDialog(this, "No record found with ID: " + id);
                }
            }

            // DELETE
            else if (e.getSource() == btnDelete) {
                if (id.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please select a record to delete");
                    return;
                }

                int confirm = JOptionPane.showConfirmDialog(this,
                        "Delete bill for customer " + id + "?\nThis cannot be undone.",
                        "Confirm Delete", JOptionPane.YES_NO_OPTION);

                if (confirm == JOptionPane.YES_OPTION) {
                    String sql = "DELETE FROM bills WHERE customer_id = ?";
                    PreparedStatement pst = con.prepareStatement(sql);
                    pst.setString(1, id);
                    pst.executeUpdate();

                    JOptionPane.showMessageDialog(this, "Bill deleted successfully");
                }
            }

            loadData();
            if (e.getSource() != btnDelete) {
                // keep form filled after add/update so user can see what was saved
            } else {
                clearForm();
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }



    private void loadData() {
        try (Connection con = DBConnection.getConnection()) {
            model.setRowCount(0);

            String sql = "SELECT * FROM bills ORDER BY customer_id";
            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getString("customer_id"),
                        rs.getString("name"),
                        rs.getString("address"),
                        rs.getString("type"),
                        rs.getInt("units"),
                        String.format("%.2f", rs.getDouble("total"))
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load bills: " + ex.getMessage());
        }
    }

    private String generateNextId(Connection con) throws SQLException {
        String sql = "SELECT customer_id FROM bills ORDER BY customer_id DESC LIMIT 1";
        PreparedStatement pst = con.prepareStatement(sql);
        ResultSet rs = pst.executeQuery();

        if (rs.next()) {
            String lastId = rs.getString(1);
            int num = Integer.parseInt(lastId.substring(1)) + 1;
            return "C" + String.format("%03d", num);
        }
        return "C001";
    }

    private JTextField disabled() {
        JTextField t = new JTextField();
        t.setEditable(false);
        t.setBackground(new Color(50, 50, 50));
        return t;
    }

    private void addLabelAndField(JPanel p, String label, JComponent f) {
        JLabel l = new JLabel(label);
        l.setForeground(Color.white);
        p.add(l);
        p.add(f);
    }

    private JButton coloredBtn(String text, Color c) {
        JButton b = new JButton(text);
        b.setBackground(c);
        b.setForeground(Color.white);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        return b;
    }

    private void clearForm() {
        txtId.setText("");
        txtName.setText("");
        txtAddress.setText("");
        txtUnits.setText("");
        txtResult.setText("");
        cmbType.setSelectedIndex(0);
    }

    public static void main(String[] args) {
        FlatDarkLaf.setup();
        SwingUtilities.invokeLater(() -> new LoginGUI());
    }
}
