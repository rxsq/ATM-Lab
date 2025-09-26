package ui;

import java.awt.*;
import javax.swing.*;

/*

Note: Used AI for helping with the drawing of visual components on splash screen + animation

*/

public class Draw extends JPanel implements Runnable{
	
	private volatile boolean running = false;
	private Thread animThread;
	
	private int offset = 0;
	
	public void start() {
		if (animThread != null && animThread.isAlive()) return;
		running = true;
		animThread = new Thread(this, "SplashAnim");
		animThread.setDaemon(true);
		animThread.start();
	}
	
	public void stop() {
		running = false;
	}
	
	public void paintComponent(Graphics g) {
		super.paintComponent(g);
		final int w = getWidth();
		final int h = getHeight();
		Graphics2D g2d = (Graphics2D) g.create();
		
		// Smooth edges
		g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		
		// Background
		g2d.setColor(new Color(245, 248, 255));
		g2d.fillRect(0, 0, w, h);
		
		// Title
		g2d.setFont(getFont().deriveFont(Font.BOLD, 26f));
		g2d.setColor(new Color(30, 60, 120));
		g2d.drawString("Bank of Canada ATM", 28, 70);
		
        // Animated diagonal lines
        g2d.setStroke(new BasicStroke(2f));
        g2d.setColor(new Color(120, 160, 255, 150));
        int spacing = 24;
        for (int x = -w; x < w * 2; x += spacing) {
            int xx = x + offset;
            g2d.drawLine(xx, 120, xx - 120, h - 20);
        }
        
        // Card shape with shadow
        int cardW = 180, cardH = 110;
        int cx = w - cardW - 10, cy = 30;
        g2d.setColor(new Color(0, 0, 0, 40));
        g2d.fillRoundRect(cx + 4, cy + 6, cardW, cardH, 16, 16);
        g2d.setColor(Color.WHITE);
        g2d.fillRoundRect(cx, cy, cardW, cardH, 16, 16);

        // Card details
        g2d.setColor(new Color(40, 40, 40));
        g2d.setFont(getFont().deriveFont(Font.PLAIN, 12f));
        g2d.drawString("CARD", cx + 14, cy + 24);
        g2d.setFont(getFont().deriveFont(Font.BOLD, 16f));
        g2d.drawString("**** 1234", cx + 14, cy + 52);
        g2d.setFont(getFont().deriveFont(Font.PLAIN, 12f));
        g2d.drawString("Vanscoy", cx + 14, cy + 80);

        g2d.dispose();
	}

	@Override
	public void run() {
		try {
			while (running) {
				offset = (offset + 4) % 48;
				SwingUtilities.invokeLater(this::repaint);
				Thread.sleep(66);
			}
		} catch (InterruptedException e) {};
	}
}
