package MarksAssignment.GUI.Notepad;

import java.awt.*;
import java.io.*;
import java.awt.event.*;

public class NotepadFunctionality {

    private Frame frame;
    private TextArea textArea;

    private File currentFile = null;
    private String lastSavedContent = "";

    private String lastSearchText = "";
    private int lastFindIndex = 0;

    public NotepadFunctionality(Frame frame, TextArea textArea)
    {
        this.frame = frame;
        this.textArea = textArea;
    }

    // ====== FILE OPERATIONS ======

    public void newFile()
    {
        if (!confirmSave()) return;

        textArea.setText("");
        currentFile = null;
        lastSavedContent = "";
        frame.setTitle("NEW--TAB");
    }


    // ====== OPEN FILE ======

    public void openFile()
    {
        if (!confirmSave()) return;

        FileDialog fd = new FileDialog(frame, "Open", FileDialog.LOAD);
        fd.setVisible(true);

        if (fd.getFile() != null)
        {
            currentFile = new File(fd.getDirectory(), fd.getFile());

            try (BufferedReader br = new BufferedReader(new FileReader(currentFile)))
            {
                textArea.setText("");
                StringBuilder sb = new StringBuilder();
                String line;

                while ((line = br.readLine()) != null)
                {
                    sb.append(line).append(System.lineSeparator());
                }

                textArea.setText(sb.toString());

                lastSavedContent = textArea.getText();
                frame.setTitle(currentFile.getName());
            }
            catch (Exception e)
            {
                showMessage("Error opening file");
            }
        }
    }


    // ====== SAVE FILE ======

