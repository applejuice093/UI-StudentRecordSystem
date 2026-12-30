package studentmanagementsystem;

/**
 * Application entry point: opens the login window.
 */
public class StudentManagementSystem {

    /**
     * @param args the command line arguments (unused)
     */
    public static void main(String[] args) {
        if (java.awt.GraphicsEnvironment.isHeadless()) {
            System.err.println("Student Record System needs a graphical desktop session. "
                    + "Unit tests can still be run with: make test");
            System.exit(1);
            return;
        }
        // Swing components must be created on the Event Dispatch Thread.
        java.awt.EventQueue.invokeLater(() -> {
            // Use the same look and feel as the forms' individual launchers.
            try {
                for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        javax.swing.UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
                java.util.logging.Logger.getLogger(StudentManagementSystem.class.getName())
                        .log(java.util.logging.Level.WARNING, "Using the default look and feel", ex);
            }
            new LoginForm().setVisible(true);
        });
    }
}
