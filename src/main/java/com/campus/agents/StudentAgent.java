package com.campus.agents;

import jade.core.Agent;
import jade.core.AID;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

public class StudentAgent extends Agent {

    private int clock = 0;

    @Override
    protected void setup() {

        System.out.println(
                getLocalName() + " lance"
        );

        Object[] args = getArguments();

        String destination = "resource";

        // Simuler des evenements locaux
        if (args != null && args.length > 0) {

            int events = Integer.parseInt(
                    args[0].toString()
            );

            for (int i = 0; i < events; i++) {
                clock++;
            }
        }

        // Choisir l'agent destinataire
        if (args != null && args.length > 1) {

            destination = args[1].toString();
        }

        clock++;

        ACLMessage msg =
                new ACLMessage(ACLMessage.REQUEST);

        msg.addReceiver(
                new AID(destination, AID.ISLOCALNAME)
        );

        msg.setContent("RESERVE");

        msg.addUserDefinedParameter(
                "clock", String.valueOf(clock)
        );

        send(msg);

        System.out.println(
                "RESERVE envoye a " + destination
                        + " | Clock = " + clock
        );

        addBehaviour(new CyclicBehaviour() {

            @Override
            public void action() {

                ACLMessage reply = receive();

                if (reply == null) {
                    block();
                    return;
                }

                String value =
                        reply.getUserDefinedParameter("clock");

                if (value != null) {

                    int receivedClock =
                            Integer.parseInt(value);

                    clock = Math.max(
                            clock, receivedClock
                    ) + 1;
                }

                System.out.println(
                        "Reponse : " + reply.getContent()
                                + " | Clock = " + clock
                );
            }
        });
    }
}