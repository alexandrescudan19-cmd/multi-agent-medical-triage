package ui;

import agents.MedicalCase;
import agents.MedicalCaseRepository;
import jade.core.AID;
import jade.core.Agent;
import jade.lang.acl.ACLMessage;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;

public class MedicalUI extends JFrame {

    private final JTextArea symptomsField = new JTextArea(4, 30);
    private final JTextField ageField;
    private final JTextField durationField;
    private final JTextField temperatureField;
    private final JTextField chronicField;

    private final JLabel caseIdValue = new JLabel("-");
    private final JLabel createdAtValue = new JLabel("-");
    private final JLabel stageValue = new JLabel("-");
    private final JLabel urgencyValue = new JLabel("-");
    private final JLabel scoreValue = new JLabel("-");
    private final JLabel redFlagsValue = new JLabel("-");
    private final JLabel conditionsValue = new JLabel("-");
    private final JLabel decisionValue = new JLabel("-");
    private final JLabel decisionReasonValue = new JLabel("-");
    private final JLabel recommendationValue = new JLabel("-");
    private final JTextArea notesArea = new JTextArea(4, 24);
    private final DefaultListModel<String> historyModel = new DefaultListModel<>();
    private final JList<String> historyList = new JList<>(historyModel);

    private final Agent agent;

