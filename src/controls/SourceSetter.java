package controls;

import gossip.GossipAbstract;
import peersim.config.Configuration;
import peersim.core.Control;
import peersim.core.Network;

public class SourceSetter implements Control {
    // Parameters from config file
    private static final String PAR_PROTOCOL_ID = "protocol";
    private static final String PAR_NUMBER_SOURCES = "numberSources";
    private final int protocolId;
    private final int numberSources;


    public SourceSetter(String prefix) {
        this.protocolId = Configuration.getPid(prefix + "." + PAR_PROTOCOL_ID);
        this.numberSources = Configuration.getInt(prefix + "." + PAR_NUMBER_SOURCES);
    }

    /*
     * Implementation of interfaces
     */

    @Override
    public boolean execute() {
        // Set only "numberSources" nodes as first senders
        for (int i = 0; i < numberSources && i < Network.size(); i++) {
            GossipAbstract ga = (GossipAbstract) Network.get(i)
                    .getProtocol(protocolId);
            ga.setSource(true);
        }
        for (int i = numberSources; i < Network.size(); i++) {
            GossipAbstract ga = (GossipAbstract) Network.get(i)
                    .getProtocol(protocolId);
            ga.setSource(false);
        }
        return false;
    }

}
