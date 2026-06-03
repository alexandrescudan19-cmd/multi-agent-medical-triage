package agents;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

import java.util.HashMap;
import java.util.Map;

public class CoordinatorAgent extends Agent {

    private final Map<String, String> caseStages = new HashMap<>();

    protected void setup() {
        System.out.println("CoordinatorAgent started");

        addBehaviour(new CyclicBehaviour() {
            @Override
            public void action() {
                ACLMessage msg = receive();
                if (msg == null) {
                    block();
                    return;
                }

                String sender = msg.getSender().getLocalName();
                MedicalCase medicalCase = MedicalCase.fromPayload(msg.getContent());

                System.out.println("Coordinator received from " + sender + " for case " + medicalCase.getCaseId());

                if ("user".equals(sender)) {
                    medicalCase.setStage("triage");
                    caseStages.put(medicalCase.getCaseId(), "triage");
                    sendTo("triage", medicalCase);
                } else if ("triage".equals(sender)) {
                    medicalCase.setStage("knowledge");
                    caseStages.put(medicalCase.getCaseId(), "knowledge");
                    sendTo("knowledge", medicalCase);
                } else if ("knowledge".equals(sender)) {
                    medicalCase.setStage("decision");
                    caseStages.put(medicalCase.getCaseId(), "decision");
                    sendTo("decision", medicalCase);
                } else if ("decision".equals(sender)) {
                    medicalCase.setStage("recommendation");
                    caseStages.put(medicalCase.getCaseId(), "recommendation");
                    sendTo("recommendation", medicalCase);
                } else if ("recommendation".equals(sender)) {
                    medicalCase.setStage("completed");
                    caseStages.put(medicalCase.getCaseId(), "completed");
                    sendTo("user", medicalCase);
                }
            }
        });
    }

    private void sendTo(String agentName, MedicalCase medicalCase) {
        ACLMessage msg = new ACLMessage(ACLMessage.REQUEST);
        msg.addReceiver(new AID(agentName, AID.ISLOCALNAME));
        msg.setConversationId(medicalCase.getCaseId());
        msg.setContent(medicalCase.toPayload());
        send(msg);
    }
}
