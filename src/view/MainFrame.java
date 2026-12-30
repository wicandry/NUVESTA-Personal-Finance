
package view;

import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

import model.*;
import service.TransactionService;

public class MainFrame extends JFrame {

    // ===== THEME COLORS =====
    private final Color NAVY = new Color(28, 43, 66);
    private final Color NAVY_LIGHT = new Color(42, 62, 91);
    private final Color BACKGROUND = new Color(246, 248, 251);
    private final Color WHITE = Color.WHITE;
    private final Color GREEN = new Color(36, 139, 115);
    private final Color TEXT = new Color(55, 65, 81);
    private final Color MUTED = new Color(120, 130, 145);
    private final Color BORDER = new Color(225, 230, 236);

    private final TransactionService service;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);

    private final JLabel balanceValue = new JLabel("Rp0");
    private final JLabel incomeValue = new JLabel("Rp0");
    private final JLabel expenseValue = new JLabel("Rp0");

    private final DefaultTableModel tableModel =
        new DefaultTableModel(
            new Object[]{"Tanggal", "Jenis", "Keterangan",
                         "Kategori", "Nominal", "ID"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

    private final JTable transactionTable = new JTable(tableModel);

    private final JComboBox<String> historyFilter =
        new JComboBox<>(new String[]{
            "Semua Transaksi",
            "Pemasukan",
            "Pengeluaran"
        });

    public MainFrame(TransactionService service) {
        this.service = service;

        setTitle("NUVESTA | Personal Finance Management");
        setSize(1050, 680);
        setMinimumSize(new Dimension(850, 580));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        getContentPane().setBackground(BACKGROUND);
        setLayout(new BorderLayout());

        content.add(buildDashboard(), "dashboard");
        content.add(buildTransactionForm(), "form");
        content.add(buildHistory(), "history");

        add(buildSidebar(), BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        refreshData();
    }

    // ===== SIDEBAR =====

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setLayout(new BorderLayout());

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBorder(new EmptyBorder(32, 20, 25, 20));

        JLabel brand = new JLabel("NUVESTA");
        brand.setFont(new Font("SansSerif", Font.BOLD, 27));
        brand.setForeground(WHITE);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("PERSONAL FINANCE");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 10));
        subtitle.setForeground(new Color(180, 195, 215));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        top.add(brand);
        top.add(Box.createVerticalStrut(5));
        top.add(subtitle);
        top.add(Box.createVerticalStrut(40));

        top.add(navButton("Dashboard", "dashboard"));
        top.add(Box.createVerticalStrut(10));
        top.add(navButton("Tambah Transaksi", "form"));
        top.add(Box.createVerticalStrut(10));
        top.add(navButton("Riwayat Transaksi", "history"));

        sidebar.add(top, BorderLayout.NORTH);

        JLabel footer = new JLabel("  NUVESTA v1.0");
        footer.setForeground(new Color(165, 180, 200));
        footer.setFont(new Font("SansSerif", Font.PLAIN, 11));
        footer.setBorder(new EmptyBorder(15, 20, 22, 10));

        sidebar.add(footer, BorderLayout.SOUTH);

        return sidebar;
    }

    private JButton navButton(String label, String page) {
        JButton button = new JButton(label);

        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(WHITE);
        button.setBackground(NAVY_LIGHT);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        button.setPreferredSize(new Dimension(180, 45));

        button.setBorder(new EmptyBorder(10, 15, 10, 10));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addActionListener(e -> {
            cardLayout.show(content, page);

            if ("history".equals(page) || "dashboard".equals(page)) {
                refreshData();
            }
        });

        return button;
    }

    // ===== DASHBOARD =====

    private JPanel buildDashboard() {
        JPanel panel = basePanel();

        JPanel header = buildPageHeader(
            "Dashboard",
            "Ringkasan kondisi keuangan pribadi Anda."
        );

        JPanel cards = new JPanel(new GridLayout(1, 3, 18, 18));
        cards.setOpaque(false);

        cards.add(summaryCard("Saldo Saat Ini", balanceValue,
            new Color(36, 139, 115)));

        cards.add(summaryCard("Total Pemasukan", incomeValue,
            new Color(55, 130, 190)));

        cards.add(summaryCard("Total Pengeluaran", expenseValue,
            new Color(210, 100, 100)));

        JPanel cardContainer = new JPanel(new BorderLayout());
        cardContainer.setOpaque(false);
        cardContainer.add(cards, BorderLayout.NORTH);

        panel.add(header, BorderLayout.NORTH);
        panel.add(cardContainer, BorderLayout.CENTER);

        return panel;
    }

    private JPanel summaryCard(String heading, JLabel value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(5, 15));

        card.setBackground(WHITE);
        card.setPreferredSize(new Dimension(220, 150));

        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(20, 18, 20, 18)
            )
        ));

        JLabel label = new JLabel(heading);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        label.setForeground(MUTED);

        value.setFont(new Font("SansSerif", Font.BOLD, 23));
        value.setForeground(NAVY);

        card.add(label, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);

        return card;
    }

    // ===== TRANSACTION FORM =====

    private JPanel buildTransactionForm() {
        JPanel panel = basePanel();

        JPanel header = buildPageHeader(
            "Tambah Transaksi",
            "Catat pemasukan dan pengeluaran keuangan Anda."
        );

        JPanel formCard = new JPanel(new BorderLayout());
        formCard.setBackground(WHITE);
        formCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            new EmptyBorder(25, 25, 25, 25)
        ));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 5, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JComboBox<String> type = new JComboBox<>(
            new String[]{"Pemasukan", "Pengeluaran"}
        );

        JTextField date = new JTextField(LocalDate.now().toString());
        JTextField description = new JTextField();
        JTextField amount = new JTextField();
        JComboBox<String> category = new JComboBox<>();
        ((AbstractDocument) amount.getDocument())
        .setDocumentFilter(new ThousandSeparatorFilter(amount));

        styleInput(type);
        styleInput(date);
        styleInput(description);
        styleInput(amount);
        styleInput(category);

        Runnable updateCategories = () -> {
            category.removeAllItems();

            for (Category c : service.getCategories(
                (String) type.getSelectedItem()
            )) {
                category.addItem(c.getName());
            }
        };

        final String[] customCategory = {null};

