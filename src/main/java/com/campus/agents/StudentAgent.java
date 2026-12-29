package com.campus.agents;

import jade.core.Agent;
import jade.core.AID;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

public class StudentAgent extends Agent {

    @Override
    protected void setup() {

        System.out.println(
                getLocalName() + " lancé"
        );

        ACLMessage msg = new ACLMessage(
                ACLMessage.REQUEST
        );

        msg.addReceiver(
                new AID("resource", AID.ISLOCALNAME)
        );

        msg.setContent("RESERVE");

        send(msg);

        System.out.println("Demande RESERVE envoyée");

        addBehaviour(new CyclicBehaviour() {

            @Override
            public void action() {

                ACLMessage reply = receive();

                if (reply != null) {

                    System.out.println(
                            "Réponse reçue : "
                                    + reply.getContent()
                    );

                } else {
                    block();
                }
            }
        });
    }
}