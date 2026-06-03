package agents;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class KnowledgeAgent extends Agent {

    private OllamaClient aiClient;
    private final Map<String, List<String>> knowledgeBase = new LinkedHashMap<>();

    protected void setup() {
        System.out.println("KnowledgeAgent started");
        aiClient = new OllamaClient();
        loadKnowledgeBase();

        addBehaviour(new CyclicBehaviour() {
            @Override
            public void action() {
                ACLMessage msg = receive();
                if (msg == null) {
                    block();
                    return;
                }

                MedicalCase medicalCase = MedicalCase.fromPayload(msg.getContent());
                String diagnosis = analyze(medicalCase);
                medicalCase.setPossibleConditions(diagnosis);
                medicalCase.setStage("decision");

                ACLMessage reply = new ACLMessage(ACLMessage.INFORM);
                reply.addReceiver(msg.getSender());
                reply.setConversationId(medicalCase.getCaseId());
                reply.setContent(medicalCase.toPayload());
                send(reply);
            }
        });
    }

    private void loadKnowledgeBase() {
        knowledgeBase.put("viral infection", List.of("fever", "cough", "sore throat", "fatigue", "body aches"));
        knowledgeBase.put("influenza", List.of("fever", "headache", "cough", "fatigue", "body aches", "chills"));
        knowledgeBase.put("covid-19", List.of("fever", "cough", "shortness of breath", "fatigue", "loss of taste", "loss of smell"));
        knowledgeBase.put("pneumonia", List.of("fever", "cough", "shortness of breath", "chest pain", "fatigue"));
        knowledgeBase.put("asthma exacerbation", List.of("wheezing", "shortness of breath", "chest tightness", "cough"));
        knowledgeBase.put("migraine", List.of("headache", "nausea", "light sensitivity", "aura"));
        knowledgeBase.put("gastroenteritis", List.of("vomiting", "diarrhea", "abdominal pain", "cramps", "fever"));
        knowledgeBase.put("dehydration", List.of("dizziness", "dry mouth", "thirst", "fatigue", "dark urine"));
        knowledgeBase.put("appendicitis", List.of("abdominal pain", "fever", "nausea", "vomiting", "right lower quadrant"));
        knowledgeBase.put("urinary tract infection", List.of("burning urination", "frequency", "urgency", "fever", "back pain"));
        knowledgeBase.put("allergic reaction", List.of("rash", "wheezing", "swelling", "itching", "shortness of breath"));
        knowledgeBase.put("cardiac event", List.of("chest pain", "shortness of breath", "sweating", "nausea", "arm pain"));
        knowledgeBase.put("meningitis", List.of("fever", "neck stiffness", "confusion", "headache", "rash"));
    }

    private String analyze(MedicalCase medicalCase) {
        String structuredData = (medicalCase.getSymptoms() + " " + medicalCase.getRedFlags() + " " + medicalCase.getUrgency() + " " + medicalCase.getChronicConditions())
                .toLowerCase(Locale.ROOT);

        if (aiClient.isConfigured()) {
            try {
                return aiClient.complete(
                        "You are a medical triage assistant. Based on the structured triage case, return the top 2 or 3 plausible conditions. Do not claim certainty. Include a short safety note if red flags exist. Keep the answer under 70 words.",
                        medicalCase.toPayload()
                );
            } catch (Exception e) {
                System.err.println("Ollama diagnosis failed, using local fallback: " + e.getMessage());
            }
        }

        List<ConditionScore> scores = new ArrayList<>();
        for (Map.Entry<String, List<String>> entry : knowledgeBase.entrySet()) {
            int score = 0;
            for (String keyword : entry.getValue()) {
                if (structuredData.contains(keyword)) {
                    score++;
                }
            }
            if (medicalCase.getUrgency().equalsIgnoreCase("HIGH") && entry.getKey().equals("covid-19")) {
                score++;
            }
            if (score > 0) {
                scores.add(new ConditionScore(entry.getKey(), score));
            }
        }

        scores.sort(Comparator.comparingInt(ConditionScore::score).reversed());
        if (scores.isEmpty()) {
            return "Possible condition: unclear; consider in-person evaluation";
        }

        String topCondition = scores.get(0).condition();
        String safetyNote = medicalCase.getUrgency().equalsIgnoreCase("HIGH")
                ? " Safety note: red flags were detected, so urgent clinical assessment is advised."
                : "";

        return scores.stream()
                .limit(3)
                .map(score -> score.condition() + " (" + score.score() + ")")
                .collect(Collectors.joining(", ")) + "." + safetyNote + " Most likely first: " + topCondition + ".";
    }

    private record ConditionScore(String condition, int score) {
    }
}
