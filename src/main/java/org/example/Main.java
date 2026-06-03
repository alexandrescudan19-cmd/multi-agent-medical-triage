package org.example;

import jade.core.Runtime;
import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.wrapper.ContainerController;

import java.util.concurrent.CountDownLatch;

public class Main {
    public static void main(String[] args) {
        try {
            Runtime rt = Runtime.instance();
            Profile p = new ProfileImpl();
            p.setParameter(Profile.GUI, "true");

            ContainerController container = rt.createMainContainer(p);

            container.createNewAgent("coordinator", "agents.CoordinatorAgent", null).start();
            container.createNewAgent("triage", "agents.TriageAgent", null).start();
            container.createNewAgent("knowledge", "agents.KnowledgeAgent", null).start();
            container.createNewAgent("decision", "agents.DecisionMakingAgent", null).start();
            container.createNewAgent("recommendation", "agents.RecommendationAgent", null).start();
            container.createNewAgent("user", "agents.UserAgent", null).start();

            // Keep the JVM alive so the JADE container and Swing UI remain running.
            new CountDownLatch(1).await();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
