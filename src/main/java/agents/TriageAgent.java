package agents;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TriageAgent extends Agent {

    protected void setup() {
        System.out.println("TriageAgent started");

        addBehaviour(new CyclicBehaviour() {
            @Override
            public void action() {
                ACLMessage msg = receive();
                if (msg == null) {
                    block();
                    return;
                }

                MedicalCase medicalCase = MedicalCase.fromPayload(msg.getContent());
                TriageResult result = analyze(medicalCase);

                medicalCase.setUrgency(result.urgency());
                medicalCase.setScore(Integer.toString(result.score()));
                medicalCase.setRedFlags(String.join(", ", result.redFlags()));
                medicalCase.setNotes(result.notes());
                medicalCase.setStage("knowledge");

                ACLMessage reply = new ACLMessage(ACLMessage.INFORM);
                reply.addReceiver(msg.getSender());
                reply.setConversationId(medicalCase.getCaseId());
                reply.setContent(medicalCase.toPayload());
                send(reply);
            }
        });
    }

    private TriageResult analyze(MedicalCase medicalCase) {
        String symptoms = (medicalCase.getSymptoms() + " " + medicalCase.getChronicConditions())
                .toLowerCase(Locale.ROOT);
        List<String> redFlags = new ArrayList<>();
        int score = 0;

        score += addIfPresent(symptoms, redFlags, 35, "chest pain", "Chest pain");
        score += addIfPresent(symptoms, redFlags, 35, "shortness of breath", "Difficulty breathing");
        score += addIfPresent(symptoms, redFlags, 35, "wheezing", "Wheezing");
        score += addIfPresent(symptoms, redFlags, 40, "loss of consciousness", "Loss of consciousness");
        score += addIfPresent(symptoms, redFlags, 40, "fainting", "Fainting");
        score += addIfPresent(symptoms, redFlags, 40, "stroke", "Stroke-like symptoms");
        score += addIfPresent(symptoms, redFlags, 40, "one-sided weakness", "One-sided weakness");
        score += addIfPresent(symptoms, redFlags, 40, "blurred vision", "Blurred vision");
        score += addIfPresent(symptoms, redFlags, 30, "severe bleeding", "Severe bleeding");
        score += addIfPresent(symptoms, redFlags, 30, "blood in stool", "Blood in stool");
        score += addIfPresent(symptoms, redFlags, 30, "blood in vomit", "Blood in vomit");
        score += addIfPresent(symptoms, redFlags, 25, "confusion", "Confusion");
        score += addIfPresent(symptoms, redFlags, 25, "neck stiffness", "Neck stiffness");
        score += addIfPresent(symptoms, redFlags, 20, "vomiting", "Persistent vomiting");
        score += addIfPresent(symptoms, redFlags, 20, "diarrhea", "Diarrhea");
        score += addIfPresent(symptoms, redFlags, 20, "rash", "Rash");
        score += addIfPresent(symptoms, redFlags, 15, "fever", "Fever");
        score += addIfPresent(symptoms, redFlags, 15, "chills", "Chills");
        score += addIfPresent(symptoms, redFlags, 12, "headache", "Headache");
        score += addIfPresent(symptoms, redFlags, 12, "abdominal pain", "Abdominal pain");
        score += addIfPresent(symptoms, redFlags, 12, "burning urination", "Burning urination");
        score += addIfPresent(symptoms, redFlags, 12, "dizziness", "Dizziness");
        score += addIfPresent(symptoms, redFlags, 12, "cough", "Cough");

        Integer age = parseInteger(medicalCase.getAge());
        if (age != null) {
            if (age < 5 || age > 65) {
                score += 10;
            }
            if (age > 80) {
                score += 10;
            }
        }

        Double temperature = parseDouble(medicalCase.getTemperature());
        if (temperature != null) {
            if (temperature >= 39.0) {
                score += 15;
                redFlags.add("High fever");
            } else if (temperature >= 38.5) {
                score += 10;
            } else if (temperature >= 38.0) {
                score += 8;
            }
        }

        Integer durationHours = parseDurationHours(medicalCase.getDuration());
        if (durationHours != null) {
            if (durationHours >= 72) {
                score += 8;
            } else if (durationHours >= 24) {
                score += 4;
            }
        }

        if (!medicalCase.getChronicConditions().isBlank()) {
            score += 5;
        }

        String chronic = medicalCase.getChronicConditions().toLowerCase(Locale.ROOT);
        if (chronic.contains("diabetes") || chronic.contains("heart") || chronic.contains("asthma") || chronic.contains("immun")) {
            score += 8;
        }

        if (symptoms.contains("worsening") || symptoms.contains("severe") || symptoms.contains("sudden")) {
            score += 10;
        }

        score = Math.min(score, 100);

        String urgency;
        if (!redFlags.isEmpty() || score >= 70) {
            urgency = "HIGH";
        } else if (score >= 40) {
            urgency = "MEDIUM";
        } else {
            urgency = "LOW";
        }

        String notes = switch (urgency) {
            case "HIGH" -> "Escalate immediately and do not delay care.";
            case "MEDIUM" -> "Needs same-day clinical review.";
            default -> "Self-care and monitoring may be reasonable if symptoms stay stable.";
        };

        return new TriageResult(urgency, score, redFlags, notes);
    }

    private int addIfPresent(String symptoms, List<String> redFlags, int score, String keyword, String label) {
        if (symptoms.contains(keyword)) {
            redFlags.add(label);
            return score;
        }
        return 0;
    }

    private Integer parseInteger(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        Matcher matcher = Pattern.compile("(\\d+)").matcher(value);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return null;
    }

    private Double parseDouble(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        Matcher matcher = Pattern.compile("(\\d+(?:[.,]\\d+)?)").matcher(value);
        if (matcher.find()) {
            return Double.parseDouble(matcher.group(1).replace(',', '.'));
        }
        return null;
    }

    private Integer parseDurationHours(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.toLowerCase(Locale.ROOT);
        Integer amount = parseInteger(value);
        if (amount == null) {
            return null;
        }
        if (normalized.contains("day")) {
            return amount * 24;
        }
        if (normalized.contains("week")) {
            return amount * 24 * 7;
        }
        return amount;
    }

    private record TriageResult(String urgency, int score, List<String> redFlags, String notes) {
    }
}
