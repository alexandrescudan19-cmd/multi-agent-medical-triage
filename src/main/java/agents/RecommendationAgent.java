package agents;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

import java.util.Locale;

public class RecommendationAgent extends Agent {

    private OllamaClient aiClient;

    protected void setup() {
        System.out.println("RecommendationAgent started");
        aiClient = new OllamaClient();

        addBehaviour(new CyclicBehaviour() {
            @Override
            public void action() {
                ACLMessage msg = receive();
                if (msg == null) {
                    block();
                    return;
                }

                MedicalCase medicalCase = MedicalCase.fromPayload(msg.getContent());
                String recommendation = recommend(medicalCase);
                medicalCase.setRecommendation(recommendation);
                medicalCase.setStage("completed");

                ACLMessage reply = new ACLMessage(ACLMessage.INFORM);
                reply.addReceiver(msg.getSender());
                reply.setConversationId(medicalCase.getCaseId());
                reply.setContent(medicalCase.toPayload());
                send(reply);
            }
        });
    }

    private String recommend(MedicalCase medicalCase) {
        String normalized = (medicalCase.getSymptoms() + " " + medicalCase.getPossibleConditions() + " " + medicalCase.getUrgency() + " " + medicalCase.getDecision())
                .toLowerCase(Locale.ROOT);

        if (aiClient.isConfigured()) {
            try {
                return aiClient.complete(
                        "You are a medical triage assistant. Recommend the next practical step based on urgency and possible conditions. Be concise, avoid definitive diagnosis, and state that emergency symptoms require urgent medical care. Keep the answer under 70 words.",
                        medicalCase.toPayload()
                );
            } catch (Exception e) {
                System.err.println("Ollama recommendation failed, using local fallback: " + e.getMessage());
            }
        }

        if ("HIGH".equalsIgnoreCase(medicalCase.getUrgency()) || normalized.contains("chest pain") || normalized.contains("shortness of breath")) {
            if (medicalCase.getDecision().equalsIgnoreCase("EMERGENCY")) {
                return "Decision: EMERGENCY. Go to the nearest emergency department immediately or call emergency services.";
            }
            return "Seek emergency care immediately. Call local emergency services if symptoms worsen or breathing becomes difficult.";
        }

        if ("MEDIUM".equalsIgnoreCase(medicalCase.getUrgency())) {
            if (medicalCase.getDecision().equalsIgnoreCase("URGENT_CLINICAL_REVIEW")) {
                return "Decision: URGENT_CLINICAL_REVIEW. Arrange same-day medical assessment and monitor for worsening signs.";
            }
            if (normalized.contains("fever") || normalized.contains("cough")) {
                return "Arrange same-day or next-day medical review, rest, hydrate, and monitor temperature and breathing.";
            }
            if (normalized.contains("urinary tract infection")) {
                return "Schedule a prompt doctor visit, drink fluids, and seek care sooner if fever or flank pain develops.";
            }
            if (normalized.contains("migraine")) {
                return "Rest in a dark room, hydrate, avoid triggers, and use prescribed migraine treatment if available.";
            }
            return "Book a prompt medical consultation and monitor symptoms closely.";
        }

        if (normalized.contains("dehydration")) {
            return "Increase oral fluids, use electrolyte solutions if tolerated, and seek care if dizziness or weakness increases.";
        }

        if (normalized.contains("migraine")) {
            return "Rest in a dark room, hydrate, and use usual migraine relief only if previously approved by a clinician.";
        }

        if (normalized.contains("viral infection") || normalized.contains("influenza") || normalized.contains("covid-19")) {
            if (medicalCase.getDecision().equalsIgnoreCase("OUTPATIENT_MONITORING")) {
                return "Decision: OUTPATIENT_MONITORING. Rest, hydrate, and monitor symptoms; seek care if breathing worsens or fever persists.";
            }
            return "Rest, hydrate, isolate if infectious symptoms are present, and monitor for worsening breathing or fever.";
        }

        if (normalized.contains("urinary tract infection")) {
            return "Increase fluids and arrange a clinical review, especially if fever, flank pain, or blood in urine appears.";
        }

        if (normalized.contains("allergic reaction")) {
            return "Stop the suspected trigger and seek urgent care if swelling, wheezing, or breathing problems occur.";
        }

        return "Home monitoring is reasonable for now. Rest, hydrate, and seek medical advice if symptoms persist, spread, or intensify.";
    }
}
