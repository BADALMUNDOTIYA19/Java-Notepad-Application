package MarksAssignment.GUI.Notepad;

import java.awt.*;
import java.awt.event.*;

public class NotepadUI implements ActionListener
{
    private Frame frame;
    private TextArea textArea;

    private MenuItem newItem, openItem, saveItem, saveAsItem, exitItem;
    private MenuItem findItem, findAndReplaceItem;

    private NotepadFunctionality functions;

    public NotepadUI()
    {
        frame = new Frame("Notepad");
        frame.setSize(700, 500);
        frame.setLayout(new BorderLayout());
        frame.setLocation(300, 150);

        Image icon = Toolkit.getDefaultToolkit()
                .getImage(getClass().getResource("notepadIcon2.png"));
        frame.setIconImage(icon);

        textArea = new TextArea();
        frame.add(textArea, BorderLayout.CENTER);

        // Initialize functionality
        functions = new NotepadFunctionality(frame, textArea);

        // Window close
        frame.addWindowListener(new WindowAdapter()
        {
            public void windowClosing(WindowEvent e)
            {
                functions.exitApp();
            }
        });

        createMenuBar();
        addMenuActions();

        frame.setVisible(true);
    }

    private void createMenuBar()
    {
        MenuBar menubar = new MenuBar();
        frame.setMenuBar(menubar);

        // FILE MENU
        Menu fileMenu = new Menu("File");

        newItem = new MenuItem("New", new MenuShortcut(KeyEvent.VK_N));
        openItem = new MenuItem("Open", new MenuShortcut(KeyEvent.VK_O));
        saveItem = new MenuItem("Save", new MenuShortcut(KeyEvent.VK_S));
        saveAsItem = new MenuItem("Save As", new MenuShortcut(KeyEvent.VK_S, true));
        exitItem = new MenuItem("Exit");

        fileMenu.add(newItem);
        fileMenu.add(openItem);
        fileMenu.add(saveItem);
        fileMenu.add(saveAsItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        menubar.add(fileMenu);

        // EDIT MENU
        Menu editMenu = new Menu("Edit");

        findItem = new MenuItem("Find", new MenuShortcut(KeyEvent.VK_F));
        findAndReplaceItem = new MenuItem("Find & Replace", new MenuShortcut(KeyEvent.VK_H));

        editMenu.add(findItem);
        editMenu.add(findAndReplaceItem);

        menubar.add(editMenu);
    }

    private void addMenuActions()
    {
        // File menu
        newItem.addActionListener(e -> functions.newFile());
        openItem.addActionListener(e -> functions.openFile());
        saveItem.addActionListener(e -> functions.saveFile());
        saveAsItem.addActionListener(e -> functions.saveAsFile());
        exitItem.addActionListener(e -> functions.exitApp());



         //Edit menu
        findItem.addActionListener(e -> functions.OpenFindDialog());
        findAndReplaceItem.addActionListener(e -> functions.ReplaceDialog());
    }

    @Override
    public void actionPerformed(ActionEvent e)
    {
        // Not required because we are using lambda listeners
    }
}