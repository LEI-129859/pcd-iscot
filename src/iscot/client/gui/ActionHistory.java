package iscot.client.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javax.swing.*;

/** Histórico das ações de um atuador, no formato "Ação - HH:MM:SS". */
public class ActionHistory extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss");
    private final JTextArea texto = new JTextArea(6, 22);

    public ActionHistory() {
        super(new BorderLayout());
        texto.setEditable(false);
        JScrollPane scroll = new JScrollPane(texto);
        scroll.setPreferredSize(new Dimension(220, 110));
        setBorder(BorderFactory.createTitledBorder("Histórico"));
        add(scroll, BorderLayout.CENTER);
    }

    public void registar(String acao) {
        String linha = acao + " - " + LocalTime.now().format(HORA) + "\n";
        SwingUtilities.invokeLater(() -> texto.append(linha));
    }
}
