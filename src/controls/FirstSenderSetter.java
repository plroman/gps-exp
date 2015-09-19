package controls;

import gossip.GossipAbstract;
import peersim.config.Configuration;
import peersim.core.Control;
import peersim.core.Network;

public class FirstSenderSetter implements Control {
    // Parameters from config file
    private static final String PAR_PROTOCOL_ID = "protocol";
    private static final String PAR_NUMBER_SENDERS = "numberSenders";
    private final int protocolId;
    private final int numberSenders;


    public FirstSenderSetter(String prefix) {
        this.protocolId = Configuration.getPid(prefix + "." + PAR_PROTOCOL_ID);
        this.numberSenders = Configuration.getInt(prefix + "." + PAR_NUMBER_SENDERS);
    }

    /*
     * Implementation of interfaces
     */

    @Override
    public boolean execute() {
        // Set only "numberSenders" nodes as first senders
        for (int i = 0; i < numberSenders && i < Network.size(); i++) {
            GossipAbstract ga = (GossipAbstract) Network.get(i)
                    .getProtocol(protocolId);
            ga.setFirstSender(true);
        }
        for (int i = numberSenders; i < Network.size(); i++) {
            GossipAbstract ga = (GossipAbstract) Network.get(i)
                    .getProtocol(protocolId);
            ga.setFirstSender(false);
        }
        return false;
    }

}
