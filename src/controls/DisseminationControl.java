package controls;

import normal.GossipAbstract;
import normal.NormalGossip;
import others.Global;
import peersim.config.Configuration;
import peersim.core.CommonState;
import peersim.core.Control;
import peersim.core.Network;
import priority.PriorityGossipAbstract;

public class DisseminationControl implements Control {
    // Parameters from config file
    private static final String PAR_PROTOCOL_ID = "protocolId";
    private final int protocolId;

    // Use to stop the printing when there is a convergence in the stats
    private double v1, v2, v3, v4;

    public DisseminationControl(String prefix) {
        this.protocolId = Configuration.getPid(prefix + "." + PAR_PROTOCOL_ID);
        this.v1 = this.v2 = this.v3 = this.v4 = 0;
    }

    /*
     * Implementation of interfaces
     */

    // Compute some stats about information dissemination, number of messages
    // per infection
    @Override
    public boolean execute() {
        long primaryNodes = 0, secondaryNodes = 0;
        long primaryReceivedMessages = 0, secondaryReceivedMessages = 0;
        long primaryInfectedNodes = 0, secondaryInfectedNodes = 0;

        // Gather the informations from the nodes
        for (int i = 0; i < Network.size(); i++) {
            GossipAbstract ga = (GossipAbstract) Network.get(i).
                    getProtocol(protocolId);

            if (ga instanceof NormalGossip) {
                primaryNodes++;
                primaryReceivedMessages += ga.getNumberOfReceivedMessages();
                primaryInfectedNodes += ga.getSizeOfReceivedMessagesMap();

            } else {
                // Priority gossip
                if (((PriorityGossipAbstract) ga).isPrimary()) {
                    primaryNodes++;
                    primaryReceivedMessages += ga.getNumberOfReceivedMessages();
                    primaryInfectedNodes += ga.getSizeOfReceivedMessagesMap();
                } else {
                    secondaryNodes++;
                    secondaryReceivedMessages += ga.getNumberOfReceivedMessages();
                    secondaryInfectedNodes += ga.getSizeOfReceivedMessagesMap();
                }
            }
        }

        // Compute all the things, avoid divisions by zero
        double primaryPercentageNodesInfected = 0;
        double primaryRatioMessagesPerInfection = 0;
        double secondaryPercentageNodesInfected = 0;
        double secondaryRatioMessagesPerInfection = 0;
        if (primaryNodes > 0) {
            primaryPercentageNodesInfected =
                    100.0 * primaryInfectedNodes / primaryNodes;
        }
        if (primaryInfectedNodes > 0) {
            primaryRatioMessagesPerInfection =
                    primaryReceivedMessages / primaryInfectedNodes;
        }
        if (secondaryNodes > 0) {
            secondaryPercentageNodesInfected =
                    100.0 * secondaryInfectedNodes / secondaryNodes;
        }
        if (secondaryInfectedNodes > 0) {
            secondaryRatioMessagesPerInfection =
                    secondaryReceivedMessages / secondaryInfectedNodes;
        }

        // Don't print stats if the system has converged
        // 100% dissemination, 2 identical consecutive rounds
        if (v1 == 100 && v3 == 100
                && v1 == primaryPercentageNodesInfected
                && v2 == primaryRatioMessagesPerInfection
                && v3 == secondaryPercentageNodesInfected
                && v4 == secondaryRatioMessagesPerInfection) {
            return false;
        }

        // Print differently depending on which gossip is used
        if (secondaryNodes == 0) {
            // Normal gossip
            System.out.println(Global.format(
                    "#%03d\tdissemination: %.5f\tmessages: %.2f",
                    CommonState.getIntTime(),
                    primaryPercentageNodesInfected,
                    primaryRatioMessagesPerInfection));
        } else {
            // Priority gossip
            System.out.println(Global.format(
                    "#%03d\tdissemination: (%.5f, %.5f)\tmessages: (%.2f, %.2f)",
                    CommonState.getIntTime(),
                    primaryPercentageNodesInfected,
                    secondaryPercentageNodesInfected,
                    primaryRatioMessagesPerInfection,
                    secondaryRatioMessagesPerInfection));
        }

        // Save stats for the next round to avoid repetitive prints
        v1 = primaryPercentageNodesInfected;
        v2 = primaryRatioMessagesPerInfection;
        v3 = secondaryPercentageNodesInfected;
        v4 = secondaryRatioMessagesPerInfection;

        // TODO: maybe stop the simulation once we hit 100% (return true)
        // Continue the simulation
        return false;
    }

}
