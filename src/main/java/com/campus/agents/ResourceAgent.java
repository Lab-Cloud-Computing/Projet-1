package com.campus.agents;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.WakerBehaviour;
import jade.lang.acl.ACLMessage;

import java.util.PriorityQueue;
import java.util.Comparator;
import java.util.Queue;

public class ResourceAgent extends Agent {

    private boolean available = true;

    private int clock = 0;

    private boolean batchScheduled = false;

    private final Queue<ACLMessage> requests =
            new PriorityQueue<>(
                    Comparator
                            .comparingInt(ResourceAgent::getClock)
                            .thenComparing(
                                    msg -> msg.getSender().getName()
                            )
            );

    private static int getClock(ACLMessage msg) {

        return Integer.parseInt(
                msg.getUserDefinedParameter("clock")
        );
    }

    @Override
    protected void setup() {

        System.out.println(getLocalName() + " lancé");

        // Comportement 1 : réception des demandes

        addBehaviour(new CyclicBehaviour() {

            @Override
            public void action() {

                ACLMessage msg = receive();

                if (msg == null) {
                    block();
                    return;
                }

                if ("RESERVE".equals(msg.getContent())) {

                    int receivedClock = getClock(msg);

                    clock = Math.max(clock, receivedClock) + 1;

                    requests.offer(msg);

                    System.out.println(
                            "Reçu : "
                                    + msg.getSender().getLocalName()
                                    + " | Clock message = " + receivedClock
                                    + " | Clock local = " + clock
                    );

                    System.out.println(
                            "Demandes en attente : " + requests.size()
                    );

                    if (!batchScheduled) {

                        batchScheduled = true;

                        addBehaviour(
                                new WakerBehaviour(
                                        ResourceAgent.this, 3000
                                ) {

                                    @Override
                                    protected void onWake() {

                                        processRequests();

                                        batchScheduled = false;
                                    }
                                }
                        );
                    }
                }
            }
        });

    }

    private void processRequests() {

        while (!requests.isEmpty()) {

            ACLMessage msg = requests.poll();

            ACLMessage reply = msg.createReply();

            if (available) {

                available = false;

                reply.setPerformative(ACLMessage.INFORM);
                reply.setContent("ACCEPTED");

            } else {

                reply.setPerformative(ACLMessage.REFUSE);
                reply.setContent("REFUSED");
            }

            // Augmenter l'horloge avant la réponse
            clock++;

            reply.addUserDefinedParameter(
                    "clock", String.valueOf(clock)
            );

            send(reply);

            System.out.println(
                    "Traité : "
                            + msg.getSender().getLocalName()
                            + " | Clock demande = " + getClock(msg)
                            + " | Résultat = " + reply.getContent()
            );
        }
    }
}