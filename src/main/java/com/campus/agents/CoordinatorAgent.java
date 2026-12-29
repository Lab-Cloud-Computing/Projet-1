package com.campus.agents;

import jade.core.Agent;
import jade.core.AID;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.WakerBehaviour;
import jade.lang.acl.ACLMessage;

import java.util.TreeSet;

public class CoordinatorAgent extends Agent {

    private int id;

    private int leaderId = -1;

    private final TreeSet<Integer> knownIds =
            new TreeSet<>();

    @Override
    protected void setup() {

        // Récupérer l'identifiant
        id = Integer.parseInt(
                getArguments()[0].toString()
        );

        knownIds.add(id);

        System.out.println(
                getLocalName() + " lancé | ID = " + id
        );

        // Comportement 1 : recevoir les messages
        addBehaviour(new CyclicBehaviour() {

            @Override
            public void action() {

                ACLMessage msg = receive();

                if (msg == null) {
                    block();
                    return;
                }

                if (msg.getPerformative() != ACLMessage.INFORM) {
                    return;
                }

                String content = msg.getContent();

                if (content == null) {
                    return;
                }

                // Réception d'un identifiant
                if (content.startsWith("ID:")) {

                    int receivedId = Integer.parseInt(
                            content.substring(3)
                    );

                    knownIds.add(receivedId);

                    System.out.println(
                            getLocalName()
                                    + " connaît les IDs : "
                                    + knownIds
                    );
                }

                // Réception du leader élu
                else if (content.startsWith("LEADER:")) {

                    leaderId = Integer.parseInt(
                            content.substring(7)
                    );

                    knownIds.add(leaderId);

                    System.out.println(
                            getLocalName()
                                    + " reconnaît le leader : "
                                    + leaderId
                    );
                }
            }
        });

        // Comportement 2 : partager son ID
        addBehaviour(new WakerBehaviour(this, 1500) {

            @Override
            protected void onWake() {

                broadcast("ID:" + id);
            }
        });

        // Comportement 3 : lancer l'élection
        addBehaviour(new WakerBehaviour(this, 5000) {

            @Override
            protected void onWake() {

                electLeader();
            }
        });
    }

    private void broadcast(String content) {

        ACLMessage msg =
                new ACLMessage(ACLMessage.INFORM);

        for (int i = 1; i <= 3; i++) {

            if (i != id) {

                msg.addReceiver(
                        new AID(
                                "coordinator" + i,
                                AID.ISLOCALNAME
                        )
                );
            }
        }

        msg.setContent(content);

        send(msg);

        System.out.println(
                getLocalName() + " envoie : " + content
        );
    }

    private void electLeader() {

        int candidate = knownIds.last();

        System.out.println(
                getLocalName()
                        + " sélectionne le candidat : "
                        + candidate
        );

        if (candidate == id) {

            leaderId = id;

            System.out.println(
                    getLocalName() + " EST LE LEADER"
            );

            broadcast("LEADER:" + id);

        } else {

            System.out.println(
                    getLocalName()
                            + " attend la confirmation du leader "
                            + candidate
            );
        }
    }
}