type.addActionListener(e -> {
    customCategory[0] = null;
    updateCategories.run();
});

updateCategories.run();

category.addActionListener(e -> {
    String selected = (String) category.getSelectedItem();

    if ("Lainnya".equalsIgnoreCase(selected)) {

        String input = JOptionPane.showInputDialog(
            this,
            "Transaksi ini termasuk kategori apa?",
            "Kategori Lainnya",
            JOptionPane.QUESTION_MESSAGE
        );

        if (input == null) {
            customCategory[0] = null;
            category.setSelectedIndex(0);
            return;
        }

        input = input.trim();

        if (input.isEmpty()) {
            customCategory[0] = null;
            showError("Nama kategori wajib diisi.");
            category.setSelectedIndex(0);
            return;
        }

        customCategory[0] = input;

    } else {
        customCategory[0] = null;
    }
});

        addFormField(form, gbc, 0, "Jenis Transaksi", type);
        addFormField(form, gbc, 1, "Tanggal (YYYY-MM-DD)", date);
        addFormField(form, gbc, 2, "Keterangan", description);
        addFormField(form, gbc, 3, "Nominal (Rupiah)", amount);
        addFormField(form, gbc, 4, "Kategori", category);

        JButton save = primaryButton("Simpan Transaksi");

        save.addActionListener(e -> {
            try {
                LocalDate parsedDate =
                    LocalDate.parse(date.getText().trim());

                String desc = description.getText().trim();
                String selectedCategory = (String) category.getSelectedItem();
                if ("Lainnya".equalsIgnoreCase(selectedCategory)) {
                    if (customCategory[0] == null) {
                        showError("Nama kategori wajib diisi.");
                        return;
                    }

    selectedCategory = customCategory[0];
}
                
                double value = Double.parseDouble(
                    amount.getText().replace(".", "").trim()
                );

                service.addTransaction(
                    (String) type.getSelectedItem(),
                    parsedDate,
                    desc,
                    value,
                    selectedCategory
);

                JOptionPane.showMessageDialog(
                    this,
                    "Transaksi berhasil disimpan!",
                    "Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
                );

                description.setText("");
                amount.setText("");

                refreshData();
                cardLayout.show(content, "dashboard");

            } catch (NumberFormatException ex) {
                showError("Nominal harus berupa angka yang valid.");

            } catch (DateTimeParseException ex) {
                showError("Format tanggal harus YYYY-MM-DD.");

            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());

            } catch (Exception ex) {
                showError("Terjadi kesalahan: " + ex.getMessage());
            }
        });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(WHITE);
        buttonPanel.setBorder(new EmptyBorder(15, 0, 0, 0));
        buttonPanel.add(save);

        formCard.add(form, BorderLayout.CENTER);
        formCard.add(buttonPanel, BorderLayout.SOUTH);

        panel.add(header, BorderLayout.NORTH);
        panel.add(formCard, BorderLayout.CENTER);

        return panel;
    }

    private void addFormField(
        JPanel panel,
        GridBagConstraints gbc,
        int row,
        String label,
        JComponent component
    ) {
        gbc.gridy = row;

        gbc.gridx = 0;
        gbc.weightx = 0.35;
        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        fieldLabel.setForeground(TEXT);
        panel.add(fieldLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        panel.add(component, gbc);
    }

    // ===== TRANSACTION HISTORY =====

    private JPanel buildHistory() {
        JPanel panel = basePanel();

        JPanel header = buildPageHeader(
            "Riwayat Transaksi",
            "Lihat dan kelola seluruh transaksi keuangan Anda."
        );

        transactionTable.setRowHeight(35);
        transactionTable.setFont(new Font("SansSerif", Font.PLAIN, 12));
        transactionTable.setForeground(TEXT);
        transactionTable.setBackground(WHITE);
        transactionTable.setGridColor(BORDER);
        transactionTable.setSelectionBackground(
            new Color(220, 235, 245)
        );
        transactionTable.setSelectionForeground(NAVY);
        transactionTable.setShowVerticalLines(false);

        transactionTable.getTableHeader().setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );
        transactionTable.getTableHeader().setBackground(
            new Color(235, 240, 246)
        );
        transactionTable.getTableHeader().setForeground(NAVY);
        transactionTable.getTableHeader().setPreferredSize(
            new Dimension(0, 38)
        );
        transactionTable.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(transactionTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER));
        scrollPane.getViewport().setBackground(WHITE);

        // Filter jenis transaksi
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        filterPanel.setOpaque(false);

        JLabel filterLabel = new JLabel("Filter Transaksi: ");
        filterLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        filterLabel.setForeground(TEXT);

        historyFilter.setFont(new Font("SansSerif", Font.PLAIN, 12));
        historyFilter.setPreferredSize(new Dimension(190, 35));
        historyFilter.setBackground(WHITE);

        filterPanel.add(filterLabel);
        filterPanel.add(historyFilter);

        historyFilter.addActionListener(e -> refreshHistoryTable());

        JButton edit = primaryButton("Edit Transaksi Terpilih");
        edit.addActionListener(e -> openEditDialog());

        JButton delete = new JButton("Hapus Transaksi Terpilih");
        delete.setFont(new Font("SansSerif", Font.BOLD, 12));
        delete.setForeground(WHITE);
        delete.setBackground(new Color(190, 70, 70));
        delete.setFocusPainted(false);
        delete.setBorder(new EmptyBorder(11, 18, 11, 18));
        delete.setCursor(new Cursor(Cursor.HAND_CURSOR));

        delete.addActionListener(e -> {
            int row = transactionTable.getSelectedRow();

            if (row < 0) {
                showError("Pilih transaksi yang ingin dihapus.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin menghapus transaksi ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                String id = (String) tableModel.getValueAt(row, 5);
                service.deleteTransaction(id);
                refreshData();
            }
        });

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(12, 0, 0, 0));
        bottom.add(edit);
        bottom.add(delete);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.add(filterPanel, BorderLayout.NORTH);
        center.add(scrollPane, BorderLayout.CENTER);
        center.add(bottom, BorderLayout.SOUTH);

        panel.add(header, BorderLayout.NORTH);
        panel.add(center, BorderLayout.CENTER);

        return panel;
    }

    // ===== EDIT TRANSACTION =====

    private void openEditDialog() {
        int row = transactionTable.getSelectedRow();

        if (row < 0) {
            showError("Pilih transaksi yang ingin diedit.");
            return;
        }

        String id = (String) tableModel.getValueAt(row, 5);

        Transaction selectedTransaction = service.getTransactions()
            .stream()
            .filter(t -> t.getId().equals(id))
            .findFirst()
            .orElse(null);

        if (selectedTransaction == null) {
            showError("Transaksi tidak ditemukan.");
            return;
        }

        JDialog dialog = new JDialog(this, "Edit Transaksi", true);
        dialog.setSize(520, 470);
        dialog.setMinimumSize(new Dimension(480, 440));
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(15, 15));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(WHITE);
        form.setBorder(new EmptyBorder(20, 20, 10, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JComboBox<String> type = new JComboBox<>(
            new String[]{"Pemasukan", "Pengeluaran"}
        );
        type.setSelectedItem(selectedTransaction.getType());

        JTextField date = new JTextField(
            selectedTransaction.getDate().toString()
        );
        JTextField description = new JTextField(
            selectedTransaction.getDescription()
        );
        JTextField amount = new JTextField();
        ((AbstractDocument) amount.getDocument())
            .setDocumentFilter(new ThousandSeparatorFilter(amount));
        amount.setText(String.format("%.0f", selectedTransaction.getAmount()));

        JComboBox<String> category = new JComboBox<>();
        category.setEditable(true);

        styleInput(type);
        styleInput(date);
        styleInput(description);
        styleInput(amount);
        styleInput(category);

        Runnable updateEditCategories = () -> {
            String currentCategory = selectedTransaction.getCategory().getName();

            category.removeAllItems();

            for (Category c : service.getCategories(
                    (String) type.getSelectedItem())) {
                category.addItem(c.getName());
            }

            category.setSelectedItem(currentCategory);
        };

        updateEditCategories.run();

        type.addActionListener(e -> updateEditCategories.run());

        addFormField(form, gbc, 0, "Jenis Transaksi", type);
        addFormField(form, gbc, 1, "Tanggal (YYYY-MM-DD)", date);
        addFormField(form, gbc, 2, "Keterangan", description);
        addFormField(form, gbc, 3, "Nominal (Rupiah)", amount);
        addFormField(form, gbc, 4, "Kategori", category);

        JLabel categoryHint = new JLabel(
            "Pilih kategori atau ketik kategori baru."
        );
        categoryHint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        categoryHint.setForeground(MUTED);

        JPanel categoryPanel = new JPanel(new BorderLayout(0, 4));
        categoryPanel.setOpaque(false);
        categoryPanel.add(category, BorderLayout.CENTER);
        categoryPanel.add(categoryHint, BorderLayout.SOUTH);

        // Ganti komponen kategori pada baris terakhir dengan panel berisi petunjuk.
        form.remove(category);
        gbc.gridy = 4;
        gbc.gridx = 1;
        gbc.weightx = 0.65;
        form.add(categoryPanel, gbc);

        JButton save = primaryButton("Simpan Perubahan");
        JButton cancel = new JButton("Batal");
        cancel.setFont(new Font("SansSerif", Font.BOLD, 13));
        cancel.setFocusPainted(false);
        cancel.addActionListener(e -> dialog.dispose());

        save.addActionListener(e -> {
            try {
                LocalDate parsedDate = LocalDate.parse(date.getText().trim());
                String desc = description.getText().trim();
                Object categoryValue = category.getEditor().getItem();
                String selectedCategory = categoryValue == null
                    ? ""
                    : categoryValue.toString().trim();

                if (selectedCategory.isEmpty()) {
                    showError("Kategori wajib diisi.");
                    return;
                }

                String amountText = amount.getText().replace(".", "").trim();
                double value = Double.parseDouble(amountText);

                service.editTransaction(
                    id,
                    (String) type.getSelectedItem(),
                    parsedDate,
                    desc,
                    value,
                    selectedCategory
                );

                JOptionPane.showMessageDialog(
                    dialog,
                    "Transaksi berhasil diperbarui!",
                    "Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
                );

                refreshData();
                dialog.dispose();

            } catch (NumberFormatException ex) {
                showError("Nominal harus berupa angka yang valid.");
            } catch (DateTimeParseException ex) {
                showError("Format tanggal harus YYYY-MM-DD.");
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            } catch (Exception ex) {
                showError("Terjadi kesalahan: " + ex.getMessage());
            }
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setBackground(WHITE);
        buttons.setBorder(new EmptyBorder(0, 20, 18, 20));
        buttons.add(cancel);
        buttons.add(save);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(buttons, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    // ===== REUSABLE COMPONENTS =====

    private JPanel basePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 25));
        panel.setBackground(BACKGROUND);
        panel.setBorder(new EmptyBorder(30, 30, 30, 30));
        return panel;
    }

    private JPanel buildPageHeader(String heading, String description) {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = new JLabel(heading);
        title.setFont(new Font("SansSerif", Font.BOLD, 27));
        title.setForeground(NAVY);

        JLabel subtitle = new JLabel(description);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(MUTED);

        header.add(title);
        header.add(Box.createVerticalStrut(7));
        header.add(subtitle);

        return header;
    }

    private void styleInput(JComponent component) {
        component.setFont(new Font("SansSerif", Font.PLAIN, 13));
        component.setPreferredSize(new Dimension(300, 40));
        component.setBackground(WHITE);
    }

    private JButton primaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(WHITE);
        button.setBackground(GREEN);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(12, 22, 12, 22));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    // ===== DATA REFRESH =====

    private void refreshData() {
        FinancialReport report = service.getReport();

        balanceValue.setText(formatRupiah(report.getBalance()));
        incomeValue.setText(formatRupiah(report.getTotalIncome()));
        expenseValue.setText(formatRupiah(report.getTotalExpense()));

        refreshHistoryTable();
    }

    private void refreshHistoryTable() {
        tableModel.setRowCount(0);

        String selectedFilter =
            (String) historyFilter.getSelectedItem();

        for (Transaction t : service.getTransactions()) {

            if ("Pemasukan".equals(selectedFilter)
                    && !"Pemasukan".equals(t.getType())) {
                continue;
            }

            if ("Pengeluaran".equals(selectedFilter)
                    && !"Pengeluaran".equals(t.getType())) {
                continue;
            }

            tableModel.addRow(new Object[]{
                t.getDate(),
                t.getType(),
                t.getDescription(),
                t.getCategory().getName(),
                formatRupiah(t.getAmount()),
                t.getId()
            });
        }

        // Sembunyikan kolom ID dari tampilan pengguna.
        if (transactionTable.getColumnModel().getColumnCount() > 5) {
            transactionTable.getColumnModel().getColumn(5).setMinWidth(0);
            transactionTable.getColumnModel().getColumn(5).setMaxWidth(0);
            transactionTable.getColumnModel().getColumn(5).setWidth(0);
        }
    }

    private String formatRupiah(double value) {
        return String.format("Rp%,.0f", value).replace(',', '.');
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
            this,
            message,
            "Validasi",
            JOptionPane.ERROR_MESSAGE
        );
    }