    public MedicalUI(Agent agent, MedicalCaseRepository repository) {
        this.agent = agent;

        setTitle("Medical Triage System");
        setSize(980, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(4, 4, 4, 4);
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.gridx = 0;
        constraints.gridy = 0;

        symptomsField.setLineWrap(true);
        symptomsField.setWrapStyleWord(true);
        addFormRow(formPanel, constraints, "Symptoms", symptomsField);
        addFormRow(formPanel, constraints, "Age", ageField = new JTextField());
        addFormRow(formPanel, constraints, "Duration", durationField = new JTextField());
        addFormRow(formPanel, constraints, "Temperature", temperatureField = new JTextField());
        addFormRow(formPanel, constraints, "Chronic conditions", chronicField = new JTextField());

        constraints.gridy++;
        constraints.gridx = 0;
        constraints.gridwidth = 2;
        constraints.weightx = 1.0;
        JButton sendButton = new JButton("Send");
        formPanel.add(sendButton, constraints);

        JLabel note = new JLabel("Structured triage input. The result panel updates the active case, while the history panel shows previous cases.");
        note.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.add(note, BorderLayout.NORTH);
        northPanel.add(formPanel, BorderLayout.CENTER);

        JPanel resultPanel = new JPanel(new GridLayout(0, 2, 8, 8));
        resultPanel.setBorder(BorderFactory.createTitledBorder("Current Case"));
        addResultRow(resultPanel, "Case ID", caseIdValue);
        addResultRow(resultPanel, "Created at", createdAtValue);
        addResultRow(resultPanel, "Stage", stageValue);
        addResultRow(resultPanel, "Urgency", urgencyValue);
        addResultRow(resultPanel, "Score", scoreValue);
        addResultRow(resultPanel, "Red flags", redFlagsValue);
        addResultRow(resultPanel, "Possible conditions", conditionsValue);
        addResultRow(resultPanel, "Decision", decisionValue);
        addResultRow(resultPanel, "Decision reason", decisionReasonValue);
        addResultRow(resultPanel, "Recommendation", recommendationValue);

        notesArea.setEditable(false);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        notesArea.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        notesArea.setBackground(new Color(248, 248, 248));
        notesArea.setBorder(BorderFactory.createTitledBorder("Notes"));

        JPanel centerPanel = new JPanel(new BorderLayout(8, 8));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
        centerPanel.add(resultPanel, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(notesArea), BorderLayout.CENTER);

        historyList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JPanel historyPanel = new JPanel(new BorderLayout());
        historyPanel.setBorder(BorderFactory.createTitledBorder("History"));
        historyPanel.add(new JScrollPane(historyList), BorderLayout.CENTER);

        JPanel mainCenter = new JPanel(new GridLayout(1, 2, 8, 8));
        mainCenter.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
        mainCenter.add(centerPanel);
        mainCenter.add(historyPanel);

        add(northPanel, BorderLayout.NORTH);
        add(mainCenter, BorderLayout.CENTER);

        sendButton.addActionListener(e -> sendSymptoms());

        loadHistory(repository.loadAll());
        setVisible(true);
    }

    private void addFormRow(JPanel panel, GridBagConstraints constraints, String label, JTextField field) {
        panel.add(new JLabel(label), constraints);
        constraints.gridx = 1;
        constraints.weightx = 1.0;
        panel.add(field, constraints);
        constraints.gridy++;
        constraints.gridx = 0;
        constraints.weightx = 0;
    }

    private void addFormRow(JPanel panel, GridBagConstraints constraints, String label, JTextArea area) {
        panel.add(new JLabel(label), constraints);
        constraints.gridx = 1;
        constraints.weightx = 1.0;
        panel.add(new JScrollPane(area), constraints);
        constraints.gridy++;
        constraints.gridx = 0;
        constraints.weightx = 0;
    }

    private void addResultRow(JPanel panel, String label, JLabel value) {
        JLabel title = new JLabel(label);
        title.setFont(title.getFont().deriveFont(Font.BOLD));
        panel.add(title);
        panel.add(value);
    }

    private void sendSymptoms() {
        String symptoms = symptomsField.getText().trim();
        if (symptoms.isEmpty()) {
            return;
        }

        MedicalCase medicalCase = MedicalCase.create(
                symptoms,
                ageField.getText().trim(),
                durationField.getText().trim(),
                temperatureField.getText().trim(),
                chronicField.getText().trim()
        );

        ACLMessage msg = new ACLMessage(ACLMessage.REQUEST);
        msg.addReceiver(new AID("coordinator", AID.ISLOCALNAME));
        msg.setConversationId(medicalCase.getCaseId());
        msg.setContent(medicalCase.toPayload());

        agent.send(msg);

        symptomsField.setText("");
        ageField.setText("");
        durationField.setText("");
        temperatureField.setText("");
        chronicField.setText("");
    }

    public void displayResult(MedicalCase medicalCase) {
        caseIdValue.setText(medicalCase.getCaseId());
        createdAtValue.setText(blankToDash(medicalCase.getCreatedAt()));
        stageValue.setText(blankToDash(medicalCase.getStage()));
        urgencyValue.setText(blankToDash(medicalCase.getUrgency()));
        scoreValue.setText(blankToDash(medicalCase.getScore()));
        redFlagsValue.setText(blankToDash(medicalCase.getRedFlags()));
        conditionsValue.setText(blankToDash(medicalCase.getPossibleConditions()));
        decisionValue.setText(blankToDash(medicalCase.getDecision()));
        decisionReasonValue.setText(blankToDash(medicalCase.getDecisionReason()));
        recommendationValue.setText(blankToDash(medicalCase.getRecommendation()));
        notesArea.setText(blankToDash(medicalCase.getNotes()));
    }

    public void loadHistory(List<MedicalCase> cases) {
        historyModel.clear();
        for (MedicalCase medicalCase : cases) {
            historyModel.addElement(summaryLine(medicalCase));
        }
    }

    public void addHistoryItem(MedicalCase medicalCase) {
        historyModel.addElement(summaryLine(medicalCase));
    }

    private String summaryLine(MedicalCase medicalCase) {
        return String.format("%s | %s | %s | %s",
                blankToDash(medicalCase.getCreatedAt()),
                blankToDash(medicalCase.getDecision().isBlank() ? medicalCase.getUrgency() : medicalCase.getDecision()),
                trimToLength(medicalCase.getSymptoms(), 36),
                trimToLength(medicalCase.getRecommendation(), 42));
    }

    private String trimToLength(String value, int maxLength) {
        if (value == null || value.isBlank()) {
            return "-";
        }
        String trimmed = value.replaceAll("\\s+", " ").trim();
        if (trimmed.length() <= maxLength) {
            return trimmed;
        }
        return trimmed.substring(0, Math.max(0, maxLength - 3)) + "...";
    }

    private String blankToDash(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }
}
