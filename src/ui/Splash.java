package ui;

import javax.swing.*;

public class Splash extends JFrame implements Runnable {
    private final Draw panel = new Draw();

    public Splash() {
        setUndecorated(true);
        setBounds(100,100,500,200);
        setLocationRelativeTo(null);
        getContentPane().add(panel);
        setVisible(true);
        
        // Start animation
        panel.start(); 

        Thread t = new Thread(this, "SplashCloser");
        t.setDaemon(true);
        t.start();
    }

    @Override
    public void run() {
    	// Force splash to run for 2 seconds so it is visual 
        try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
        SwingUtilities.invokeLater(() -> {
            panel.stop();  
            dispose();
            new ATMApp().setVisible(true);
        });
    }
}