    public void saveFile()
    {
        if (currentFile == null)
        {
            saveAsFile();
            return;
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(currentFile)))
        {
            bw.write(textArea.getText());
            lastSavedContent = textArea.getText();
        }
        catch (Exception e)
        {
            showMessage("Error saving file");
        }
    }

    // ====== SAVE AS ======

    public void saveAsFile()
    {
        FileDialog fd = new FileDialog(frame, "Save", FileDialog.SAVE);
        fd.setVisible(true);

        if (fd.getFile() != null)
        {
            currentFile = new File(fd.getDirectory(), fd.getFile());
            frame.setTitle(currentFile.getName());
            saveFile();
        }
    }

    public void exitApp()
    {
        if (confirmSave())
        {
            System.exit(0);
        }
    }

    // ====== SAVE CONFIRM DIALOG ======

    private boolean confirmSave()
    {
        String currentContent = textArea.getText();

        if (currentContent.equals(lastSavedContent))
        {
            return true;
        }

        Dialog dialog = new Dialog(frame, "Save Changes?", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(350, 150);
        dialog.setLocationRelativeTo(frame);

        Label message = new Label("Do you want to save changes?", Label.CENTER);
        dialog.add(message, BorderLayout.CENTER);

        Panel buttonPanel = new Panel();

        Button saveBtn = new Button("Save");
        Button dontSaveBtn = new Button("Don't Save");
        Button cancelBtn = new Button("Cancel");

        buttonPanel.add(saveBtn);
        buttonPanel.add(dontSaveBtn);
        buttonPanel.add(cancelBtn);

        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.addWindowListener(new WindowAdapter()
        {
            public void windowClosing(WindowEvent e)
            {
                dialog.dispose();
            }
        });

        final boolean[] result = {false};

        saveBtn.addActionListener(e ->
        {
            saveFile();
            result[0] = true;
            dialog.dispose();
        });

        dontSaveBtn.addActionListener(e ->
        {
            result[0] = true;
            dialog.dispose();
        });

        cancelBtn.addActionListener(e ->
        {
            result[0] = false;
            dialog.dispose();
        });

        dialog.setVisible(true);

        return result[0];
    }

    // ====== FIND ======

    public void OpenFindDialog()
    {
        Dialog dialog = new Dialog(frame, "Find", false);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 150);
        dialog.setLocationRelativeTo(frame);

        Panel inputPanel = new Panel(new FlowLayout());
        Label label = new Label("Find:");
        TextField findField = new TextField(20);

        inputPanel.add(label);
        inputPanel.add(findField);

        dialog.add(inputPanel, BorderLayout.CENTER);

        dialog.addWindowListener(new WindowAdapter()
        {
            public void windowClosing(WindowEvent e)
            {
                dialog.dispose();
            }
        });


        Panel buttonPanel = new Panel();

        Button findBtn = new Button("Find");
        Button findNextBtn = new Button("Find Next");
        Button closeBtn = new Button("Close");

        buttonPanel.add(findBtn);
        buttonPanel.add(findNextBtn);
        buttonPanel.add(closeBtn);

        dialog.add(buttonPanel, BorderLayout.SOUTH);

        findBtn.addActionListener(e ->
        {
            lastSearchText = findField.getText();
            lastFindIndex = 0;
            findNext();
        });

        findNextBtn.addActionListener(e -> findNext());

        closeBtn.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }


    // ===== FIND-NEXT =====

    private void findNext()
    {
        if (lastSearchText == null || lastSearchText.isEmpty())
            return;

        String originalText = textArea.getText();
        String searchText = originalText.replace("\r", "");

        int index = searchText.indexOf(lastSearchText, lastFindIndex);

        if (index != -1)
        {
            textArea.requestFocus();

            textArea.select(index, index + lastSearchText.length());

            lastFindIndex = index + lastSearchText.length();
        }
        else
        {
            showMessage("Text not found");
            lastFindIndex = 0;
        }
    }


    // ====== FIND & REPLACE ======

    public void ReplaceDialog() {
        Dialog dialog = new Dialog(frame, "Find & Replace", false);
        dialog.setLayout(new GridLayout(3, 1));
        dialog.setSize(450, 200);
        dialog.setLocationRelativeTo(frame);

        Panel p1 = new Panel();
        Label findLabel = new Label("Find:");
        TextField findField = new TextField(20);
        p1.add(findLabel);
        p1.add(findField);

        Panel p2 = new Panel();
        Label replaceLabel = new Label("Replace:");
        TextField replaceField = new TextField(20);
        p2.add(replaceLabel);
        p2.add(replaceField);

        Panel p3 = new Panel();

        Button replaceBtn = new Button("Replace");
        Button replaceAllBtn = new Button("Replace All");
        Button closeBtn = new Button("Close");

        p3.add(replaceBtn);
        p3.add(replaceAllBtn);
        p3.add(closeBtn);

        dialog.add(p1);
        dialog.add(p2);
        dialog.add(p3);

        dialog.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                dialog.dispose();
            }
        });


        replaceBtn.addActionListener(e ->
        {
            String findText = findField.getText();
            String replaceText = replaceField.getText();

            if (findText.isEmpty()) return;

            lastSearchText = findText;

            int start = textArea.getSelectionStart();
            int end = textArea.getSelectionEnd();

            if (textArea.getSelectedText() != null &&
                    textArea.getSelectedText().equals(findText))
            {

                textArea.replaceRange(replaceText, start, end);

                lastFindIndex = start + replaceText.length();
            }

            findNext();
        });


        replaceAllBtn.addActionListener(e ->
        {
            String updated = textArea.getText()
                    .replace(findField.getText(), replaceField.getText());

            textArea.setText(updated);
        });

        closeBtn.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    // ====== MESSAGE ======

    private void showMessage(String msg)
    {
        Dialog d = new Dialog(frame, "Message", true);
        d.setLayout(new FlowLayout());
        d.setSize(250, 120);
        d.setLocationRelativeTo(frame);

        Label l = new Label(msg);
        Button ok = new Button("OK");

        ok.addActionListener(e -> d.dispose());

        d.add(l);
        d.add(ok);

        d.setVisible(true);
    }
}