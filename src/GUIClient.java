import javax.swing.*;
import java.io.*;
import java.net.Socket;

public class GUIClient {
    public static void main(String[] args) throws Exception {

        Socket socket = new Socket("127.0.0.1", 9999);
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        JFrame f = new JFrame("Order Management");
        f.setSize(400, 350);
        f.setLayout(null);

        JTextField name = new JTextField();
        name.setBounds(120, 10, 150, 25);
        f.add(name);

        JTextField number = new JTextField();
        number.setBounds(120, 40, 150, 25);
        f.add(number);

        JTextField quantity = new JTextField("0");
        quantity.setBounds(120, 70, 150, 25);
        quantity.setEditable(false);
        f.add(quantity);

        f.add(new JLabel("Name:")).setBounds(10, 10, 100, 25);
        f.add(new JLabel("Number:")).setBounds(10, 40, 100, 25);
        f.add(new JLabel("Number of Items:")).setBounds(10, 70, 120, 25);

        JCheckBox cb1 = new JCheckBox("SunGlasses");
        cb1.setBounds(10, 100, 120, 25); f.add(cb1);

        JCheckBox cb2 = new JCheckBox("Belt");
        cb2.setBounds(140, 100, 80, 25); f.add(cb2);

        JCheckBox cb3 = new JCheckBox("Scarf");
        cb3.setBounds(230, 100, 80, 25); f.add(cb3);

        JButton send = new JButton("Send");
        send.setBounds(50, 140, 100, 30); f.add(send);

        JButton dis = new JButton("Disconnect");
        dis.setBounds(200, 140, 120, 30); f.add(dis);

        JTextArea log = new JTextArea();
        log.setEditable(false);
        JScrollPane sp = new JScrollPane(log);
        sp.setBounds(10, 180, 360, 130); f.add(sp);

        Runnable updateQuantity = () -> {
            int count = 0;
            if (cb1.isSelected()) count++;
            if (cb2.isSelected()) count++;
            if (cb3.isSelected()) count++;
            quantity.setText(String.valueOf(count));
        };

        cb1.addActionListener(e -> updateQuantity.run());
        cb2.addActionListener(e -> updateQuantity.run());
        cb3.addActionListener(e -> updateQuantity.run());

        send.addActionListener(e -> {
            String clientName = name.getText().trim();
            String clientNumber = number.getText().trim();

            if(clientName.isEmpty() || clientNumber.isEmpty()) {
                JOptionPane.showMessageDialog(f, "Error: Please enter both Name and Number", 
                                              "Missing Data", JOptionPane.ERROR_MESSAGE);
                return;
            }

            StringBuilder items = new StringBuilder();
            if(cb1.isSelected()) items.append("SunGlasses");
            if(cb2.isSelected()) { if(items.length()>0) items.append(","); items.append("Belt"); }
            if(cb3.isSelected()) { if(items.length()>0) items.append(","); items.append("Scarf"); }

            int qty = Integer.parseInt(quantity.getText());
            out.println(clientName + ";" + clientNumber + ";" + items + ";" + qty);
            log.append("Sent: " + clientName + ";" + clientNumber + ";" + items + ";" + qty + "\n");

            name.setText("");
            number.setText("");
            quantity.setText("0");
            cb1.setSelected(false);
            cb2.setSelected(false);
            cb3.setSelected(false);
        });

        dis.addActionListener(e -> {
            try { out.println("Disconnecting"); socket.close(); } catch(Exception ignored){}
            log.append("Disconnected\n"); send.setEnabled(false); dis.setEnabled(false);
        });

        new Thread(() -> {
            try { String line; while((line=in.readLine())!=null) log.append(line+"\n"); }
            catch(Exception ignored){}
        }).start();

        f.setVisible(true);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }
}
