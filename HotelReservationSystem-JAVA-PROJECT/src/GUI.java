import gui.MainFrame;
import javax.swing.SwingUtilities;

public class GUI {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new MainFrame();
        });

    }
}