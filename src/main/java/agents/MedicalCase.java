package agents;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.StringJoiner;
import java.util.UUID;

public class MedicalCase {

    private final String caseId;
    private String createdAt;
    private String stage;
    private String symptoms;
    private String age;
    private String duration;
    private String temperature;
    private String chronicConditions;
    private String urgency;
    private String score;
    private String redFlags;
    private String possibleConditions;
    private String decision;
    private String decisionReason;
    private String recommendation;
    private String notes;

    public MedicalCase(String caseId) {
        this.caseId = caseId == null || caseId.isBlank() ? UUID.randomUUID().toString() : caseId;
        this.createdAt = Instant.now().toString();
        this.stage = "user";
        this.symptoms = "";
        this.age = "";
        this.duration = "";
        this.temperature = "";
        this.chronicConditions = "";
        this.urgency = "";
        this.score = "";
        this.redFlags = "";
        this.possibleConditions = "";
        this.decision = "";
        this.decisionReason = "";
        this.recommendation = "";
        this.notes = "";
    }

    public static MedicalCase create(String symptoms, String age, String duration, String temperature, String chronicConditions) {
        MedicalCase medicalCase = new MedicalCase(null);
        medicalCase.setSymptoms(symptoms);
        medicalCase.setAge(age);
        medicalCase.setDuration(duration);
        medicalCase.setTemperature(temperature);
        medicalCase.setChronicConditions(chronicConditions);
        return medicalCase;
    }

    public static MedicalCase fromPayload(String payload) {
        String caseId = null;
        String createdAt = "";
        String stage = "";
        String symptoms = "";
        String age = "";
        String duration = "";
        String temperature = "";
        String chronic = "";
        String urgency = "";
        String score = "";
        String redFlags = "";
        String conditions = "";
        String decision = "";
        String decisionReason = "";
        String recommendation = "";
        String notes = "";

        if (payload == null || payload.isBlank()) {
            return new MedicalCase(null);
        }

        String[] parts = payload.split(";");
        for (String part : parts) {
            int separator = part.indexOf('=');
            if (separator <= 0) {
                continue;
            }

            String key = part.substring(0, separator).trim();
            String value = decode(part.substring(separator + 1).trim());
            switch (key) {
                case "caseId" -> caseId = value;
                case "createdAt" -> createdAt = value;
                case "stage" -> stage = value;
                case "symptoms" -> symptoms = value;
                case "age" -> age = value;
                case "duration" -> duration = value;
                case "temperature" -> temperature = value;
                case "chronic" -> chronic = value;
                case "urgency" -> urgency = value;
                case "score" -> score = value;
                case "redFlags" -> redFlags = value;
                case "conditions" -> conditions = value;
                case "decision" -> decision = value;
                case "decisionReason" -> decisionReason = value;
                case "recommendation" -> recommendation = value;
                case "notes" -> notes = value;
                default -> {
                }
            }
        }

        MedicalCase medicalCase = new MedicalCase(caseId);
        if (!createdAt.isBlank()) {
            medicalCase.setCreatedAt(createdAt);
        }
        medicalCase.setStage(stage);
        medicalCase.setSymptoms(symptoms);
        medicalCase.setAge(age);
        medicalCase.setDuration(duration);
        medicalCase.setTemperature(temperature);
        medicalCase.setChronicConditions(chronic);
        medicalCase.setUrgency(urgency);
        medicalCase.setScore(score);
        medicalCase.setRedFlags(redFlags);
        medicalCase.setPossibleConditions(conditions);
        medicalCase.setDecision(decision);
        medicalCase.setDecisionReason(decisionReason);
        medicalCase.setRecommendation(recommendation);
        medicalCase.setNotes(notes);
        return medicalCase;
    }

    public String toPayload() {
        StringJoiner joiner = new StringJoiner(";");
        add(joiner, "caseId", caseId);
        add(joiner, "createdAt", createdAt);
        add(joiner, "stage", stage);
        add(joiner, "symptoms", symptoms);
        add(joiner, "age", age);
        add(joiner, "duration", duration);
        add(joiner, "temperature", temperature);
        add(joiner, "chronic", chronicConditions);
        add(joiner, "urgency", urgency);
        add(joiner, "score", score);
        add(joiner, "redFlags", redFlags);
        add(joiner, "conditions", possibleConditions);
        add(joiner, "decision", decision);
        add(joiner, "decisionReason", decisionReason);
        add(joiner, "recommendation", recommendation);
        add(joiner, "notes", notes);
        return joiner.toString();
    }

