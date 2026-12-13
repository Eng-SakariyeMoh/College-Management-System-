package forms;

import javax.swing.*;
import java.awt.*;

public class SplashScreen extends JFrame {
    private JProgressBar progressBar;

    public SplashScreen() {
        setUndecorated(true);
        setSize(520, 300);
        setLocationRelativeTo(null);
        setLayout(null);
        getContentPane().setBackground(new Color(20, 50, 90));

        JLabel title = new JLabel("COLLEGE MANAGEMENT SYSTEM", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        title.setBounds(40, 80, 440, 40);
        add(title);

        JLabel subtitle = new JLabel("Loading, please wait...", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(Color.LIGHT_GRAY);
        subtitle.setBounds(40, 130, 440, 30);
        add(subtitle);

        progressBar = new JProgressBar(0, 100);
        progressBar.setBounds(90, 190, 340, 25);
        progressBar.setStringPainted(true);
        progressBar.setForeground(new Color(0, 150, 136));
        add(progressBar);

        setVisible(true);
        startLoading();
    }

    private void startLoading() {
        new Thread(() -> {
            try {
                for (int i = 0; i <= 100; i++) {
                    Thread.sleep(25);
                    progressBar.setValue(i);
                }
                dispose();
                new LoginForm().setVisible(true);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SplashScreen::new);
    }
}