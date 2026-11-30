import javax.swing.*;

/**
 * Entry point for the Recursive File Lister (IT 2045C Lab 11).
 * Launches the GUI on the Swing event dispatch thread.
 */
public class RecursiveListerRunner
{
    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(() -> new RecursiveListerFrame());
    }
}
