package agents;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import agents.MedicalCase;
import agents.MedicalCaseRepository;
import ui.MedicalUI;

import javax.swing.SwingUtilities;

public class UserAgent extends Agent {

    private MedicalUI ui;
    private MedicalCaseRepository repository;

    protected void setup() {
        System.out.println("UserAgent started");
        repository = new MedicalCaseRepository();

        SwingUtilities.invokeLater(() -> ui = new MedicalUI(this, repository));

        addBehaviour(new CyclicBehaviour() {
            @Override
            public void action() {
                ACLMessage msg = receive();
                if (msg == null) {
                    block();
                    return;
                }

                MedicalCase result = MedicalCase.fromPayload(msg.getContent());
                System.out.println("FINAL: " + result.toPayload());

                repository.save(result);

                if (ui != null) {
                    ui.displayResult(result);
                    ui.addHistoryItem(result);
                }
            }
        });
    }
}
