package agents;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

import java.util.Locale;

public class DecisionMakingAgent extends Agent {

    protected void setup() {
        System.out.println("DecisionMakingAgent started");

        addBehaviour(new CyclicBehaviour() {
            @Override
            public void action() {
                ACLMessage msg = receive();
                if (msg == null) {
                    block();
                    return;
                }

                MedicalCase medicalCase = MedicalCase.fromPayload(msg.getContent());
                DecisionOutcome outcome = decide(medicalCase);
                medicalCase.setDecision(outcome.decision());
                medicalCase.setDecisionReason(outcome.reason());
                medicalCase.setStage("recommendation");

                ACLMessage reply = new ACLMessage(ACLMessage.INFORM);
                reply.addReceiver(msg.getSender());
                reply.setConversationId(medicalCase.getCaseId());
                reply.setContent(medicalCase.toPayload());
                send(reply);
            }
        });
    }

    private DecisionOutcome decide(MedicalCase medicalCase) {
        String urgency = medicalCase.getUrgency() == null ? "" : medicalCase.getUrgency().toUpperCase(Locale.ROOT);
        String conditions = (medicalCase.getPossibleConditions() + " " + medicalCase.getRedFlags()).toLowerCase(Locale.ROOT);
        String symptoms = medicalCase.getSymptoms().toLowerCase(Locale.ROOT);
        String scoreText = medicalCase.getScore();

        int score = 0;
        try {
            score = Integer.parseInt(scoreText.trim());
        } catch (Exception ignored) {
        }

        if ("HIGH".equals(urgency) || score >= 70 || containsAny(conditions, "cardiac event", "stroke", "pneumonia", "meningitis", "appendicitis")) {
            return new DecisionOutcome(
                    "EMERGENCY",
                    "High-risk symptoms or red flags were detected, so the case should be escalated immediately."
            );
        }

        if ("MEDIUM".equals(urgency) || score >= 40 || containsAny(conditions, "influenza", "covid-19", "asthma exacerbation", "urinary tract infection", "gastroenteritis")) {
            return new DecisionOutcome(
                    "URGENT_CLINICAL_REVIEW",
                    "The case needs prompt clinical assessment because the symptom pattern may worsen or needs same-day review."
            );
        }

        if (containsAny(symptoms, "dehydration", "migraine", "viral", "flu")) {
            return new DecisionOutcome(
                    "OUTPATIENT_MONITORING",
                    "Symptoms appear manageable with monitoring and standard home care, unless they worsen."
            );
        }

        return new DecisionOutcome(
                "ROUTINE_OBSERVATION",
                "No major red flags were identified, so monitoring and a routine medical consultation are reasonable."
        );
    }

    private boolean containsAny(String value, String... keywords) {
        for (String keyword : keywords) {
            if (value.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private record DecisionOutcome(String decision, String reason) {
    }
}
