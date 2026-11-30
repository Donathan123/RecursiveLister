import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.io.File;
import java.util.Arrays;

/**
 * Swing GUI that lets the user pick a directory with a JFileChooser and then
 * recursively lists every file in that directory and all of its sub-directories.
 *
 * Recursion:
 *   - Base (terminal) case: the item is a file -> display it.
 *   - Recursive case: the item is a directory -> display it, then call
 *     listFiles() on each of its children.
 */
public class RecursiveListerFrame extends JFrame
{
    private static final Color HEADER_COLOR = new Color(34, 49, 63);
    private static final Color ACCENT_COLOR = new Color(52, 152, 219);
    private static final Color QUIT_COLOR = new Color(192, 57, 43);

    private JTextArea fileTextArea;
    private JLabel statusLabel;

    private int fileCount;
    private int dirCount;

    public RecursiveListerFrame()
    {
        super("Recursive File Lister");

        JPanel mainPnl = new JPanel(new BorderLayout());
        mainPnl.add(createTitlePanel(), BorderLayout.NORTH);
        mainPnl.add(createDisplayPanel(), BorderLayout.CENTER);
        mainPnl.add(createControlPanel(), BorderLayout.SOUTH);
        add(mainPnl);

        // Size the frame relative to the screen and center it
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(screen.width * 3 / 5, screen.height * 3 / 4);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    // ---------- GUI construction ----------

    private JPanel createTitlePanel()
    {
        JPanel titlePnl = new JPanel(new GridLayout(2, 1));
        titlePnl.setBackground(HEADER_COLOR);
        titlePnl.setBorder(new EmptyBorder(12, 10, 12, 10));

        JLabel titleLbl = new JLabel("Recursive File Lister", SwingConstants.CENTER);
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 30));
        titleLbl.setForeground(Color.WHITE);

        JLabel subtitleLbl = new JLabel("Pick a folder to list every file inside it and all of its sub-folders",
                SwingConstants.CENTER);
        subtitleLbl.setFont(new Font("SansSerif", Font.ITALIC, 14));
        subtitleLbl.setForeground(new Color(200, 214, 229));

        titlePnl.add(titleLbl);
        titlePnl.add(subtitleLbl);
        return titlePnl;
    }

    private JPanel createDisplayPanel()
    {
        JPanel displayPnl = new JPanel(new BorderLayout());
        displayPnl.setBorder(new EmptyBorder(10, 10, 5, 10));

        fileTextArea = new JTextArea();
        fileTextArea.setEditable(false);
        fileTextArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        fileTextArea.setMargin(new Insets(6, 6, 6, 6));

        JScrollPane scroller = new JScrollPane(fileTextArea);
        scroller.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(ACCENT_COLOR, 2), "Files",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 14), ACCENT_COLOR));

        statusLabel = new JLabel("No directory selected.");
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        statusLabel.setBorder(new EmptyBorder(5, 2, 0, 2));

        displayPnl.add(scroller, BorderLayout.CENTER);
        displayPnl.add(statusLabel, BorderLayout.SOUTH);
        return displayPnl;
    }

    private JPanel createControlPanel()
    {
        JPanel controlPnl = new JPanel(new GridLayout(1, 2, 15, 0));
        controlPnl.setBorder(new EmptyBorder(5, 10, 10, 10));

        JButton startBtn = makeButton("Start", ACCENT_COLOR);
        startBtn.addActionListener(e -> chooseAndList());

        JButton quitBtn = makeButton("Quit", QUIT_COLOR);
        quitBtn.addActionListener(e -> System.exit(0));

        controlPnl.add(startBtn);
        controlPnl.add(quitBtn);
        return controlPnl;
    }

    private JButton makeButton(String text, Color color)
    {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 18));
        btn.setForeground(Color.WHITE);
        btn.setBackground(color);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(0, 45));
        return btn;
    }

    // ---------- Behavior ----------

    /** Shows a directories-only JFileChooser and lists the chosen folder. */
    private void chooseAndList()
    {
        JFileChooser chooser = new JFileChooser(new File(System.getProperty("user.dir")));
        chooser.setDialogTitle("Choose a directory to list");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setAcceptAllFileFilterUsed(false);

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
        {
            File chosenDir = chooser.getSelectedFile();

            fileTextArea.setText("");
            fileCount = 0;
            dirCount = 0;

            fileTextArea.append("Listing: " + chosenDir.getAbsolutePath() + "\n");
            fileTextArea.append("=".repeat(60) + "\n");

            listFiles(chosenDir, 0);

            fileTextArea.setCaretPosition(0);
            statusLabel.setText("Directory: " + chosenDir.getAbsolutePath()
                    + "   |   Files: " + fileCount + "   |   Sub-folders: " + dirCount);
        }
        else
        {
            statusLabel.setText("No directory selected.");
        }
    }

    /**
     * Recursively lists every file in dir and its sub-directories.
     *
     * @param dir   the directory to list
     * @param depth how deep we are (used only for indenting the output)
     */
    private void listFiles(File dir, int depth)
    {
        File[] contents = dir.listFiles();

        // listFiles() returns null if the folder can't be read (permissions, etc.)
        if (contents == null)
        {
            fileTextArea.append(indent(depth) + "[cannot read " + dir.getName() + "]\n");
            return;
        }

        Arrays.sort(contents); // keep output in a predictable order

        for (File f : contents)
        {
            if (f.isDirectory())
            {
                // Recursive case: show the folder, then recurse into it
                dirCount++;
                fileTextArea.append(indent(depth) + "[DIR] " + f.getName() + File.separator + "\n");
                listFiles(f, depth + 1);
            }
            else
            {
                // Terminal case: it's a file, so display it
                fileCount++;
                fileTextArea.append(indent(depth) + f.getName() + "\n");
            }
        }
    }

    private String indent(int depth)
    {
        return "    ".repeat(depth);
    }
}
