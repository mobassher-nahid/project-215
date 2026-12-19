package gui;

import Service.HistoryManager;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public class HistoryPanel extends JPanel {

    private final HistoryManager historyManager;
    private final JTextArea textArea = new JTextArea();

    public HistoryPanel(HistoryManager historyManager) {
        this.historyManager = historyManager;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        textArea.setEditable(false);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> refreshData());
        top.add(btnRefresh);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(textArea), BorderLayout.CENTER);

        refreshData();
    }

    public final void refreshData() {
        StringBuilder sb = new StringBuilder();
        List<?> items = historyManager.getAllHistory();
        for (Object item : items) {
            sb.append(item).append("\n");
        }
        textArea.setText(sb.toString());
    }
}