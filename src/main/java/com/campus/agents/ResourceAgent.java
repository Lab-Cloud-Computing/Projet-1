package com.campus.agents;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.WakerBehaviour;
import jade.lang.acl.ACLMessage;

import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Queue;

public class ResourceAgent extends Agent {

    private boolean available = true;
    private boolean active;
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

    protected boolean startsActive() {
        return true;
    }

    private static int getClock(ACLMessage msg) {

        return Integer.parseInt(
                msg.getUserDefinedParameter("clock")
        );
    }

    @Override
    protected void setup() {

        active = startsActive();

        System.out.println(
                getLocalName()
                        + (active ? " ACTIVE" : " STANDBY")
        );

        // Comportement 1 : réception des demandes

        addBehaviour(new CyclicBehaviour() {

            @Override
            public void action() {

                ACLMessage msg = receive();

                if (msg == null) {
                    block();
                    return;
                }

                String content = msg.getContent();

                // Heartbeat
                if ("PING".equals(content)) {

                    if (active) {
                        replyControl(msg, "PONG");
                    }

                    return;
                }

                // Activation du BackupAgent
                if ("ACTIVATE".equals(content)) {

                    active = true;

                    System.out.println(
                            getLocalName() + " ACTIVE"
                    );

                    replyControl(msg, "ACTIVE");

                    return;
                }

                // Gestion des reservations
                if ("RESERVE".equals(content)) {

                    int receivedClock = getClock(msg);

                    clock = Math.max(
                            clock, receivedClock
                    ) + 1;

                    // Un agent en standby refuse
                    // les demandes de reservation
                    if (!active) {

                        replyReservation(
                                msg,
                                ACLMessage.REFUSE,
                                "STANDBY"
                        );

                        return;
                    }

                    requests.offer(msg);

                    System.out.println(
                            "Recu : "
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

            String result;

            if (available) {

                available = false;

                result = "ACCEPTED";

                replyReservation(
                        msg,
                        ACLMessage.INFORM,
                        result
                );

            } else {

                result = "REFUSED";

                replyReservation(
                        msg,
                        ACLMessage.REFUSE,
                        result
                );
            }

            System.out.println(
                    "Traite : "
                            + msg.getSender().getLocalName()
                            + " | Clock demande = " + getClock(msg)
                            + " | Resultat = " + result
            );
        }
    }

    private void replyReservation(
            ACLMessage request,
            int performative,
            String content
    ) {

        ACLMessage reply = request.createReply();

        reply.setPerformative(performative);

        reply.setContent(content);

        clock++;

        reply.addUserDefinedParameter(
                "clock", String.valueOf(clock)
        );

        send(reply);
    }

    private void replyControl(
            ACLMessage request,
            String content
    ) {

        ACLMessage reply = request.createReply();

        reply.setPerformative(ACLMessage.INFORM);

        reply.setContent(content);

        send(reply);
    }
}