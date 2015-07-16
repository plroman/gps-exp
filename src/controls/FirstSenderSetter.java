package controls;

import normal.GossipAbstract;
import peersim.config.Configuration;
import peersim.core.CommonState;
import peersim.core.Control;
import peersim.core.Network;
import priority.PriorityGossipAbstract;

public class FirstSenderSetter implements Control {
    // Parameters from config file
    private static final String PAR_PROTOCOL_ID = "protocolId";
    private final int protocolId;


    public FirstSenderSetter(String prefix) {
        this.protocolId = Configuration.getPid(prefix + "." + PAR_PROTOCOL_ID);
    }

    /*
     * Implementation of interfaces
     */

    @Override
    public boolean execute() {
        // Set all the nodes as non first sender
        for (int i = 0; i < Network.size(); i++) {
            GossipAbstract ga = (GossipAbstract) Network.get(i)
                    .getProtocol(protocolId);
            ga.setFirstSender(false);
        }

        GossipAbstract ga = (GossipAbstract) Network.get(0)
                .getProtocol(protocolId);
        if (ga instanceof PriorityGossipAbstract) {
            // Priority gossip: first sender is the first node in P
            for (int i = 0; i < Network.size(); i++) {
                PriorityGossipAbstract pga = (PriorityGossipAbstract)
                        Network.get(i).getProtocol(protocolId);
                if (pga.isPrimary()) {
                    pga.setFirstSender(true);
                    break;
                }
            }
        } else {
            // Normal gossip: first sender is the first node
            ga.setFirstSender(true);
        }

        // Continue the simulation
        return false;
    }

}
