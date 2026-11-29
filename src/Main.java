import ui.MainFrame;

import javax.swing.*;
import java.awt.Color;

/**
 * OOP Concept: Application Entry Point
 * Main initializes the runtime environment, configures global Swing look-and-feel properties,
 * and launches MainFrame on the Event Dispatch Thread (EDT) for thread safety.
 */
public class Main {
    public static void main(String[] args) {
        // Enable subpixel anti-aliasing for text rendering across all Swing components
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        // Set clean cross-platform look and feel to prevent OS dark mode conflicts
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Apply native Inter typography globally to all Swing controls
        MainFrame.applyGlobalUIFont(MainFrame.getRegular(14f));

        // Setup base neutral color palette for consistent appearance
        UIManager.put("Panel.background", new Color(248, 250, 252));
        UIManager.put("TextField.background", Color.WHITE);
        UIManager.put("TextField.foreground", new Color(15, 23, 42));
        UIManager.put("TextField.caretForeground", new Color(15, 23, 42));
        UIManager.put("TextArea.background", Color.WHITE);
        UIManager.put("TextArea.foreground", new Color(15, 23, 42));
        UIManager.put("TabbedPane.foreground", new Color(15, 23, 42));
        UIManager.put("TabbedPane.selectedForeground", new Color(15, 23, 42));

        // Safely launch GUI on the Swing Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
