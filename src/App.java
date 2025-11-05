import javax.swing.*;

public class App {
    public static void main(String[] args) {
        //use invokeLater to ensure that gui excuted on the event dispatch
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new MusicPlayerGUI().setVisible(true);



            }
        });

    }
}