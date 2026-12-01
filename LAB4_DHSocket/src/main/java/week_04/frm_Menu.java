package week_04;

import java.awt.EventQueue;
import java.awt.Font;
import javax.swing.GroupLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.LayoutStyle;
import javax.swing.WindowConstants;

public class frm_Menu extends JFrame {

    private JButton btn_alice;
    private JButton btn_bob;
    private JButton btn_client;
    private JButton btn_descs;
    private JButton btn_history;
    private JButton btn_server;
    private JButton btn_sql;
    private JLabel jLabel1;
    private JLabel jLabel2;

    public frm_Menu() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        jLabel1 = new JLabel("LAB 4 - DIFFIE-HELLMAN VÀ TCP SOCKET");
        jLabel1.setFont(new Font("Segoe UI", Font.BOLD, 20));

        jLabel2 = new JLabel("Chọn form cần mở (có thể mở nhiều form cùng lúc):");

        btn_alice = new JButton("4.1 Alice");
        btn_alice.addActionListener(this::btn_aliceActionPerformed);

        btn_bob = new JButton("4.1 Bob");
        btn_bob.addActionListener(this::btn_bobActionPerformed);

        btn_descs = new JButton("4.1 DESCS");
        btn_descs.addActionListener(this::btn_descsActionPerformed);

        btn_server = new JButton("4.2 Socket Server");
        btn_server.addActionListener(this::btn_serverActionPerformed);

        btn_client = new JButton("4.2 Socket Client");
        btn_client.addActionListener(this::btn_clientActionPerformed);

        btn_sql = new JButton("Kết nối SQL Server");
        btn_sql.addActionListener(this::btn_sqlActionPerformed);

        btn_history = new JButton("Xem lịch sử");
        btn_history.addActionListener(this::btn_historyActionPerformed);

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setTitle("LAB 4 - Diffie-Hellman và Socket");

        GroupLayout layout = new GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, GroupLayout.DEFAULT_SIZE, 640, Short.MAX_VALUE)
                    .addComponent(jLabel2, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(btn_alice, GroupLayout.PREFERRED_SIZE, 200, GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btn_bob, GroupLayout.PREFERRED_SIZE, 200, GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btn_descs, GroupLayout.PREFERRED_SIZE, 200, GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(btn_server, GroupLayout.PREFERRED_SIZE, 200, GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btn_client, GroupLayout.PREFERRED_SIZE, 200, GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btn_sql, GroupLayout.PREFERRED_SIZE, 200, GroupLayout.PREFERRED_SIZE))
                            .addComponent(btn_history, GroupLayout.PREFERRED_SIZE, 200, GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(20, 20, 20))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel1, GroupLayout.PREFERRED_SIZE, 38, GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(jLabel2, GroupLayout.PREFERRED_SIZE, 22, GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_alice, GroupLayout.PREFERRED_SIZE, 30, GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_bob, GroupLayout.PREFERRED_SIZE, 30, GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_descs, GroupLayout.PREFERRED_SIZE, 30, GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_server, GroupLayout.PREFERRED_SIZE, 30, GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_client, GroupLayout.PREFERRED_SIZE, 30, GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_sql, GroupLayout.PREFERRED_SIZE, 30, GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addComponent(btn_history, GroupLayout.PREFERRED_SIZE, 30, GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
        );

        pack();
    }

    private void btn_aliceActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_Alice().setVisible(true);
    }

    private void btn_bobActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_Bob().setVisible(true);
    }

    private void btn_descsActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_DESCS().setVisible(true);
    }

    private void btn_serverActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_socket_Server().setVisible(true);
    }

    private void btn_clientActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_socket_Client().setVisible(true);
    }

    private void btn_sqlActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_KetNoiSQL().setVisible(true);
    }

    private void btn_historyActionPerformed(java.awt.event.ActionEvent evt) {
        new frm_LichSu().setVisible(true);
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new frm_Menu().setVisible(true));
    }
}
