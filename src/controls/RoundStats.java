package controls;

import java.util.HashMap;
import java.util.Map;

import gossip.GossipAbstract;
import gossip.SimpleGossip;
import gossip.PriorityGossipAbstract;
import others.Global;
import peersim.config.Configuration;
import peersim.core.CommonState;
import peersim.core.Control;
import peersim.core.Network;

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
                + "msgInfect,msgInfectP,msgInfectS,"
                + "consist,consistP,consistS");
    }

    /*
     * Implementation of interfaces
     */

    // Compute some round stats
    @Override
    public boolean execute() {
        // This control is executed before the protocol, so nothing is ever
        // seen by this control at round 0
        if (CommonState.getIntTime() == 0) {
            return false;
        }

        // If it's simple gossip, nullify the weight of the secondary nodes
        if ((GossipAbstract) Network.get(0).getProtocol(protocolId)
                instanceof SimpleGossip) {
            density = 1;
        }

        // Gather the messages informations from the nodes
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
            long recv = ga.getNumberOfMessagesReceived()
                    - ga.getNumberOfMessagesSentAsSource();

            // Nodes in simple gossip are considered as primary
            if (ga instanceof SimpleGossip
                    || ((PriorityGossipAbstract) ga).isPrimary()) {
                primary++;
                messagesSentByPrimary += sent;
                messagesReceivedByPrimary += recv;
                if (sent > 0) primaryWhoSent++;
                if (recv > 0) primaryWhoReceived++;
            } else {
                secondary++;
                messagesSentBySecondary += sent;
                messagesReceivedBySecondary += recv;
                if (sent > 0) secondaryWhoSent++;
                if (recv > 0) secondaryWhoReceived++;
            }
        }

        // Compute all the messages stats, avoid divisions by zero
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

        // Gather the consistency informations from the nodes
        Map<Long, Long> mapHashHitInPrimary = new HashMap<>();
        Map<Long, Long> mapHashHitInSecondary = new HashMap<>();
        for (int i = 0; i < Network.size(); i++) {
            GossipAbstract ga = (GossipAbstract) Network.get(i).
                    getProtocol(protocolId);

            // Ignore when data isn't received yet
            if (ga.getReplicatedData() == null ||
                    ga.getReplicatedData().query(null) == null) {
                continue;
            }

            // One map for primary nodes, on for secondaries
            Map<Long, Long> map;
            if (ga instanceof SimpleGossip
                    || ((PriorityGossipAbstract) ga).isPrimary()) {
                map = mapHashHitInPrimary;
            } else {
                map = mapHashHitInSecondary;
            }

            // Update the map for every node
            long hash = ga.getReplicatedData().query(null).hashCode();
            if (map.containsKey(hash)) {
                long hit = map.get(hash) + 1;
                map.put(hash, hit);
            } else {
                map.put(hash, 1L);
            }
        }

        // Compute the consistency stats
        long topHitInPrimary = 0;
        long topHitInSecondary = 0;
        double percentagePrimaryConsistent = 0;
        double percentageSecondaryConsistent = 0;
        for (Long hit: mapHashHitInPrimary.values()) {
            topHitInPrimary = Math.max(topHitInPrimary, hit);
        }
        for (Long hit: mapHashHitInSecondary.values()) {
            topHitInSecondary = Math.max(topHitInSecondary, hit);
        }
        if (primary > 0) {
            percentagePrimaryConsistent = 100.0 * topHitInPrimary / primary;
        }
        if (secondary > 0) {
            percentageSecondaryConsistent = 100.0 *  topHitInSecondary / secondary;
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
        double percentageAllConsistent =
                percentagePrimaryConsistent * density
                + percentageSecondaryConsistent * (1 - density);

        // Print the round data as a csv line
        System.out.println(Global.format("%02d,"
                + "%d,%d,%d,"
                + "%f,%f,%f,"
                + "%f,%f,%f,"
                + "%d,%d,%d,"
                + "%d,%d,%d,"
                + "%f,%f,%f,"
                + "%f,%f,%f",
                CommonState.getIntTime() - 1,
                // -1 because executed before protocol (it's actually the stats
                // of the previous round)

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
                ratioMessagesPerInfectionSecondary,

                percentageAllConsistent,
                percentagePrimaryConsistent,
                percentageSecondaryConsistent
                ));

        // Continue the simulation
        return false;
    }

}