private static class ThousandSeparatorFilter extends DocumentFilter {

    private final JTextField textField;

    public ThousandSeparatorFilter(JTextField textField) {
        this.textField = textField;
    }

    @Override
    public void insertString(
        FilterBypass fb,
        int offset,
        String text,
        AttributeSet attr
    ) throws BadLocationException {
        replace(fb, offset, 0, text, attr);
    }

    @Override
    public void remove(
        FilterBypass fb,
        int offset,
        int length
    ) throws BadLocationException {
        replace(fb, offset, length, "", null);
    }

    @Override
    public void replace(
        FilterBypass fb,
        int offset,
        int length,
        String text,
        AttributeSet attrs
    ) throws BadLocationException {

        String current = fb.getDocument().getText(
            0, fb.getDocument().getLength()
        );

        String inserted = text == null ? "" : text;

        String combined =
            current.substring(0, offset)
            + inserted
            + current.substring(offset + length);

        String digits = combined.replaceAll("[^0-9]", "");

        String formatted = addSeparators(digits);
        System.out.println("FILTER AKTIF: " + formatted);

        int digitsBeforeCaret =
            countDigits(current.substring(0, offset))
            + countDigits(inserted);

        fb.replace(
            0,
            fb.getDocument().getLength(),
            formatted,
            attrs
        );

        int caret = positionForDigitCount(
            formatted,
            digitsBeforeCaret
        );

        SwingUtilities.invokeLater(() ->
            textField.setCaretPosition(
                Math.min(caret, textField.getDocument().getLength())
            )
        );
    }

    private static String addSeparators(String digits) {
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < digits.length(); i++) {
            if (i > 0 && (digits.length() - i) % 3 == 0) {
                result.append('.');
            }
            result.append(digits.charAt(i));
        }

        return result.toString();
    }

    private static int countDigits(String text) {
        int count = 0;

        for (char c : text.toCharArray()) {
            if (Character.isDigit(c)) {
                count++;
            }
        }

        return count;
    }

    private static int positionForDigitCount(
        String text,
        int digitCount
    ) {
        if (digitCount <= 0) {
            return 0;
        }

        int count = 0;

        for (int i = 0; i < text.length(); i++) {
            if (Character.isDigit(text.charAt(i))) {
                count++;
            }

            if (count == digitCount) {
                return i + 1;
            }
        }

        return text.length();
    }
}
}