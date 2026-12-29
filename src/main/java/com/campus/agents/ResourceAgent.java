package com.campus.agents;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.TickerBehaviour;
import jade.lang.acl.ACLMessage;

import java.util.Queue;
import java.util.ArrayDeque;

public class ResourceAgent extends Agent {

    private boolean available = true;

    private final Queue<ACLMessage> requests =
            new ArrayDeque<>();

    @Override
    protected void setup() {

        System.out.println(getLocalName() + " lancé");

        // Comportement 1 : réception des demandes

        addBehaviour(new CyclicBehaviour() {

            @Override
            public void action() {

                ACLMessage msg = receive();

                if (msg != null) {

                    if ("RESERVE".equals(msg.getContent())) {

                        requests.offer(msg);

                        System.out.println(
                                "Demande reçue : "
                                        + msg.getSender().getLocalName()
                        );

                        System.out.println(
                                "Demandes en attente : "
                                        + requests.size()
                        );
                    }

                } else {
                    block();
                }
            }
        });

        // Comportement 2 : traitement FIFO

        addBehaviour(new TickerBehaviour(this, 2000) {

            @Override
            protected void onTick() {

                ACLMessage msg = requests.poll();

                if (msg == null) {
                    return;
                }

                ACLMessage reply = msg.createReply();

                if (available) {

                    available = false;

                    reply.setPerformative(ACLMessage.INFORM);
                    reply.setContent("ACCEPTED");

                } else {

                    reply.setPerformative(ACLMessage.REFUSE);
                    reply.setContent("REFUSED");
                }

                send(reply);

                System.out.println(
                        "Demande traitée : "
                                + msg.getSender().getLocalName()
                                + " -> "
                                + reply.getContent()
                );
            }
        });
    }
}