package controls;

import normal.GossipAbstract;
import normal.NormalGossip;
import others.Global;
import peersim.config.Configuration;
import peersim.core.CommonState;
import peersim.core.Control;
import peersim.core.Network;
import priority.PriorityGossipAbstract;

public class RoundStats implements Control {
    // Parameters from config file
    private static final String PAR_PROTOCOL_ID = "protocol";
    private static final String PAR_DENSITY = "density";
    private final int protocolId;
    private double density;


    public RoundStats(String prefix) {
        this.protocolId = Configuration.getPid(prefix + "." + PAR_PROTOCOL_ID);
        this.density = Configuration.getDouble(prefix + "." + PAR_DENSITY);

        // Print the csv header
        System.out.println("round,"
                + "nodes,nodesP,nodesS,"
                + "nodesSent,nodesSentP,nodesSentS,"
                + "nodesRecv,nodesRecvP,nodesRecvS,"
                + "msgSent,msgSentP,msgSentS,"
                + "msgRecv,msgRecvP,msgRecvS,"
                + "msgInfect,msgInfectP,msgInfectS");
    }

    /*
     * Implementation of interfaces
     */

    // Compute some round stats
    @Override
    public boolean execute() {
        // Gather the informations from the nodes
        long primary = 0;
        long secondary = 0;
        long messagesSentByPrimary = 0;
        long messagesSentBySecondary= 0;
        long messagesReceivedByPrimary = 0;
        long messagesReceivedBySecondary = 0;
        long primaryWhoSent = 0;
        long secondaryWhoSent = 0;
        long primaryWhoReceived = 0;
        long secondaryWhoReceived = 0;

        for (int i = 0; i < Network.size(); i++) {
            GossipAbstract ga = (GossipAbstract) Network.get(i).
                    getProtocol(protocolId);
            long sent = ga.getNumberOfMessagesSent();
            long recv = ga.getNumberOfMessagesReceived();

            // Nodes in normal gossip are considered as primary
            if (ga instanceof NormalGossip
                    || ((PriorityGossipAbstract) ga).isPrimary()) {
                primary++;
                messagesSentByPrimary += sent;
                messagesReceivedByPrimary += recv;
                if (sent > 0) primaryWhoSent++ ;
                if (recv > 0) primaryWhoReceived++ ;
            } else {
                secondary++;
                messagesSentBySecondary += sent;
                messagesReceivedBySecondary += recv;
                if (sent > 0) secondaryWhoSent++ ;
                if (recv > 0) secondaryWhoReceived++ ;
            }
        }

        // Compute all the things, avoid divisions by zero
        double percentagePrimarySent = 0;
        double percentageSecondarySent = 0;
        double percentagePrimaryReceived = 0;
        double percentageSecondaryReceived = 0;
        double ratioMessagesPerInfectionPrimary = 0;
        double ratioMessagesPerInfectionSecondary = 0;

        if (primary > 0) {
            percentagePrimarySent = 100.0 * primaryWhoSent / primary;
            percentagePrimaryReceived = 100.0 * primaryWhoReceived / primary;
        }
        if (secondary > 0) {
            percentageSecondarySent = 100.0 * secondaryWhoSent / secondary;
            percentageSecondaryReceived = 100.0 * secondaryWhoReceived / secondary;
        }
        if (primaryWhoReceived > 0) {
            ratioMessagesPerInfectionPrimary =
                    messagesReceivedByPrimary / primaryWhoReceived;
        }
        if (secondaryWhoReceived > 0) {
            ratioMessagesPerInfectionSecondary =
                    messagesReceivedBySecondary / secondaryWhoReceived;
        }

        // If it's normal gossip, nullify the weight of the secondary nodes
        if ((GossipAbstract) Network.get(0).getProtocol(protocolId)
                instanceof NormalGossip) {
            density = 1;
        }

        // Compute the weighted sums
        double percentageAllSent = percentagePrimarySent * density
                + percentageSecondarySent * (1-density);
        double percentageAllReceived = percentagePrimaryReceived * density
                + percentageSecondaryReceived * (1-density);
        long messagesSentByAll =
                messagesSentByPrimary + messagesSentBySecondary;
        long messagesReceivedByAll =
                messagesReceivedByPrimary + messagesReceivedBySecondary;
        double ratioMessagesPerInfectionAll =
                ratioMessagesPerInfectionPrimary * density
                + ratioMessagesPerInfectionSecondary * (1-density);

        // TODO: bug? percentageSent is always the same as percentageReceived

        // Print the round data as a csv line
        System.out.println(Global.format("%02d,"
                + "%d,%d,%d,"
                + "%f,%f,%f,"
                + "%f,%f,%f,"
                + "%d,%d,%d,"
                + "%d,%d,%d,"
                + "%f,%f,%f",
                CommonState.getIntTime(),

                primary+secondary,
                primary,
                secondary,

                percentageAllSent,
                percentagePrimarySent,
                percentageSecondarySent,

                percentageAllReceived,
                percentagePrimaryReceived,
                percentageSecondaryReceived,

                messagesSentByAll,
                messagesSentByPrimary,
                messagesSentBySecondary,

                messagesReceivedByAll,
                messagesReceivedByPrimary,
                messagesReceivedBySecondary,

                ratioMessagesPerInfectionAll,
                ratioMessagesPerInfectionPrimary,
                ratioMessagesPerInfectionSecondary
                ));

        return false;
    }

}
