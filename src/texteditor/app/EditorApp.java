package texteditor.app;

import texteditor.view.EditorFrame;
import javax.swing.SwingUtilities;

/**
 * PATTERN: Singleton
 * Uygulama genelinde tek bir EditorApp örneği bulunur.
 * Double-checked locking ile thread-safe singleton.
 */
public class EditorApp {

    private static volatile EditorApp instance;
    private EditorFrame mainFrame;
    private String lastOpenedDir = System.getProperty("user.home");

    private EditorApp() {}

    public static EditorApp getInstance() {
        if (instance == null) {
            synchronized (EditorApp.class) {
                if (instance == null) {
                    instance = new EditorApp();
                }
            }
        }
        return instance;
    }

    public void launch() {
        SwingUtilities.invokeLater(() -> {
            mainFrame = new EditorFrame();
            mainFrame.setVisible(true);
        });
    }

    public String getLastOpenedDir()           { return lastOpenedDir; }
    public void   setLastOpenedDir(String dir) { this.lastOpenedDir = dir; }
    public EditorFrame getMainFrame()          { return mainFrame; }
}
