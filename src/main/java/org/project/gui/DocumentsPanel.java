package org.project.gui;


import org.project.model.Document;
import org.project.model.DocumentType;
import org.project.model.User;
import org.project.factory.DocumentFactory;
import org.project.repository.DocumentRepo;
import org.project.service.DocumentService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.Arrays;
import java.util.List;
public class DocumentsPanel extends JPanel {
    private final User user;
    private final DocumentService service;
    private final DocumentRepo repository;

    private JTable table;
    private DefaultTableModel tableModel;

    public DocumentsPanel(User user) {

        this.user = user;
        this.service = new DocumentService();
        this.repository = DocumentRepo.getInstance();

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel title = new JLabel("Documents Management");
        title.setFont(new Font("Arial", Font.BOLD, 25));

        add(title, BorderLayout.NORTH);

        String[] columns = {"ID", "Name", "Type", "File Path"};

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(30);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));

        JScrollPane scrollPane = new JScrollPane(table);

        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonsPanel = new JPanel(new GridLayout(2, 4, 8, 8));
        buttonsPanel.setOpaque(false);

        JButton openButton = new JButton("Open Document");
        JButton addButton = new JButton("Add Document");
        JButton deleteButton = new JButton("Delete Document");
        JButton exportButton = new JButton("Export Secured");
        JButton restoreButton = new JButton("Restore Secured");
        JButton backupButton = new JButton("Backup to Cloud");
        JButton refreshButton = new JButton("Refresh");

        openButton.addActionListener(e -> openDocument());
        addButton.addActionListener(e -> addDocument());
        deleteButton.addActionListener(e -> deleteDocument());
        exportButton.addActionListener(e -> exportSecured());
        restoreButton.addActionListener(e -> restoreSecured());
        backupButton.addActionListener(e -> backupToCloud());
        refreshButton.addActionListener(e -> refreshTable());

        buttonsPanel.add(openButton);
        buttonsPanel.add(addButton);
        buttonsPanel.add(deleteButton);
        buttonsPanel.add(exportButton);
        buttonsPanel.add(restoreButton);
        buttonsPanel.add(backupButton);
        buttonsPanel.add(refreshButton);

        add(buttonsPanel, BorderLayout.SOUTH);

        // Apply permissions
        addButton.setEnabled(user.canAdd());
        deleteButton.setEnabled(user.canDelete());
        exportButton.setEnabled(user.canSecure());
        restoreButton.setEnabled(user.canSecure());
        backupButton.setEnabled(user.canSecure());

        if (!user.canSecure()) {
            exportButton.setToolTipText("Admin only");
            restoreButton.setToolTipText("Admin only");
            backupButton.setToolTipText("Admin only");
        }

        refreshTable();
    }

    private void refreshTable() {

        tableModel.setRowCount(0);

        List<Document> documents = repository.getAllDocuments();

        for (Document document : documents) {
            tableModel.addRow(new Object[]{
                    document.getId(),
                    document.getName(),
                    document.getType(),
                    document.getFilePath()
            });
        }
    }




    private void openDocument() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a document first."
            );
            return;
        }

        int id = (int) tableModel.getValueAt(selectedRow, 0);

        Document document = repository.findById(id);

        if (document == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Document not found."
            );
            return;
        }

        if (!user.canView()) {
            JOptionPane.showMessageDialog(
                    this,
                    "You do not have permission to open documents."
            );
            return;
        }

        try {

            java.io.File file = new java.io.File(document.getFilePath());

            if (!file.exists() || !file.isFile()) {
                JOptionPane.showMessageDialog(
                        this,
                        "File does not exist at the saved path."
                );
                return;
            }

            if (!java.awt.Desktop.isDesktopSupported()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Opening files is not supported on this system."
                );
                return;
            }

            java.awt.Desktop.getDesktop().open(file);

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not open document: " + ex.getMessage(),
                    "Open Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }


    private void addDocument() {

        // 1. Create input fields
        JTextField nameField = new JTextField();

        JComboBox<DocumentType> typeCombo =
                new JComboBox<>(DocumentType.values());

        JTextField pathField = new JTextField();
        pathField.setEditable(true);
        pathField.setPreferredSize(new Dimension(300, 35));

        // 2. Browse button
        JButton browseButton = new JButton("Browse File");

        browseButton.addActionListener(e -> {

            JFileChooser fileChooser = new JFileChooser();

            int result = fileChooser.showOpenDialog(this);

            if (result == JFileChooser.APPROVE_OPTION) {

                java.io.File selectedFile =
                        fileChooser.getSelectedFile();

                pathField.setText(selectedFile.getAbsolutePath());

                if (nameField.getText().trim().isEmpty()) {
                    nameField.setText(selectedFile.getName());
                }
            }
        });

        // 3. Create form
        JPanel form = new JPanel(new GridLayout(3, 2, 10, 15));

        form.add(new JLabel("Document Name:"));
        form.add(nameField);

        form.add(new JLabel("Document Type:"));
        form.add(typeCombo);

        form.add(new JLabel("File Path:"));

        JPanel filePanel = new JPanel(new BorderLayout(5, 0));
        filePanel.add(pathField, BorderLayout.CENTER);
        filePanel.add(browseButton, BorderLayout.EAST);

        form.add(filePanel);

        // 4. Show dialog
        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                "Add New Document",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        // 5. Read values
        try {

            String name = nameField.getText().trim();
            String path = pathField.getText().trim();

            DocumentType type =
                    (DocumentType) typeCombo.getSelectedItem();

            // 6. Validate inputs
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please enter document name.",
                        "Validation Error",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            if (path.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please enter file path or select a file using Browse.",
                        "Validation Error",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            java.io.File selectedFile = new java.io.File(path);

            if (!selectedFile.exists() || !selectedFile.isFile()) {
                JOptionPane.showMessageDialog(
                        this,
                        "The selected file does not exist!",
                        "Invalid File",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            if (!isValidFile(path, type)) {
                JOptionPane.showMessageDialog(
                        this,
                        "File extension does not match document type!",
                        "Invalid File Type",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            // 7. Create document using Factory (id 0 = temporary, the database assigns the real one)
            Document document = DocumentFactory.createDocument(
                    type,
                    0,
                    name,
                    path
            );

            // 8. Save through Service and Repository
            service.addDocument(user, document);

            // A real id is assigned only after a successful save
            if (document.getId() == 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "The document could not be added. Check your permissions and the database connection.",
                        "Add Failed",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            // The success toast is shown by the Observer, so there is no extra dialog here
            refreshTable();

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error adding document: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }


    private void deleteDocument() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a document first."
            );
            return;
        }

        int id = (int) tableModel.getValueAt(selectedRow, 0);

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this document?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation == JOptionPane.YES_OPTION) {
            service.deleteDocument(user, id);
            refreshTable();
        }
    }

    // ---------- Adapter feature: backup through DocumentStorage ----------

    private void backupToCloud() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a document first.");
            return;
        }

        int id = (int) tableModel.getValueAt(selectedRow, 0);

        try {

            if (service.backupDocument(user, id)) {
                JOptionPane.showMessageDialog(this,
                        "Document backed up to the cloud successfully.",
                        "Backup", JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(this,
                    "Backup failed: " + ex.getMessage(),
                    "Backup Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------- Decorator feature: compress / encrypt ----------

    private void exportSecured() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a document first.");
            return;
        }

        int id = (int) tableModel.getValueAt(selectedRow, 0);
        Document document = repository.findById(id);

        if (document == null) {
            JOptionPane.showMessageDialog(this, "Document not found.");
            return;
        }

        if (!new File(document.getFilePath()).isFile()) {
            JOptionPane.showMessageDialog(this, "File does not exist at the saved path.");
            return;
        }

        JCheckBox compressBox = new JCheckBox("Compress (GZIP)", true);
        JCheckBox encryptBox = new JCheckBox("Encrypt (AES-256)");
        JPasswordField passwordField = new JPasswordField();
        passwordField.setEnabled(false);
        encryptBox.addActionListener(e -> passwordField.setEnabled(encryptBox.isSelected()));

        JPanel form = new JPanel(new GridLayout(0, 1, 5, 8));
        form.add(new JLabel("Document: " + document.getName()));
        form.add(compressBox);
        form.add(encryptBox);
        form.add(new JLabel("Password:"));
        form.add(passwordField);

        int result = JOptionPane.showConfirmDialog(
                this, form, "Export Secured Copy",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        boolean compress = compressBox.isSelected();
        boolean encrypt = encryptBox.isSelected();
        char[] password = passwordField.getPassword();

        try {

            if (!compress && !encrypt) {
                JOptionPane.showMessageDialog(this,
                        "Select at least one option (compress or encrypt).",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (encrypt && password.length < 4) {
                JOptionPane.showMessageDialog(this,
                        "Password must be at least 4 characters.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File(document.getName() + ".dms"));

            if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                return;
            }

            boolean exported = service.exportSecured(
                    user, id, chooser.getSelectedFile().toPath(),
                    compress, encrypt, password
            );

            if (exported) {
                JOptionPane.showMessageDialog(this,
                        "Secured copy saved successfully.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(this,
                    "Export failed: " + ex.getMessage(),
                    "Export Error", JOptionPane.ERROR_MESSAGE);

        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private void restoreSecured() {

        JFileChooser openChooser = new JFileChooser();
        openChooser.setDialogTitle("Select a secured (.dms) file");

        if (openChooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File source = openChooser.getSelectedFile();
        char[] password = new char[0];

        try {

            int flags = service.readFlags(source.toPath());

            if ((flags & DocumentService.FLAG_ENCRYPTED) != 0) {
                JPasswordField passwordField = new JPasswordField();
                int result = JOptionPane.showConfirmDialog(
                        this, passwordField, "Enter the file password",
                        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
                );
                if (result != JOptionPane.OK_OPTION) {
                    return;
                }
                password = passwordField.getPassword();
            }

            String defaultName = source.getName().endsWith(".dms")
                    ? source.getName().substring(0, source.getName().length() - 4)
                    : source.getName() + ".restored";

            JFileChooser saveChooser = new JFileChooser();
            saveChooser.setDialogTitle("Save the restored file");
            saveChooser.setSelectedFile(new File(source.getParentFile(), defaultName));

            if (saveChooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                return;
            }

            service.restoreSecured(
                    user, source.toPath(),
                    saveChooser.getSelectedFile().toPath(), password
            );

            JOptionPane.showMessageDialog(this,
                    "File restored successfully.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);

            offerToAddRestored(saveChooser.getSelectedFile());

        } catch (java.security.GeneralSecurityException ex) {

            JOptionPane.showMessageDialog(this,
                    "Wrong password or the file was modified.",
                    "Restore Error", JOptionPane.ERROR_MESSAGE);

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(this,
                    "Restore failed: " + ex.getMessage(),
                    "Restore Error", JOptionPane.ERROR_MESSAGE);

        } finally {
            Arrays.fill(password, '\0');
        }
    }

    /** After a restore, lets the user register the recovered file as a normal document. */
    private void offerToAddRestored(File restored) {

        if (!user.canAdd()) {
            return;
        }

        DocumentType type = detectType(restored.getName());

        if (type == null) {
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Add the restored file to the system as a " + type + " document?",
                "Add Document",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        Document document = DocumentFactory.createDocument(
                type, 0, restored.getName(), restored.getAbsolutePath()
        );

        service.addDocument(user, document);
        refreshTable();
    }

    private DocumentType detectType(String fileName) {

        String name = fileName.toLowerCase();

        if (name.endsWith(".pdf")) return DocumentType.PDF;
        if (name.endsWith(".doc") || name.endsWith(".docx")) return DocumentType.WORD;
        if (name.endsWith(".xls") || name.endsWith(".xlsx")) return DocumentType.EXCEL;

        return null;
    }

    private boolean isValidFile(String filePath, DocumentType type) {

        String path = filePath.toLowerCase();

        switch (type) {
            case PDF:
                return path.endsWith(".pdf");

            case WORD:
                return path.endsWith(".doc") || path.endsWith(".docx");

            case EXCEL:
                return path.endsWith(".xls") || path.endsWith(".xlsx");

            default:
                return false;
        }
    }

}