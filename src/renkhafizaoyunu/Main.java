package renkhafizaoyunu;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

                Model model = new Model();
                View view = new View();
                new Controller(model, view);

                view.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}