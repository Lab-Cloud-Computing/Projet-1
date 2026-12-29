package com.campus.agents;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

public class ResourceAgent extends Agent {

    private boolean available = true;

    @Override
    protected void setup() {

        System.out.println(
                getLocalName() + " lancé"
        );

        addBehaviour(new CyclicBehaviour() {

            @Override
            public void action() {

                ACLMessage msg = receive();

                if (msg != null) {

                    if ("RESERVE".equals(msg.getContent())) {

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
                                msg.getSender().getLocalName()
                                        + " : "
                                        + reply.getContent()
                        );
                    }

                } else {
                    block();
                }
            }
        });
    }
}