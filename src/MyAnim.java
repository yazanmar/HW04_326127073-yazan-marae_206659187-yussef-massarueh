import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.io.*;
import java.util.ArrayList;

public class MyAnim extends JPanel implements ActionListener {
    Timer t = new Timer(10, this);

    double x = 0, y = 0, velX = 2, velY = 2;
    double angle = 0;
    double scale = 1.0;
    double scaleStep = 0.01;
    Color movingColor = Color.RED;

    int[] xArr, yArr, xArr1, yArr1;

    public MyAnim() {
        loadPolygon();
        t.start();
    }

    private void loadPolygon() {
        ArrayList<Integer> xs = new ArrayList<>();
        ArrayList<Integer> ys = new ArrayList<>();
        ArrayList<Integer> xa = new ArrayList<>();
        ArrayList<Integer> ya = new ArrayList<>();

        try {
            BufferedReader br = new BufferedReader(new FileReader("M.txt"));
            BufferedReader br1 = new BufferedReader(new FileReader("A.txt"));
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isEmpty()) continue;
                String[] p = line.split(",");
                xs.add(Integer.parseInt(p[0].trim()));
                ys.add(Integer.parseInt(p[1].trim()));
            }
            while ((line = br1.readLine()) != null) {
                if (line.isEmpty()) continue;
                String[] p1 = line.split(",");
                xa.add(Integer.parseInt(p1[0].trim()));
                ya.add(Integer.parseInt(p1[1].trim()));
            }
            br.close();
            br1.close();

            xArr = new int[xs.size()];
            yArr = new int[ys.size()];
            for (int i = 0; i < xs.size(); i++) {
                xArr[i] = xs.get(i);
                yArr[i] = ys.get(i);
            }
            xArr1 = new int[xa.size()];
            yArr1 = new int[ya.size()];
            for (int i = 0; i < xa.size(); i++) {
                xArr1[i] = xa.get(i);
                yArr1[i] = ya.get(i);
            }
        } catch (Exception e) {}
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        if (xArr != null) {
            g2.setColor(Color.BLACK);
            g2.drawPolygon(xArr, yArr, xArr.length);
            g2.drawPolygon(xArr1, yArr1, xArr1.length);
        }

        g2.setColor(movingColor);

        Graphics2D gM1 = (Graphics2D) g2.create(); 
        gM1.rotate(angle, x + 30, y + 50); 
        int[] m1X = {(int) x, (int) x + 20, (int) x + 30, (int) x + 40, (int) x + 60};
        int[] m1Y = {(int) y + 100, (int) y, (int) y + 50, (int) y, (int) y + 100};
        gM1.drawPolyline(m1X, m1Y, 5);
        gM1.dispose(); 
        
        Graphics2D gA1 = (Graphics2D) g2.create();
        gA1.translate(x + 85, y + 50);
        gA1.scale(scale, scale);
        gA1.translate(-(x + 85), -(y + 50));
        int[] a1X = {(int) x + 70, (int) x + 85, (int) x + 100};
        int[] a1Y = {(int) y + 100, (int) y, (int) y + 100};
        gA1.drawPolyline(a1X, a1Y, 3);
        gA1.drawLine((int) x + 77, (int) y + 60, (int) x + 93, (int) y + 60);
        gA1.dispose();

        int[] m2X = {(int) x + 120, (int) x + 140, (int) x + 150, (int) x + 160, (int) x + 180};
        int[] m2Y = {(int) y + 100, (int) y, (int) y + 50, (int) y, (int) y + 100};
        g2.drawPolyline(m2X, m2Y, 5);

        int[] a2X = {(int) x + 190, (int) x + 205, (int) x + 220};
        int[] a2Y = {(int) y + 100, (int) y, (int) y + 100};
        g2.drawPolyline(a2X, a2Y, 3);
        g2.drawLine((int) x + 197, (int) y + 60, (int) x + 213, (int) y + 60);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        x += velX;
        y += velY;
        angle += 0.05;
        scale += scaleStep;

        if (scale > 1.5 || scale < 0.5) {
            scaleStep = -scaleStep;
        }

        if (x < 0 || x > getWidth() - 250) {
            velX = -velX;
            changeColor();
        }
        if (y < 0 || y > getHeight() - 150) {
            velY = -velY;
            changeColor();
        }
        repaint();
    }

    private void changeColor() {
        movingColor = new Color((int) (Math.random() * 255), (int) (Math.random() * 255), (int) (Math.random() * 255));
    }

    public static void main(String[] args) {
        JFrame f = new JFrame();
        f.add(new MyAnim());
        f.setSize(600, 400);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setVisible(true);
    }
}