    public String toHumanSummary() {
        StringBuilder builder = new StringBuilder();
        builder.append("Case ").append(caseId).append('\n');
        builder.append("Created at: ").append(blankIfEmpty(createdAt)).append('\n');
        builder.append("Stage: ").append(blankIfEmpty(stage)).append('\n');
        builder.append("Symptoms: ").append(blankIfEmpty(symptoms)).append('\n');
        builder.append("Age: ").append(blankIfEmpty(age)).append('\n');
        builder.append("Duration: ").append(blankIfEmpty(duration)).append('\n');
        builder.append("Temperature: ").append(blankIfEmpty(temperature)).append('\n');
        builder.append("Chronic conditions: ").append(blankIfEmpty(chronicConditions)).append('\n');
        builder.append("Urgency: ").append(blankIfEmpty(urgency)).append('\n');
        builder.append("Score: ").append(blankIfEmpty(score)).append('\n');
        builder.append("Red flags: ").append(blankIfEmpty(redFlags)).append('\n');
        builder.append("Possible conditions: ").append(blankIfEmpty(possibleConditions)).append('\n');
        builder.append("Decision: ").append(blankIfEmpty(decision)).append('\n');
        builder.append("Decision reason: ").append(blankIfEmpty(decisionReason)).append('\n');
        builder.append("Recommendation: ").append(blankIfEmpty(recommendation)).append('\n');
        if (!notes.isBlank()) {
            builder.append("Notes: ").append(notes).append('\n');
        }
        return builder.toString().trim();
    }

    private static void add(StringJoiner joiner, String key, String value) {
        joiner.add(key + "=" + encode(value));
    }

    private static String blankIfEmpty(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    private static String encode(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
    }

    private static String decode(String value) {
        return URLDecoder.decode(value == null ? "" : value, StandardCharsets.UTF_8);
    }

    public String getCaseId() {
        return caseId;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt == null ? "" : createdAt;
    }

    public String getStage() {
        return stage;
    }

    public void setStage(String stage) {
        this.stage = stage == null ? "" : stage;
    }

    public String getSymptoms() {
        return symptoms;
    }

    public void setSymptoms(String symptoms) {
        this.symptoms = symptoms == null ? "" : symptoms;
    }

    public String getAge() {
        return age;
    }

    public void setAge(String age) {
        this.age = age == null ? "" : age;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration == null ? "" : duration;
    }

    public String getTemperature() {
        return temperature;
    }

    public void setTemperature(String temperature) {
        this.temperature = temperature == null ? "" : temperature;
    }

    public String getChronicConditions() {
        return chronicConditions;
    }

    public void setChronicConditions(String chronicConditions) {
        this.chronicConditions = chronicConditions == null ? "" : chronicConditions;
    }

    public String getUrgency() {
        return urgency;
    }

    public void setUrgency(String urgency) {
        this.urgency = urgency == null ? "" : urgency;
    }

    public String getScore() {
        return score;
    }

    public void setScore(String score) {
        this.score = score == null ? "" : score;
    }

    public String getRedFlags() {
        return redFlags;
    }

    public void setRedFlags(String redFlags) {
        this.redFlags = redFlags == null ? "" : redFlags;
    }

    public String getPossibleConditions() {
        return possibleConditions;
    }

    public void setPossibleConditions(String possibleConditions) {
        this.possibleConditions = possibleConditions == null ? "" : possibleConditions;
    }

    public String getDecision() {
        return decision;
    }

    public void setDecision(String decision) {
        this.decision = decision == null ? "" : decision;
    }

    public String getDecisionReason() {
        return decisionReason;
    }

    public void setDecisionReason(String decisionReason) {
        this.decisionReason = decisionReason == null ? "" : decisionReason;
    }

    public String getRecommendation() {
        return recommendation;
    }

    public void setRecommendation(String recommendation) {
        this.recommendation = recommendation == null ? "" : recommendation;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes == null ? "" : notes;
    }
}
