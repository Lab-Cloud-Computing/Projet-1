package com.campus.agents;

import jade.core.Agent;
import jade.core.AID;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.WakerBehaviour;
import jade.core.behaviours.TickerBehaviour;
import jade.lang.acl.ACLMessage;

import java.util.TreeSet;

public class CoordinatorAgent extends Agent {

    private int id;
    private int leaderId = -1;

    private final TreeSet<Integer> knownIds =
            new TreeSet<>();

    private long lastPongNanos;

    private boolean failoverRequested = false;

    private boolean backupActive = false;

    @Override
    protected void setup() {

        id = Integer.parseInt(
                getArguments()[0].toString()
        );

        knownIds.add(id);

        System.out.println(
                getLocalName() + " lance | ID = " + id
        );

        // Reception des messages
        addBehaviour(new CyclicBehaviour() {

            @Override
            public void action() {

                ACLMessage msg = receive();

                if (msg == null) {
                    block();
                    return;
                }

                if (msg.getPerformative()
                        != ACLMessage.INFORM) {
                    return;
                }

                String content = msg.getContent();

                if (content == null) {
                    return;
                }

                // Reception des IDs
                if (content.startsWith("ID:")) {

                    int receivedId = Integer.parseInt(
                            content.substring(3)
                    );

                    knownIds.add(receivedId);

                    System.out.println(
                            getLocalName()
                                    + " connait les IDs : "
                                    + knownIds
                    );
                }

                // Reception du leader
                else if (content.startsWith("LEADER:")) {

                    leaderId = Integer.parseInt(
                            content.substring(7)
                    );

                    knownIds.add(leaderId);

                    System.out.println(
                            getLocalName()
                                    + " reconnait le leader : "
                                    + leaderId
                    );
                }

                // Reception d'un PONG
                else if (
                        "PONG".equals(content)
                                && "resource".equals(
                                msg.getSender().getLocalName()
                        )
                ) {

                    lastPongNanos = System.nanoTime();

                    System.out.println(
                            "PONG recu : ResourceAgent actif"
                    );
                }

                // Confirmation de l'activation du backup
                else if (
                        "ACTIVE".equals(content)
                                && "backup".equals(
                                msg.getSender().getLocalName()
                        )
                ) {

                    backupActive = true;

                    System.out.println(
                            "FAILOVER REUSSI : BackupAgent actif"
                    );
                }
            }
        });

        // Partager les identifiants
        addBehaviour(new WakerBehaviour(this, 1500) {

            @Override
            protected void onWake() {

                broadcast("ID:" + id);
            }
        });

        // Election du leader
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

        if (candidate == id) {

            leaderId = id;

            System.out.println(
                    getLocalName() + " EST LE LEADER"
            );

            broadcast("LEADER:" + id);

            // Seul le leader demarre Heartbeat
            startHeartbeat();

        } else {

            System.out.println(
                    getLocalName()
                            + " attend le leader "
                            + candidate
            );
        }
    }

    private void sendCommand(
            String receiver,
            String content
    ) {

        ACLMessage msg =
                new ACLMessage(ACLMessage.REQUEST);

        msg.addReceiver(
                new AID(receiver, AID.ISLOCALNAME)
        );

        msg.setContent(content);

        send(msg);
    }

    private void startHeartbeat() {

        lastPongNanos = System.nanoTime();

        System.out.println("Heartbeat demarre");

        addBehaviour(new TickerBehaviour(this, 2000) {

            @Override
            protected void onTick() {

                // Uniquement le leader
                if (leaderId != id) {
                    return;
                }

                // Si le failover a deja ete demande
                if (failoverRequested) {

                    // Reessayer si le backup
                    // n'a pas confirme son activation
                    if (!backupActive) {

                        sendCommand(
                                "backup", "ACTIVATE"
                        );
                    }

                    return;
                }

                // Temps depuis le dernier PONG
                long elapsed =
                        (System.nanoTime() - lastPongNanos)
                                / 1_000_000;

                // Detection de panne
                if (elapsed >= 6000) {

                    System.out.println(
                            "PANNE SUSPECTEE : ResourceAgent"
                    );

                    failoverRequested = true;

                    sendCommand(
                            "backup", "ACTIVATE"
                    );

                    System.out.println(
                            "Activation du BackupAgent demandee"
                    );

                } else {

                    sendCommand(
                            "resource", "PING"
                    );

                    System.out.println("PING envoye");
                }
            }
        });
    }
}