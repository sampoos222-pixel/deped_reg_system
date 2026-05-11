package com.deped.registration.ui;

import com.deped.registration.dao.LearnerDAO;
import com.deped.registration.export.FormExporter;
import com.deped.registration.model.Learner;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class MainWindow extends JFrame {

    private final LearnerDAO dao = new LearnerDAO();
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField tfSearch;
    private JComboBox<String> cbGradeFilter;
    private JComboBox<String> cbSyFilter;
    private JLabel lblStatus, lblCount;
    private List<Learner> currentData;

    // Dashboard labels
    private JLabel lblTotalReg, lblRecentReg;

    private static final Color DEPED_BLUE = new Color(20, 80, 170);
    private static final Color DEPED_GOLD = new Color(200, 160, 0);
    private static final Color BG = new Color(240, 244, 255);

    public MainWindow() {
        super("DepEd - Basic Education Early Registration System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 750);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        buildUI();
        loadData();
        updateDashboard();
    }

    private void buildUI() {
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(BG);

        add(buildTopBar(), BorderLayout.NORTH);
        add(buildSidebar(), BorderLayout.WEST);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);
    }

    // ==================== TOP BAR ====================
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(DEPED_BLUE);
        bar.setBorder(new EmptyBorder(8, 15, 8, 15));

        // Logo + Title
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);

        BufferedImage logo = loadLogo();
        if (logo != null) {
            Image scaled = logo.getScaledInstance(50, 50, Image.SCALE_SMOOTH);
            JLabel logoLbl = new JLabel(new ImageIcon(scaled));
            left.add(logoLbl);
        }

        JPanel titles = new JPanel(new GridLayout(2, 1));
        titles.setOpaque(false);
        JLabel t1 = new JLabel("Kagawaran ng Edukasyon – Republika ng Pilipinas");
        t1.setFont(new Font("Arial", Font.ITALIC, 11));
        t1.setForeground(new Color(200, 220, 255));
        JLabel t2 = new JLabel("Basic Education Early Registration System");
        t2.setFont(new Font("Arial", Font.BOLD, 16));
        t2.setForeground(Color.WHITE);
        titles.add(t1);
        titles.add(t2);
        left.add(titles);
        bar.add(left, BorderLayout.CENTER);

        // Right: current date/time
        JLabel time = new JLabel(java.time.LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy")));
        time.setFont(new Font("Arial", Font.PLAIN, 10));
        time.setForeground(new Color(180, 210, 255));
        bar.add(time, BorderLayout.EAST);
        return bar;
    }

    // ==================== SIDEBAR ====================
    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(new Color(18, 60, 130));
        side.setPreferredSize(new Dimension(200, 0));
        side.setBorder(new EmptyBorder(10, 0, 10, 0));

        addSideButton(side, "📋  Dashboard", this::showDashboard);
        addSideButton(side, "📜  School Guidelines", this::showSchoolGuidelines);
        addSideButton(side, "➕  New Registration", this::addRecord);
        addSideButton(side, "🔍  Search Records", () -> tfSearch.requestFocus());
        addSideButton(side, "📤  Export Form (PDF)", this::exportSelected);
        addSideButton(side, "✏️  Edit Record", this::editRecord);
        addSideButton(side, "🗑️  Delete Record", this::deleteRecord);
        side.add(Box.createVerticalGlue());

        // Stats at bottom of sidebar
        JPanel stats = new JPanel(new GridLayout(2, 1, 0, 5));
        stats.setOpaque(false);
        stats.setBorder(new EmptyBorder(10, 10, 5, 10));
        lblTotalReg = createStatLabel("Total: 0 learners");
        lblRecentReg = createStatLabel("Today: 0 new");
        stats.add(lblTotalReg);
        stats.add(lblRecentReg);
        side.add(stats);
        return side;
    }

    private void addSideButton(JPanel parent, String text, Runnable action) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.PLAIN, 11));
        btn.setForeground(new Color(200, 225, 255));
        btn.setBackground(new Color(18, 60, 130));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setBorder(new EmptyBorder(8, 18, 8, 10));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(new Color(30, 100, 200)); }
            public void mouseExited(MouseEvent e) { btn.setBackground(new Color(18, 60, 130)); }
        });
        btn.addActionListener(e -> action.run());
        parent.add(btn);
    }

    private JLabel createStatLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Arial", Font.BOLD, 10));
        l.setForeground(new Color(170, 200, 255));
        l.setHorizontalAlignment(SwingConstants.CENTER);
        l.setOpaque(true);
        l.setBackground(new Color(10, 40, 100));
        l.setBorder(new EmptyBorder(5, 5, 5, 5));
        return l;
    }

    // ==================== CENTER ====================
    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(5, 5));
        center.setBackground(BG);
        center.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Search panel
        center.add(buildSearchPanel(), BorderLayout.NORTH);

        // Table
        center.add(buildTablePanel(), BorderLayout.CENTER);

        // Action buttons below table
        center.add(buildTableActions(), BorderLayout.SOUTH);
        return center;
    }

    private JPanel buildSearchPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(180, 200, 240)),
                new EmptyBorder(5, 8, 5, 8)));

        p.add(new JLabel("🔍 Search:"));
        tfSearch = new JTextField(22);
        tfSearch.setFont(new Font("Arial", Font.PLAIN, 11));
        tfSearch.setToolTipText("Search by name or LRN");
        p.add(tfSearch);

        p.add(new JLabel("Grade:"));
        cbGradeFilter = new JComboBox<>(new String[]{
                "All", "Kinder", "Grade 1", "Grade 2", "Grade 3", "Grade 4",
                "Grade 5", "Grade 6", "Grade 7", "Grade 8", "Grade 9", "Grade 10",
                "Grade 11", "Grade 12"});
        cbGradeFilter.setFont(new Font("Arial", Font.PLAIN, 10));
        p.add(cbGradeFilter);

        p.add(new JLabel("School Year:"));
        cbSyFilter = new JComboBox<>(new String[]{"All", "2025", "2026", "2027"});
        cbSyFilter.setFont(new Font("Arial", Font.PLAIN, 10));
        cbSyFilter.setEditable(true);
        p.add(cbSyFilter);

        JButton btnSearch = new JButton("Search");
        styleSmallButton(btnSearch, DEPED_BLUE, Color.WHITE);
        btnSearch.addActionListener(e -> loadData());
        p.add(btnSearch);

        JButton btnClear = new JButton("Clear");
        styleSmallButton(btnClear, Color.GRAY, Color.WHITE);
        btnClear.addActionListener(e -> {
            tfSearch.setText("");
            cbGradeFilter.setSelectedIndex(0);
            cbSyFilter.setSelectedIndex(0);
            loadData();
        });
        p.add(btnClear);

        // Press Enter in search to trigger
        tfSearch.addActionListener(e -> loadData());
        return p;
    }

    private JPanel buildTablePanel() {
        String[] cols = {"ID", "LRN", "Last Name", "First Name", "Middle Name", "Grade Level", "School Year", "Sex", "Registered"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setFont(new Font("Arial", Font.PLAIN, 11));
        table.setRowHeight(24);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 11));
        table.getTableHeader().setBackground(DEPED_BLUE);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(180, 210, 255));
        table.setSelectionForeground(Color.BLACK);
        table.setGridColor(new Color(220, 230, 245));
        table.setAutoCreateRowSorter(true);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);

        // Column widths
        int[] widths = {40, 100, 120, 120, 100, 80, 90, 60, 130};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        // Alternating row colors
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                if (!sel) setBackground(r % 2 == 0 ? Color.WHITE : new Color(240, 246, 255));
                return this;
            }
        });

        // Double-click to edit
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) editRecord();
            }
        });

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(new LineBorder(new Color(180, 200, 240)));
        JPanel p = new JPanel(new BorderLayout());
        p.add(sp);
        return p;
    }

    private JPanel buildTableActions() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 5));
        p.setBackground(BG);

        lblCount = new JLabel("0 records");
        lblCount.setFont(new Font("Arial", Font.ITALIC, 10));
        lblCount.setForeground(Color.GRAY);
        p.add(lblCount);
        p.add(Box.createHorizontalStrut(20));

        JButton btnAdd = new JButton("➕ Add New");
        JButton btnEdit = new JButton("✏️ Edit");
        JButton btnDel = new JButton("🗑️ Delete");
        JButton btnExport = new JButton("📤 Export Form");
        JButton btnViewAll = new JButton("🔄 Refresh");

        styleSmallButton(btnAdd, new Color(20, 140, 60), Color.WHITE);
        styleSmallButton(btnEdit, new Color(20, 80, 170), Color.WHITE);
        styleSmallButton(btnDel, new Color(180, 40, 40), Color.WHITE);
        styleSmallButton(btnExport, new Color(130, 60, 0), Color.WHITE);
        styleSmallButton(btnViewAll, new Color(80, 80, 80), Color.WHITE);

        btnAdd.addActionListener(e -> addRecord());
        btnEdit.addActionListener(e -> editRecord());
        btnDel.addActionListener(e -> deleteRecord());
        btnExport.addActionListener(e -> exportSelected());
        btnViewAll.addActionListener(e -> loadData());

        p.add(btnViewAll);
        p.add(btnAdd);
        p.add(btnEdit);
        p.add(btnDel);
        p.add(btnExport);
        return p;
    }

    private JPanel buildStatusBar() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(230, 235, 250));
        p.setBorder(new EmptyBorder(3, 10, 3, 10));
        lblStatus = new JLabel("Ready");
        lblStatus.setFont(new Font("Arial", Font.PLAIN, 10));
        p.add(lblStatus, BorderLayout.WEST);
        JLabel copy = new JLabel("DepEd – Basic Education Early Registration System  |  XAMPP/MySQL");
        copy.setFont(new Font("Arial", Font.PLAIN, 10));
        copy.setForeground(Color.GRAY);
        p.add(copy, BorderLayout.EAST);
        return p;
    }

    // ==================== DATA OPERATIONS ====================
    private void loadData() {
        try {
            String kw = tfSearch.getText().trim();
            String grade = cbGradeFilter.getSelectedItem() != null ? cbGradeFilter.getSelectedItem().toString() : "All";
            String sy = cbSyFilter.getSelectedItem() != null ? cbSyFilter.getSelectedItem().toString() : "All";
            if ("All".equals(sy)) sy = null;

            currentData = dao.search(kw.isEmpty() ? null : kw, grade, sy);
            tableModel.setRowCount(0);

            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm");
            for (Learner l : currentData) {
                tableModel.addRow(new Object[]{
                        l.getId(),
                        l.getLrn() != null ? l.getLrn() : "",
                        l.getLastName(),
                        l.getFirstName(),
                        l.getMiddleName() != null ? l.getMiddleName() : "",
                        l.getGradeLevel() != null ? l.getGradeLevel() : "",
                        l.getSchoolYearFrom() != null ? l.getSchoolYearFrom() + "-" + (l.getSchoolYearTo() != null ? l.getSchoolYearTo() : "") : "",
                        l.getSex() != null ? l.getSex() : "",
                        l.getDateRegistered() != null ? l.getDateRegistered().format(fmt) : ""
                });
            }
            lblCount.setText(currentData.size() + " record(s) found");
            setStatus("Loaded " + currentData.size() + " records.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading data:\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            setStatus("Error: " + e.getMessage());
        }
    }

    private void updateDashboard() {
        try {
            int total = dao.count();
            lblTotalReg.setText("Total: " + total + " learners");
            List<Learner> recent = dao.findRecent(100);
            long today = recent.stream().filter(l -> l.getDateRegistered() != null
                    && l.getDateRegistered().toLocalDate().equals(java.time.LocalDate.now()))
                    .count();
            lblRecentReg.setText("Today: " + today + " new");
        } catch (Exception e) {
            lblTotalReg.setText("Total: N/A");
        }
    }

    private void addRecord() {
        RegistrationDialog dlg = new RegistrationDialog(this, null);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            loadData();
            updateDashboard();
            setStatus("New learner registered successfully.");
        }
    }

    private void editRecord() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a record to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        Learner l = currentData.get(modelRow);
        RegistrationDialog dlg = new RegistrationDialog(this, l);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            loadData();
            setStatus("Record updated: " + l.getFullName());
        }
    }

    private void deleteRecord() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a record to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        Learner l = currentData.get(modelRow);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete record for: " + l.getFullName() + "?\nThis cannot be undone.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                dao.delete(l.getId());
                loadData();
                updateDashboard();
                setStatus("Record deleted: " + l.getFullName());
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error deleting: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a record to export.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        Learner l = currentData.get(modelRow);
        setStatus("Preparing form export for: " + l.getFullName());
        FormExporter.exportToPdf(l, this);
    }

    private void showSchoolGuidelines() {
        SchoolGuidelinesDialog dlg = new SchoolGuidelinesDialog(this);
        dlg.setVisible(true);
    }

    private void showDashboard() {
        updateDashboard();
        try {
            int total = dao.count();
            List<Learner> recent = dao.findRecent(5);
            StringBuilder sb = new StringBuilder();
            sb.append("=== DepEd Registration Dashboard ===\n\n");
            sb.append("Total Enrolled Learners: ").append(total).append("\n\n");
            sb.append("Most Recently Registered:\n");
            for (Learner l : recent) {
                sb.append("  • ").append(l.getFullName())
                        .append(" (Grade ").append(l.getGradeLevel() != null ? l.getGradeLevel() : "N/A").append(")\n");
            }
            JOptionPane.showMessageDialog(this, sb.toString(), "Dashboard Summary", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==================== UTILITIES ====================
    private void styleSmallButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Arial", Font.BOLD, 10));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(110, 28));
    }

    private void setStatus(String msg) {
        lblStatus.setText(msg);
        // Clear after 5 seconds
        Timer timer = new Timer(5000, e -> lblStatus.setText("Ready"));
        timer.setRepeats(false);
        timer.start();
    }

    private BufferedImage loadLogo() {
        try {
            File f = new File("resources/logo.jpg");
            if (!f.exists()) f = new File("logo.jpg");
            if (f.exists()) return ImageIO.read(f);
        } catch (Exception ignored) {}
        return null;
    }
}
